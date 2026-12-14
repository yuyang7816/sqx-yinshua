param(
    [ValidateSet('all', 'auth', 'home', 'address', 'notify', 'repair', 'wallet', 'user')]
    [string]$Module = 'all',
    [switch]$Verbose
)

$ErrorActionPreference = 'Stop'
$configPath = Join-Path $PSScriptRoot 'e2e-config.json'
$config = Get-Content $configPath -Raw | ConvertFrom-Json
$baseUrl = $config.baseUrl.TrimEnd('/')
$token = $null
$passed = 0
$failed = 0
$results = @()

function Write-Result($name, $ok, $detail, $elapsedMs) {
    $script:results += [pscustomobject]@{ Name = $name; Ok = $ok; Detail = $detail; Ms = $elapsedMs }
    if ($ok) { $script:passed++ } else { $script:failed++ }
    $mark = if ($ok) { 'PASS' } else { 'FAIL' }
    Write-Host "[$mark] $name (${elapsedMs}ms) $detail"
}

function Ensure-Token {
    if ($token) { return $token }
    $phone = "139{0}" -f (Get-Random -Minimum 10000000 -Maximum 99999999)
    $body = @{ openId = "e2e-openid-$phone"; phone = $phone; username = "e2eUser" } | ConvertTo-Json
    $resp = Invoke-RestMethod -Uri "$baseUrl/app/base/auth/wxJsRegister" -Method Post -ContentType 'application/json' -Body $body -TimeoutSec 30
    if ($resp.code -ne 0 -or -not $resp.data.token) {
        throw "注册测试用户失败: $($resp.msg)"
    }
    $script:token = $resp.data.token
    if ($Verbose) { Write-Host "测试 token 已获取 phone=$phone" }
    return $script:token
}

function Invoke-Case($case) {
    $headers = @{}
    if ($case.auth) {
        $headers['token'] = Ensure-Token
    }
    $uri = "$baseUrl$($case.path)"
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    try {
        if ($case.method -eq 'GET') {
            $resp = Invoke-RestMethod -Uri $uri -Method Get -Headers $headers -TimeoutSec $config.timeoutSec
        } else {
            $body = if ($case.body) { ($case.body | ConvertTo-Json -Depth 6) } else { '{}' }
            $resp = Invoke-RestMethod -Uri $uri -Method Post -ContentType 'application/json' -Body $body -Headers $headers -TimeoutSec $config.timeoutSec
        }
        $sw.Stop()
        $elapsed = $sw.ElapsedMilliseconds
        $ok = $true
        $detail = ''
        if ($null -ne $case.expectBizCode) {
            $ok = [int]$resp.code -eq [int]$case.expectBizCode
            $detail = "code=$($resp.code)"
        } elseif ($null -ne $case.expectCode) {
            $ok = [int]$resp.code -eq [int]$case.expectCode
            $detail = "code=$($resp.code)"
        }
        if ($ok -and $case.maxMs -and $elapsed -gt [int]$case.maxMs) {
            $ok = $false
            $detail = "超时 ${elapsed}ms > $($case.maxMs)ms"
        }
        Write-Result $case.name $ok $detail $elapsed
    } catch {
        $sw.Stop()
        Write-Result $case.name $false $_.Exception.Message $sw.ElapsedMilliseconds
    }
}

Write-Host "=== E2E 联调测试 baseUrl=$baseUrl module=$Module ==="
$moduleKeys = if ($Module -eq 'all') { $config.modules.PSObject.Properties.Name } else { @($Module) }
foreach ($key in $moduleKeys) {
    Write-Host "`n--- 模块: $key ---"
    foreach ($case in $config.modules.$key) {
        Invoke-Case $case
    }
}

Write-Host "`n=== 汇总: PASS=$passed FAIL=$failed TOTAL=$($passed + $failed) ==="
if ($failed -gt 0) { exit 1 }
