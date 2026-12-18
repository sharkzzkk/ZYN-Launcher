# Visual lock screen / Tela de bloqueio visual

## Português

A tela de bloqueio do ZYN é apenas uma camada visual. Ela não substitui a tela de bloqueio segura do Android e não autentica o usuário. PIN, senha, padrão e biometria continuam sendo apresentados e validados pelo Android depois que a camada visual é removida.

### Ativação

1. Abra as configurações do ZYN e entre em **Tela de bloqueio**.
2. Ative **Tela de bloqueio visual**.
3. Toque em **Ativar serviço de tela de bloqueio**.
4. Em **Configurações → Acessibilidade → Apps baixados/serviços instalados**, habilite o serviço de acessibilidade do ZYN.
5. Volte ao ZYN e confirme que o serviço está ativo.

O serviço usa uma janela de acessibilidade visual, com `canRetrieveWindowContent=false`. Ele não lê o conteúdo de outros aplicativos e não captura credenciais.

### Fabricantes e execução em segundo plano

- Se o fabricante encerrar o serviço em segundo plano, defina o uso de bateria do ZYN como **Irrestrito / Sem restrições** nas configurações de bateria.
- Em dispositivos Xiaomi, Huawei e Oppo, habilite também **Inicialização automática / Autostart** quando essa opção existir.
- Não force a parada do ZYN e permita que o serviço de acessibilidade permaneça ativo. O Android ou o fabricante pode revogar ou encerrar o serviço; nesse caso, volte às configurações de Acessibilidade e habilite-o novamente.

### Uso e limitações

Quando a tela acende e o Android informa que o dispositivo está bloqueado, o ZYN pode exibir a camada visual. Toque nela ou use o gesto de saída para removê-la; a autenticação segura nativa do Android permanece responsável pelo desbloqueio. Ao receber o evento de usuário autenticado, a camada também é removida.

Se não houver PIN, senha, padrão ou biometria configurados, remover a camada visual pode revelar diretamente o conteúdo do dispositivo. O ZYN nunca cria um PIN próprio, nunca simula autenticação e não pode desbloquear o Android.

Os atalhos visuais não substituem os controles do sistema. A disponibilidade e o momento de exibição dependem da versão do Android e das restrições do fabricante.

## English

ZYN's lock screen is a visual layer only. It does not replace Android's secure keyguard or authenticate the user. Android remains responsible for PIN, password, pattern and biometric verification after the visual layer is dismissed.

### Enable it

1. Open ZYN settings and go to **Lock Screen**.
2. Enable **Visual lock screen**.
3. Tap **Enable lock screen service**.
4. In **Settings → Accessibility → Downloaded apps/Installed services**, enable ZYN's lock screen accessibility service.
5. Return to ZYN and confirm that the service is active.

The service uses a visual accessibility overlay with `canRetrieveWindowContent=false`. It does not read other apps' window content or capture credentials.

### Background operation on some manufacturers

- If the manufacturer stops background services, set ZYN's battery usage to **Unrestricted / No restrictions** in battery settings.
- On Xiaomi, Huawei and Oppo devices, also enable **Autostart** when that option is available.
- Do not force-stop ZYN; allow its accessibility service to remain enabled. Android or the manufacturer may revoke or stop the service. If that happens, enable it again in Accessibility settings.

### Behavior and limitations

When the screen turns on and Android reports that the device is locked, ZYN may display its visual layer. Tap it or use the dismissal gesture to remove the layer; Android's native secure authentication remains responsible for unlocking. The layer is also removed after the authenticated-user event.

If no PIN, password, pattern or biometric security is configured, dismissing the visual layer may reveal the device directly. ZYN never creates its own PIN, simulates authentication or unlocks Android.

Visual shortcuts do not replace system controls. Availability and timing depend on the Android version and manufacturer restrictions.
