param([string]$Image = 'team-merge-app:latest', [switch]$QuietLogging)

$ErrorActionPreference = 'Stop'
$id = [Guid]::NewGuid().ToString('N').Substring(0, 8)
$network = "qaryati-write-$id"
$issuer = "$network-issuer"
$db = "$network-db"
$app = "$network-api"
$password = [Guid]::NewGuid().ToString('N')
$url = "http://${issuer}:8080"
$results = Join-Path $PSScriptRoot 'results'
New-Item -ItemType Directory -Force $results | Out-Null
$variant = if ($QuietLogging) { 'quiet' } else { 'debug' }
$report = Join-Path $results "write-$variant-$id.txt"

function Invoke-Docker {
    & docker @args
    if ($LASTEXITCODE -ne 0) { throw "Docker command failed (exit $LASTEXITCODE)." }
}

$oldToken = $env:AUTH_TOKEN
$started = @()
Invoke-Docker image inspect $Image --format '{{.Id}}' | Out-Null
Invoke-Docker network create $network | Out-Null
try {
    $source = Join-Path $PSScriptRoot 'write-test-issuer.cjs'
    Invoke-Docker run -d --rm --name $issuer --network $network --env "ISSUER=$url" --mount "type=bind,source=$source,target=/issuer.cjs,readonly" node:22-alpine node /issuer.cjs | Out-Null
    $started += $issuer
    Invoke-Docker run -d --rm --name $db --network $network -e POSTGRES_DB=qaryati -e POSTGRES_USER=qaryati -e "POSTGRES_PASSWORD=$password" postgres:16-alpine | Out-Null
    $started += $db

    $ready = $false
    for ($i = 0; $i -lt 30; $i++) {
        & docker exec $db pg_isready -h 127.0.0.1 -U qaryati -d qaryati | Out-Null
        if ($LASTEXITCODE -eq 0) { $ready = $true; break }
        Start-Sleep -Seconds 1
    }
    if (!$ready) { throw 'Test PostgreSQL did not start.' }

    $appArgs = @('run', '-d', '--rm', '--name', $app, '--network', $network, '-p', '127.0.0.1::8080',
        '-e', "DB_URL=jdbc:postgresql://${db}:5432/qaryati", '-e', 'DB_USER=qaryati',
        '-e', "DB_PASSWORD=$password", '-e', 'SPRING_DOCKER_COMPOSE_ENABLED=false',
        '-e', "SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=$url",
        '-e', "SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI=$url/jwks",
        '-e', 'SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_AUDIENCES=qaryati-perf')
    if ($QuietLogging) {
        $appArgs += @('-e', 'LOGGING_LEVEL_PS_QARYATI=INFO', '-e', 'LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_WEB=INFO',
            '-e', 'LOGGING_LEVEL_ORG_HIBERNATE_SQL=INFO', '-e', 'LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_TRANSACTION=INFO')
    }
    $appArgs += $Image
    Invoke-Docker @appArgs | Out-Null
    $started += $app
    $binding = Invoke-Docker port $app 8080/tcp
    $port = ($binding -split ':')[-1]
    $ready = $false
    for ($i = 0; $i -lt 45; $i++) {
        try {
            $health = Invoke-RestMethod "http://127.0.0.1:$port/actuator/health" -TimeoutSec 2
            if ($health.status -eq 'UP') { $ready = $true; break }
        } catch {}
        Start-Sleep -Seconds 1
    }
    if (!$ready) { throw 'Test Qaryati API did not become healthy.' }

    $env:AUTH_TOKEN = Invoke-Docker exec $issuer cat /tmp/editor-token
    $probe = Invoke-RestMethod "http://127.0.0.1:$port/api/v1/villages" -Method Post -Headers @{Authorization = "Bearer $env:AUTH_TOKEN"} -ContentType 'application/json' -Body '{"nameAr":"Write benchmark probe"}'
    if (!$probe.id) { throw 'Authenticated write probe did not return a village ID.' }

    Get-Content (Join-Path $PSScriptRoot 'write-load-test.js') -Raw |
        docker run --rm -i --network $network -e AUTH_TOKEN -e ALLOW_WRITES=yes -e "RUN_ID=$id" -e "BASE_URL=http://${app}:8080" grafana/k6 run - |
        Tee-Object -FilePath $report
    $result = $LASTEXITCODE
    $logs = @(docker logs $app 2>&1)
    $debugLines = @($logs | Select-String -SimpleMatch ' DEBUG ').Count
    "Application log sample count ($variant): $($logs.Count) lines, $debugLines DEBUG" |
        Tee-Object -FilePath $report -Append
    Write-Host "Result file: $report"
    if ($result -ne 0) { throw "k6 reported an unsuccessful run (exit $result)." }
} finally {
    $env:AUTH_TOKEN = $oldToken
    foreach ($container in $started) { docker stop $container | Out-Null }
    docker network rm $network | Out-Null
}
