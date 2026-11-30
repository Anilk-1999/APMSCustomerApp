<#
.SYNOPSIS
    Runs one flow of the MQTT suite: the scenarios in src/test/resources/features/<Module>. TestPilot's worker runs it
    the same way as the app suite's run-tests.ps1.

.PARAMETER Module
    A folder under src/test/resources/features: machine-status, notifications.

.PARAMETER Tags
    Only the scenarios with these tags, e.g. "@running". The runner's own exclusions (@appdefect, @discovery) still apply.

.PARAMETER Features
    Only these scenarios, by line, as TestPilot names them: features/notifications/StopNotifications.feature:12:22,...

.PARAMETER Env
    The settings file to use: src/test/resources/config/<Env>.properties. Default stage (the new server and Linux
    HMI since 2026-11-03; the payload templates are in its format).

.PARAMETER LogFile
    Where Maven's output goes. Default a file in %TEMP%.

.PARAMETER Online
    Always let Maven go online. Without it Maven runs offline once this pom's dependencies are on this computer, and
    online the first time (and after a pom change); an offline run that misses something is run again online.

.NOTES
    Works on any laptop: Java 17+ and Maven are found or fetched by ..\scripts\run-setup.ps1. The login password, the
    processor password and the license token are never in git: they come from src\test\resources\config\
    secrets-<Env>.properties (git-ignored) or the LOGIN_PASSWORD, PROCESSOR_PASSWORD and LICENSE_TOKEN environment
    variables. Run from a terminal without them, the script asks for them once and saves that file.

.EXAMPLE
    .\run-tests.ps1 -Module notifications
    .\run-tests.ps1 -Module notifications -Tags "@running"
    .\run-tests.ps1 -Module notifications -Features "features/notifications/StopNotifications.feature:12:22"
#>
param(
    [Parameter(Mandatory = $true)] [string] $Module,
    [string] $Tags = "",
    [string] $Features = "",
    [string] $Env = "stage",
    [string] $LogFile = "",
    [switch] $Online
)

# a native program's stderr line would end the script under Stop
$ErrorActionPreference = "Continue"
$root = $PSScriptRoot
$runnerTags = "not @appdefect and not @discovery"

if ($Module -notmatch '^[A-Za-z0-9_-]{1,100}$') {
    Write-Host "-Module '$Module' is not a folder name" -ForegroundColor Red
    exit 1
}
$folder = Join-Path $root "src\test\resources\features\$Module"
if (-not (Test-Path $folder -PathType Container)) {
    Write-Host "No flow '$Module': $folder does not exist" -ForegroundColor Red
    exit 1
}
if ($Env -notmatch '^[A-Za-z0-9_-]{1,40}$' -or -not (Test-Path (Join-Path $root "src\test\resources\config\$Env.properties"))) {
    Write-Host "-Env '$Env' has no src\test\resources\config\$Env.properties" -ForegroundColor Red
    exit 1
}

if ($Features) {
    # TestPilot names the classpath path (features/...), which Cucumber reads with the classpath: prefix
    $parts = @()
    foreach ($p in $Features.Split(",")) {
        $p = $p.Trim()
        if ($p -notmatch '^features/[A-Za-z0-9_./-]+\.feature(:\d+)*$' -or $p.Contains("..")) {
            Write-Host "-Features '$p' is not a features/... path" -ForegroundColor Red
            exit 1
        }
        $parts += "classpath:$p"
    }
    $selection = $parts -join ","
} else {
    $selection = "src/test/resources/features/$Module"
}

if (-not $LogFile) { $LogFile = Join-Path $env:TEMP ("mqtt-" + $Module.ToLower() + "-run-" + (Get-Date -Format "HHmmss") + ".log") }

# ── this computer's Java and Maven ────────────────────────────────────────────
$repoRoot = Split-Path $root
. (Join-Path $repoRoot "scripts\run-setup.ps1")
if (-not (Use-Jdk17)) { exit 1 }
$mvn = Get-MavenCommand $repoRoot
if (-not $mvn) { exit 1 }

# ── the secrets, which git never holds ────────────────────────────────────────
# Read the way config.Environment reads them: an environment variable, else secrets-<Env>.properties, else
# secrets.properties. A missing one would fail every scenario at its login with "Missing setting", so stop here instead.
$configDir = Join-Path $root "src\test\resources\config"
$secretsFile = Join-Path $configDir "secrets-$Env.properties"
$readFrom = if (Test-Path $secretsFile) { $secretsFile } elseif (Test-Path (Join-Path $configDir "secrets.properties")) { Join-Path $configDir "secrets.properties" } else { $null }
function Get-PropertyValue([string] $File, [string] $Key) {
    foreach ($line in (Get-Content $File)) {
        if ($line -match "^\s*$([regex]::Escape($Key))\s*[=:]\s*(.*?)\s*$") { return $Matches[1] }
    }
    return ""
}
$missing = @()
foreach ($key in @("login.password", "processor.password", "license.token")) {
    $value = [Environment]::GetEnvironmentVariable($key.ToUpper().Replace('.', '_'))
    if (-not $value -and $readFrom) { $value = Get-PropertyValue $readFrom $key }
    if (-not $value) { $missing += $key }
}
if ($missing.Count -gt 0) {
    $canAsk = [Environment]::UserInteractive -and -not [Console]::IsInputRedirected
    if (-not $canAsk) {
        Write-Host "[setup] $Env needs $($missing -join ', '), which git does not hold. Put them in $secretsFile" -ForegroundColor Red
        Write-Host "[setup] (copy secrets.example.properties) or set $(($missing | ForEach-Object { $_.ToUpper().Replace('.', '_') }) -join ', ')." -ForegroundColor Red
        exit 1
    }
    Write-Host "[setup] $Env needs $($missing -join ', '), which git does not hold. Enter each once (ask the suite's owner);" -ForegroundColor Yellow
    Write-Host "[setup] they are saved to $secretsFile, which git ignores." -ForegroundColor Yellow
    $lines = @(if (Test-Path $secretsFile) { Get-Content $secretsFile } else { "# $Env secrets for the MQTT suite - git-ignored, never commit this file" })
    foreach ($key in $missing) {
        $secure = Read-Host -AsSecureString "  $key"
        $bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
        try { $plain = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr) }
        if (-not $plain) { Write-Host "[setup] no value for $key - stopping" -ForegroundColor Red; exit 1 }
        $lines = @($lines | Where-Object { $_ -notmatch "^\s*$([regex]::Escape($key))\s*[=:]" })
        # a .properties file reads '\' as an escape
        $lines += "$key=$($plain.Replace('\', '\\'))"
    }
    Set-Content -Path $secretsFile -Value $lines -Encoding ascii
    Write-Host "[setup] saved $secretsFile" -ForegroundColor Green
}

$mvnArgs = @("test", "-Denv=$Env", "-Dcucumber.features=$selection")
$modeArgs = if ($Online) { @() } else { @(Get-MavenModeArgs $root) }
# -Dcucumber.filter.tags REPLACES the runner's own tag filter, so it carries the runner's exclusions with it
if ($Tags) {
    if ($Tags -notmatch '^[@A-Za-z0-9_ ()!&|-]{1,200}$') {
        Write-Host "-Tags '$Tags' is not a tag expression" -ForegroundColor Red
        exit 1
    }
    $mvnArgs += "-Dcucumber.filter.tags=($runnerTags) and ($Tags)"
}

Write-Host "[run] $selection (env $Env)" -ForegroundColor Cyan
if ($Tags) { Write-Host "[run] tags: ($runnerTags) and ($Tags)" -ForegroundColor Cyan }
Write-Host "[run] log -> $LogFile" -ForegroundColor DarkGray

Push-Location $root
# Maven prints UTF-8; PowerShell would decode it with the console's DOS code page (an em dash became three wrong characters)
$consoleEncoding = $null
try { $consoleEncoding = [Console]::OutputEncoding; [Console]::OutputEncoding = New-Object System.Text.UTF8Encoding $false } catch { }
try {
    & $mvn @($modeArgs + $mvnArgs) *> $LogFile
    $exit = $LASTEXITCODE
    if ($modeArgs -contains "-o" -and (Test-OfflineMiss $LogFile)) {
        Write-Host "[run] the offline run missed a dependency - running again online" -ForegroundColor Yellow
        & $mvn @mvnArgs *> $LogFile
        $exit = $LASTEXITCODE
    }
    Set-MavenReady $root $LogFile
} finally {
    if ($consoleEncoding) { try { [Console]::OutputEncoding = $consoleEncoding } catch { } }
    Pop-Location
}

$summary = Select-String -Path $LogFile -Pattern '^\[(INFO|ERROR|WARNING)\] Tests run: \d+, Failures: \d+, Errors: \d+, Skipped: \d+$' | Select-Object -Last 1
if ($summary) {
    Write-Host ("[run] " + $summary.Line.Substring($summary.Line.IndexOf("Tests run"))) -ForegroundColor $(if ($exit -eq 0) { "Green" } else { "Yellow" })
} else {
    Write-Host "[run] Maven ended with exit code $exit before any test ran; see $LogFile" -ForegroundColor Red
}
# each failed scenario with the first line of its failure, so nobody has to open the log to see why
$scenario = ""
$reported = @{}
foreach ($line in (Get-Content $LogFile)) {
    if ($line -match '^\s*Scenario(?: Outline)?: (.+?)\s+#') { $scenario = $Matches[1] }
    elseif ($scenario -and -not $reported.ContainsKey($scenario) -and $line -match '^\s+((?:java|org|io|com)\.[\w.$]+(?:Error|Exception)\b.*)$') {
        if ($reported.Count -eq 0) { Write-Host "[run] failures:" -ForegroundColor Yellow }
        $reported[$scenario] = $true
        $why = $Matches[1]
        if ($why.Length -gt 400) { $why = $why.Substring(0, 400) + " ..." }
        Write-Host "  - $scenario" -ForegroundColor Yellow
        Write-Host "      $why" -ForegroundColor DarkGray
    }
}
exit $exit
