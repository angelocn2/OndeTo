@echo off
chcp 65001 >nul
echo ========================================================
echo       OndeTô - Baixar Outras Regiões do Brasil
echo ========================================================
echo.
echo Escolha a região do Brasil que deseja baixar:
echo.
echo  [1] Região Sudeste (SP, RJ, MG, ES)              ~768 MB
echo  [2] Região Sul (PR, SC, RS)                       ~387 MB
echo  [3] Região Nordeste (BA, PE, CE, RN, PB, etc.)    ~442 MB
echo  [4] Região Norte (AM, PA, AC, RO, RR, AP, TO)     ~284 MB
echo  [5] Região Centro-Oeste (Brasília, GO, MT, MS)    ~234 MB
echo  [6] Brasil Completo (Território Nacional)        ~2.2 GB
echo  [0] Sair
echo.

set /p OPT=Digite o número da opção (0-6): 

if "%OPT%"=="1" (
    echo Baixando Sudeste...
    curl.exe -L -C - -o "maps\sudeste.map" "https://download.mapsforge.org/maps/v5/south-america/brazil/sudeste.map"
)
if "%OPT%"=="2" (
    echo Baixando Sul...
    curl.exe -L -C - -o "maps\sul.map" "https://download.mapsforge.org/maps/v5/south-america/brazil/sul.map"
)
if "%OPT%"=="3" (
    echo Baixando Nordeste...
    curl.exe -L -C - -o "maps\nordeste.map" "https://download.mapsforge.org/maps/v5/south-america/brazil/nordeste.map"
)
if "%OPT%"=="4" (
    echo Baixando Norte...
    curl.exe -L -C - -o "maps\norte.map" "https://download.mapsforge.org/maps/v5/south-america/brazil/norte.map"
)
if "%OPT%"=="5" (
    echo Baixando Centro-Oeste...
    curl.exe -L -C - -o "maps\centro-oeste.map" "https://download.mapsforge.org/maps/v5/south-america/brazil/centro-oeste.map"
)
if "%OPT%"=="6" (
    echo Baixando Brasil Completo...
    curl.exe -L -C - -o "maps\brazil.map" "https://download.mapsforge.org/maps/v5/south-america/brazil.map"
)

echo.
echo Concluído! O arquivo foi salvo na pasta 'maps'.
pause

