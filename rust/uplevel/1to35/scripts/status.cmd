@echo off
rem Ban Windows cua status.sh (xem rust\uplevel\1to35\README.md, muc Windows).
setlocal
set "S=%~dp0status.sh"
call "%~dp0bash.cmd" "%S:\=/%" %*
exit /b %ERRORLEVEL%
