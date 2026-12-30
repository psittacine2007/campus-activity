@echo off
cd /d "%~dp0"
echo Initialize campus-activity database.
set "DB_USER="
set /p "DB_USER=MySQL username [root]: "
if "%DB_USER%"=="" set "DB_USER=root"
set "DB_PASSWORD="
set /p "DB_PASSWORD=MySQL password [123456]: "
if "%DB_PASSWORD%"=="" set "DB_PASSWORD=123456"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start-classroom.ps1" -InitDb -OnlyInit -DbUser "%DB_USER%" -DbPassword "%DB_PASSWORD%"
echo.
pause
