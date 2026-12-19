param(
    [string]$MavenRepository = (Join-Path $env:USERPROFILE '.m2/repository')
)

$ErrorActionPreference = 'Stop'
$cache = (Resolve-Path -LiteralPath $MavenRepository).Path
$dockerfile = Join-Path $PSScriptRoot 'Dockerfile.cached'
$modules = 'employee-service', 'report-service', 'gateway-service', 'file-storage-service', 'eureka-server'

Push-Location -LiteralPath $PSScriptRoot
try {
    foreach ($module in $modules) {
        Write-Host "Building $module from the local Maven cache"
        docker build --progress plain --pull=false --build-context "maven-cache=$cache" --target $module -t "employee-system-${module}:latest" -f $dockerfile .
        if ($LASTEXITCODE -ne 0) { throw "Docker build failed for $module. Check the Maven cache path and the build output." }
    }

    docker compose up -d --no-build --wait --wait-timeout 120
    if ($LASTEXITCODE -ne 0) { throw 'Docker Compose failed to start the services.' }

    $paths = '/api/employees', '/report-service/actuator/health', '/file-storage-service/actuator/health'
    $deadline = (Get-Date).AddSeconds(90)
    foreach ($path in $paths) {
        $ready = $false
        while ((Get-Date) -lt $deadline) {
            try {
                $response = Invoke-WebRequest -UseBasicParsing -TimeoutSec 4 -Uri "http://127.0.0.1:8080$path"
                if ($response.StatusCode -eq 200) { $ready = $true; break }
            } catch {
                Start-Sleep -Seconds 2
            }
        }
        if (-not $ready) { throw "Gateway route did not become ready: $path" }
        Write-Host "HTTP 200 $path"
    }
    docker compose ps
    if ($LASTEXITCODE -ne 0) { throw 'Could not list the running services.' }
} finally {
    Pop-Location
}
