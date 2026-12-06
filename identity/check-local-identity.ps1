param([string]$Api = 'http://127.0.0.1:18090')
$ErrorActionPreference = 'Stop'
$oidc = 'http://127.0.0.1:18089/realms/qaryati/protocol/openid-connect'
$client = 'qaryati-local-check'

function Assert-Status([int]$Expected, [hashtable]$Request) {
    try {
        $actual = [int](Invoke-WebRequest @Request -UseBasicParsing -TimeoutSec 10).StatusCode
    } catch {
        if (!$_.Exception.Response) { throw }
        $actual = [int]$_.Exception.Response.StatusCode
    }
    if ($actual -ne $Expected) { throw "Expected HTTP $Expected but received $actual." }
}

function Login([string]$Role) {
    Invoke-RestMethod "$oidc/token" -Method Post -TimeoutSec 10 -Body @{
        grant_type = 'password'; client_id = $client
        username = "demo-$Role"; password = "Local-$Role-2026!"
    }
}

Assert-Status 400 @{
    Uri = "$oidc/token"; Method = 'Post'; Body = @{
        grant_type = 'password'; client_id = $client
        username = 'demo-editor'; password = 'intentionally-incorrect'
    }
}
$viewer = Login 'viewer'
$editor = Login 'editor'
$reviewer = Login 'reviewer'
Assert-Status 401 @{ Uri = "$Api/api/v1/audit" }
Assert-Status 403 @{ Uri = "$Api/api/v1/audit"; Headers = @{ Authorization = "Bearer $($editor.access_token)" } }
Assert-Status 200 @{ Uri = "$Api/api/v1/audit"; Headers = @{ Authorization = "Bearer $($reviewer.access_token)" } }
Assert-Status 403 @{
    Uri = "$Api/api/v1/villages"; Method = 'Post'; ContentType = 'application/json'
    Body = '{}'; Headers = @{ Authorization = "Bearer $($viewer.access_token)" }
}
Assert-Status 204 @{
    Uri = "$oidc/logout"; Method = 'Post'
    Body = @{ client_id = $client; refresh_token = $reviewer.refresh_token }
}
Assert-Status 400 @{
    Uri = "$oidc/token"; Method = 'Post'
    Body = @{ grant_type = 'refresh_token'; client_id = $client; refresh_token = $reviewer.refresh_token }
}
Write-Host 'PASS - sign-in, API roles, sign-out, and refresh rejection.'
