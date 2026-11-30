<#
.SYNOPSIS
    Runs a module slice with the device hygiene that keeps a run trustworthy.

.DESCRIPTION
    Every long debugging session here has been derailed by the same two things: an Appium server
    that has been up for days (it starts answering every command with "cannot be proxied to
    UiAutomator2 server", which looks exactly like a test failure), and app state left over from
    the previous run. This does both cleanups, runs the slice, and prints just the failures.

.PARAMETER Module
    Which module to run: Machines (default), Users, Operators, Activities, Scraps, ...
    It selects the JUnit runner and the default feature folder.

.PARAMETER Features
    Cucumber feature selection. Defaults to the whole module folder plus login.
    Examples:
      -Features "Machines/MachineCreation.feature"
      -Features "Machines/MachineView.feature:96,Machines/MachineUpdate.feature"
    Paths are relative to src/test/resources/features/CustomerLogin/Configurations. A path that starts with
    features/ is the classpath one TestPilot sends for chosen scenarios (one file, several lines:
    "features/CustomerLogin/Configurations/Spares/SpareCreation.feature:66:207").

.PARAMETER Rerun
    Reruns exactly the scenarios that failed last time, from target/rerun.txt.

.PARAMETER SkipAppiumRestart
    Leaves the running Appium server alone (use when it was started minutes ago).

.PARAMETER Tags
    Runs only scenarios with this Cucumber tag expression, e.g. -Tags "@sanity". It is combined with the runner's own
    exclusions (@appdefect, @delete, ...) instead of replacing them, and the login feature (@login) always runs.
    TestPilot's "Sanity" button uses this.

.PARAMETER AppEnv
    The app environment to log in to: a word the login screen's footer shows for it (default Test). The login step
    taps the footer until it shows this word, and fails if it never does. TestPilot's run settings use this.

.PARAMETER NoRetry
    By default each scenario that failed is run once more right after the run (device reset first). Its second
    result goes into the same report, so TestPilot and Allure show both attempts and mark a pass on the second one
    as flaky. -NoRetry runs every scenario once.

.PARAMETER RetryLimit
    More failures than this (default 20) are not retried: so many share a cause (a changed locator, a dead session),
    and retrying them would double the run for nothing.

.PARAMETER RecordScreen
    Records the screen of every scenario and keeps the video of the failing ones (target/evidence, linked from the
    reports). Off by default: recording adds load on the emulator, where memory pressure is what crashes UiAutomator2.

.PARAMETER Capabilities
    Extra Appium capabilities for this run, name=value pairs separated by ';', e.g.
    -Capabilities "app=C:\ApkFiles\ApmsCustomer-qa.apk;newCommandTimeout=600". They go on top of BaseClass's own.
    Passed to the tests in the APMS_CAPABILITIES environment variable (mvn.cmd would split a -D value at ';').

.PARAMETER Udid
    The device to run on, as "adb devices" lists it. Default: the attached emulator (else the attached phone); with
    nothing attached, an emulator is started (-Avd).

.PARAMETER Avd
    The emulator to start when no device is attached. Default APMS_AVD, else an AVD with APMS in its name, else the
    first one Android Studio has.

.PARAMETER Apk
    The APK under test. Default APMS_APK, else %USERPROFILE%\ApkFiles\ApmsCustomer.apk, else the newest .apk in
    %USERPROFILE%\ApkFiles. With no APK on this computer the APMS app already on the device is tested.

.PARAMETER DevicePin
    The device's screen-lock PIN, for the app's re-authentication gate. Default APMS_DEVICE_PIN, else 1234.

.NOTES
    Works on any laptop: Java 17+ and Maven come from scripts\run-setup.ps1; the Android SDK is found from ANDROID_HOME,
    ANDROID_SDK_ROOT or Android Studio's default folder; Appium and its UiAutomator2 driver are installed with npm when
    missing (Node.js is needed); the upload test files in device-files\ (and three padded PDFs it makes) are copied to
    the device when it lacks them.

.EXAMPLE
    .\run-tests.ps1 -Features "Machines/MachineCreation.feature"
.EXAMPLE
    .\run-tests.ps1 -Rerun
.EXAMPLE
    .\run-tests.ps1 -Module Users
#>
param(
    [string] $Module = "Machines",
    [string] $Features = "",
    [switch] $Rerun,
    [switch] $SkipAppiumRestart,
    [string] $Udid = "",
    [string] $Avd = "",
    [string] $Apk = "",
    [string] $DevicePin = "",
    [string] $LogFile = "",
    [string] $Tags = "",
    [string] $AppEnv = "",
    [string] $Capabilities = "",
    [switch] $NoRetry,
    [int] $RetryLimit = 20,
    [switch] $RecordScreen
)

$ErrorActionPreference = "Continue"
$root      = $PSScriptRoot
$featureRoot = "src/test/resources/features/CustomerLogin"

# Module -> JUnit runner. The runner carries the glue packages AND the tag filter, so it has
# to match the module or the run quietly covers the wrong scenarios.
$runners = @{
    "Machines"          = "MachinesTestRunner"
    "Users"             = "UserTestRunner"
    "Operators"         = "OperatorTestRunner"
    "Activities"        = "ActivitiesTestRunner"
    "ActivityGroups"    = "ActivityGroupsTestRunner"
    "Holidays"          = "HolidaysTestRunner"
    "MachineGroups"     = "MachineGroupsTestRunner"
    "Products"          = "ProductsTestRunner"
    "ProductGroups"     = "ProductGroupsTestRunner"
    "ProductSetupTypes" = "ProductSetupTypesTestRunner"
    "RawMaterials"      = "RawMaterialsTestRunner"
    "Reasons"           = "ReasonsTestRunner"
    "ReasonGroups"      = "ReasonGroupsTestRunner"
    "Scraps"            = "ScrapsTestRunner"
    "Spares"            = "SparesTestRunner"
    "ProductionPlans"   = "ProductionPlansTestRunner"
    "Shifts"            = "ShiftsTestRunner"
    "OperatorTeams"     = "OperatorTeamsTestRunner"
    "HealthParameters"  = "HealthParametersTestRunner"
    "Maintenance"       = "MaintenanceTestRunner"
}
# ShiftsTestRunner covers Creation + Update + View and tags out @delete, because -Module replaces
# the runner's feature list with the whole directory and would otherwise pull in the deferred
# ShiftDelete.feature.
if (-not $runners.ContainsKey($Module)) {
    Write-Host "Unknown -Module '$Module'. Known: $($runners.Keys -join ', ')" -ForegroundColor Red
    exit 1
}
$runner = $runners[$Module]
$loginFeature = "$featureRoot/01_Login.feature"

# ── this computer's tools: found, never assumed ───────────────────────────────
. (Join-Path $root "scripts\run-setup.ps1")
if (-not (Use-Jdk17)) { exit 1 }
$mvn = Get-MavenCommand $root
if (-not $mvn) { exit 1 }

function Find-AndroidSdk {
    foreach ($candidate in @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, (Join-Path $env:LOCALAPPDATA "Android\Sdk"))) {
        if ($candidate -and (Test-Path (Join-Path $candidate "platform-tools\adb.exe"))) { return $candidate }
    }
    $adbOnPath = Get-Command adb -ErrorAction SilentlyContinue
    if ($adbOnPath) { return (Split-Path (Split-Path $adbOnPath.Source)) }
    return $null
}
$sdk = Find-AndroidSdk
if (-not $sdk) {
    Write-Host "[setup] no Android SDK found (adb). Install Android Studio, or set ANDROID_HOME to the SDK folder." -ForegroundColor Red
    exit 1
}
if (-not (Get-Command adb -ErrorAction SilentlyContinue)) { $env:Path = (Join-Path $sdk "platform-tools") + ";" + $env:Path }

# The versions this suite runs on; installed only when this computer has no Appium / UiAutomator2 driver at all.
$AppiumVersion = "2.17.1"
$UiAutomator2Version = "4.2.3"
$appiumJs = $null

function Find-AppiumMain {
    $npmDefault = Join-Path $env:APPDATA "npm\node_modules\appium\index.js"
    if (Test-Path $npmDefault) { return $npmDefault }
    if (Get-Command npm -ErrorAction SilentlyContinue) {
        $globalRoot = & npm root -g 2>$null | Select-Object -First 1
        if ($globalRoot) {
            $main = Join-Path "$globalRoot".Trim() "appium\index.js"
            if (Test-Path $main) { return $main }
        }
    }
    return $null
}

function Initialize-Appium {
    if (-not (Get-Command node -ErrorAction SilentlyContinue)) {
        Write-Host "[setup] Node.js is not installed - Appium needs it. Install the LTS from https://nodejs.org and run again." -ForegroundColor Red
        return $false
    }
    $script:appiumJs = Find-AppiumMain
    if (-not $script:appiumJs) {
        Write-Host "[setup] Appium is not installed - installing appium@$AppiumVersion with npm (once)" -ForegroundColor Cyan
        & npm install -g "appium@$AppiumVersion" 2>&1 | Out-Null
        $script:appiumJs = Find-AppiumMain
        if (-not $script:appiumJs) {
            Write-Host "[setup] Appium did not install. Run:  npm install -g appium@$AppiumVersion" -ForegroundColor Red
            return $false
        }
    }
    $appiumHome = if ($env:APPIUM_HOME) { $env:APPIUM_HOME } else { Join-Path $env:USERPROFILE ".appium" }
    $driver = Join-Path $appiumHome "node_modules\appium-uiautomator2-driver"
    if (-not (Test-Path $driver)) {
        Write-Host "[setup] installing Appium's UiAutomator2 driver $UiAutomator2Version (once)" -ForegroundColor Cyan
        & node $script:appiumJs driver install "uiautomator2@$UiAutomator2Version" 2>&1 | Out-Null
        if (-not (Test-Path $driver)) {
            Write-Host "[setup] the UiAutomator2 driver did not install. Run:  appium driver install uiautomator2@$UiAutomator2Version" -ForegroundColor Red
            return $false
        }
    }
    return $true
}

function Test-AppiumListening {
    return [bool](Get-NetTCPConnection -State Listen -LocalPort 4723 -ErrorAction SilentlyContinue)
}

# ── the device: the one attached, else an emulator started here ───────────────
function Get-AttachedDevices {
    return @(& adb devices 2>$null | Select-Object -Skip 1 | ForEach-Object { if ("$_" -match '^(\S+)\s+device\s*$') { $Matches[1] } })
}

function Start-Emulator {
    $emulatorExe = Join-Path $sdk "emulator\emulator.exe"
    if (-not (Test-Path $emulatorExe)) { return $false }
    $avds = @(& $emulatorExe -list-avds 2>$null | ForEach-Object { "$_".Trim() } | Where-Object { $_ -and $_ -notmatch '^(INFO|WARNING|ERROR)\b' })
    if ($avds.Count -eq 0) { return $false }
    $wanted = if ($Avd) { $Avd } elseif ($env:APMS_AVD) { $env:APMS_AVD } else { "" }
    if ($wanted -and $avds -notcontains $wanted) {
        Write-Host "[setup] there is no emulator '$wanted'. This computer has: $($avds -join ', ')" -ForegroundColor Red
        return $false
    }
    $name = if ($wanted) { $wanted } elseif (@($avds | Where-Object { $_ -match 'APMS' }).Count -gt 0) { @($avds | Where-Object { $_ -match 'APMS' })[0] } else { $avds[0] }
    Write-Host "[setup] no device attached - starting the emulator $name (cold boot, a few minutes)" -ForegroundColor Cyan
    # Cold boot with Google's DNS: a snapshot carries an aged process, and the emulator's own Wi-Fi DNS can be dead.
    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName = $emulatorExe
    $psi.Arguments = "-avd `"$name`" -no-snapshot-load -dns-server 8.8.8.8,8.8.4.4"
    $psi.UseShellExecute = $true
    $psi.WindowStyle = "Minimized"
    [System.Diagnostics.Process]::Start($psi) | Out-Null
    $deadline = (Get-Date).AddMinutes(6)
    while ((Get-Date) -lt $deadline) {
        Start-Sleep -Seconds 5
        $device = @(Get-AttachedDevices | Where-Object { $_ -like "emulator-*" }) | Select-Object -First 1
        if (-not $device) { continue }
        $booted = ((& adb -s $device shell getprop sys.boot_completed 2>$null) -join "").Trim()
        if ($booted -eq "1") {
            Write-Host "[setup] $name is up as $device" -ForegroundColor Green
            # the launcher and System UI are still starting right after boot
            Start-Sleep -Seconds 15
            return $true
        }
    }
    Write-Host "[setup] the emulator $name did not finish booting in 6 minutes" -ForegroundColor Red
    return $false
}

function Select-Device {
    if ($script:Udid) { return }
    $devices = @(Get-AttachedDevices)
    if ($devices.Count -eq 0) {
        if (-not (Start-Emulator)) {
            Write-Host "[setup] no Android device is attached and no emulator could be started. Create one in Android Studio's" -ForegroundColor Red
            Write-Host "[setup] Device Manager (a Google APIs or Google Play image, e.g. Android 15) or plug in a phone with USB debugging." -ForegroundColor Red
            exit 1
        }
        $devices = @(Get-AttachedDevices)
    }
    $emulators = @($devices | Where-Object { $_ -like "emulator-*" })
    $script:Udid = if ($emulators.Count -gt 0) { $emulators[0] } else { $devices[0] }
    if ($devices.Count -gt 1) {
        Write-Host "[setup] $($devices.Count) devices attached ($($devices -join ', ')) - using $script:Udid (choose with -Udid)" -ForegroundColor Yellow
    } else {
        Write-Host "[setup] device: $script:Udid" -ForegroundColor DarkGray
    }
}

function Restart-AppiumServer {
    $existing = Get-Process -Name node -ErrorAction SilentlyContinue
    foreach ($p in $existing) {
        $cmd = (Get-CimInstance Win32_Process -Filter "ProcessId = $($p.Id)" -ErrorAction SilentlyContinue).CommandLine
        if ($cmd -and $cmd -match "appium") {
            $age = [int]((Get-Date) - $p.StartTime).TotalHours
            Write-Host "[hygiene] stopping Appium (pid $($p.Id), up $age h)" -ForegroundColor Yellow
            Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue
        }
    }
    Start-Sleep -Seconds 3
    # Detached on purpose: a plain Start-Process dies with the shell that launched it, and a Git
    # Bash launch rewrites --base-path=/wd/hub into a Windows path (MSYS conversion) so every
    # request then 404s. UseShellExecute keeps the server alive after this script exits.
    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName        = (Get-Command node).Source
    $psi.Arguments       = "`"$appiumJs`" --base-path=/wd/hub --allow-insecure=adb_shell"
    $psi.UseShellExecute = $true
    $psi.WindowStyle     = "Minimized"
    [System.Diagnostics.Process]::Start($psi) | Out-Null

    Write-Host "[hygiene] Appium starting..." -ForegroundColor Cyan
    # Readiness = the port is accepting connections. Do NOT probe /wd/hub/status: this Appium
    # build answers it 404, so a status-code check waits the full timeout every single run.
    for ($i = 0; $i -lt 30; $i++) {
        Start-Sleep -Seconds 2
        $listening = Get-NetTCPConnection -State Listen -LocalPort 4723 -ErrorAction SilentlyContinue
        if ($listening) {
            Write-Host "[hygiene] Appium ready" -ForegroundColor Green
            return
        }
    }
    Write-Host "[hygiene] Appium did not report ready - continuing anyway" -ForegroundColor Red
}

# The APK under test: the run's app= capability, else BaseClass's default. Its package is read off the file, because the
# QA build (1.0.22-qa) installs as com.apms.ai.qa beside the store app com.apms.ai.
$apkExplicit = $true
$apkPath = if ($Apk) { $Apk } elseif ($env:APMS_APK) { $env:APMS_APK } else { $apkExplicit = $false; Join-Path $env:USERPROFILE "ApkFiles\ApmsCustomer.apk" }
foreach ($pair in ($Capabilities -split ';')) {
    if ($pair -match '^\s*(appium:)?app\s*=\s*(.+?)\s*$') { $apkPath = $Matches[2]; $apkExplicit = $true }
}
if (-not $apkExplicit -and -not (Test-Path $apkPath)) {
    # no ApmsCustomer.apk: the newest APK in the same folder
    $newest = Get-ChildItem (Join-Path $env:USERPROFILE "ApkFiles") -Filter "*.apk" -File -ErrorAction SilentlyContinue |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($newest) { $apkPath = $newest.FullName }
}
$AppPackage = ""
# The QA build installs as com.apms.ai.qa beside the store app com.apms.ai; the QA one wins when both are there.
$KnownPackages = @("com.apms.ai.qa", "com.apms.ai")

function Get-InstalledApmsPackage([long] $ApkSize = -1) {
    # With a size: the package whose installed APK is that file (Android keeps the APK byte for byte as base.apk).
    foreach ($candidate in $KnownPackages) {
        $path = ((& adb -s $Udid shell pm path $candidate 2>$null) -join "") -replace '^package:', ''
        if (-not $path.Trim()) { continue }
        if ($ApkSize -lt 0) { return $candidate }
        $size = ((& adb -s $Udid shell stat -c %s $path.Trim() 2>$null) -join "").Trim()
        if ($size -eq "$ApkSize") { return $candidate }
    }
    return $null
}

function Install-App {
    if (-not (Test-Path $apkPath)) {
        if ($apkExplicit) {
            Write-Host "[hygiene] the APK $apkPath does not exist" -ForegroundColor Red
            exit 1
        }
        # No APK on this computer: test the APMS app the device already has.
        $script:AppPackage = Get-InstalledApmsPackage
        if (-not $script:AppPackage) {
            Write-Host "[hygiene] no APK on this computer and no APMS app on $Udid. Put the APK at" -ForegroundColor Red
            Write-Host "[hygiene] $(Join-Path $env:USERPROFILE 'ApkFiles\ApmsCustomer.apk') or pass -Apk <path>." -ForegroundColor Red
            exit 1
        }
        Write-Host "[hygiene] no APK on this computer - testing the $($script:AppPackage) already on $Udid" -ForegroundColor Yellow
        return
    }
    # The QA build carries Flutter for ARM only but x86_64 copies of some plugin libraries. Left to choose, Android
    # installs it as x86_64 and the app dies at launch loading libflutter.so; forced to arm64 the emulator translates it.
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zip = [System.IO.Compression.ZipFile]::OpenRead($apkPath)
    $flutterAbis = @($zip.Entries | Where-Object { $_.FullName -like "lib/*/libflutter.so" } | ForEach-Object { $_.FullName.Split('/')[1] })
    $zip.Dispose()
    $abi = if ($flutterAbis -notcontains "x86_64" -and $flutterAbis -contains "arm64-v8a") { "arm64-v8a" } else { "" }

    $aapt = Get-ChildItem (Join-Path $sdk "build-tools\*\aapt2.exe") -ErrorAction SilentlyContinue |
        Sort-Object { try { [version]$_.Directory.Name } catch { [version]"0.0" } } | Select-Object -Last 1
    $badging = if ($aapt) { (& $aapt.FullName dump badging $apkPath 2>$null | Select-Object -First 1) } else { "" }
    if ($badging -notmatch "name='([^']+)' versionCode='(\d+)'") {
        # No SDK build-tools here to read the APK's package: match the installed APK by size, else install and look again.
        $apkSize = (Get-Item $apkPath).Length
        $script:AppPackage = Get-InstalledApmsPackage $apkSize
        if ($script:AppPackage) { return }
        Write-Host "[hygiene] installing $(Split-Path $apkPath -Leaf)$(if ($abi) { " as $abi" })" -ForegroundColor Yellow
        $installArgs = @("-s", $Udid, "install", "-r", "-g") + $(if ($abi) { @("--abi", $abi) } else { @() }) + $apkPath
        $out = (& adb @installArgs 2>&1 | ForEach-Object { "$_" }) -join " "
        $script:AppPackage = Get-InstalledApmsPackage $apkSize
        if (-not $script:AppPackage) {
            Write-Host "[hygiene] $(Split-Path $apkPath -Leaf) did not install on ${Udid}: $out" -ForegroundColor Red
            Write-Host "[hygiene] (an older APMS app may block it: uninstall it from the device, or install the SDK build-tools)" -ForegroundColor Red
            exit 1
        }
        return
    }
    $script:AppPackage = $Matches[1]
    $apkVersion = $Matches[2]

    $package = (& adb -s $Udid shell dumpsys package $script:AppPackage 2>$null) -join "`n"
    $installedVersion = [regex]::Match($package, 'versionCode=(\d+)').Groups[1].Value
    $installedAbi = [regex]::Match($package, 'primaryCpuAbi=(\S+)').Groups[1].Value
    if ($installedVersion -eq $apkVersion -and (-not $abi -or $installedAbi -eq $abi)) { return }

    Write-Host "[hygiene] installing $($script:AppPackage) $apkVersion$(if ($abi) { " as $abi" }) (installed: '$installedVersion' $installedAbi)" -ForegroundColor Yellow
    if ($installedVersion) { & adb -s $Udid uninstall $script:AppPackage 2>$null | Out-Null }
    $installArgs = @("-s", $Udid, "install", "-g") + $(if ($abi) { @("--abi", $abi) } else { @() }) + $apkPath
    & adb @installArgs 2>&1 | Out-Null
    $package = (& adb -s $Udid shell dumpsys package $script:AppPackage 2>$null) -join "`n"
    if ([regex]::Match($package, 'versionCode=(\d+)').Groups[1].Value -ne $apkVersion) {
        Write-Host "[hygiene] $($script:AppPackage) $apkVersion did not install on $Udid. Stopping." -ForegroundColor Red
        exit 1
    }
}

# ── the files the upload scenarios pick on the device ─────────────────────────
# The Android file picker offers files by name, so the device must hold them; a new emulator has none. The small ones
# are in device-files\; the 1, 25 and 26 MB PDFs (Production Plan's raw material size limit) are made here, not kept in git.
$deviceFiles = Join-Path $root "device-files"
$pictureFiles = @("apms-test.png", "health-img-1.jpg", "health-img-2.jpg", "health-img-3.jpg",
                  "maintenance-img-1.png", "maintenance-img-2.png", "maintenance-img-3.png")
$paddedPdfs = [ordered]@{ "pp-rm-1mb.pdf" = 1048576; "pp-rm-25mb.pdf" = 26214400; "pp-rm-26mb.pdf" = 27262976 }

function New-PaddedPdf([string] $Path, [long] $Size) {
    # a one-page PDF, padded to the exact size with a comment line
    $head = [Text.Encoding]::ASCII.GetBytes("%PDF-1.4`n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj`n2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj`n3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 200 200]>>endobj`n%")
    $tail = [Text.Encoding]::ASCII.GetBytes("`ntrailer<</Root 1 0 R>>`n%%EOF`n")
    $stream = [IO.File]::Create($Path)
    try {
        $stream.Write($head, 0, $head.Length)
        $chunk = [byte[]]::new(1048576)
        for ($i = 0; $i -lt $chunk.Length; $i++) { $chunk[$i] = 65 }
        $left = $Size - $head.Length - $tail.Length
        while ($left -gt 0) {
            $n = [int][Math]::Min($left, $chunk.Length)
            $stream.Write($chunk, 0, $n)
            $left -= $n
        }
        $stream.Write($tail, 0, $tail.Length)
    } finally { $stream.Dispose() }
}

function Sync-DeviceFiles {
    $inDownload = @(& adb -s $Udid shell ls /sdcard/Download/ 2>$null | ForEach-Object { "$_".Trim() })
    $inPictures = @(& adb -s $Udid shell ls /sdcard/Pictures/ 2>$null | ForEach-Object { "$_".Trim() })
    $pushed = New-Object System.Collections.Generic.List[string]
    foreach ($file in (Get-ChildItem $deviceFiles -File -ErrorAction SilentlyContinue)) {
        if ($inDownload -notcontains $file.Name) {
            & adb -s $Udid push $file.FullName "/sdcard/Download/$($file.Name)" 2>&1 | Out-Null
            $pushed.Add("/sdcard/Download/$($file.Name)")
        }
        if ($pictureFiles -contains $file.Name -and $inPictures -notcontains $file.Name) {
            & adb -s $Udid push $file.FullName "/sdcard/Pictures/$($file.Name)" 2>&1 | Out-Null
            $pushed.Add("/sdcard/Pictures/$($file.Name)")
        }
    }
    foreach ($name in $paddedPdfs.Keys) {
        if ($inDownload -contains $name) { continue }
        $temp = Join-Path $env:TEMP $name
        New-PaddedPdf $temp $paddedPdfs[$name]
        & adb -s $Udid push $temp "/sdcard/Download/$name" 2>&1 | Out-Null
        Remove-Item $temp -Force
        $pushed.Add("/sdcard/Download/$name")
    }
    if ($pushed.Count -eq 0) { return }
    # the picker lists what the media store knows, so index the new files
    foreach ($path in $pushed) {
        & adb -s $Udid shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d "file://$path" 2>&1 | Out-Null
    }
    & adb -s $Udid shell content call --uri content://media --method scan_volume --arg external_primary 2>&1 | Out-Null
    Write-Host "[hygiene] copied $($pushed.Count) upload test file(s) to $Udid" -ForegroundColor Yellow
}

function Reset-Device {
    $state = (& adb devices) -join "`n"
    if ($state -notmatch [regex]::Escape($Udid)) {
        Write-Host "[hygiene] $Udid is NOT attached - start the emulator first" -ForegroundColor Red
        exit 1
    }
    # "adb devices" listing the emulator is NOT proof it works: a wedged emulator still shows as
    # "device" while every shell command returns nothing. That state silently hangs the whole run
    # (pm clear appears to work, the app sits at the login screen, Maven never starts), so prove
    # the shell answers before going further.
    $alive = (& adb -s $Udid shell echo alive 2>$null) -join ""
    if ($alive -notmatch "alive") {
        Write-Host "[hygiene] $Udid is wedged - it lists as connected but its shell does not answer." -ForegroundColor Red
        Write-Host "[hygiene] Restart it with:  adb -s $Udid emu kill   (never force-kill qemu)" -ForegroundColor Red
        exit 1
    }
    # A cold-booted emulator raises "System UI isn't responding" a minute or two after boot; left up, it covers the app
    # and every scenario fails at its first screen (2026-11-02, and again 2026-11-03 21:40 overnight). Close it.
    for ($try = 0; $try -lt 3; $try++) {
        $focus = (& adb -s $Udid shell "dumpsys window | grep mCurrentFocus" 2>$null) -join ""
        if ($focus -notmatch "Not Responding") { break }
        & adb -s $Udid shell uiautomator dump /sdcard/anr.xml 2>$null | Out-Null
        $xml = (& adb -s $Udid shell cat /sdcard/anr.xml 2>$null) -join ""
        $m = [regex]::Match($xml, 'text="Close app"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"')
        if (-not $m.Success) { break }
        $x = ([int]$m.Groups[1].Value + [int]$m.Groups[3].Value) / 2
        $y = ([int]$m.Groups[2].Value + [int]$m.Groups[4].Value) / 2
        & adb -s $Udid shell input tap $x $y 2>$null | Out-Null
        Write-Host "[hygiene] closed a 'not responding' dialog: $focus" -ForegroundColor Yellow
        Start-Sleep -Seconds 4
    }
    # An emulator's Wi-Fi ("AndroidWifi") hands out an IPv6 resolver (fec0::3) that silently times
    # out, while its LTE network carries the working 10.0.2.3 resolver. When Wi-Fi is up and
    # unvalidated the app cannot resolve stage-casservice.apms.ai at all: every scenario then
    # fails at login with no error of its own, which reads exactly like a broken test. Drop to
    # the validated transport. Only ever done on an emulator, and only when Wi-Fi is the problem.
    if ($Udid -like "emulator-*") {
        $conn = (& adb -s $Udid shell dumpsys connectivity) -join "`n"
        $wifi = $conn -split "NetworkAgentInfo" | Where-Object { $_ -match "type: WIFI" }
        if ($wifi -and ($wifi -join "") -match "lastValidated\{false\}") {
            Write-Host "[hygiene] emulator Wi-Fi is not validated (dead DNS) - switching to LTE" -ForegroundColor Yellow
            & adb -s $Udid shell svc wifi disable 2>$null | Out-Null
        }
    }
    # The keypad checks read the keys the keyboard publishes into the accessibility tree. Appium's own AppiumIME
    # publishes none: left as the default keyboard (2026-10-28, set by something outside this suite) it failed the
    # Spares and Operators keypad checks with "no digit keys". Gboard is the keyboard the suite was written against.
    $gboard = "com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME"
    $ime = ((& adb -s $Udid shell settings get secure default_input_method 2>$null) -join "").Trim()
    if ($ime -ne $gboard) {
        Write-Host "[hygiene] the keyboard is '$ime' - switching to Gboard" -ForegroundColor Yellow
        & adb -s $Udid shell ime enable $gboard 2>$null | Out-Null
        & adb -s $Udid shell ime set $gboard 2>$null | Out-Null
        $ime = ((& adb -s $Udid shell settings get secure default_input_method 2>$null) -join "").Trim()
        if ($ime -ne $gboard) {
            Write-Host "[hygiene] the keyboard is still '$ime', not Gboard: every keypad check would fail. Stopping." -ForegroundColor Red
            Write-Host "[hygiene] Use an emulator with a Google APIs or Google Play image (they include Gboard)." -ForegroundColor Red
            exit 1
        }
    }
    # A day-old emulator process slows every step and fakes failures; adb reboot does not help, a cold boot does.
    if ($Udid -like "emulator-*") {
        $qemu = Get-Process -Name "qemu-system-x86_64" -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($qemu) {
            $hours = [int]((Get-Date) - $qemu.StartTime).TotalHours
            if ($hours -ge 24) {
                Write-Host "[hygiene] the emulator has been up $hours h - restart it before trusting this run:" -ForegroundColor Yellow
                Write-Host "[hygiene]   adb -s $Udid emu kill, then emulator -avd <name> -no-snapshot-load -dns-server 8.8.8.8,8.8.4.4" -ForegroundColor Yellow
            }
        }
    }
    & adb -s $Udid shell settings put global heads_up_notifications_enabled 0 2>$null | Out-Null
    & adb -s $Udid shell cmd statusbar collapse 2>$null | Out-Null
    Install-App
    Sync-DeviceFiles
    & adb -s $Udid shell pm clear $AppPackage 2>$null | Out-Null
    # pm clear drops runtime permissions too; Android 13+ would ask for notifications over the onboarding screen
    & adb -s $Udid shell pm grant $AppPackage android.permission.POST_NOTIFICATIONS 2>$null | Out-Null
    Write-Host "[hygiene] device reset (${AppPackage}: Gboard keyboard, notifications off, shade closed, app data cleared)" -ForegroundColor Green
}

# ── build the cucumber selection ──────────────────────────────────────────────
# rerun.txt holds entries like "file:path/to.feature:12:34" - one file, many line numbers.
# Cucumber wants them as separate "path:line" selectors, so expand each line before joining.
function Get-FailedSelectors([string] $rerunFile) {
    if (-not (Test-Path $rerunFile)) { return @() }
    $selectors = @()
    foreach ($entry in (Get-Content $rerunFile | Where-Object { $_.Trim() })) {
        # -replace takes a REGEX, so the backslash must be escaped. A lone '\' throws
        # InvalidRegularExpression, leaves $clean null, and the rerun silently degrades to running
        # the login feature alone - which looks like a pass.
        $clean = ($entry.Trim() -replace '^file:', '') -replace '\\', '/'
        $bits  = $clean.Split(':')
        # Windows paths keep a drive letter, so the path is everything before the first purely
        # numeric segment; the numeric segments after it are the scenario lines.
        $pathParts = @(); $lineParts = @()
        foreach ($b in $bits) {
            if ($b -match '^[0-9]+$' -and $pathParts.Count -gt 0) { $lineParts += $b }
            else { $pathParts += $b }
        }
        $path = $pathParts -join ':'
        if ($lineParts.Count -eq 0) { $selectors += $path }
        else { foreach ($ln in $lineParts) { $selectors += "${path}:${ln}" } }
    }
    return $selectors
}

# ── Allure report generator ───────────────────────────────────────────────────
# The tests write raw results (target\allure-results); turning them into a page needs the Allure command line.
# It is fetched once from Maven Central, checked against Maven Central's SHA-1, and kept in tools\ (git-ignored).
$AllureVersion = "2.46.1"
function Get-AllureCli {
    $allureHome = Join-Path $root "tools\allure-$AllureVersion"
    $cli = Join-Path $allureHome "bin\allure.bat"
    if (Test-Path $cli) { return $cli }
    $base = "https://repo1.maven.org/maven2/io/qameta/allure/allure-commandline/$AllureVersion/allure-commandline-$AllureVersion.zip"
    $zip = Join-Path $env:TEMP "allure-commandline-$AllureVersion.zip"
    Write-Host "[run] fetching the Allure command line $AllureVersion (once)" -ForegroundColor DarkGray
    Invoke-WebRequest -UseBasicParsing -TimeoutSec 300 $base -OutFile $zip
    $expected = (Invoke-WebRequest -UseBasicParsing -TimeoutSec 30 "$base.sha1").Content.Trim().Split(' ')[0].ToLower()
    $actual = (Get-FileHash $zip -Algorithm SHA1).Hash.ToLower()
    if ($actual -ne $expected) {
        Remove-Item $zip -Force
        throw "the Allure download does not match Maven Central's SHA-1 ($actual, expected $expected)"
    }
    Expand-Archive $zip -DestinationPath (Join-Path $root "tools") -Force
    Remove-Item $zip -Force
    if (-not (Test-Path $cli)) { throw "the Allure archive has no bin\allure.bat" }
    return $cli
}

if ($Rerun) {
    $rerunFile = Join-Path $root "target\rerun.txt"
    if (-not (Test-Path $rerunFile)) { Write-Host "No target/rerun.txt - nothing failed last run." -ForegroundColor Green; exit 0 }
    $selectors = @(Get-FailedSelectors $rerunFile)
    if ($selectors.Count -eq 0) { Write-Host "target/rerun.txt is empty - nothing to rerun." -ForegroundColor Green; exit 0 }
    $selection = "$loginFeature,$($selectors -join ',')"
    Write-Host "[run] rerunning ONLY last run's $($selectors.Count) failure(s)" -ForegroundColor Cyan
} elseif ($Features) {
    # TestPilot's chosen scenarios name the classpath path (features/...); a path typed here is under Configurations
    $parts = $Features.Split(",") | ForEach-Object {
        $p = $_.Trim()
        if ($p -like "features/*") { "src/test/resources/$p" } else { "$featureRoot/Configurations/$p" }
    }
    $selection = "$loginFeature,$($parts -join ',')"
} else {
    # Insights modules live under Insights/, the rest under Configurations/
    $folders = @{ "ProductionPlans" = "Insights/Machines/ProductionPlan"; "Maintenance" = "Insights/Maintenance" }
    $folder = if ($folders.ContainsKey($Module)) { $folders[$Module] } else { "Configurations/$Module" }
    $selection = "$loginFeature,$featureRoot/$folder"
}

if (-not $LogFile) { $LogFile = Join-Path $env:TEMP ($Module.ToLower() + "-run-" + (Get-Date -Format "HHmmss") + ".log") }

Select-Device
if (-not $SkipAppiumRestart -or -not (Test-AppiumListening)) {
    if (-not (Initialize-Appium)) { exit 1 }
    Restart-AppiumServer
}
Reset-Device

Write-Host "[run] $selection" -ForegroundColor Cyan
Write-Host "[run] log -> $LogFile" -ForegroundColor DarkGray

# Allure appends to its results folder; without this a report would mix this run with every earlier one.
$allureResults = Join-Path $root "target\allure-results"
if (Test-Path $allureResults) { Remove-Item -Recurse -Force $allureResults }
# screen recordings of failing scenarios (-RecordScreen); the reports link to them by file name
$evidence = Join-Path $root "target\evidence"
if (Test-Path $evidence) { Remove-Item -Recurse -Force $evidence }
# The retry below reads target\rerun.txt, and a runner without the rerun plugin never rewrites it: a file left by
# another module's run was retried with this runner's glue, every step undefined (RawMaterials, 2026-10-23).
# -Rerun has already read it into $selection.
$rerunTxt = Join-Path $root "target\rerun.txt"
if (Test-Path $rerunTxt) { Remove-Item -Force $rerunTxt }

# -Dcucumber.filter.tags REPLACES the runner's own tag filter, so a tag selection has to carry the runner's
# exclusions with it. Login scenarios carry @login: a filtered run still needs them after pm clear.
$pin = if ($DevicePin) { $DevicePin } elseif ($env:APMS_DEVICE_PIN) { $env:APMS_DEVICE_PIN } else { "1234" }
# -DdeviceReady: everything testBase.LocalSetup would do for a run started from a runner class is done above.
$mvnArgs = @("test", "-Dtest=$runner", "-Dcucumber.features=$selection", "-Dudid=$Udid", "-DdevicePin=$pin", "-DfailIfNoTests=false", "-DappPackage=$AppPackage", "-DdeviceReady=true")
# the APK BaseClass gives Appium: the one installed above (an environment variable, as a path with spaces would not
# survive mvn.cmd's argument handling); empty when the device's own app is tested
$env:APMS_APP = if (Test-Path $apkPath) { (Resolve-Path $apkPath).Path } else { "" }
$modeArgs = @(Get-MavenModeArgs $root)
if ($Tags) {
    $runnerSource = Join-Path $root "src\test\java\testRunner\$runner.java"
    $runnerTags = [regex]::Match((Get-Content $runnerSource -Raw), 'tags\s*=\s*"([^"]+)"').Groups[1].Value
    $expression = if ($runnerTags) { "($runnerTags) and ($Tags or @login)" } else { "$Tags or @login" }
    $mvnArgs += "-Dcucumber.filter.tags=$expression"
    Write-Host "[run] tags: $expression" -ForegroundColor Cyan
}
if ($AppEnv) {
    if ($AppEnv -notmatch '^[A-Za-z0-9_-]{1,40}$') {
        Write-Host "-AppEnv '$AppEnv' is not a plain word (letters, digits, '_' or '-')" -ForegroundColor Red
        exit 1
    }
    $mvnArgs += "-DappEnv=$AppEnv"
    Write-Host "[run] app environment: $AppEnv" -ForegroundColor Cyan
}
# Always set, even to nothing: a script's $env: change outlives it in the calling shell, and the previous run's
# capabilities must not leak into this one. utilities.RunSettings validates the pairs.
$env:APMS_CAPABILITIES = $Capabilities
if ($Capabilities) { Write-Host "[run] extra capabilities: $Capabilities" -ForegroundColor Cyan }
if ($RecordScreen) {
    $mvnArgs += "-DrecordScreen=true"
    Write-Host "[run] recording the screen; videos of failing scenarios go to target\evidence" -ForegroundColor Cyan
}
$started = Get-Date

& $mvn @($modeArgs + $mvnArgs) *> $LogFile
if ($modeArgs -contains "-o" -and (Test-OfflineMiss $LogFile)) {
    Write-Host "[run] the offline run missed a dependency - running again online" -ForegroundColor Yellow
    $modeArgs = @()
    & $mvn @mvnArgs *> $LogFile
}
Set-MavenReady $root $LogFile

# ── one retry of each failed scenario ─────────────────────────────────────────
# The retry pass overwrites the runner's JSON report, so the first pass is kept aside and the retried scenarios are
# appended to it afterwards (merge-retry-report.ps1): one report, both attempts, in order.
$retriedCount = 0
if (-not $NoRetry -and -not $Rerun) {
    $failed = @(Get-FailedSelectors (Join-Path $root "target\rerun.txt"))
    $runnerSource = Join-Path $root "src\test\java\testRunner\$runner.java"
    if ((Get-Content $runnerSource -Raw) -notmatch '"rerun:target/rerun\.txt"') {
        $note = "[run] $runner has no rerun:target/rerun.txt plugin, so its failures cannot be retried"
        Write-Output $note *>> $LogFile
        Write-Host $note -ForegroundColor Yellow
    }
    $jsonMatch = [regex]::Match((Get-Content $runnerSource -Raw), '"json:([^"]+)"')
    $report = if ($jsonMatch.Success) { Join-Path $root $jsonMatch.Groups[1].Value } else { $null }
    if ($failed.Count -gt $RetryLimit) {
        # a retry is for the odd flaky scenario; this many failures share a cause, and retrying them doubles the run
        $note = "[run] $($failed.Count) failures - more than -RetryLimit $RetryLimit, so the run looks broken rather than flaky; not retried"
        Write-Output $note *>> $LogFile
        Write-Host $note -ForegroundColor Yellow
    } elseif ($failed.Count -gt 0 -and $report -and (Test-Path $report)) {
        $firstPass = "$report.attempt1"
        Copy-Item $report $firstPass -Force
        Write-Output "[run] retrying $($failed.Count) failed scenario(s) once" *>> $LogFile
        Write-Host "[run] retrying $($failed.Count) failed scenario(s) once" -ForegroundColor Cyan
        Reset-Device
        $retryArgs = @($mvnArgs | Where-Object { $_ -notlike "-Dcucumber.features=*" }) + "-Dcucumber.features=$loginFeature,$($failed -join ',')"
        & $mvn @($modeArgs + $retryArgs) *>> $LogFile
        if (Test-Path $report) {
            try {
                $retriedCount = & (Join-Path $root "merge-retry-report.ps1") -FirstAttempt $firstPass -RetryAttempt $report -Selectors $failed -Out $report
                Remove-Item $firstPass -Force
            } catch {
                # never lose the run: without the merge, the first pass alone is reported
                Move-Item $firstPass $report -Force
                Write-Host "[run] could not merge the retry ($($_.Exception.Message)); keeping the first pass's results" -ForegroundColor Yellow
            }
        } else {
            # the retry pass wrote no report (it crashed): the first pass is still the truth
            Move-Item $firstPass $report -Force
            Write-Host "[run] the retry pass wrote no report; keeping the first pass's results" -ForegroundColor Yellow
        }
    } elseif ($failed.Count -gt 0) {
        Write-Host "[run] $($failed.Count) failure(s), but the runner's JSON report was not found - not retried" -ForegroundColor Yellow
    }
}

$elapsed = [int]((Get-Date) - $started).TotalMinutes

# ── report ────────────────────────────────────────────────────────────────────
Write-Host ""
$summaries = @(Select-String -Path $LogFile -Pattern "Tests run: .*Failures")
$summary = if ($retriedCount -gt 0 -and $summaries.Count -ge 2) { $summaries[0] } else { $summaries | Select-Object -Last 1 }
Write-Host ("RESULT: " + $(if ($summary) { $summary.Line.Trim() } else { "no summary line - the run did not finish" })) -ForegroundColor Cyan
if ($retriedCount -gt 0) {
    $retryLine = $summaries | Select-Object -Last 1
    Write-Host ("RETRY:  $retriedCount scenario(s) again - " + $retryLine.Line.Trim() + " (login included)") -ForegroundColor Cyan
}
Write-Host "TIME:   $elapsed min" -ForegroundColor Cyan

$crashes = (Select-String -Path $LogFile -Pattern "cannot be proxied|socket hang up" -ErrorAction SilentlyContinue | Measure-Object).Count
if ($crashes -gt 0) {
    Write-Host "WARNING: $crashes UiAutomator2 crash(es) - those results are infrastructure noise, not test failures." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "FAILURES:" -ForegroundColor Yellow
$current = ""
foreach ($line in Get-Content $LogFile) {
    if ($line -match '^Scenario(?: Outline)?: (.+?)\s*#') { $current = $Matches[1] }
    elseif ($line -match '^\s{6}(java|org|io)\.\S+') {
        $msg = $line.Trim()
        if ($msg.Length -gt 150) { $msg = $msg.Substring(0, 150) }
        Write-Host "  - $current"
        Write-Host "      $msg" -ForegroundColor DarkGray
    }
}
Write-Host ""
Write-Host "Failures above include the first pass of retried scenarios; target/rerun.txt lists what still failed." -ForegroundColor DarkGray
Write-Host "Rerun just these with:  .\run-tests.ps1 -Rerun -SkipAppiumRestart" -ForegroundColor DarkGray
$allureCount = (Get-ChildItem $allureResults -Filter "*-result.json" -ErrorAction SilentlyContinue | Measure-Object).Count
Write-Host "Allure results: $allureCount scenario(s) in target\allure-results" -ForegroundColor DarkGray

# One self-contained page beside the Extent HTML and PDF, so every report of a run is under reports\ and opens
# straight from disk (a regular Allure report needs a web server).
if ($allureCount -gt 0) {
    $allureReport = Join-Path $root "reports\allure-report"
    # categories.json, environment.properties and executor.json come from the tests themselves (reporting.AllureEnvironment).
    try {
        $allureCli = Get-AllureCli
        & $allureCli generate $allureResults --clean --single-file -o $allureReport *>> $LogFile
        if ($LASTEXITCODE -ne 0 -or -not (Test-Path (Join-Path $allureReport "index.html"))) { throw "allure generate ended with code $LASTEXITCODE (see the log)" }
        # The next run rebuilds the page above, so each run also keeps a dated copy; the newest ten are kept.
        $history = Join-Path $root "reports\allure-history"
        New-Item -ItemType Directory -Force $history | Out-Null
        $copy = "$($started.ToString('yyyy-MM-dd_HHmm'))-$Module.html"
        Copy-Item (Join-Path $allureReport "index.html") (Join-Path $history $copy) -Force
        Get-ChildItem $history -Filter "*.html" | Sort-Object LastWriteTime -Descending | Select-Object -Skip 10 | Remove-Item -Force
        Write-Host "Allure report:  reports\allure-report\index.html (this run also in reports\allure-history\$copy)" -ForegroundColor Cyan
    } catch {
        # the test results stand without the page; it can be built again from target\allure-results
        Write-Host "[run] the Allure report was not built: $($_.Exception.Message)" -ForegroundColor Yellow
    }
    # The APMS QA page from the same results: overview and failure categories for the dev team, each failure with its
    # message and screenshot. Its history.json (the trend, new failures) and the last ten pages stay beside it.
    try {
        $apmsDir = Join-Path $root "reports\apms-report"
        $summary = & (Join-Path $root "report-builder\build-apms-report.ps1") -Results $allureResults -Out (Join-Path $apmsDir "index.html")
        $runs = Join-Path $apmsDir "runs"
        New-Item -ItemType Directory -Force $runs | Out-Null
        $page = "$($started.ToString('yyyy-MM-dd_HHmm'))-$Module.html"
        Copy-Item (Join-Path $apmsDir "index.html") (Join-Path $runs $page) -Force
        Get-ChildItem $runs -Filter "*.html" | Sort-Object LastWriteTime -Descending | Select-Object -Skip 10 | Remove-Item -Force
        Write-Host "APMS report:    reports\apms-report\index.html ($summary)" -ForegroundColor Cyan
    } catch {
        Write-Host "[run] the APMS report was not built: $($_.Exception.Message)" -ForegroundColor Yellow
    }
}
