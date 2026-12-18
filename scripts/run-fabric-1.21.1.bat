@echo off
setlocal
set "ROOT=%~dp0.."
if defined JAVA_HOME_21 (
  set "JAVA_HOME=%JAVA_HOME_21%"
  set "PATH=%JAVA_HOME%\bin;%PATH%"
)
if exist "%ROOT%\gradlew.bat" (
  cd /d "%ROOT%"
  call gradlew.bat runClient --no-daemon %*
) else (
  gradle -p "%ROOT%" runClient --no-daemon %*
)
exit /b %errorlevel%
