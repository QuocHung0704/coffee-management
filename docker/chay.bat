@echo off
chcp 65001 >nul
cd /d "%~dp0"
docker info >nul 2>&1
if errorlevel 1 (
    echo Docker chua chay. Hay mo Docker Desktop, doi bao "Engine running" roi chay lai.
    pause
    exit /b 1
)
docker image inspect coffee-management:1.0 >nul 2>&1
if errorlevel 1 (
    echo Dang nap ung dung tu coffee-management-1.0.tar ...
    docker load -i coffee-management-1.0.tar
)
echo Dang khoi dong (lan dau co the mat vai phut)...
docker compose up -d
if errorlevel 1 (
    echo Khoi dong that bai. Xem loi o tren.
    pause
    exit /b 1
)
for /f "tokens=2 delims==" %%p in ('findstr /b "APP_PORT=" .env') do set PORT=%%p
if "%PORT%"=="" set PORT=8080
echo.
echo Da khoi dong. Mo trinh duyet: http://localhost:%PORT%
echo Tai khoan quan ly: admin01 / 123456
timeout /t 20 >nul
start "" http://localhost:%PORT%
pause
