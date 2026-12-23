# 🗺️ OndeTô - Mapas Offline do Brasil para Android

O **OndeTô** é um aplicativo Android moderno desenvolvido em **Kotlin** e **Jetpack Compose (Material 3)** projetado para funcionar **100% SEM CONEXÃO COM A INTERNET**.

O aplicativo utiliza renderização vetorial local de alto desempenho através da biblioteca open-source **Mapsforge**, lendo arquivos vetoriais compactos (`.map`) derivados do OpenStreetMap diretamente do armazenamento do dispositivo.

---

## 🚀 Principais Recursos

- **100% Offline (Zero Internet)**: Toda a renderização de ruas, rodovias, cidades, relevo e pontos de interesse é calculada localmente na GPU/CPU do celular.
- **GPS Satélite Nativo**: Triangulação direta com a constelação de satélites GPS/GLONASS/Galileo, operando sem rede celular ou Wi-Fi.
- **Mapa Pré-Baixado**: O mapa da **Região Centro-Oeste (com Brasília/DF, GO, MT, MS e Pantanal)** já foi baixado (`maps/centro-oeste.map` ~245 MB) e está pronto para uso imediato.
- **Gerenciador de Mapas Integrado**: Permite gerenciar mapas instalados, alternar entre regiões, excluir arquivos para liberar espaço ou baixar outras regiões do Brasil sob demanda.
- **Mapas Regionais do Brasil (Offline)**:
  - **Centro-Oeste**: DF (Brasília), GO, MT, MS e Pantanal (`centro-oeste.map` ~245 MB)
  - **Norte**: AM, PA, AC, RO, RR, AP, TO (`norte.map` ~284 MB)
  - **Sul**: PR, SC, RS (`sul.map` ~387 MB)
  - **Nordeste**: BA, PE, CE, RN, PB, MA, PI, AL, SE (`nordeste.map` ~442 MB)
  - **Sudeste**: SP, RJ, MG, ES (`sudeste.map` ~768 MB)
  - **Brasil Completo**: Território Nacional (~2.2 GB)
- **Importador de Arquivos `.map` (SAF)**: Botão para importar qualquer arquivo `.map` do cartão SD, pasta Downloads ou WhatsApp.
- **Capitais do Brasil**: Catálogo com as 27 capitais estaduais para salto rápido no mapa com 1 toque.
- **Marcadores e Pontos Salvos (POIs)**: Salve sua localização atual ou locais importantes com nome e anotações para acessar sem internet.
- **Telemetria GPS Offline**: Coordenadas decimais, precisão em metros, velocidade real em km/h e altitude.

---

## 📦 Arquivos Gerados

- **APK de Instalação**: [`OndeTo-debug.apk`](file:///d:/Antigravity/OndeTô/OndeTo-debug.apk) (Tamanho: ~20 MB)
- **Mapa Offline Baixado**: [`maps/centro-oeste.map`](file:///d:/Antigravity/OndeTô/maps/centro-oeste.map) (Tamanho: ~245 MB)
- **Script de Instalação Automática**: [`instalar_no_celular.bat`](file:///d:/Antigravity/OndeTô/instalar_no_celular.bat)
- **Script de Download de Outras Regiões**: [`download_outras_regioes.bat`](file:///d:/Antigravity/OndeTô/download_outras_regioes.bat)

---

## 📲 Como Instalar e Usar no Celular

### Opção 1: Instalação Automática via USB (Recomendado)
1. Ative a **Depuração USB** nas Opções de Desenvolvedor do seu celular Android.
2. Conecte o celular ao computador via cabo USB.
3. Dê um duplo clique no script:
   ```cmd
   instalar_no_celular.bat
   ```
4. O script instalará o APK e copiará automaticamente o mapa `centro-oeste.map` para a pasta do aplicativo e para a pasta `Download`.

### Opção 2: Instalação Manual
1. Copie o arquivo `OndeTo-debug.apk` para o celular e instale-o.
2. Copie o arquivo `maps/centro-oeste.map` para a pasta `Download/` ou `Android/data/br.com.ondeto/files/maps/` do celular.
3. Abra o aplicativo **OndeTô**. Se o mapa não for detectado automaticamente, abra o **Gerenciador de Mapas** (ícone de mapa no topo) e toque em **"Importar arquivo .map do aparelho"** para selecionar o arquivo.

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem**: Kotlin 2.3.20
- **Interface**: Jetpack Compose & Material 3
- **Motor de Mapas**: Mapsforge 0.25.0 (`mapsforge-map-android`, `mapsforge-themes`)
- **GPS Offline**: Android Location Services & Hardware GPS Provider
- **Rede / Download**: OkHttp 4.12.0 com streaming direto para disco
- **Android Target**: SDK 36 (Android 16 / 15 / 14 compatível até Android 7.0+)

