@echo off
setlocal DisableDelayedExpansion
cd /d "%~dp0"
if not exist ".env" (
    echo Missing .env. See README.md to initialize the local demo.
    goto :failed
)
set "GYM_CLIENT_JAR=client\target\gym-client.jar"
rem A running client can lock the original JAR. Prefer the newest completed build.
if exist "client\target\gym-client-next.jar" (
    for /f "delims=" %%J in ('dir /b /a:-d /o:d /t:w "client\target\gym-client.jar" "client\target\gym-client-next.jar" 2^>nul') do set "GYM_CLIENT_JAR=client\target\%%J"
)
if not exist "%GYM_CLIENT_JAR%" (
    echo Missing client\target\gym-client.jar. See README.md to build the client.
    goto :failed
)
where javaw.exe >nul 2>&1
if errorlevel 1 (
    echo Java 21 is required. Add javaw.exe to PATH.
    goto :failed
)

set "GYM_CLIENT_API_URL="
set "GYM_CLIENT_TIMEOUT_SECONDS="
set "GYM_STARTUP_TIMEOUT_SECONDS=900"
for /f "usebackq eol=# tokens=1,* delims==" %%A in (".env") do (
    if /i "%%A"=="GYM_CLIENT_NATIVE_API_URL" set "GYM_CLIENT_API_URL=%%B"
    if /i "%%A"=="GYM_CLIENT_TIMEOUT_SECONDS" set "GYM_CLIENT_TIMEOUT_SECONDS=%%B"
    if /i "%%A"=="GYM_STARTUP_TIMEOUT_SECONDS" set "GYM_STARTUP_TIMEOUT_SECONDS=%%B"
)
if not defined GYM_CLIENT_API_URL goto :badconfig
if not defined GYM_CLIENT_TIMEOUT_SECONDS goto :badconfig

set "GYM_KIRI=kiri.exe"
where kiri.exe >nul 2>&1
if errorlevel 1 if exist "%LOCALAPPDATA%\Kiri\bin\kiri.exe" set "GYM_KIRI=%LOCALAPPDATA%\Kiri\bin\kiri.exe"
curl.exe --fail --silent --max-time 2 "%GYM_CLIENT_API_URL%/api/health" >nul 2>&1
if errorlevel 1 (
    echo Starting the GymApp backend in Kiri...
    "%GYM_KIRI%" compose up -d --wait --wait-timeout %GYM_STARTUP_TIMEOUT_SECONDS% db backend
    if errorlevel 1 goto :failed
    curl.exe --fail --silent --max-time 5 "%GYM_CLIENT_API_URL%/api/health" >nul 2>&1
    if errorlevel 1 goto :badconfig
)
start "" javaw.exe -jar "%CD%\%GYM_CLIENT_JAR%"
if errorlevel 1 goto :failed
exit /b 0

:badconfig
echo Check GYM_CLIENT_NATIVE_API_URL and GYM_CLIENT_TIMEOUT_SECONDS in .env.
:failed
pause
exit /b 1
