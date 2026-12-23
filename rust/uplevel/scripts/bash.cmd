@echo off
rem Chay mot script .sh bang Git Bash (Git for Windows). Cac file .cmd khac goi file nay:
rem   call "%~dp0bash.cmd" "%~dp0<script>.sh" [tham so...]
setlocal
chcp 65001 >nul 2>&1
set "NSO_BASH="
for /f "delims=" %%g in ('where git 2^>nul') do if not defined NSO_BASH if exist "%%~dpg..\bin\bash.exe" set "NSO_BASH=%%~dpg..\bin\bash.exe"
if not defined NSO_BASH if exist "%ProgramFiles%\Git\bin\bash.exe" set "NSO_BASH=%ProgramFiles%\Git\bin\bash.exe"
if not defined NSO_BASH (
    echo Khong tim thay Git Bash. Cai Git for Windows: https://git-scm.com/download/win 1>&2
    set "RC=1"
    goto :end
)
"%NSO_BASH%" %*
set "RC=%ERRORLEVEL%"
:end
rem Nhap dup chuot thi giu cua so de doc ket qua.
echo %CMDCMDLINE% | find /i "/c" >nul && pause
exit /b %RC%
