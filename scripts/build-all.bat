@echo off
setlocal EnableExtensions EnableDelayedExpansion
set "ROOT=%~dp0.."
for %%I in ("%ROOT%") do set "ROOT=%%~fI"
set "BOOTSTRAP=%ROOT%\.gradle-bootstrap"
set "FAILED=0"
if not exist "%BOOTSTRAP%" mkdir "%BOOTSTRAP%"

echo [IrisCache] Detecting installed JDKs...
for /f "usebackq delims=" %%J in (`powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0find-java.ps1" -Major 21`) do set "JAVA_HOME_21=%%J"
if not defined JAVA_HOME_21 (
  echo [IrisCache] JDK 21 was not found. Install Oracle JDK 21 or Eclipse Temurin 21.
  exit /b 1
)
for /f "usebackq delims=" %%J in (`powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0find-java.ps1" -Major 25`) do set "JAVA_HOME_25=%%J"
if not defined JAVA_HOME_25 (
  echo [IrisCache] JDK 25 was not found. Install Oracle JDK 25 or Eclipse Temurin 25.
  exit /b 1
)
echo [IrisCache] JDK 21: !JAVA_HOME_21!
echo [IrisCache] JDK 25: !JAVA_HOME_25!

call :build "%ROOT%" "Java 21 / Fabric 1.21.1" "JAVA_HOME_21" "8.14.3"
call :build "%ROOT%\platforms\neoforge\1.21.1" "Java 21 / NeoForge 1.21.1" "JAVA_HOME_21" "8.14.3"
call :build "%ROOT%\platforms\fabric\26.1.2" "Java 25 / Fabric 26.1.2" "JAVA_HOME_25" "9.8.0"
call :build "%ROOT%\platforms\fabric\26.2" "Java 25 / Fabric 26.2" "JAVA_HOME_25" "9.8.0"
call :build "%ROOT%\platforms\fabric\26.3" "Java 25 / Fabric 26.3" "JAVA_HOME_25" "9.8.0"
call :build "%ROOT%\platforms\fabric\26.4" "Java 25 / Fabric 26.4" "JAVA_HOME_25" "9.8.0"
call :build "%ROOT%\platforms\neoforge\26.1.2" "Java 25 / NeoForge 26.1.2" "JAVA_HOME_25" "9.2.1"
call :build "%ROOT%\platforms\neoforge\26.2" "Java 25 / NeoForge 26.2" "JAVA_HOME_25" "9.2.1"
call :build "%ROOT%\platforms\neoforge\26.3" "Java 25 / NeoForge 26.3" "JAVA_HOME_25" "9.2.1"
call :build "%ROOT%\platforms\neoforge\26.4" "Java 25 / NeoForge 26.4" "JAVA_HOME_25" "9.2.1"

echo.
if "!FAILED!"=="0" (
  echo [IrisCache] All configured build targets completed successfully.
) else (
  echo [IrisCache] One or more build targets failed. See the output above.
)
exit /b !FAILED!

:build
if not exist "%~1\build.gradle" (
  echo [FAIL] %~2 - build.gradle not found.
  set "FAILED=1"
  exit /b 0
)
set "JAVA_HOME=!%~3!"
set "PATH=!JAVA_HOME!\bin;%PATH%"
set "GRADLE_VERSION=%~4"
set "GRADLE_HOME=%BOOTSTRAP%\gradle-!GRADLE_VERSION!"
set "GRADLE_EXE=!GRADLE_HOME!\bin\gradle.bat"

if not exist "!GRADLE_EXE!" (
  echo [IrisCache] Downloading Gradle !GRADLE_VERSION! (first run only)...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $v='!GRADLE_VERSION!'; $zip=Join-Path '%BOOTSTRAP%' ('gradle-'+$v+'-bin.zip'); Invoke-WebRequest -UseBasicParsing ('https://services.gradle.org/distributions/gradle-'+$v+'-bin.zip') -OutFile $zip; Expand-Archive -LiteralPath $zip -DestinationPath '%BOOTSTRAP%' -Force; Remove-Item $zip -Force"
  if errorlevel 1 (
    echo [FAIL] Could not download Gradle !GRADLE_VERSION!.
    set "FAILED=1"
    exit /b 0
  )
)
if not exist "!GRADLE_EXE!" (
  echo [FAIL] Gradle !GRADLE_VERSION! was not available after download.
  set "FAILED=1"
  exit /b 0
)

echo.
echo ============================================================
echo Building %~2
echo ============================================================
pushd "%~1"
call "!GRADLE_EXE!" build --no-daemon
if errorlevel 1 (
  echo [FAIL] %~2
  set "FAILED=1"
) else (
  echo [PASS] %~2
)
popd
exit /b 0
