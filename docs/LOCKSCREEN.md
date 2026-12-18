# Visual lock screen / Tela de bloqueio visual

## Português

A tela de bloqueio do ZYN é uma camada visual opcional. Ela não substitui a tela de bloqueio segura do Android e não autentica o usuário. PIN, senha, padrão e biometria continuam sob controle do Android.

### Ativação

1. Abra **Configurações → Tela de bloqueio**.
2. Ative **Tela de bloqueio visual**. Se o serviço ainda não estiver habilitado, o ZYN tentará abrir diretamente a página do serviço; quando o fabricante não permite esse atalho, abrirá a lista de Acessibilidade.
3. Na página do Android, selecione o serviço do ZYN e confirme **Usar serviço**.
4. Volte ao ZYN. O estado é atualizado quando a tela de configurações retorna.

O Android exige confirmação manual: um aplicativo comum não pode habilitar o próprio serviço de acessibilidade. Em Android 13 ou superior, instalações feitas por APK podem exigir **Informações do app → menu ⋮ → Permitir configurações restritas** antes que o Android permita ativar o serviço.

O serviço usa `TYPE_ACCESSIBILITY_OVERLAY` e declara `canRetrieveWindowContent=false`. Ele não lê o conteúdo de outros aplicativos e não captura credenciais.

### Compatibilidade e execução em segundo plano

O ZYN usa APIs padrão do Android, mas não existe uma API pública que garanta comportamento idêntico em todas as versões e personalizações de fabricantes. Nomes e caminhos dos menus mudam entre versões.

- **Xiaomi / Redmi / POCO (MIUI e HyperOS):** se o serviço for encerrado, procure por **Inicialização automática / Background autostart** e defina a bateria do ZYN como **Sem restrições**. Em algumas versões há também uma permissão separada para janelas/pop-ups em segundo plano.
- **Samsung (One UI):** confira **Bateria → Limites de uso em segundo plano** e adicione o ZYN a **Nunca suspensos / Never sleeping apps**. Não o coloque em suspensão profunda.
- **Motorola (Android próximo do padrão):** confira **Bateria → Otimização de bateria** e permita uso irrestrito/sem otimização para o ZYN, se o aparelho oferecer essa opção.
- **Outros fabricantes:** procure nas configurações por **inicialização automática**, **bateria sem restrições**, **apps em suspensão** e **exibir na tela de bloqueio**. Ative apenas opções que existam no aparelho.

Não force a parada do ZYN. O sistema ou o fabricante ainda pode encerrar/revogar o serviço; se isso ocorrer, reative-o em Acessibilidade.

### Comportamento e segurança

A camada é exibida quando o display está interativo e o Android informa que o keyguard está bloqueado. O ZYN reavalia o estado após os eventos de tela ligada/desligada e mudanças de janela, pois a ordem desses eventos varia entre versões do Android.

Deslize para cima para remover a camada e revelar a tela de bloqueio nativa; a autenticação segura continua sendo feita pelo Android. Se não houver PIN, senha, padrão ou biometria configurados, remover a camada visual pode revelar diretamente o conteúdo do dispositivo.

Os atalhos visuais não substituem controles do sistema. A disponibilidade e o momento de exibição dependem da versão do Android, do fabricante e das políticas do aparelho.

## English

ZYN's lock screen is an optional visual layer. It does not replace Android's secure keyguard or authenticate the user. PIN, password, pattern and biometrics remain under Android's control.

### Enable it

1. Open **Settings → Lock Screen**.
2. Turn on **Visual lock screen**. If its service is not enabled, ZYN first attempts to open that service's detail page; if the manufacturer does not expose that shortcut, it opens the Accessibility list.
3. On Android's page, select ZYN's service and confirm **Use service**.
4. Return to ZYN. The status is refreshed when the settings activity resumes.

Android requires the user to confirm this permission. An ordinary app cannot enable its own accessibility service. On Android 13 or later, APK-installed apps may require **App info → ⋮ → Allow restricted settings** before Android allows the service to be enabled.

The service uses `TYPE_ACCESSIBILITY_OVERLAY` and declares `canRetrieveWindowContent=false`. It does not read other apps' window content or capture credentials.

### Manufacturer compatibility and background operation

ZYN uses standard Android APIs, but no public API guarantees identical behavior across every Android version and manufacturer customization. Menu names and paths vary.

- **Xiaomi / Redmi / POCO (MIUI and HyperOS):** if the service is stopped, look for **Autostart / Background autostart** and set ZYN battery usage to **No restrictions**. Some versions also have a separate background pop-up/window permission.
- **Samsung (One UI):** check **Battery → Background usage limits** and add ZYN to **Never sleeping apps**. Do not put it in Deep sleeping apps.
- **Motorola (near-stock Android):** check **Battery → Battery optimization** and allow unrestricted use / no optimization for ZYN if available.
- **Other manufacturers:** search Settings for **autostart**, **unrestricted battery**, **sleeping apps**, and **display on lock screen**. Enable only options that exist on the device.

Do not force-stop ZYN. Android or the manufacturer can still stop or revoke the service; if that happens, enable it again in Accessibility.

### Behavior and security

The layer is shown when the display is interactive and Android reports that the keyguard is locked. ZYN rechecks state after screen on/off and window-change events because their order varies across Android builds.

Swipe up to dismiss the layer and reveal the native lock screen; Android still performs secure authentication. If no PIN, password, pattern or biometric security is configured, dismissing the visual layer may reveal the device content directly.

Visual shortcuts do not replace system controls. Availability and timing depend on Android, the manufacturer and device policies.
