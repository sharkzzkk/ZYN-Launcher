<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_foreground.png" width="132" height="132" alt="Ícone do ZYN Launcher">
</p>

<h1 align="center">ZYN Launcher</h1>

<p align="center">
  <strong>Liquid Glass. Sua tela, do seu jeito.</strong><br>
  Um launcher Android inspirado no visual do iOS, com vidro translúcido, widgets, biblioteca de apps e personalização profunda.
</p>

<p align="center">
  <a href="https://github.com/sharkzzkk/ZYN-Launcher/releases/latest/download/ZYN-Launcher.apk"><b>⬇️ Baixar APK</b></a>
  ·
  <a href="https://github.com/sharkzzkk/ZYN-Launcher/releases"><b>Versões</b></a>
  ·
  <a href="https://github.com/sharkzzkk/ZYN-Launcher/actions"><b>Builds</b></a>
</p>

<p align="center">
  <a href="#instalação">Instalação</a> ·
  <a href="#recursos">Recursos</a> ·
  <a href="#primeiro-uso">Primeiro uso</a> ·
  <a href="#perguntas-frequentes">FAQ</a> ·
  <a href="docs/DEVELOPMENT.md">Desenvolvimento</a> ·
  <a href="README.en.md">English</a>
</p>

| Tela inicial | Widgets do dia | Biblioteca de apps |
| :---: | :---: | :---: |
| ![Tela inicial do ZYN](etc/01-home-screen.png) | ![Página Today com widgets](etc/05-today-widgets.png) | ![Biblioteca de apps](etc/06-app-library.png) |
| **Pastas** | **Galeria de widgets** | **Liquid Glass** |
| ![Pasta aberta](etc/02-folder.png) | ![Galeria de widgets](etc/12-widget-gallery.png) | ![Ajustes do vidro](etc/20-glass-settings.png) |

> As imagens são capturas reais do app em um POCO X5. Veja a [galeria completa](etc/README.md), com buscas, menus, widgets, configurações e transições.

---

## Instalação

1. Baixe o [APK mais recente](https://github.com/sharkzzkk/ZYN-Launcher/releases/latest/download/ZYN-Launcher.apk).
2. Abra o arquivo e autorize a instalação pelo navegador ou gerenciador de arquivos, se o Android pedir.
3. Pressione **Home** e escolha **ZYN Launcher** como aplicativo de tela inicial.

Requer **Android 12 ou superior**. O identificador do app é `com.zyn.launcher`.

O APK é publicado nas [Releases do GitHub](https://github.com/sharkzzkk/ZYN-Launcher/releases). O link direto acima fica disponível depois da primeira release concluída. Builds de teste e relatórios ficam na aba [Actions](https://github.com/sharkzzkk/ZYN-Launcher/actions).

## Recursos

### Uma tela inicial que parece sua

- **Liquid Glass:** superfícies translúcidas, contornos suaves, blur e ajustes de aparência para combinar com o wallpaper.
- **Grade e páginas:** organize ícones, escolha o tamanho da grade, mova apps entre páginas e mantenha os favoritos no dock.
- **Pastas e menus:** agrupe aplicativos e acesse ações pelo menu contextual.
- **Ícones e nomes:** personalize o estilo dos ícones, a tonalidade, os nomes exibidos e os apps ocultos.
- **Transições:** escolha entre cinco efeitos de página: padrão, rotação, flip, zoom e alpha.

### Widgets, Today e biblioteca

- **Widgets Android:** adicione widgets de aplicativos instalados e use a galeria para encontrar e posicionar cada um.
- **Widgets integrados:** relógio, calendário, fotos e previsão do tempo.
- **Smart Stacks:** agrupe widgets e alterne entre eles no mesmo espaço.
- **Today:** mantenha uma página de widgets separada da grade principal; ocultá-la preserva o conteúdo salvo.
- **App Library:** navegue pelos apps por categoria, pesquise e acesse a lista completa.

### Ilha dinâmica, teclado e wallpaper

- **Island:** cápsula opcional com informações e controles de sessões de mídia compatíveis, além de indicação de carregamento. Precisa das permissões de acessibilidade/overlay e acesso a notificações explicadas dentro do app.
- **Teclado ZYN:** teclado próprio com aprendizado local. Sugestões de IA são opcionais e só fazem uma solicitação quando você toca no botão de sugestões.
- **Wallpaper GIF:** escolha um GIF e aplique-o como papel de parede animado do Android.
- **Gestos:** atribua ações a deslizes, toque duplo em espaço vazio e pressionamentos repetidos de Home.

### Clima e personalização

- **Clima:** pesquise uma cidade ou escolha localização aproximada para consultar a previsão via Open-Meteo. Não é necessário criar uma conta ou cadastrar uma chave de API.
- **Idioma:** o seletor do app permite trocar o idioma sem depender da configuração global do celular.
- **Layout:** exporte e importe configurações para transportar uma organização entre instalações.

## Primeiro uso

Na primeira abertura, conclua as etapas de boas-vindas e escolha o ZYN como launcher padrão. Depois, pressione e segure uma área vazia da tela para entrar no modo de edição e organizar páginas, ícones e widgets.

Alguns recursos são opcionais e pedem acesso especial do Android:

| Recurso | Acesso solicitado | Para que serve |
| --- | --- | --- |
| Blur do wallpaper | Acesso a todos os arquivos, quando necessário no Android 13+ | Ler o bitmap do papel de parede para compor o efeito de vidro. Sem esse acesso, o app usa uma superfície translúcida. |
| Clima por localização | Localização aproximada | Consultar a previsão para a posição escolhida. Também é possível selecionar uma cidade manualmente. |
| Calendário | Leitura do calendário | Mostrar próximos eventos nos widgets, somente quando você escolhe usar esse conteúdo. |
| Island | Serviço de acessibilidade/overlay e acesso a notificações | Exibir a cápsula e obter controles de sessões de mídia compatíveis. |
| Teclado | Ativar o método de entrada ZYN nas configurações do Android | Usar o teclado integrado. A troca de teclado é controlada pelo sistema. |
| Wallpaper GIF | Seletor de arquivos/GIF e confirmação do Android | Selecionar o GIF e confirmar a aplicação como papel de parede animado. |

As permissões são concedidas pelo Android. O ZYN não consegue ativá-las silenciosamente.

## Privacidade

O projeto não inclui SDKs de anúncios, analytics, rastreadores, Firebase, serviços do Google Play nem relatórios de falhas de terceiros. Layout e preferências do launcher ficam no dispositivo.

Há conexões de rede quando você usa recursos que precisam delas:

- **Clima:** consultas de cidade e coordenadas da previsão são enviadas ao Open-Meteo.
- **Busca na web:** abre o provedor escolhido em um aplicativo externo.
- **Sugestões de IA no teclado:** são desativadas por padrão. Digitar não envia nada. Depois de configurar um endpoint HTTPS, salvar a chave e aceitar a confirmação para aquele host, tocar no botão de sugestões envia até os últimos 160 caracteres do campo atual ao provedor para gerar até três sugestões. O provedor trata esse texto conforme os próprios termos e pode aplicar limites ou cobranças. Evite inserir senhas e informações sensíveis. Campos marcados como privados não disparam a solicitação.
- **Island:** usa o acesso concedido pelo Android para consultar sessões de mídia e controles compatíveis; não é um serviço de sincronização em nuvem.

A chave de API do teclado é criptografada no dispositivo pelo Android Keystore e não é incluída nos backups do Android. Leia também as notas técnicas em [Desenvolvimento](docs/DEVELOPMENT.md).

## Perguntas frequentes

**O ZYN substitui o launcher do fabricante?**

Sim. Depois de instalar, pressione Home e escolha ZYN como aplicativo de tela inicial. Você pode voltar ao launcher anterior nas configurações de apps padrão do Android.

**Por que o blur não aparece?**

No Android 13 ou superior, a leitura do bitmap do wallpaper pode exigir o acesso especial explicado em Ajustes. Sem ele, o ZYN mantém uma superfície translúcida em vez de ler seus arquivos.

**A Island não aparece?**

Confira se o recurso está ativado e se as permissões de acessibilidade/overlay e acesso a notificações foram concedidas. Alguns fabricantes também aplicam restrições próprias de bateria e inicialização.

**As sugestões de IA são enviadas enquanto digito?**

Não. A solicitação é feita somente quando você toca no botão de sugestões, depois de configurar o provedor e aceitar a confirmação. Até 160 caracteres do campo atual podem ser enviados ao endpoint escolhido.

**O APK não atualiza uma versão já instalada?**

O Android só aceita uma atualização quando ela é assinada pela mesma chave da instalação existente. Releases futuras deste repositório usam uma chave persistente configurada em GitHub Actions. Se uma instalação anterior foi assinada por outra chave, a primeira troca pode exigir backup dos dados e remoção da versão antiga antes de instalar a nova.

**O link de download está dando 404?**

A release pode ainda não existir ou o workflow pode estar em execução. Confira [Actions](https://github.com/sharkzzkk/ZYN-Launcher/actions) e [Releases](https://github.com/sharkzzkk/ZYN-Launcher/releases). O guia de [publicação](docs/RELEASING.md) explica o processo.

## Compilar do código-fonte

Requisitos: JDK 17 e Android SDK com a plataforma 37. Para um build de desenvolvimento:

```bash
./gradlew :app:assembleDebug
```

Para rodar os testes unitários e gerar o APK de debug:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Para um APK de release assinado com a chave persistente, use o assistente de setup:

```bash
bash scripts/setup.sh
```

O script pode ser executado no Termux a partir da pasta extraída. Ele sincroniza o projeto com `~/ZYN-Launcher-repo` (ou `ZYN_REPO_DIR`), cria a chave somente na primeira execução, configura os segredos do GitHub, pede confirmação antes de enviar os arquivos e dispara o workflow de Release. A chave privada e as senhas ficam fora do repositório. Veja [docs/RELEASING.md](docs/RELEASING.md) antes de publicar.

## Estrutura do projeto

| Caminho | Conteúdo |
| --- | --- |
| `app/src/main/java/com/zyn/launcher/` | Código Kotlin do launcher e serviços Android |
| `app/src/main/java/com/zyn/launcher/ui/` | Interface Compose: Home, widgets, biblioteca, menus, vidro e configurações |
| `app/src/main/java/com/zyn/launcher/data/` | Modelos, persistência, layout, biblioteca e dados de clima/calendário |
| `app/src/main/java/com/zyn/launcher/island/` | Runtime, janela, mídia e controles da Island |
| `app/src/main/java/com/zyn/launcher/keyboard/` | Método de entrada e sugestões opcionais de IA |
| `app/src/main/res/` | Recursos Android, strings, temas e declarações de serviços |
| `etc/` | Capturas de tela e demonstrações das transições |
| `scripts/` | Automação de setup e publicação |
| `.github/workflows/` | CI e publicação de Releases |

## Créditos e licença

ZYN Launcher é mantido como software livre sob **GPL-3.0-or-later**. Consulte [LICENSE](LICENSE) para os termos completos.

Relatos de bugs, sugestões, traduções e pull requests são bem-vindos. Ao contribuir, mantenha identificadores e comentários de código em inglês, coloque os textos da interface em `res/values/strings.xml` e preserve as decisões de privacidade do projeto.
