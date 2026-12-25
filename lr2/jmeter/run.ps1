param(
    [string]$BaseUrl = 'http://localhost:8080/lr1',
    [string]$JMeterHome = $env:JMETER_HOME,
    [ValidateRange(2,20)][int]$Users = 4
)
$ErrorActionPreference = 'Stop'
if (-not $JMeterHome) { throw 'Set JMETER_HOME or pass -JMeterHome (Apache JMeter 5.6.3).' }
$projectRoot = Split-Path $PSScriptRoot -Parent
$runDir = Join-Path $projectRoot ('results/run-' + (Get-Date -Format 'yyyyMMdd-HHmmss-fff'))
New-Item -ItemType Directory -Path $runDir | Out-Null
& (Join-Path $JMeterHome 'bin/jmeter.bat') -n -t (Join-Path $PSScriptRoot 'concurrency.jmx') `
    "-Jscenario=$(Join-Path $PSScriptRoot 'scenario.groovy')" "-JbaseUrl=$BaseUrl" "-Jusers=$Users" `
    "-Jevidence=$(Join-Path $runDir 'evidence.jsonl')" -l (Join-Path $runDir 'samples.jtl') `
    -j (Join-Path $runDir 'jmeter.log') -e -o (Join-Path $runDir 'dashboard')
if ($LASTEXITCODE -ne 0) { throw "JMeter process failed: $LASTEXITCODE" }
$samples = @(Import-Csv (Join-Path $runDir 'samples.jtl'))
$failed = @($samples | Where-Object success -ne 'true')
$stages = @($samples | Where-Object { $_.label -notmatch '^(GET|POST|PUT|DELETE) ' })
$evidence = @(Get-Content (Join-Path $runDir 'evidence.jsonl') | ForEach-Object { $_ | ConvertFrom-Json })
if ($stages.Count -ne (1 + 15*$Users) -or $evidence.Count -ne (15*$Users) -or $failed.Count -gt 0) {
    throw "FAILED: samples=$($samples.Count), failures=$($failed.Count). Inspect $runDir"
}
Write-Host "PASS: $($stages.Count) stages, $($samples.Count) JTL rows including HTTP requests. Results: $runDir"
