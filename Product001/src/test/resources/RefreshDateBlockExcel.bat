@echo off
setlocal

:: Get script's directory (project root)
set PROJECT_DIR=%~dp0

:: Excel file and PS script
set EXCEL_PATH=%PROJECT_DIR%\\Excel\\Date_Block.xlsx
set PS_SCRIPT=%PROJECT_DIR%\RefreshExcel.ps1

:: Run PowerShell script with Excel path
powershell -ExecutionPolicy Bypass -File "%PS_SCRIPT%" -ExcelPath "%EXCEL_PATH%"

endlocal
