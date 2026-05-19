param(
    [switch]$SkipTests,
    [switch]$SkipFrontend,
    [switch]$BuildOnly
)

$ErrorActionPreference = "Stop"
$RootDir = $PSScriptRoot

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  BUILDING EVENT TICKETING SYSTEM" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$mvnArgs = "clean install"
if ($SkipTests) {
    $mvnArgs = "clean install -DskipTests"
}

# Step 1: Build all Maven modules (vuhso-common + all services)
Write-Host "`n[1/2] Building all services..." -ForegroundColor Yellow
Push-Location $RootDir
try {
    & mvn $mvnArgs.Split(" ") -f pom.xml
    if ($LASTEXITCODE -ne 0) { throw "Maven build failed" }
} finally {
    Pop-Location
}

# Step 2: Build frontend (optional, Dockerfile handles this)
if (-not $SkipFrontend -and -not $BuildOnly) {
    Write-Host "`n[Extra] Building frontend locally..." -ForegroundColor Yellow
    Push-Location "$RootDir\frontend\event_ticket"
    try {
        & npm install
        if ($LASTEXITCODE -ne 0) { throw "npm install failed" }
        & npm run build
        if ($LASTEXITCODE -ne 0) { throw "npm build failed" }
    } finally {
        Pop-Location
    }
}

# Step 3: Build Docker images
if (-not $BuildOnly) {
    Write-Host "`n========================================" -ForegroundColor Cyan
    Write-Host "  BUILDING DOCKER IMAGES" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Push-Location $RootDir
    try {
        docker compose build
        if ($LASTEXITCODE -ne 0) { throw "Docker build failed" }
    } finally {
        Pop-Location
    }
    
    Write-Host "`n========================================" -ForegroundColor Green
    Write-Host "  BUILD COMPLETE!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "To start all services:" -ForegroundColor White
    Write-Host "  docker compose up -d" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Service URLs:" -ForegroundColor White
    Write-Host "  Frontend:  http://localhost:3000" -ForegroundColor Cyan
    Write-Host "  Gateway:   http://localhost:8888" -ForegroundColor Cyan
    Write-Host "  Eureka:    http://localhost:8761" -ForegroundColor Cyan
    Write-Host "  Kafka UI:  http://localhost:8080" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "To stop all services:" -ForegroundColor White
    Write-Host "  docker compose down" -ForegroundColor Yellow
} else {
    Write-Host "`nMaven build complete! Run 'docker compose build' to build images." -ForegroundColor Green
}
