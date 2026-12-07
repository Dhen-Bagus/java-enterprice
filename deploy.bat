@echo off
setlocal
cd /d "%~dp0"

if "%TOMCAT_HOME%"=="" set TOMCAT_HOME=C:\tools\apache-tomcat-10.1.62
set CATALINA_HOME=%TOMCAT_HOME%
set CATALINA_BASE=%TOMCAT_HOME%

if not exist "%TOMCAT_HOME%\bin\startup.bat" (
    echo [GAGAL] Tomcat tidak ditemukan di "%TOMCAT_HOME%".
    echo Set TOMCAT_HOME ke folder instalasi Tomcat 10.1 Anda.
    exit /b 1
)

echo ==========================================
echo  PUSTAKA KAMPUS - BUILD ^& DEPLOY
echo  Tomcat: %TOMCAT_HOME%
echo ==========================================

call "%~dp0build.bat"
if errorlevel 1 exit /b 1

echo.
echo [1/3] Menghentikan Tomcat...
call "%TOMCAT_HOME%\bin\shutdown.bat" >nul 2>&1
ping -n 6 127.0.0.1 >nul

echo [2/3] Menyalin WAR...
if exist "%TOMCAT_HOME%\webapps\pustaka-kampus" rmdir /s /q "%TOMCAT_HOME%\webapps\pustaka-kampus"
copy /Y "%~dp0target\pustaka-kampus.war" "%TOMCAT_HOME%\webapps\" >nul
if errorlevel 1 (
    echo [GAGAL] Tidak dapat menyalin WAR. Pastikan Tomcat sudah berhenti.
    exit /b 1
)

echo [3/3] Menjalankan Tomcat...
powershell -NoProfile -ExecutionPolicy Bypass -Command "Start-Process -FilePath '%TOMCAT_HOME%\bin\startup.bat' -WindowStyle Hidden"

echo.
echo [OK] Deploy selesai. Tunggu 10-15 detik lalu buka:
echo      http://localhost:8080/pustaka-kampus/
echo.
echo Password admin awal: %TOMCAT_HOME%\logs\ADMIN_INITIAL_PASSWORD.txt
endlocal
