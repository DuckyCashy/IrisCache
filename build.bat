@echo off
setlocal
cd /d "%~dp0"

if defined JAVA_HOME_21 (
  set "JAVA_HOME=%JAVA_HOME_21%"
  set "PATH=%JAVA_HOME%\bin;%PATH%"
)

where gradlew.bat >nul 2>nul
if exist "gradlew.bat" (
  call gradlew.bat build --no-daemon %*
  exit /b %errorlevel%
)

where gradle >nul 2>nul
if errorlevel 1 (
  echo [IrisCache] Gradle was not found.
  echo Install Gradle 8.14.3 and Java 21, or add the Gradle wrapper.
  exit /b 1
)

gradle build --no-daemon %*
exit /b %errorlevel%
