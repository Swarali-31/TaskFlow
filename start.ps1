Write-Host "Stopping any existing server on port 8080..." -ForegroundColor Yellow
$pids = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue |
    Select-Object -ExpandProperty OwningProcess -Unique

if ($pids) {
    foreach ($processId in $pids) {
        $proc = Get-Process -Id $processId -ErrorAction SilentlyContinue
        if ($proc) {
            Write-Host "Stopping $($proc.ProcessName) (PID $processId)..." -ForegroundColor Yellow
            Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
        }
    }
    Start-Sleep -Seconds 2

    $stillInUse = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
    if ($stillInUse) {
        Write-Host "Port 8080 is still in use. Stop the process manually or change server.port in application.yml." -ForegroundColor Red
        exit 1
    }
    Write-Host "Port 8080 is free." -ForegroundColor Green
} else {
    Write-Host "Port 8080 is free." -ForegroundColor Green
}

Write-Host "`nCompiling latest code..." -ForegroundColor Cyan
mvn compile -q
if ($LASTEXITCODE -ne 0) {
    Write-Host "Compile failed. Fix errors above and try again." -ForegroundColor Red
    exit 1
}

Write-Host "`nStarting TaskFlow..." -ForegroundColor Cyan
Write-Host "Open http://localhost:8080 in your browser`n" -ForegroundColor Cyan
mvn spring-boot:run
