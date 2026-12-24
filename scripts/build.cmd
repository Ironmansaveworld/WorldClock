@echo off
rem Convenience wrapper: avoids the PowerShell execution-policy prompt for this script only.
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1" %*
exit /b %ERRORLEVEL%
