@echo off
setlocal
set "PROJECT=%~dp0..\platforms\neoforge\1.21.1"
if defined JAVA_HOME_21 (
  set "JAVA_HOME=%JAVA_HOME_21%"
  set "PATH=%JAVA_HOME%\bin;%PATH%"
)
if exist "%PROJECT%\gradlew.bat" (
  cd /d "%PROJECT%"
  call gradlew.bat runClient --no-daemon %*
) else (
  gradle -p "%PROJECT%" runClient --no-daemon %*
)
exit /b %errorlevel%
