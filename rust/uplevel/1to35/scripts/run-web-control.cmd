@echo off
rem Ban Windows cua run-web-control.sh (xem rust\uplevel\1to35\README.md, muc Windows).
setlocal
set "S=%~dp0run-web-control.sh"
call "%~dp0bash.cmd" "%S:\=/%" %*
exit /b %ERRORLEVEL%
