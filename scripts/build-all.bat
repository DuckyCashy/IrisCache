@echo off
setlocal EnableExtensions EnableDelayedExpansion
set "ROOT=%~dp0.."
for %%I in ("%ROOT%") do set "ROOT=%%~fI"
set "FAILED=0"
set "GRADLE_EXE="

if not defined JAVA_HOME_21 (
  echo [IrisCache] Set JAVA_HOME_21 to your JDK 21 folder first.
  exit /b 1
)
if not defined JAVA_HOME_25 (
  echo [IrisCache] Set JAVA_HOME_25 to your JDK 25 folder first.
  exit /b 1
)

rem Resolve Gradle before changing JAVA_HOME or PATH for individual targets.
for /f "delims=" %%G in ('where gradle 2^>nul') do if not defined GRADLE_EXE set "GRADLE_EXE=%%G"
if not defined GRADLE_EXE (
  echo [IrisCache] Gradle was not found in PATH.
  echo [IrisCache] Install Gradle or add its bin folder to PATH, then reopen the terminal.
  exit /b 1
)
echo [IrisCache] Using Gradle: !GRADLE_EXE!

call :build "%ROOT%" "Java 21 / Fabric 1.21.1" "JAVA_HOME_21"
call :build "%ROOT%\platforms\neoforge\1.21.1" "Java 21 / NeoForge 1.21.1" "JAVA_HOME_21"
call :build "%ROOT%\platforms\fabric\26.1.2" "Java 25 / Fabric 26.1.2" "JAVA_HOME_25"
call :build "%ROOT%\platforms\fabric\26.2" "Java 25 / Fabric 26.2" "JAVA_HOME_25"
call :build "%ROOT%\platforms\fabric\26.3" "Java 25 / Fabric 26.3" "JAVA_HOME_25"
call :build "%ROOT%\platforms\fabric\26.4" "Java 25 / Fabric 26.4" "JAVA_HOME_25"
call :build "%ROOT%\platforms\neoforge\26.1.2" "Java 25 / NeoForge 26.1.2" "JAVA_HOME_25"
call :build "%ROOT%\platforms\neoforge\26.2" "Java 25 / NeoForge 26.2" "JAVA_HOME_25"
call :build "%ROOT%\platforms\neoforge\26.3" "Java 25 / NeoForge 26.3" "JAVA_HOME_25"
call :build "%ROOT%\platforms\neoforge\26.4" "Java 25 / NeoForge 26.4" "JAVA_HOME_25"

echo.
if "!FAILED!"=="0" (
  echo [IrisCache] All configured build targets completed successfully.
) else (
  echo [IrisCache] One or more build targets failed. See the output above.
)
exit /b !FAILED!

:build
if not exist "%~1\build.gradle" (
  echo [SKIP] %~2 - build.gradle not found.
  set "FAILED=1"
  exit /b 0
)
echo.
echo ============================================================
echo Building %~2
echo ============================================================

set "OLD_JAVA_HOME=!JAVA_HOME!"
set "OLD_PATH=!PATH!"
for %%V in (%~3) do set "JAVA_HOME=!%%V!"
set "PATH=!JAVA_HOME!\bin;!OLD_PATH!"

pushd "%~1"
call "!GRADLE_EXE!" build --no-daemon
if errorlevel 1 (
  echo [FAIL] %~2
  set "FAILED=1"
) else (
  echo [PASS] %~2
)
popd

set "JAVA_HOME=!OLD_JAVA_HOME!"
set "PATH=!OLD_PATH!"
set "OLD_JAVA_HOME="
set "OLD_PATH="
exit /b 0
