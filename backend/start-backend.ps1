$apiKey = [Environment]::GetEnvironmentVariable("DASHSCOPE_DXM_API_KEY", "User")

if ([string]::IsNullOrWhiteSpace($apiKey)) {
  Write-Error "DASHSCOPE_DXM_API_KEY is not set in Windows User environment variables."
  Write-Host "Set it once with:"
  Write-Host '[Environment]::SetEnvironmentVariable("DASHSCOPE_DXM_API_KEY", "your-api-key", "User")'
  exit 1
}

$env:DASHSCOPE_DXM_API_KEY = $apiKey

Write-Host "Waiting for PostgreSQL at localhost:5432 ..."
for ($i = 1; $i -le 30; $i++) {
  $pgReady = docker exec -e PGPASSWORD=content_ai_pwd my_pgvector pg_isready -h localhost -U content_ai -d content_ai 2>$null
  if ($LASTEXITCODE -eq 0) {
    Write-Host "PostgreSQL is ready."
    break
  }
  if ($i -eq 30) {
    Write-Error "PostgreSQL is not ready after waiting. Check Docker container my_pgvector."
    exit 1
  }
  Start-Sleep -Seconds 2
}

Write-Host "Checking Redis at localhost:6379 ..."
$redisPing = docker exec redis-stack redis-cli PING 2>$null
if ($LASTEXITCODE -ne 0 -or $redisPing -ne "PONG") {
  Write-Error "Redis is not ready. Check Docker container redis-stack."
  exit 1
}
Write-Host "Redis is ready."

$serverPort = if ([string]::IsNullOrWhiteSpace($env:SERVER_PORT)) { 8080 } else { [int]$env:SERVER_PORT }

$portOwner = Get-NetTCPConnection -LocalPort $serverPort -ErrorAction SilentlyContinue | Select-Object -First 1
if ($portOwner) {
  $process = Get-Process -Id $portOwner.OwningProcess -ErrorAction SilentlyContinue
  $name = if ($process) { $process.ProcessName } else { "unknown" }
  Write-Error "Port $serverPort is already in use by PID $($portOwner.OwningProcess) ($name). Stop it or set SERVER_PORT to another port."
  Write-Host "Stop command:"
  Write-Host "Stop-Process -Id $($portOwner.OwningProcess) -Force"
  exit 1
}

mvn spring-boot:run
