@echo off
rem Ban Windows cua stop-web-control.sh (xem rust\uplevel\1to35\README.md, muc Windows).
setlocal
set "S=%~dp0stop-web-control.sh"
call "%~dp0bash.cmd" "%S:\=/%" %*
exit /b %ERRORLEVEL%
