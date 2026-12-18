@echo off
setlocal EnableExtensions EnableDelayedExpansion
set "ROOT=%~dp0.."
for %%I in ("%ROOT%") do set "ROOT=%%~fI"
set "FAILED=0"

if not defined JAVA_HOME_21 (
  echo [IrisCache] Set JAVA_HOME_21 to your JDK 21 folder first.
  exit /b 1
)
if not defined JAVA_HOME_25 (
  echo [IrisCache] Set JAVA_HOME_25 to your JDK 25 folder first.
  exit /b 1
)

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
  echo [IrisCache] All configured build targets completed.
) else (
  echo [IrisCache] One or more build targets failed. See the output above.
)
exit /b !FAILED!

:build
if not exist "%~1\build.gradle" (
  echo [SKIP] %~2 - project not present.
  exit /b 0
)
echo.
echo ============================================================
echo Building %~2
echo ============================================================
if defined %~3 (
  for %%V in (%~3) do (
    if defined %%V (
      set "OLD_JAVA_HOME=!JAVA_HOME!"
      set "JAVA_HOME=!%%V!"
      set "PATH=!JAVA_HOME!\bin;!PATH!"
    )
  )
)
pushd "%~1"
if exist "gradlew.bat" (
  call gradlew.bat build --no-daemon
) else (
  where gradle >nul 2>nul
  if errorlevel 1 (
    echo [FAIL] Gradle not found.
    set "FAILED=1"
    popd
    exit /b 0
  )
  gradle build --no-daemon
)
if errorlevel 1 set "FAILED=1"
popd
if defined OLD_JAVA_HOME (
  set "JAVA_HOME=!OLD_JAVA_HOME!"
  set "OLD_JAVA_HOME="
)
exit /b 0
