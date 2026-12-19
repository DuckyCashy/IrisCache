# IrisCache multi-target build script. Keep variable names distinct from PowerShell automatic variables.
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$bootstrap = Join-Path $root '.gradle-bootstrap'
New-Item -ItemType Directory -Force -Path $bootstrap | Out-Null

function Find-Jdk([int]$Major) {
    $candidates = [System.Collections.Generic.List[string]]::new()
    $roots = @(
        "$env:ProgramFiles\Java",
        "$env:ProgramFiles\Eclipse Adoptium",
        "$env:ProgramFiles\Temurin",
        "$env:ProgramFiles\Microsoft",
        "$env:LOCALAPPDATA\Programs\Eclipse Adoptium",
        "$env:LOCALAPPDATA\Programs\Microsoft",
        "$env:USERPROFILE\.jdks"
    )
    foreach ($base in $roots) {
        if (Test-Path -LiteralPath $base) {
            Get-ChildItem -LiteralPath $base -Directory -ErrorAction SilentlyContinue | ForEach-Object {
                $candidates.Add($_.FullName)
            }
        }
    }
    $registryRoots = @(
        'HKLM:\SOFTWARE\JavaSoft\JDK',
        'HKLM:\SOFTWARE\WOW6432Node\JavaSoft\JDK',
        'HKCU:\SOFTWARE\JavaSoft\JDK',
        'HKLM:\SOFTWARE\Eclipse Adoptium',
        'HKLM:\SOFTWARE\WOW6432Node\Eclipse Adoptium'
    )
    foreach ($key in $registryRoots) {
        if (Test-Path $key) {
            Get-ChildItem $key -ErrorAction SilentlyContinue | ForEach-Object {
                $entry = Get-ItemProperty $_.PSPath
                if ($entry.JavaHome) { $candidates.Add([string]$entry.JavaHome) }
                if ($entry.Path) { $candidates.Add([string]$entry.Path) }
            }
        }
    }
    foreach ($candidateJdkDirectory in ($candidates | Select-Object -Unique)) {
        $java = Join-Path $candidateJdkDirectory 'bin\java.exe'
        if (-not (Test-Path -LiteralPath $java)) { continue }
        # Read both output streams through .NET. This avoids PowerShell 5.1
        # treating Java's normal -version stderr output as a terminating error.
        $startInfo = New-Object System.Diagnostics.ProcessStartInfo
        $startInfo.FileName = $java
        $startInfo.Arguments = '-version'
        $startInfo.UseShellExecute = $false
        $startInfo.CreateNoWindow = $true
        $startInfo.RedirectStandardOutput = $true
        $startInfo.RedirectStandardError = $true
        $process = New-Object System.Diagnostics.Process
        $process.StartInfo = $startInfo
        [void]$process.Start()
        $stdout = $process.StandardOutput.ReadToEnd()
        $stderr = $process.StandardError.ReadToEnd()
        $process.WaitForExit()
        $versionText = $stdout + "`n" + $stderr
        $process.Dispose()
        if ($versionText -match 'version "?(\d+)' -and [int]$Matches[1] -eq $Major) {
            return $candidateJdkDirectory
        }
    }
    throw "JDK $Major was not found. Install Oracle JDK $Major or Eclipse Temurin $Major."
}

try {
    Write-Host '[IrisCache] Detecting installed JDKs...'
    $jdk21 = Find-Jdk 21
    $jdk25 = Find-Jdk 25
    Write-Host "[IrisCache] JDK 21: $jdk21"
    Write-Host "[IrisCache] JDK 25: $jdk25"
} catch {
    Write-Host "[IrisCache] ERROR: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

$targets = @(
    @{ Path = '.'; Name = 'Fabric 1.21.1'; Java = $jdk21; Gradle = '8.14.3' },
    @{ Path = 'platforms/neoforge/1.21.1'; Name = 'NeoForge 1.21.1'; Java = $jdk21; Gradle = '8.14.3' },
    @{ Path = 'platforms/fabric/26.1.2'; Name = 'Fabric 26.1.2'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/fabric/26.2'; Name = 'Fabric 26.2'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/fabric/26.3'; Name = 'Fabric 26.3'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/fabric/26.4'; Name = 'Fabric 26.4'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/neoforge/26.1.2'; Name = 'NeoForge 26.1.2'; Java = $jdk25; Gradle = '9.2.1' },
    @{ Path = 'platforms/neoforge/26.2'; Name = 'NeoForge 26.2'; Java = $jdk25; Gradle = '9.2.1' },
    @{ Path = 'platforms/neoforge/26.3'; Name = 'NeoForge 26.3'; Java = $jdk25; Gradle = '9.2.1' },
    @{ Path = 'platforms/neoforge/26.4'; Name = 'NeoForge 26.4'; Java = $jdk25; Gradle = '9.2.1' }
)

$originalJavaHome = $env:JAVA_HOME
$originalPath = $env:PATH
$failed = 0

foreach ($target in $targets) {
    $project = Join-Path $root $target.Path
    if (-not (Test-Path (Join-Path $project 'build.gradle'))) {
        Write-Host "[FAIL] $($target.Name): build.gradle not found." -ForegroundColor Red
        $failed++
        continue
    }

    $version = $target.Gradle
    $gradleHome = Join-Path $bootstrap "gradle-$version"
    $gradleExe = Join-Path $gradleHome 'bin\gradle.bat'

    if (-not (Test-Path $gradleExe)) {
        Write-Host "[IrisCache] Downloading Gradle $version (first run only)..."
        $archive = Join-Path $bootstrap "gradle-$version-bin.zip"
        try {
            Invoke-WebRequest -UseBasicParsing "https://services.gradle.org/distributions/gradle-$version-bin.zip" -OutFile $archive
            Expand-Archive -LiteralPath $archive -DestinationPath $bootstrap -Force
            Remove-Item -LiteralPath $archive -Force
        } catch {
            Write-Host "[FAIL] Could not download Gradle $version. $($_.Exception.Message)" -ForegroundColor Red
            $failed++
            continue
        }
    }

    Write-Host ''
    Write-Host '============================================================'
    Write-Host "Building $($target.Name)"
    Write-Host '============================================================'

    try {
        $env:JAVA_HOME = $target.Java
        $env:PATH = "$(Join-Path $target.Java 'bin');$originalPath"
        Push-Location $project
        try {
            & $gradleExe build --no-daemon
            if ($LASTEXITCODE -ne 0) { throw "Gradle exited with code $LASTEXITCODE" }
            Write-Host "[PASS] $($target.Name)" -ForegroundColor Green
        } finally {
            Pop-Location
        }
    } catch {
        Write-Host "[FAIL] $($target.Name): $($_.Exception.Message)" -ForegroundColor Red
        $failed++
    } finally {
        $env:JAVA_HOME = $originalJavaHome
        $env:PATH = $originalPath
    }
}

if ($failed -eq 0) {
    Write-Host ''
    Write-Host '[IrisCache] All 10 build targets completed successfully.' -ForegroundColor Green
    exit 0
}
Write-Host ''
Write-Host "[IrisCache] $failed build target(s) failed." -ForegroundColor Red
exit 1
