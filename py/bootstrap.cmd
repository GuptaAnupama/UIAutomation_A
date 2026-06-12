@echo off
REM Windows double-click wrapper for bootstrap.ps1.
REM Runs PowerShell with -ExecutionPolicy Bypass so users don't have to fight
REM the default Restricted policy on a fresh Windows machine.
setlocal
echo Launching bootstrap.ps1 ...
echo.
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0bootstrap.ps1"
set RC=%ERRORLEVEL%
echo.
if %RC% NEQ 0 (
  echo Bootstrap exited with code %RC%.
) else (
  echo Bootstrap finished successfully.
)
echo.
pause
exit /b %RC%
