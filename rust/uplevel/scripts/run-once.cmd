@echo off
rem Ban Windows cua run-once.sh (xem rust\uplevel\README.md, muc Windows).
setlocal
set "S=%~dp0run-once.sh"
call "%~dp0bash.cmd" "%S:\=/%" %*
exit /b %ERRORLEVEL%
