@echo off
setlocal
cd /d "%~dp0"
set "MVN="
for /f "delims=" %%F in ('where.exe mvn.cmd 2^>nul') do if /I not "%%~fF"=="%~f0" if not defined MVN set "MVN=%%~fF"
if defined MVN goto ready
echo Maven 3.9 bin klasorunu PATH degiskenine ekleyin.
exit /b 1
:ready
if /i "%*"=="clean test" goto tablo
call "%MVN%" %*
exit /b %errorlevel%
:tablo
echo Testler calisiyor...
call "%MVN%" -B clean test > "TestDetay.log" 2>&1
set "SONUC=%errorlevel%"
if not "%SONUC%"=="0" goto hata
set "PS=powershell.exe"
where.exe pwsh.exe >nul 2>&1 && set "PS=pwsh.exe"
"%PS%" -NoProfile -File "%~dp0Rapor.ps1" "%~dp0target\surefire-reports\TEST-odev.KitapAppTest.xml" "%~dp0target\Test-Raporu.html"
if errorlevel 1 goto raporhata
echo   BUILD SUCCESS   /   target\Test-Raporu.html
exit /b 0
:raporhata
echo Testler gecti ancak rapor olusturulamadi. TestDetay.log dosyasina bakin.
exit /b 1
:hata
type "TestDetay.log"
exit /b %SONUC%
