# TV Analógico

Aplicativo Android com interface inspirada em televisores analógicos, navegação por controle remoto e reprodução de playlists M3U fornecidas pelo usuário.

## Primeira versão (R01)
- Interface em tela cheia e orientação horizontal.
- Player AndroidX Media3 / ExoPlayer.
- Carregamento de playlist M3U por URL.
- Seleção de canais, CH+ / CH− e teclas numéricas.
- Compatibilidade Android a partir da API 23; build Java sem bibliotecas nativas próprias, sujeito às capacidades da TV Box.

## Como gerar o APK
O GitHub Actions compila automaticamente o APK de depuração a cada push. O arquivo fica disponível em **Actions → workflow → Artifacts**, com o nome `TV-Analogico-debug`.

## Limitações conhecidas do R01
- O app não inclui canais nem listas IPTV. O usuário deve fornecer uma playlist M3U autorizada.
- Não há guia de programação (EPG), inicialização automática no boot nem sintonia de canais abertos embutida nesta primeira versão.
- Compatibilidade e funcionamento do controle remoto precisam ser testados no modelo exato da TV Box.
- APK de depuração, não assinado para distribuição na Play Store.

## Build
- Java 17
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- compileSdk 35 / minSdk 23
- AndroidX Media3 1.5.1
