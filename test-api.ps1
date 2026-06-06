Write-Host "=== TaskFlow API Test ===" -ForegroundColor Cyan

Write-Host "`n1. Login as admin..." -ForegroundColor Yellow
$session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$loginBody = '{"username":"admin","password":"admin123"}'
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method POST -ContentType "application/json" -Body $loginBody -WebSession $session | Out-Null
    Write-Host "Logged in." -ForegroundColor Green
} catch {
    Write-Host "Login failed. Is the server running? Use .\start.ps1" -ForegroundColor Red
    exit 1
}

Write-Host "`n2. List workflows..." -ForegroundColor Yellow
Invoke-RestMethod -Uri "http://localhost:8080/api/workflows" -WebSession $session | ConvertTo-Json -Depth 5

Write-Host "`n3. Trigger PAYMENT_RECEIVED event..." -ForegroundColor Yellow
$event = Invoke-RestMethod -Uri "http://localhost:8080/api/events" -Method POST -ContentType "application/json" -WebSession $session -Body '{"eventType":"PAYMENT_RECEIVED","correlationId":"payment-001","payload":"{\"paymentId\":\"PAY-001\",\"accountId\":\"ACC-42\",\"amount\":149.99}"}'
$event | ConvertTo-Json -Depth 5

Write-Host "`n4. Check execution details..." -ForegroundColor Yellow
$executionId = $event.executions[0].id
Invoke-RestMethod -Uri "http://localhost:8080/api/executions/$executionId" -WebSession $session | ConvertTo-Json -Depth 5

Write-Host "`nDone! TaskFlow is working." -ForegroundColor Green
