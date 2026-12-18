@echo off
setlocal
cd /d "%~dp0"
if exist "gradlew.bat" (
  call gradlew.bat clean --no-daemon
) else (
  where gradle >nul 2>nul
  if errorlevel 1 (
    echo [IrisCache] Gradle was not found.
    exit /b 1
  )
  gradle clean --no-daemon
)
exit /b %errorlevel%
