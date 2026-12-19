# IrisCache multi-target build script. Keep variable names distinct from PowerShell automatic variables.
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$bootstrap = Join-Path $root '.gradle-bootstrap'
New-Item -ItemType Directory -Force -Path $bootstrap | Out-Null

function Find-Jdk([int]$Major) {
    $candidates = [System.Collections.Generic.List[string]]::new()

    # Prefer explicitly configured Java installations and the Java executable on PATH.
    if ($env:JAVA_HOME) {
        $candidates.Add($env:JAVA_HOME)
    }

    $javaCommands = @(Get-Command java.exe, java -ErrorAction SilentlyContinue)
    foreach ($javaCommand in $javaCommands) {
        if ($javaCommand.Source) {
            $javaPath = [string]$javaCommand.Source
        } elseif ($javaCommand.Path) {
            $javaPath = [string]$javaCommand.Path
        } else {
            continue
        }
        if ((Split-Path -Leaf (Split-Path -Parent $javaPath)) -ieq 'bin') {
            $candidates.Add((Split-Path -Parent (Split-Path -Parent $javaPath)))
        }
    }

    # Include common vendor locations. Search one directory below each vendor root
    # to support versioned folders such as jdk-21.0.12.1-hotspot.
    $roots = @(
        "$env:ProgramFiles\Java",
        "$env:ProgramFiles\Eclipse Adoptium",
        "$env:ProgramFiles\Temurin",
        "$env:ProgramFiles\Microsoft",
        "$env:LOCALAPPDATA\Programs\Eclipse Adoptium",
        "$env:LOCALAPPDATA\Programs\Microsoft",
        "$env:USERPROFILE\.jdks",
        'C:\Java'
    ) | Where-Object { $_ }

    foreach ($base in $roots) {
        if (Test-Path -LiteralPath $base) {
            Get-ChildItem -LiteralPath $base -Directory -ErrorAction SilentlyContinue | ForEach-Object {
                $candidates.Add($_.FullName)
                Get-ChildItem -LiteralPath $_.FullName -Directory -ErrorAction SilentlyContinue | ForEach-Object {
                    $candidates.Add($_.FullName)
                }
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
        if (-not $candidateJdkDirectory) { continue }
        $java = Join-Path $candidateJdkDirectory 'bin\java.exe'
        $releaseFile = Join-Path $candidateJdkDirectory 'release'
        if (-not (Test-Path -LiteralPath $java)) { continue }
        if (-not (Test-Path -LiteralPath $releaseFile)) { continue }

        $releaseText = Get-Content -LiteralPath $releaseFile -Raw
        if ($releaseText -match '(?m)^JAVA_VERSION="?(\d+)(?:[."]|$)' -and [int]$Matches[1] -eq $Major) {
            return $candidateJdkDirectory
        }
    }

    throw "JDK $Major was not found. Install a JDK $Major (Oracle, Eclipse Temurin, Microsoft, or another distribution), then rerun this script."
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
    @{ Path = 'platforms/fabric/1.21.11'; Name = 'Fabric 1.21.11'; Java = $jdk21; Gradle = '9.4.0' },
    @{ Path = 'platforms/quilt/1.21.11'; Name = 'Quilt 1.21.11'; Java = $jdk21; Gradle = '9.4.0' },
    @{ Path = 'platforms/neoforge/1.21.11'; Name = 'NeoForge 1.21.11'; Java = $jdk21; Gradle = '9.2.1' },
    @{ Path = 'platforms/fabric/26.1.2'; Name = 'Fabric 26.1.2'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/quilt/26.1.2'; Name = 'Quilt 26.1.2'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/fabric/26.2'; Name = 'Fabric 26.2'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/quilt/26.2'; Name = 'Quilt 26.2'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/fabric/26.3'; Name = 'Fabric 26.3'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/quilt/26.3'; Name = 'Quilt 26.3'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/fabric/26.4'; Name = 'Fabric 26.4'; Java = $jdk25; Gradle = '9.8.0' },
    @{ Path = 'platforms/quilt/26.4'; Name = 'Quilt 26.4'; Java = $jdk25; Gradle = '9.8.0' },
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
    Write-Host '[IrisCache] All build targets completed successfully.' -ForegroundColor Green
    exit 0
}
Write-Host ''
Write-Host "[IrisCache] $failed build target(s) failed." -ForegroundColor Red
exit 1
