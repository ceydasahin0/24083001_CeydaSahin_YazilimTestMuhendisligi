@echo off
setlocal
cd /d "%~dp0"
call "%~dp0mvn.cmd" clean test
set "KOD=%ERRORLEVEL%"
pause
exit /b %KOD%

