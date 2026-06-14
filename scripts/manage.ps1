param([string]$Action)

$RepoRoot = Split-Path -Parent $PSScriptRoot
$FrontendDir = Join-Path $RepoRoot 'frontend'
$BackendDir = Join-Path $RepoRoot 'backend'
$PidsDir = Join-Path $RepoRoot 'scripts\pids'
$LogsDir = Join-Path $RepoRoot 'scripts\logs'

if (-not (Test-Path $PidsDir)) { New-Item -ItemType Directory -Path $PidsDir | Out-Null }
if (-not (Test-Path $LogsDir)) { New-Item -ItemType Directory -Path $LogsDir | Out-Null }

$BackendPid = Join-Path $PidsDir 'backend.pid'
$FrontendPid = Join-Path $PidsDir 'frontend.pid'

function Show-Usage {
  Write-Host "Usage: manage.ps1 <build|start|stop|status>"
}

function Logs {
  param([string]$Target = 'all')
  Write-Host "Tailing logs for: $Target (Ctrl-C to exit)"
  if ($Target -eq 'backend' -or $Target -eq 'all') {
    $bLog = Join-Path $LogsDir 'backend.log'
    if (Test-Path $bLog) { Get-Content $bLog -Tail 200 -Wait }
    else { Write-Host 'No backend log found' }
  }
  if ($Target -eq 'frontend' -or $Target -eq 'all') {
    $fLog = Join-Path $LogsDir 'frontend.log'
    if (Test-Path $fLog) { Get-Content $fLog -Tail 200 -Wait }
    else { Write-Host 'No frontend log found' }
  }
}

function Build {
  Write-Host "Building backend..."
  Push-Location $BackendDir
  mvn -B clean package -DskipTests
  Pop-Location

  if (Test-Path $FrontendDir) {
    Write-Host "Building frontend..."
    Push-Location $FrontendDir
    npm install
    npm run build
    Pop-Location
  }
}

function Start {
  if (Test-Path $BackendPid) {
    $pid = Get-Content $BackendPid
    if (Get-Process -Id $pid -ErrorAction SilentlyContinue) { Write-Host "Backend running PID $pid"; return }
  }
  Write-Host "Starting backend..."
  $proc = Start-Process -FilePath mvn -ArgumentList "-Dspring-boot.run.profiles=dev","spring-boot:run" -WorkingDirectory $BackendDir -RedirectStandardOutput (Join-Path $LogsDir 'backend.log') -RedirectStandardError (Join-Path $LogsDir 'backend.err') -PassThru
  $proc.Id | Out-File -FilePath $BackendPid

  if (Test-Path $FrontendDir) {
    if (Test-Path $FrontendPid) {
      $pid = Get-Content $FrontendPid
      if (Get-Process -Id $pid -ErrorAction SilentlyContinue) { Write-Host "Frontend running PID $pid"; return }
    }
    Write-Host "Starting frontend dev server..."
    $procF = Start-Process -FilePath npm -ArgumentList 'run','dev' -WorkingDirectory $FrontendDir -RedirectStandardOutput (Join-Path $LogsDir 'frontend.log') -RedirectStandardError (Join-Path $LogsDir 'frontend.err') -PassThru
    $procF.Id | Out-File -FilePath $FrontendPid
  }
}

function Stop {
  Write-Host "Stopping services..."
  if (Test-Path $BackendPid) {
    $pid = Get-Content $BackendPid
    Get-Process -Id $pid -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
    Remove-Item $BackendPid -ErrorAction SilentlyContinue
  }
  if (Test-Path $FrontendPid) {
    $pid = Get-Content $FrontendPid
    Get-Process -Id $pid -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
    Remove-Item $FrontendPid -ErrorAction SilentlyContinue
  }
}

function Status {
  Write-Host "Backend:"
  if (Test-Path $BackendPid) {
    $pid = Get-Content $BackendPid
    if (Get-Process -Id $pid -ErrorAction SilentlyContinue) { Write-Host "  Running PID $pid"; Get-Content (Join-Path $LogsDir 'backend.log') -Tail 20 }
    else { Write-Host "  Not running, stale pidfile present" }
  } else { Write-Host "  Not running" }

  Write-Host "Frontend:"
  if (Test-Path $FrontendPid) {
    $pid = Get-Content $FrontendPid
    if (Get-Process -Id $pid -ErrorAction SilentlyContinue) { Write-Host "  Running PID $pid"; Get-Content (Join-Path $LogsDir 'frontend.log') -Tail 20 }
    else { Write-Host "  Not running, stale pidfile present" }
  } else { Write-Host "  Not running" }
}

switch ($Action) {
  'build' { Build }
  'start' { Start }
  'stop'  { Stop }
  'logs'  { Logs }
  'status'{ Status }
  default  { Show-Usage }
}
