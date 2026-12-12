$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$env:Path = [System.Environment]::GetEnvironmentVariable("Path","Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path","User")
$env:MAVEN_HOME = "C:\Tools\apache-maven-3.9.9"
$env:Path = "$env:MAVEN_HOME\bin;" + $env:Path

Write-Host "Starting ShopPass backend on :8088 ..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$root\backend`"; mvn spring-boot:run"

Start-Sleep -Seconds 3
Write-Host "Starting ShopPass frontend on :5173 ..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$root\frontend`"; npm run dev -- --host 127.0.0.1 --port 5173"

Write-Host ""
Write-Host "Open http://127.0.0.1:5173" -ForegroundColor Green
Write-Host "Demo password for all accounts: password123"
Write-Host "  maya@shoppass.local          (member)"
Write-Host "  supervisor@shoppass.local    (supervisor)"
Write-Host "  admin@shoppass.local         (admin)"
