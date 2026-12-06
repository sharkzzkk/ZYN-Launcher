#!/usr/bin/env bash
# One-time signing setup + safe GitHub publish for ZYN Launcher.
# The private keystore and credentials stay outside the repository.
set -Eeuo pipefail

readonly SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
readonly SOURCE_ROOT="$(cd -- "$SCRIPT_DIR/.." && pwd)"
readonly DEFAULT_REPO="sharkzzkk/ZYN-Launcher"
readonly DEFAULT_DEST="${HOME}/ZYN-Launcher-repo"
readonly CONFIG_ROOT="${XDG_CONFIG_HOME:-${HOME}/.config}/zyn-launcher/signing"
readonly KEYSTORE_FILE="${CONFIG_ROOT}/release.p12"
readonly CREDENTIALS_FILE="${CONFIG_ROOT}/credentials.sh"
readonly INITIALIZED_FILE="${CONFIG_ROOT}/initialized"
readonly KEY_ALIAS="zyn-launcher"

log() { printf '\n\033[1;36m[ZYN]\033[0m %s\n' "$*"; }
warn() { printf '\n\033[1;33m[ZYN]\033[0m %s\n' "$*" >&2; }
die() { printf '\n\033[1;31m[ZYN] ERRO:\033[0m %s\n' "$*" >&2; exit 1; }
need() { command -v "$1" >/dev/null 2>&1 || die "Ferramenta '$1' não encontrada. Instale-a e rode o setup novamente."; }

for tool in git gh java keytool openssl base64 tr tar; do need "$tool"; done

gh auth status >/dev/null 2>&1 || die "GitHub CLI não está autenticado. Rode: gh auth login"

# If the ZIP was extracted outside Git, sync it into the existing clone (or clone it).
PROJECT_ROOT="$SOURCE_ROOT"
if ! git -C "$PROJECT_ROOT" rev-parse --show-toplevel >/dev/null 2>&1; then
  DEST_ROOT="${ZYN_REPO_DIR:-$DEFAULT_DEST}"
  if [[ ! -d "$DEST_ROOT/.git" ]]; then
    [[ ! -e "$DEST_ROOT" ]] || die "O destino '$DEST_ROOT' existe, mas não é um clone Git. Defina ZYN_REPO_DIR para uma pasta vazia ou um clone válido."
    log "Clonando ${DEFAULT_REPO} em ${DEST_ROOT}..."
    mkdir -p "$(dirname -- "$DEST_ROOT")"
    gh repo clone "$DEFAULT_REPO" "$DEST_ROOT"
  fi
  log "Sincronizando os arquivos do ZIP para ${DEST_ROOT} (sem tocar em .git ou caches)..."
  tar -C "$SOURCE_ROOT" \
    --exclude='./.git' --exclude='./.kotlin' --exclude='./.gradle' \
    --exclude='./build' --exclude='*/build' --exclude='./local.properties' \
    --exclude='*.jks' --exclude='*.keystore' --exclude='*.p12' \
    --exclude='.env' --exclude='.env.*' \
    -cf - . | tar -C "$DEST_ROOT" -xf -
  PROJECT_ROOT="$DEST_ROOT"
fi

cd "$PROJECT_ROOT"
REPO_ROOT="$(git rev-parse --show-toplevel)"
[[ "$REPO_ROOT" == "$PROJECT_ROOT" ]] || PROJECT_ROOT="$REPO_ROOT"

# The active gh identity must have write access to this repository.
REPO="$(gh repo view --json nameWithOwner --jq .nameWithOwner 2>/dev/null)" || die "Não consegui identificar o repositório GitHub desta pasta. Confira o remote origin."
[[ -n "$REPO" ]] || die "O GitHub CLI não retornou o nome do repositório."

# Keep signing material outside the Git checkout, even if XDG_CONFIG_HOME was customized.
case "$KEYSTORE_FILE" in
  "$PROJECT_ROOT"/*) die "O caminho da chave está dentro do repositório. Configure XDG_CONFIG_HOME fora do projeto." ;;
esac

mkdir -p "$CONFIG_ROOT"
chmod 700 "$CONFIG_ROOT"

if [[ -f "$KEYSTORE_FILE" && -f "$CREDENTIALS_FILE" && -f "$INITIALIZED_FILE" ]]; then
  # shellcheck disable=SC1090
  source "$CREDENTIALS_FILE"
  log "Chave persistente encontrada. Vou reutilizar a mesma identidade de assinatura."
elif [[ -e "$KEYSTORE_FILE" || -e "$CREDENTIALS_FILE" || -e "$INITIALIZED_FILE" ]]; then
  die "A pasta de assinatura está incompleta. Não vou gerar outra chave automaticamente. Restaure release.p12 e credentials.sh do backup privado."
else
  log "Primeira execução: criando a chave de assinatura persistente..."
  STORE_PASSWORD="$(openssl rand -hex 32)"
  KEY_PASSWORD="$STORE_PASSWORD"
  ZYN_KEYSTORE_FILE="$KEYSTORE_FILE"
  ZYN_KEYSTORE_PASSWORD="$STORE_PASSWORD"
  ZYN_KEY_ALIAS="$KEY_ALIAS"
  ZYN_KEY_PASSWORD="$KEY_PASSWORD"
  keytool -genkeypair -noprompt \
    -keystore "$KEYSTORE_FILE" \
    -storetype PKCS12 \
    -storepass "$STORE_PASSWORD" \
    -keypass "$KEY_PASSWORD" \
    -alias "$KEY_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=ZYN Launcher, OU=Android, O=ZYN Launcher, C=BR" \
    >/dev/null
  keytool -list -keystore "$KEYSTORE_FILE" -storepass "$STORE_PASSWORD" -alias "$KEY_ALIAS" >/dev/null \
    || die "A chave foi criada, mas a validação falhou. O setup foi interrompido sem marcar a inicialização."
  {
    printf 'export ZYN_KEYSTORE_FILE=%q\n' "$ZYN_KEYSTORE_FILE"
    printf 'export ZYN_KEYSTORE_PASSWORD=%q\n' "$ZYN_KEYSTORE_PASSWORD"
    printf 'export ZYN_KEY_ALIAS=%q\n' "$ZYN_KEY_ALIAS"
    printf 'export ZYN_KEY_PASSWORD=%q\n' "$ZYN_KEY_PASSWORD"
  } > "$CREDENTIALS_FILE"
  chmod 600 "$KEYSTORE_FILE" "$CREDENTIALS_FILE"
  : > "$INITIALIZED_FILE"
  chmod 600 "$INITIALIZED_FILE"
  log "Chave criada e validada. Ela não será recriada nas próximas execuções."
  warn "Faça backup privado de ${CONFIG_ROOT}. Não envie essa pasta ao GitHub nem compartilhe o arquivo ou as senhas."
fi

# Existing key material must always validate before it can be sent to Actions.
[[ -s "${ZYN_KEYSTORE_FILE:-}" ]] || die "O caminho salvo para a chave está vazio ou não existe. Restaure o backup privado; o setup não gera uma substituta."
keytool -list -keystore "$ZYN_KEYSTORE_FILE" -storepass "$ZYN_KEYSTORE_PASSWORD" -alias "$ZYN_KEY_ALIAS" >/dev/null \
  || die "Não foi possível validar a chave persistente. Nenhum segredo foi enviado."

log "Configurando os GitHub Actions Secrets em ${REPO}..."
base64 "$ZYN_KEYSTORE_FILE" | tr -d '\r\n' | gh secret set ZYN_KEYSTORE_BASE64 --repo "$REPO"
printf '%s' "$ZYN_KEYSTORE_PASSWORD" | gh secret set ZYN_KEYSTORE_PASSWORD --repo "$REPO"
printf '%s' "$ZYN_KEY_ALIAS" | gh secret set ZYN_KEY_ALIAS --repo "$REPO"
printf '%s' "$ZYN_KEY_PASSWORD" | gh secret set ZYN_KEY_PASSWORD --repo "$REPO"

VERSION_NAME="$(sed -nE 's/^[[:space:]]*versionName[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' app/build.gradle.kts | head -n 1)"
VERSION_CODE="$(sed -nE 's/^[[:space:]]*versionCode[[:space:]]*=[[:space:]]*([0-9]+).*/\1/p' app/build.gradle.kts | head -n 1)"
[[ -n "$VERSION_NAME" && -n "$VERSION_CODE" ]] || die "Não consegui ler versionName/versionCode de app/build.gradle.kts."
TAG="v${VERSION_NAME}"

log "Versão encontrada: ${VERSION_NAME} (versionCode ${VERSION_CODE}; tag ${TAG})."
log "Arquivos que serão enviados:"
git status --short

if [[ -n "$(git status --porcelain)" ]]; then
  printf '\nO setup precisa criar um commit com as alterações acima e enviá-lo para origin/main.\n'
  read -r -p 'Continuar e publicar estes arquivos no GitHub? [s/N] ' answer
  case "$answer" in
    s|S|sim|SIM|y|Y|yes|YES)
      git add -A
      if ! git diff --cached --quiet; then
        git commit -m "chore: prepare ZYN Launcher release"
      fi
      ;;
    *) die "Publicação cancelada. A chave e os secrets já foram preparados; nenhum arquivo foi enviado." ;;
  esac
fi

git fetch origin main
AUTO_RELEASE=false
if git diff --name-only origin/main...HEAD | grep -Fxq 'app/build.gradle.kts'; then
  AUTO_RELEASE=true
fi

log "Enviando o commit para origin/main (sem force push)..."
git push origin "HEAD:main"

if git ls-remote --exit-code --tags origin "refs/tags/${TAG}" >/dev/null 2>&1; then
  warn "A tag ${TAG} já existe. Para criar uma nova release, aumente versionCode e versionName em app/build.gradle.kts e rode o setup novamente."
  exit 0
fi

if [[ "$AUTO_RELEASE" == true ]]; then
  log "O push alterou app/build.gradle.kts; o gatilho automático já iniciou o workflow Release."
else
  log "Disparando o workflow Release no GitHub Actions..."
  gh workflow run release.yml --repo "$REPO" --ref main
fi
printf '\nAcompanhe o build em:\nhttps://github.com/%s/actions\n' "$REPO"
printf 'A release esperada, quando o build terminar, será:\nhttps://github.com/%s/releases/tag/%s\n' "$REPO" "$TAG"
