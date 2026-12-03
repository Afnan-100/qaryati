param([string]$Image = 'team-merge-app:latest')
$ErrorActionPreference = 'Stop'
$id = [Guid]::NewGuid().ToString('N').Substring(0,8)
$net = "qaryati-search-$id"
$db = "$net-db"
$app = "$net-api"
$pw = [Guid]::NewGuid().ToString('N')
$out = Join-Path $PSScriptRoot "results/search-$id"
$started = @()

function D {
    & docker @args
    if ($LASTEXITCODE) { throw "Docker command failed (exit $LASTEXITCODE)." }
}
function Sql([string]$Query) {
    D exec $db psql -X -U qaryati -d qaryati -v ON_ERROR_STOP=1 -c $Query
}
function Measure-Search([string]$Phase) {
    foreach ($sql in @("select id from village where $predicate order by id desc limit 20",
                        "select count(*) from village where $predicate")) {
        Sql "explain (analyze, buffers) $sql" |
            Tee-Object -FilePath (Join-Path $out "plan-$Phase.txt") -Append
    }
    Get-Content (Join-Path $PSScriptRoot 'read-load-test.js') -Raw |
        docker run --rm -i --network $net -e "BASE_URL=http://${app}:8080" -e "READ_PATH=$path" grafana/k6 run - |
        Tee-Object -FilePath (Join-Path $out "read-$Phase.txt")
    if ($LASTEXITCODE) { Write-Warning "Check the k6 summary for $Phase." }
}

D image inspect $Image --format '{{.Id}}' | Out-Null
New-Item -ItemType Directory -Force $out | Out-Null
D network create $net | Out-Null
try {
    D run -d --rm --name $db --network $net -e POSTGRES_DB=qaryati -e POSTGRES_USER=qaryati -e "POSTGRES_PASSWORD=$pw" postgres:16-alpine | Out-Null
    $started += $db
    $ready = $false
    for ($i=0; $i -lt 30; $i++) {
        & docker exec $db pg_isready -h 127.0.0.1 -U qaryati -d qaryati | Out-Null
        if (!$LASTEXITCODE) { $ready = $true; break }
        Start-Sleep -Seconds 1
    }
    if (!$ready) { throw 'PostgreSQL did not start.' }
    D run -d --rm --name $app --network $net -p 127.0.0.1::8080 -e "DB_URL=jdbc:postgresql://${db}:5432/qaryati" -e DB_USER=qaryati -e "DB_PASSWORD=$pw" -e SPRING_DOCKER_COMPOSE_ENABLED=false $Image | Out-Null
    $started += $app
    $port = ((D port $app 8080/tcp) -split ':')[-1]
    $base = "http://127.0.0.1:$port"
    $ready = $false
    for ($i=0; $i -lt 45; $i++) {
        try {
            if ((Invoke-RestMethod "$base/actuator/health" -TimeoutSec 2).status -eq 'UP') {
                $ready = $true
                break
            }
        } catch {}
        Start-Sleep -Seconds 1
    }
    if (!$ready) { throw 'Qaryati did not start.' }
    Sql @'
-- This instance is disposable. Remove the migration indexes for the baseline.
drop index if exists idx_village_name_ar_trgm, idx_village_name_en_trgm, idx_village_name_origin_trgm;
insert into village (current_name_ar, current_name_en, name_origin, status)
select 'Fixture ' || n,
       (case when n % 1000 = 0 then 'needlebench ' else 'Village ' end) || n,
       'Synthetic benchmark origin ' || n, 'PUBLISHED'
from generate_series(1, 100000) as series(n);
-- Add 100 alias-only matches, one for each non-overlapping fixture.
insert into village_name (village_id, name, name_type, language)
select id, 'needlebench alias ' || id, 'ALTERNATIVE', 'en'
from village
where (substring(current_name_ar from '^Fixture ([0-9]+)$')::integer % 1000) = 1;
analyze village_name;
analyze village;
'@
    $path = '/api/v1/villages?q=needlebench&page=0&size=20&sort=id,desc'
    $predicate = "id in (select id from village where lower(current_name_ar) like '%needlebench%' or lower(current_name_en) like '%needlebench%' or lower(name_origin) like '%needlebench%' union select village_id from village_name where lower(name) like '%needlebench%')"
    $before = Invoke-RestMethod "$base$path"
    if ($before.content.Count -ne 20 -or $before.totalElements -ne 200) { throw 'Expected 200 matches and 20 results on the first page.' }
    Measure-Search before
    Sql @'
create extension if not exists pg_trgm;
create index idx_village_name_ar_trgm on village using gin (lower(current_name_ar) gin_trgm_ops);
create index idx_village_name_en_trgm on village using gin (lower(current_name_en) gin_trgm_ops);
create index idx_village_name_origin_trgm on village using gin (lower(name_origin) gin_trgm_ops);
analyze village;
'@
    $after = Invoke-RestMethod "$base$path"
    if (($before.content.id -join ',') -ne ($after.content.id -join ',')) { throw 'Search results changed.' }
    Measure-Search after
    Write-Host "Plans and k6 summaries: $out"
} finally {
    foreach ($container in @($app, $db)) {
        if ($container -in $started) { docker stop $container | Out-Null }
    }
    docker network rm $net | Out-Null
}