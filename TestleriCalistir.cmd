@echo off
setlocal
cd /d "%~dp0"
call mvn clean test
set "KOD=%ERRORLEVEL%"
pause
exit /b %KOD%
