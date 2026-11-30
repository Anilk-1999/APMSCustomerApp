<#
.SYNOPSIS
    Appends the retried scenarios of a retry pass to the first pass's Cucumber JSON report.

.DESCRIPTION
    run-tests.ps1 retries each failed scenario once. The retry pass writes its own report over the runner's JSON, so
    this puts the first pass back and appends only the retried scenarios (with the Background just before each). The
    login scenarios the retry pass runs again are left out: they were not retried, they only made the retry possible.

    The result is one report in which a retried scenario appears twice, in order. TestPilot reads a scenario that
    appears twice as two attempts, the last one final (a pass on the second attempt is a flaky test).

    Windows PowerShell's ConvertFrom-Json refuses JSON over about 2 MB, and reports with screenshots are larger, so
    the .NET serializer is used with its limit raised. The first pass's text is kept byte for byte.

.EXAMPLE
    .\merge-retry-report.ps1 -FirstAttempt target\cucumber-reports\holidays.json.attempt1 `
        -RetryAttempt target\cucumber-reports\holidays.json -Selectors "src/test/resources/features/X.feature:12" `
        -Out target\cucumber-reports\holidays.json
#>
param(
    [Parameter(Mandatory = $true)] [string] $FirstAttempt,
    [Parameter(Mandatory = $true)] [string] $RetryAttempt,
    [Parameter(Mandatory = $true)] [string[]] $Selectors,
    [Parameter(Mandatory = $true)] [string] $Out
)
$ErrorActionPreference = "Stop"

function Get-Key([string] $uri, $line) {
    return (($uri -replace '^(file|classpath):', '') -replace '\\', '/') + ":" + $line
}

Add-Type -AssemblyName System.Web.Extensions
$serializer = New-Object System.Web.Script.Serialization.JavaScriptSerializer
$serializer.MaxJsonLength = [int]::MaxValue
$serializer.RecursionLimit = 1000

$wanted = @{}
foreach ($s in $Selectors) {
    $clean = ($s -replace '^(file|classpath):', '') -replace '\\', '/'
    $wanted[$clean] = $true
}

$first = [IO.File]::ReadAllText((Resolve-Path $FirstAttempt)).Trim()
if (-not ($first.StartsWith("[") -and $first.EndsWith("]"))) { throw "$FirstAttempt is not a Cucumber JSON report (a list of features)" }
$retry = $serializer.DeserializeObject([IO.File]::ReadAllText((Resolve-Path $RetryAttempt)))

$kept = New-Object System.Collections.ArrayList
$retried = 0
foreach ($feature in @($retry)) {
    $elements = New-Object System.Collections.ArrayList
    $background = $null
    foreach ($element in @($feature["elements"])) {
        if ($element["type"] -eq "background") { $background = $element; continue }
        if ($element["type"] -eq "scenario" -and $wanted.ContainsKey((Get-Key $feature["uri"] $element["line"]))) {
            if ($background) { [void] $elements.Add($background) }
            [void] $elements.Add($element)
            $retried++
        }
        $background = $null
    }
    if ($elements.Count -gt 0) {
        $copy = @{}
        foreach ($k in $feature.Keys) { $copy[$k] = $feature[$k] }
        $copy["elements"] = $elements.ToArray()
        [void] $kept.Add($copy)
    }
}

$firstInner = $first.Substring(1, $first.Length - 2).Trim()
$retryInner = if ($kept.Count -gt 0) { $serializer.Serialize($kept.ToArray()).Trim().TrimStart("[").TrimEnd("]") } else { "" }
$joined = @($firstInner, $retryInner) | Where-Object { $_ }
[IO.File]::WriteAllText($Out, "[" + ($joined -join ",") + "]", (New-Object Text.UTF8Encoding $false))
Write-Output $retried
