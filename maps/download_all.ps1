$ErrorActionPreference = "Stop"
$destDir = "d:\Antigravity\OndeTô\maps"

$regions = @(
    "norte.map",
    "sul.map",
    "nordeste.map",
    "sudeste.map"
)

foreach ($file in $regions) {
    $targetPath = Join-Path $destDir $file
    Write-Host "=========================================================="
    Write-Host "[$(Get-Date -Format 'HH:mm:ss')] Iniciando download de $file..."
    Write-Host "=========================================================="
    
    $urlEsslingen = "https://ftp-stud.hs-esslingen.de/pub/Mirrors/download.mapsforge.org/maps/v5/south-america/brazil/$file"
    $urlMapsforge = "https://download.mapsforge.org/maps/v5/south-america/brazil/$file"
    
    & curl.exe -L -C - --retry 3 --retry-delay 2 -o $targetPath $urlEsslingen
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[AVISO] Tentando servidor alternativo para $file..."
        & curl.exe -L -C - --retry 3 --retry-delay 2 -o $targetPath $urlMapsforge
    }
    
    if (Test-Path $targetPath) {
        $sizeMb = [math]::Round((Get-Item $targetPath).Length / 1MB, 2)
        Write-Host "[OK] $file baixado com sucesso! Tamanho: $sizeMb MB"
    } else {
        Write-Host "[ERRO] Falha ao baixar $file"
    }
}

Write-Host "=========================================================="
Write-Host "Todos os downloads concluidos com sucesso!"
Write-Host "=========================================================="

