@echo off
chcp 65001 >nul
echo ========================================================
echo        OndeTô - Instalador do App e Mapa Offline
echo ========================================================
echo.

set ADB=C:\Users\angel\AppData\Local\Android\Sdk\platform-tools\adb.exe
if not exist "%ADB%" (
    where adb >nul 2>nul
    if %ERRORLEVEL% equ 0 (
        set ADB=adb
    ) else (
        echo [ERRO] adb.exe nao encontrado. Certifique-se de que o Android SDK esta instalado.
        pause
        exit /b 1
    )
)

echo [1/4] Verificando aparelho ou emulador conectado...
"%ADB%" devices
echo.

"%ADB%" get-state >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo [AVISO] Nenhum celular ou emulador detectado no adb!
    echo Conecte o celular via cabo USB com Depuracao USB ativada e tente novamente.
    echo.
    pause
    exit /b 1
)

echo [2/4] Instalando OndeTo-debug.apk no aparelho...
"%ADB%" install -r "OndeTo-debug.apk"
if %ERRORLEVEL% neq 0 (
    echo [ERRO] Falha ao instalar o APK.
    pause
    exit /b 1
)

echo.
echo [3/4] Enviando mapas offline do Brasil para o aparelho...
"%ADB%" shell "mkdir -p /sdcard/Android/data/br.com.ondeto/files/maps/"
for %%F in ("maps\*.map") do (
    echo Enviando %%~nxF...
    "%ADB%" push "%%F" "/sdcard/Android/data/br.com.ondeto/files/maps/"
)

echo.
echo [4/4] Iniciando o aplicativo OndeTô...
"%ADB%" shell am start -n br.com.ondeto/.MainActivity

echo.
echo ========================================================
echo  Instalação concluída com sucesso!
echo  O aplicativo OndeTô já está funcionando 100%% offline!
echo ========================================================
pause

