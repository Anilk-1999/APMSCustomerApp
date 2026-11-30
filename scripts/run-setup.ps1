<#
.SYNOPSIS
    Finds Java and Maven on THIS computer for run-tests.ps1 and mqtt-automation\run-tests.ps1, so a fresh clone runs on
    any laptop without editing a path.

.DESCRIPTION
    Dot-sourced, not run:  . (Join-Path $repoRoot "scripts\run-setup.ps1")
    - Use-Jdk17          JAVA_HOME if it is a JDK 17+, else java on PATH, else the usual install folders (Program Files
                         vendors, ~\.jdks, Downloads, Android Studio's bundled jbr). Sets JAVA_HOME and PATH for this run.
    - Get-MavenCommand   mvn on PATH, else Maven $MavenVersion in tools\ (downloaded once from Maven Central and checked
                         against its SHA-1, like the Allure command line).
    - Get-MavenModeArgs  "-o" only once this pom's dependencies were downloaded on this computer (a first run, or a run
                         after a pom change, goes online). Set-MavenReady records that after a run that got to the tests.
#>

$MavenVersion = "3.9.11"

function Write-Setup([string] $Message, [string] $Color = "DarkGray") {
    Write-Host "[setup] $Message" -ForegroundColor $Color
}

function Get-JavaMajor([string] $JavaExe) {
    if (-not $JavaExe -or -not (Test-Path $JavaExe)) { return 0 }
    # java -version prints to stderr; each line comes back as a record whose text is the line
    $line = & $JavaExe -version 2>&1 | Select-Object -First 1 | ForEach-Object { "$_" }
    if ($line -match 'version "(\d+)(?:\.(\d+))?') {
        $major = [int]$Matches[1]
        if ($major -eq 1 -and $Matches[2]) { $major = [int]$Matches[2] }
        return $major
    }
    return 0
}

function Use-Jdk17 {
    $candidates = New-Object System.Collections.Generic.List[string]
    if ($env:JAVA_HOME) { $candidates.Add($env:JAVA_HOME) }
    $onPath = Get-Command java -ErrorAction SilentlyContinue
    if ($onPath) { $candidates.Add((Split-Path (Split-Path $onPath.Source))) }
    $roots = @("$env:ProgramFiles\Java", "$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Microsoft",
               "$env:ProgramFiles\Zulu", "$env:ProgramFiles\Amazon Corretto", "$env:ProgramFiles\BellSoft",
               "$env:USERPROFILE\.jdks", "$env:USERPROFILE\Downloads")
    foreach ($root in $roots) {
        if (-not (Test-Path $root)) { continue }
        # a JDK zip unpacks one folder deeper (Downloads\jdk-17_windows-x64_bin\jdk-17.0.16)
        foreach ($dir in (Get-ChildItem $root -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) {
            $candidates.Add($dir.FullName)
            foreach ($sub in (Get-ChildItem $dir.FullName -Directory -ErrorAction SilentlyContinue)) { $candidates.Add($sub.FullName) }
        }
    }
    $candidates.Add("$env:ProgramFiles\Android\Android Studio\jbr")
    $candidates.Add("$env:LOCALAPPDATA\Programs\Android Studio\jbr")

    foreach ($jdk in $candidates) {
        $java = Join-Path $jdk "bin\java.exe"
        # Maven compiles the tests, so a JRE alone is not enough
        if (-not (Test-Path (Join-Path $jdk "bin\javac.exe"))) { continue }
        $major = Get-JavaMajor $java
        if ($major -ge 17) {
            if ($env:JAVA_HOME -ne $jdk) { Write-Setup "Java $major from $jdk" }
            $env:JAVA_HOME = $jdk
            $env:Path = (Join-Path $jdk "bin") + ";" + $env:Path
            return $true
        }
    }
    Write-Setup "no JDK 17 or newer found. Install one (https://adoptium.net, Temurin 17 or 21) or set JAVA_HOME to it." Red
    return $false
}

function Get-MavenCommand([string] $RepoRoot) {
    $onPath = Get-Command mvn -ErrorAction SilentlyContinue
    if ($onPath) { return $onPath.Source }
    $mavenHome = Join-Path $RepoRoot "tools\apache-maven-$MavenVersion"
    $cmd = Join-Path $mavenHome "bin\mvn.cmd"
    if (Test-Path $cmd) { return $cmd }

    $base = "https://repo1.maven.org/maven2/org/apache/maven/apache-maven/$MavenVersion/apache-maven-$MavenVersion-bin.zip"
    $zip = Join-Path $env:TEMP "apache-maven-$MavenVersion-bin.zip"
    Write-Setup "Maven is not installed here - fetching Maven $MavenVersion into tools\ (once)" Cyan
    try {
        Invoke-WebRequest -UseBasicParsing -TimeoutSec 300 $base -OutFile $zip
        $expected = (Invoke-WebRequest -UseBasicParsing -TimeoutSec 30 "$base.sha1").Content.Trim().Split(' ')[0].ToLower()
        $actual = (Get-FileHash $zip -Algorithm SHA1).Hash.ToLower()
        if ($actual -ne $expected) { throw "the Maven download does not match Maven Central's SHA-1 ($actual, expected $expected)" }
        Expand-Archive $zip -DestinationPath (Join-Path $RepoRoot "tools") -Force
    } catch {
        Write-Setup "could not fetch Maven: $($_.Exception.Message). Install Maven 3.9 and put its bin folder on PATH." Red
        return $null
    } finally {
        if (Test-Path $zip) { Remove-Item $zip -Force }
    }
    if (Test-Path $cmd) { return $cmd }
    Write-Setup "the Maven archive has no bin\mvn.cmd" Red
    return $null
}

function Get-PomStamp([string] $ProjectDir) {
    return (Get-FileHash (Join-Path $ProjectDir "pom.xml") -Algorithm SHA256).Hash
}

function Get-MavenModeArgs([string] $ProjectDir) {
    $marker = Join-Path $ProjectDir "target\.maven-dependencies-ready"
    if ((Test-Path $marker) -and ((Get-Content $marker -Raw).Trim() -eq (Get-PomStamp $ProjectDir))) { return @("-o") }
    Write-Setup "Maven runs online this time (first run of this pom here): it downloads what is missing" Cyan
    return @()
}

function Set-MavenReady([string] $ProjectDir, [string] $LogFile) {
    # The run reached the tests, so every dependency is in the local repository: later runs can stay offline.
    if (-not (Test-Path $LogFile)) { return }
    if (-not (Select-String -Path $LogFile -Pattern "Tests run:" -Quiet)) { return }
    $target = Join-Path $ProjectDir "target"
    New-Item -ItemType Directory -Force $target | Out-Null
    Set-Content -Path (Join-Path $target ".maven-dependencies-ready") -Value (Get-PomStamp $ProjectDir) -Encoding ascii
}

function Test-OfflineMiss([string] $LogFile) {
    # An offline run that needs something not downloaded yet: the run never started, so it is worth one online try.
    if (-not (Test-Path $LogFile)) { return $false }
    return [bool](Select-String -Path $LogFile -Quiet -Pattern "offline mode", "has not been downloaded from it before", "Cannot access .* in offline mode")
}
