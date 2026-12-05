@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>&1
if errorlevel 1 (
    echo Monaliza0 needs Java 17 or later available on your PATH.
    pause
    exit /b 1
)

java -jar Monaliza0.jar --interactive
set "MONALIZA_EXIT=%ERRORLEVEL%"
echo.
pause
exit /b %MONALIZA_EXIT%
