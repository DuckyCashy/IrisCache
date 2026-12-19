param(
    [Parameter(Mandatory=$true)][ValidateSet(21,25)][int]$Major
)

$ErrorActionPreference = 'SilentlyContinue'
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

foreach ($root in $roots) {
    if (Test-Path $root) {
        Get-ChildItem -LiteralPath $root -Directory | ForEach-Object {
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
        Get-ChildItem $key | ForEach-Object {
            $p = Get-ItemProperty $_.PSPath
            if ($p.JavaHome) { $candidates.Add([string]$p.JavaHome) }
            if ($p.Path) { $candidates.Add([string]$p.Path) }
        }
    }
}

$valid = foreach ($home in ($candidates | Select-Object -Unique)) {
    $java = Join-Path $home 'bin\java.exe'
    if (-not (Test-Path $java)) { continue }
    $versionText = (& $java -version 2>&1 | Out-String)
    if ($versionText -match 'version "?(\d+)') {
        if ([int]$Matches[1] -eq $Major) {
            [PSCustomObject]@{ Home = $home; Version = $versionText }
        }
    }
}

$match = $valid | Select-Object -First 1
if (-not $match) {
    Write-Error "Could not find a JDK $Major installation. Install Oracle JDK or Eclipse Temurin JDK $Major."
    exit 1
}
Write-Output $match.Home
