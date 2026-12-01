@echo off
rem Ban Windows cua build.sh (xem windows\README.md).
call "%~dp0..\..\windows\nso.cmd" uplevel35to49 build %*
exit /b %ERRORLEVEL%
