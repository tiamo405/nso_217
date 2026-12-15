@echo off
rem Chay web NSO Tools: http://127.0.0.1:8095  (doi cong: set TOOLS_WEB_PORT=8096)
rem Bam dup file nay hoac chay: tools_web\run.cmd   -  Tat web: Ctrl+C
cd /d "%~dp0.."
call windows\py.cmd -c "import fastapi, uvicorn" 1>NUL 2>NUL
if errorlevel 1 (
    echo Thieu FastAPI/Uvicorn. Cai bang lenh: py -3 -m pip install fastapi uvicorn
    pause
    exit /b 1
)
call windows\py.cmd tools_web\app.py
pause
