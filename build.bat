@echo off
setlocal
cd /d "%~dp0"
echo ==========================================
echo  PUSTAKA KAMPUS - BUILD
echo ==========================================
call mvn clean package -DskipTests
if errorlevel 1 (
    echo.
    echo [GAGAL] Build gagal. Periksa pesan di atas.
    exit /b 1
)
echo.
echo [OK] WAR dibuat: %~dp0target\pustaka-kampus.war
endlocal
