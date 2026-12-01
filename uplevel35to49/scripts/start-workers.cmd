@echo off
rem Ban Windows cua start-workers.sh (xem windows\README.md).
call "%~dp0..\..\windows\nso.cmd" uplevel35to49 start-workers %*
exit /b %ERRORLEVEL%
