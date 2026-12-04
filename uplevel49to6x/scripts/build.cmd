@echo off
rem Ban Windows cua build.sh (xem windows\README.md).
call "%~dp0..\..\windows\nso.cmd" uplevel49to6x build %*
exit /b %ERRORLEVEL%
