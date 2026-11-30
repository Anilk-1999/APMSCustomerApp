<#
.SYNOPSIS
    Builds the APMS QA report (reports\apms-report\index.html) from a run's Allure results.

.DESCRIPTION
    One self-contained page with two screens: Overview (totals, status, pass-rate trend, suites by feature, failure
    categories, new failures, environment, executor) and Categories (each failure sorted by the project's
    categories.json rules, with its message and failure screenshot). Allure's own report stays the place for steps;
    this page is what a developer reads first.

    Each run is added to history.json next to the page, which feeds the trend and tells new failures from old ones.
#>
param(
    [Parameter(Mandatory)] [string] $Results,
    [Parameter(Mandatory)] [string] $Out,
    [string] $AllureReportLink = "../allure-report/index.html",
    [int] $HistoryRuns = 50,
    [int] $MaxScreenshots = 40
)

$ErrorActionPreference = "Stop"
# .NET file calls resolve relative paths against the process folder, not PowerShell's location: make them absolute.
$Results = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Results)
$Out = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Out)
$here = $PSScriptRoot
$template = Join-Path $here "template.html"
$outDir = Split-Path $Out -Parent
New-Item -ItemType Directory -Force $outDir | Out-Null
$historyFile = Join-Path $outDir "history.json"

# PS 5.1's ConvertFrom-Json emits a JSON array as ONE object, so @(...) would nest it; returning it from a variable
# hands back its items.
function Read-Json([string] $path) { $parsed = Get-Content $path -Raw -Encoding UTF8 | ConvertFrom-Json; $parsed }
function Label($result, [string] $name) { ($result.labels | Where-Object { $_.name -eq $name } | Select-Object -First 1).value }

# -- results: one entry per scenario, its last attempt deciding the status ---------
$attempts = @(Get-ChildItem $Results -Filter "*-result.json" | ForEach-Object { Read-Json $_.FullName })
if ($attempts.Count -eq 0) { throw "no Allure results in $Results" }
$tests = @()
foreach ($group in ($attempts | Group-Object { if ($_.historyId) { $_.historyId } else { $_.uuid } })) {
    $runs = @($group.Group | Sort-Object { [long]$_.start })
    $last = $runs[-1]
    $earlierFailed = @($runs | Select-Object -SkipLast 1 | Where-Object { $_.status -in "failed", "broken" }).Count -gt 0
    $flaky = $last.status -eq "passed" -and ($earlierFailed -or [bool]$last.statusDetails.flaky)
    $feature = [string](Label $last "feature")
    $tests += [pscustomobject]@{
        id       = [string]$group.Name
        name     = [string]$last.name
        status   = [string]$last.status
        flaky    = $flaky
        feature  = ($feature -split ' - ', 2)[0]
        module   = [string](Label $last "parentSuite")
        priority = [string](Label $last "severity")
        start    = [long]$last.start
        stop     = [long]$last.stop
        message  = [string]$last.statusDetails.message
        trace    = [string]$last.statusDetails.trace
        result   = $last
    }
}

$total = $tests.Count
$count = @{}
foreach ($s in "passed", "failed", "broken", "skipped") { $count[$s] = @($tests | Where-Object { $_.status -eq $s }).Count }
$flakyCount = @($tests | Where-Object { $_.flaky }).Count
$passRate = if ($total) { [math]::Round(100.0 * $count.passed / $total, 1) } else { 0 }
$started = ($tests | Measure-Object start -Minimum).Minimum
$stopped = ($tests | Measure-Object stop -Maximum).Maximum

# -- categories: the project's own rules, first match wins (as Allure applies them) --
$categoriesFile = Join-Path $Results "categories.json"
$rules = if (Test-Path $categoriesFile) { @(Read-Json $categoriesFile) } else { @() }
function Matches-Rule($rule, $test) {
    if ($rule.matchedStatuses -and $test.status -notin $rule.matchedStatuses) { return $false }
    if ($rule.messageRegex -and -not [regex]::IsMatch($test.message, "^(?:" + $rule.messageRegex + ")$")) { return $false }
    if ($rule.traceRegex -and -not [regex]::IsMatch($test.trace, "^(?:" + $rule.traceRegex + ")$")) { return $false }
    return $true
}
$failing = @($tests | Where-Object { $_.status -in "failed", "broken" } | Sort-Object start)
foreach ($t in $failing) {
    $t | Add-Member -NotePropertyName category -NotePropertyValue "Not categorised"
    foreach ($rule in $rules) { if (Matches-Rule $rule $t) { $t.category = [string]$rule.name; break } }
}

# -- failure screenshots, so the page shows what the app looked like ---------------
function Find-Image($node) {
    $found = @()
    foreach ($a in @($node.attachments)) { if ($a -and $a.type -like "image/*") { $found += $a } }
    foreach ($s in @($node.steps)) { if ($s) { $found += Find-Image $s } }
    return $found
}
$shots = [ordered]@{}
foreach ($t in $failing) {
    if ($shots.Count -ge $MaxScreenshots) { break }
    $images = @(Find-Image $t.result)
    $image = ($images | Where-Object { $_.name -like "*failed*" } | Select-Object -Last 1)
    if (-not $image) { $image = $images | Select-Object -Last 1 }
    if (-not $image) { continue }
    $file = Join-Path $Results $image.source
    if (Test-Path $file) { $shots[$t.id] = "data:" + $image.type + ";base64," + [Convert]::ToBase64String([IO.File]::ReadAllBytes($file)) }
}

# -- history: the trend, and which failures are new --------------------------------
$history = @()
if (Test-Path $historyFile) { $history = @(Read-Json $historyFile) }
$runNumber = if ($history.Count) { [int]$history[-1].run + 1 } else { 1 }
$previous = if ($history.Count) { $history[-1] } else { $null }
foreach ($t in $failing) {
    $before = $null
    for ($i = $history.Count - 1; $i -ge 0 -and $null -eq $before; $i--) {
        $p = $history[$i].statuses.PSObject.Properties[$t.id]
        if ($p) { $before = $p.Value }
    }
    $t | Add-Member -NotePropertyName isNew -NotePropertyValue ($before -notin "failed", "broken")
    $t | Add-Member -NotePropertyName before -NotePropertyValue $(if ($before) { $before } else { "" })
}

$environment = [ordered]@{}
$envFile = Join-Path $Results "environment.properties"
if (Test-Path $envFile) {
    foreach ($line in Get-Content $envFile -Encoding UTF8) {
        if ($line -match '^\s*#' -or $line -notmatch '=') { continue }
        $k, $v = $line -split '=', 2
        $environment[$k.Trim() -replace '\\(.)', '$1'] = ($v.Trim() -replace '\\(.)', '$1')
    }
}
$executor = if (Test-Path (Join-Path $Results "executor.json")) { Read-Json (Join-Path $Results "executor.json") } else { $null }
$kind = if ($executor -and $executor.buildName) { ($executor.buildName -split ' \u00B7 ')[1] } else { "" }

$statuses = [ordered]@{}
foreach ($t in $tests) { $statuses[$t.id] = if ($t.flaky) { "flaky" } else { $t.status } }
$entry = [ordered]@{
    run = $runNumber; started = $started; title = $(if ($executor) { [string]$executor.reportName } else { "APMS" }); kind = $kind
    total = $total; passed = $count.passed; failed = $count.failed; broken = $count.broken; skipped = $count.skipped
    flaky = $flakyCount; passRate = $passRate; statuses = $statuses
}
$history = @($history) + @([pscustomobject]$entry)
if ($history.Count -gt $HistoryRuns) { $history = $history[($history.Count - $HistoryRuns)..($history.Count - 1)] }
[IO.File]::WriteAllText($historyFile, (ConvertTo-Json -InputObject $history -Depth 6 -Compress), [Text.UTF8Encoding]::new($false))

# -- the page ----------------------------------------------------------------------
$features = foreach ($g in ($tests | Group-Object feature | Sort-Object Name)) {
    [ordered]@{
        name = $g.Name; total = $g.Count
        passed = @($g.Group | Where-Object status -eq "passed").Count; failed = @($g.Group | Where-Object status -eq "failed").Count
        broken = @($g.Group | Where-Object status -eq "broken").Count; skipped = @($g.Group | Where-Object status -eq "skipped").Count
    }
}
$data = [ordered]@{
    title       = $entry.title
    run         = $runNumber
    kind        = $kind
    modules     = @($tests | ForEach-Object module | Where-Object { $_ } | Sort-Object -Unique)
    started     = $started
    stopped     = $stopped
    totals      = [ordered]@{ total = $total; passed = $count.passed; failed = $count.failed; broken = $count.broken; skipped = $count.skipped; flaky = $flakyCount; passRate = $passRate }
    previous    = $(if ($previous) { [ordered]@{ run = $previous.run; passRate = $previous.passRate } } else { $null })
    trend       = @($history | Select-Object -Last 8 | ForEach-Object { [ordered]@{ run = $_.run; passRate = $_.passRate; total = $_.total } })
    features    = @($features)
    failures    = @($failing | ForEach-Object { [ordered]@{
                        id = $_.id; name = $_.name; status = $_.status; feature = $_.feature; priority = $_.priority
                        duration = $_.stop - $_.start; message = $_.message; category = $_.category; isNew = $_.isNew; before = $_.before } })
    flakyTests  = @($tests | Where-Object flaky | ForEach-Object { [ordered]@{ id = $_.id; name = $_.name; feature = $_.feature; duration = $_.stop - $_.start } })
    rules       = @($rules)
    environment = $environment
    executor    = $executor
    allure      = $AllureReportLink
}
$json = (ConvertTo-Json -InputObject $data -Depth 8 -Compress) -replace '</', '<\/'
$shotsJs = "{" + (($shots.Keys | ForEach-Object { '"' + $_ + '":"' + $shots[$_] + '"' }) -join ",") + "}"
$page = (Get-Content $template -Raw -Encoding UTF8).Replace("__APMS_REPORT_DATA__", $json).Replace("__APMS_REPORT_SHOTS__", $shotsJs)
[IO.File]::WriteAllText($Out, $page, [Text.UTF8Encoding]::new($false))
Write-Output "$total scenario(s), run #$runNumber, $($failing.Count) failing, $($shots.Count) screenshot(s)"
