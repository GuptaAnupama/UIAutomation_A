@echo off
setlocal

rem === Create temporary PowerShell script file ===
set "tempPS=%temp%\refresh_excel.ps1"

(
echo $excel = New-Object -ComObject Excel.Application
echo $excel.Visible = $false
echo $workbook = $excel.Workbooks.Open("C:\Users\Ragini\eclipse-workspace\Product001\src\test\resources\Excel\Date_Block.xlsx")
echo $workbook.RefreshAll()
echo Start-Sleep -Seconds 25
echo $workbook.Save()
echo $workbook.Close($false)
echo $excel.Quit()
echo [System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) > $null
) > "%tempPS%"

rem === Run the temporary PowerShell script ===
PowerShell -NoProfile -ExecutionPolicy Bypass -File "%tempPS%"

rem === Delete temporary file ===
del "%tempPS%"

echo Excel workbook refreshed successfully.
pause
