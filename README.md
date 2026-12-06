<p align="center">
  <img src="etc/01-home-screen.png" alt="ZYN Launcher home screen" width="220">
</p>

<h1 align="center">ZYN Launcher</h1>

<p align="center">
  <strong>Zero-Fee Android Launcher</strong><br>
  Uma tela inicial inspirada no iOS, com vidro translúcido, widgets e personalização — sem anúncios e sem rastreadores.
</p>

<p align="center">
  <a href="https://github.com/sharkzzkk/ZYN-Launcher/releases/latest"><strong>⬇️ Baixar a versão mais recente</strong></a>
  ·
  <a href="docs/DEVELOPMENT.md"><strong>Desenvolvimento</strong></a>
  ·
  <a href="README.en.md"><strong>English</strong></a>
</p>

<p align="center">
  <img alt="Android 12+" src="https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white">
  <img alt="License" src="https://img.shields.io/badge/License-GPL--3.0--or--later-blue">
</p>

ZYN é um launcher Android gratuito e de código aberto. Ele combina uma interface limpa, superfícies de vidro fosco, ícones arredondados e ferramentas para organizar sua tela inicial sem adicionar publicidade, analytics ou rastreadores.

## Visão geral

| Tela inicial | Widgets | Biblioteca de apps |
| :---: | :---: | :---: |
| ![Tela inicial](etc/01-home-screen.png) | ![Galeria de widgets](etc/12-widget-gallery.png) | ![Biblioteca](etc/06-app-library.png) |
| **Pastas** | **Clima** | **Personalização** |
| ![Pasta](etc/02-folder.png) | ![Clima](etc/04-weather-page.png) | ![Configurações de vidro](etc/20-glass-settings.png) |

Veja a [galeria completa de capturas e transições](etc/README.md).

## Recursos

- **Tela inicial personalizável:** páginas, grade, dock, pastas, atalhos e organização por arrastar e soltar.
- **Biblioteca de apps:** categorias, busca e acesso rápido aos aplicativos instalados.
- **Widgets:** relógio, calendário, fotos, clima e widgets fornecidos por outros apps compatíveis.
- **Visual de vidro:** superfícies translúcidas, desfoque do papel de parede, cantos suaves e dock personalizável.
- **Ícones e nomes:** ícones personalizados, rótulos e nomes de aplicativos ajustáveis.
- **Gestos:** configure deslizes, toque duplo e ações do botão Home.
- **Transições:** escolha entre diferentes animações ao navegar entre páginas.
- **Island opcional:** cápsula de mídia com controles de reprodução e indicação de carregamento. Requer permissões concedidas pelo usuário.
- **Privacidade:** layout e preferências ficam no dispositivo. Não há SDK de anúncios, analytics, crash reporting ou Firebase.

Alguns recursos dependem da versão do Android, de permissões concedidas pelo usuário ou da compatibilidade do app/widget de terceiros. Consulte a documentação e as telas de configuração no próprio launcher.

## Instalação

1. Abra [Releases](https://github.com/sharkzzkk/ZYN-Launcher/releases).
2. Baixe o APK da versão desejada.
3. Abra o APK e autorize a instalação quando o Android solicitar.
4. Pressione Home e selecione **ZYN Launcher** como aplicativo de tela inicial.

**Requisitos:** Android 12 (API 31) ou superior.

> O primeiro APK assinado com a chave permanente pode exigir uma migração única caso você já tenha instalado uma build assinada com outra chave. Faça backup do layout e dos dados importantes antes de desinstalar qualquer versão antiga.

## Compilar

Consulte [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) para os requisitos do ambiente, comandos Gradle, configuração de assinatura e publicação de releases.

Build de desenvolvimento:

```bash
./gradlew :app:assembleDebug
```

Instalar em um dispositivo conectado:

```bash
./gradlew :app:installDebug
```

## Privacidade e permissões

ZYN não inclui anúncios, rastreadores, analytics, crash reporters, Firebase ou Google Play Services. As permissões são vinculadas a recursos específicos:

- Acesso a arquivos é usado para ler a imagem do papel de parede para o efeito de desfoque; sem essa permissão, o launcher usa uma superfície translúcida.
- Localização aproximada é opcional e usada pelo recurso de clima quando o usuário escolhe a localização atual.
- Calendário é solicitado quando o usuário adiciona um widget que mostra eventos.
- Acesso a notificações e sobreposição são opcionais e usados pela Island para consultar sessões de mídia e exibir sua cápsula.

A funcionalidade de clima usa Open-Meteo. Consulte [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) e os comentários do AndroidManifest para detalhes técnicos.

## Contribuir

Relatos de bugs, sugestões, traduções e pull requests são bem-vindos. Antes de alterar o código, leia [AGENTS.md](AGENTS.md) e [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md). Preserve os princípios de privacidade e não adicione SDKs de anúncios, analytics ou rastreamento.

## Licença

ZYN Launcher é distribuído sob a **GNU General Public License v3.0 ou posterior**. Consulte [LICENSE](LICENSE).
