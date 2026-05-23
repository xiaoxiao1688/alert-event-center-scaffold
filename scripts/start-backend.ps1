Set-Location (Join-Path $PSScriptRoot "..\backend")
Write-Host "Starting backend..."
mvn spring-boot:run

