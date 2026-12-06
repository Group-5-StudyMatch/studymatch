# Runs the baseline (1 virtual user) and the load test (several virtual users)
# with Apache JMeter in non-GUI mode and writes results/summary.md.
#
# Before running:
#   - start the backend with the demo data (see README.md)
#   - set JMETER_HOME to the JMeter folder (the one that contains bin\jmeter.bat)
#   - set ADMIN_EMAIL and ADMIN_PASSWORD in this terminal (never write them in a file)
param(
    [string]$JMeterHome = $env:JMETER_HOME,
    [int]$LoadUsers = 20,
    [int]$LoadLoops = 10,
    [int]$RampUp = 10,
    [int]$BaselineLoops = 20
)

$ErrorActionPreference = 'Stop'

if (-not $JMeterHome) { throw 'Set JMETER_HOME or pass -JMeterHome.' }
if (-not $env:ADMIN_EMAIL -or -not $env:ADMIN_PASSWORD) {
    throw 'Set ADMIN_EMAIL and ADMIN_PASSWORD in this terminal.'
}

$here = $PSScriptRoot
$jmeter = Join-Path $JMeterHome 'bin\jmeter.bat'
$plan = Join-Path $here 'studymatch.jmx'
$output = Join-Path $here 'output'
$results = Join-Path $here 'results'
New-Item -ItemType Directory -Force $results | Out-Null

function Invoke-Run($name, $threads, $loops, $rampUp) {
    $dir = Join-Path $output $name
    if (Test-Path $dir) { Remove-Item $dir -Recurse -Force }
    New-Item -ItemType Directory -Force $dir | Out-Null

    Write-Host "Running '$name': $threads virtual user(s), $loops loop(s) each..."
    & $jmeter -n -t $plan `
        -l (Join-Path $dir 'results.jtl') `
        -j (Join-Path $dir 'jmeter.log') `
        -e -o (Join-Path $dir 'report') `
        "-Jthreads=$threads" "-Jloops=$loops" "-Jrampup=$rampUp" `
        "-JadminEmail=$env:ADMIN_EMAIL" "-JadminPassword=$env:ADMIN_PASSWORD"
    if ($LASTEXITCODE -ne 0) { throw "JMeter failed for '$name'." }

    Copy-Item (Join-Path $dir 'report\statistics.json') (Join-Path $results "$name-statistics.json") -Force
}

Invoke-Run 'baseline' 1 $BaselineLoops 1
Invoke-Run 'load' $LoadUsers $LoadLoops $RampUp

function Read-Stats($name) {
    $json = Get-Content (Join-Path $results "$name-statistics.json") -Raw | ConvertFrom-Json
    $map = @{}
    foreach ($p in $json.PSObject.Properties) { $map[$p.Name] = $p.Value }
    $map
}

$base = Read-Stats 'baseline'
$load = Read-Stats 'load'

$cpu = (Get-CimInstance Win32_Processor | Select-Object -First 1).Name
$ram = [math]::Round((Get-CimInstance Win32_ComputerSystem).TotalPhysicalMemory / 1GB, 1)
$os = (Get-CimInstance Win32_OperatingSystem).Caption
$java = (cmd /c "java -version 2>&1" | Select-Object -First 1)

$lines = @()
$lines += '# Performance test results'
$lines += ''
$lines += "Date: $(Get-Date -Format 'yyyy-MM-dd HH:mm')"
$lines += ''
$lines += '## Environment'
$lines += ''
$lines += "- OS: $os"
$lines += "- CPU: $cpu"
$lines += "- RAM: $ram GB"
$lines += "- Java: $java"
$lines += "- JMeter: $(Split-Path $JMeterHome -Leaf)"
$lines += '- Backend, MySQL and JMeter ran on the same computer (local environment, demo dataset of 23 fictional students)'
$lines += ''
$lines += '## Load configuration'
$lines += ''
$lines += '| Run | Virtual users | Loops per user | Ramp-up (s) | Think time between requests |'
$lines += '|---|---|---|---|---|'
$lines += "| Baseline | 1 | $BaselineLoops | 1 | 500 ms |"
$lines += "| Load | $LoadUsers | $LoadLoops | $RampUp | 500 ms |"
$lines += ''
$lines += 'Times are in milliseconds. p95 = 95th percentile.'
$lines += ''
$lines += '## Results'
$lines += ''
$lines += '| Request | Run | Samples | Average | Median | p95 | Throughput (req/s) | Error rate |'
$lines += '|---|---|---|---|---|---|---|---|'

$labels = @($base.Keys | Where-Object { $_ -ne 'Total' } | Sort-Object) + 'Total'
foreach ($label in $labels) {
    foreach ($run in @(@('Baseline', $base), @('Load', $load))) {
        $s = $run[1][$label]
        if ($null -eq $s) { continue }
        $lines += ('| {0} | {1} | {2} | {3} | {4} | {5} | {6} | {7}% |' -f `
            $label, $run[0], $s.sampleCount, [math]::Round($s.meanResTime), [math]::Round($s.medianResTime),
            [math]::Round($s.pct2ResTime), [math]::Round($s.throughput, 2), [math]::Round($s.errorPct, 2))
    }
}

$lines | Set-Content (Join-Path $results 'summary.md') -Encoding UTF8
Write-Host "Done. Summary: $(Join-Path $results 'summary.md')"
