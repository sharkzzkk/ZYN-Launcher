# Publicação e assinatura

O ZYN usa uma chave Android persistente para assinar APKs de distribuição. Essa chave identifica a instalação: para o Android aceitar uma atualização, o APK novo precisa continuar assinado pelo mesmo certificado.

O script `scripts/setup.sh` automatiza a preparação. Ele foi pensado para Linux, macOS e Termux, inclusive quando o ZIP foi extraído fora do clone Git.

## O que o setup faz

Ao executar:

```bash
bash scripts/setup.sh
```

O script:

1. Encontra o repositório clonado em `~/ZYN-Launcher-repo` ou usa a pasta Git atual. Se necessário, clona `sharkzzkk/ZYN-Launcher`.
2. Sincroniza os arquivos do projeto extraído para o clone, preservando `.git` e ignorando caches e saídas locais.
3. Cria uma chave PKCS12 apenas na primeira execução, em `~/.config/zyn-launcher/signing/` (ou no caminho equivalente de `XDG_CONFIG_HOME`).
4. Salva as credenciais locais com permissão restrita e grava um marcador de inicialização. Em execuções seguintes, reutiliza a mesma chave.
5. Configura os segredos `ZYN_KEYSTORE_BASE64`, `ZYN_KEYSTORE_PASSWORD`, `ZYN_KEY_ALIAS` e `ZYN_KEY_PASSWORD` no repositório pelo GitHub CLI.
6. Mostra as alterações e pede confirmação antes de criar um commit e enviar os arquivos para `main`.
7. Dispara o workflow `Release` no GitHub Actions para compilar e publicar o APK.

A compilação de release acontece no GitHub Actions. O Termux só precisa do Git, GitHub CLI, JDK (para `keytool`) e OpenSSL; não é necessário instalar o Android SDK no celular para publicar pelo workflow.

## Primeira execução no Termux

Instale as ferramentas:

```bash
pkg update -y
pkg install git gh openjdk-17 openssl -y
```

Entre na pasta extraída do projeto e rode:

```bash
cd ~/ZYN-Launcher-main
bash scripts/setup.sh
```

Se sua pasta tiver outro nome, use o caminho em que `scripts/setup.sh` está localizado. O script usa `~/ZYN-Launcher-repo` como destino padrão quando a pasta extraída ainda não é um clone Git. Para escolher outro destino:

```bash
ZYN_REPO_DIR="$HOME/meu-clone-ZYN" bash scripts/setup.sh
```

Antes da confirmação final, revise a lista de arquivos que será enviada. O script faz `git add -A` no clone e cria um commit único se houver alterações. Ele não usa `git push --force`.

O GitHub CLI precisa estar autenticado em uma conta com permissão de escrita no repositório:

```bash
gh auth login
gh auth status
```

Não cole tokens, senhas ou códigos de autenticação em chats ou issues.

## A chave é criada uma vez

Na primeira execução, o script cria:

```text
~/.config/zyn-launcher/signing/
├── release.p12       # chave privada de assinatura
├── credentials.sh   # caminho, alias e senhas locais
└── initialized       # marcador de que a chave já foi criada
```

O script não grava esses arquivos dentro do projeto. Eles ficam fora do Git e recebem permissões restritas do sistema.

**Não apague, substitua ou regenere `release.p12` nem `credentials.sh`.** A rotina registra que a chave já foi inicializada. Se o arquivo da chave ou as credenciais desaparecerem, o script para com erro em vez de gerar silenciosamente outra identidade. Isso evita que uma atualização futura seja assinada por uma chave diferente.

Faça uma cópia de segurança da pasta `signing/` em um local privado e seguro. Não envie o backup para o repositório, não inclua no ZIP e não compartilhe o arquivo ou as senhas. Os segredos do GitHub Actions são usados apenas para o build remoto; eles não substituem seu backup privado.

### Segredos do repositório

O script atualiza estes quatro GitHub Actions Secrets:

| Secret | Conteúdo |
| --- | --- |
| `ZYN_KEYSTORE_BASE64` | Keystore PKCS12 codificado em Base64. |
| `ZYN_KEYSTORE_PASSWORD` | Senha do keystore. |
| `ZYN_KEY_ALIAS` | Alias da chave. |
| `ZYN_KEY_PASSWORD` | Senha da chave. |

O workflow restaura o arquivo temporariamente no runner, valida o alias e remove o arquivo ao terminar. A chave não é adicionada ao Git.

## Publicar uma nova versão

Antes de uma nova release, atualize os dois campos em `app/build.gradle.kts`:

```kotlin
versionCode = 4
versionName = "0.4.0"
```

`versionCode` precisa aumentar em relação à versão anterior. `versionName` cria a tag `v<versionName>`; cada versão deve ter uma tag nova. Por exemplo, `0.3.0` resulta em `v0.3.0`.

Depois execute `bash scripts/setup.sh`. Ao confirmar, o script envia o commit e solicita a execução do workflow `Release`. O Actions compila, assina e publica o asset estável:

```text
ZYN-Launcher.apk
```

Link de download:

```text
https://github.com/sharkzzkk/ZYN-Launcher/releases/latest/download/ZYN-Launcher.apk
```

O SHA-256 acompanha o APK em `ZYN-Launcher.apk.sha256` e também aparece nas notas da release. Consulte [Actions](https://github.com/sharkzzkk/ZYN-Launcher/actions) para acompanhar o build e [Releases](https://github.com/sharkzzkk/ZYN-Launcher/releases) para baixar o resultado.

Se a tag da versão já existir, o script não tenta substituir a identidade dessa release: aumente `versionCode`, atualize `versionName` e rode novamente. Para republicar uma versão, revise conscientemente a estratégia de release em `.github/workflows/release.yml`.

## Troca de chave e primeira instalação

O Android compara o certificado de assinatura ao instalar atualizações. Se o APK que já está no aparelho tiver sido assinado com outra chave (por exemplo, uma chave debug temporária), o APK assinado com a chave persistente não será aceito como atualização direta.

Nesse caso, faça backup do que for importante e considere que a primeira instalação da release pode exigir remover a versão incompatível antes de instalar a nova. Depois dessa migração, mantenha a mesma chave persistente para todas as versões seguintes.

## Recuperação e problemas comuns

**O script diz que a chave foi inicializada, mas o arquivo sumiu.**

Não apague o marcador nem crie outra chave por cima. Restaure a pasta `signing/` do backup privado. Se a chave original foi perdida sem backup, os APKs futuros não poderão atualizar instalações assinadas com ela.

**`gh secret set` falha.**

Rode `gh auth status` e confirme que a conta ativa tem acesso de escrita e permissão para Actions Secrets no repositório correto.

**O Release workflow termina sem APK.**

Abra o job na aba Actions. Confira se os quatro secrets existem, se o alias corresponde à chave, se a tag ainda não existia e se `versionName`/`versionCode` foram atualizados.

**O download retorna 404.**

A URL só funciona depois que uma release com `ZYN-Launcher.apk` for publicada. Uma execução de CI de debug gera um artefato temporário, não uma release pública.
