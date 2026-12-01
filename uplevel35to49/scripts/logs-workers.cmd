@echo off
rem Ban Windows cua logs-workers.sh (xem windows\README.md).
call "%~dp0..\..\windows\nso.cmd" uplevel35to49 logs-workers %*
exit /b %ERRORLEVEL%
