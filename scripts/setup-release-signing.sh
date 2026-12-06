#!/usr/bin/env bash
set -euo pipefail

REPO="sharkzzkk/ZYN-Launcher"
KEY_ALIAS="zyn-launcher"
BACKUP_DIR="$HOME/ZYN-Launcher-signing-backup"
KEYSTORE="$BACKUP_DIR/zyn-release.jks"
CREDENTIALS="$BACKUP_DIR/credentials.txt"

for cmd in keytool openssl gh base64; do
  command -v "$cmd" >/dev/null 2>&1 || {
    echo "Erro: '$cmd' não encontrado. Instale Java (keytool), OpenSSL e GitHub CLI."
    exit 1
  }
done

if ! gh auth status >/dev/null 2>&1; then
  echo "Autentique o GitHub primeiro: gh auth login -s repo"
  exit 1
fi

echo "Verificando secrets existentes em $REPO..."
existing="$(gh secret list --repo "$REPO" 2>/dev/null || true)"
for name in ZYN_KEYSTORE_BASE64 ZYN_KEYSTORE_PASSWORD ZYN_KEY_ALIAS ZYN_KEY_PASSWORD; do
  if printf '%s\n' "$existing" | awk '{print $1}' | grep -Fxq "$name"; then
    echo "ERRO: o secret $name já existe."
    echo "Por segurança, não vou substituir uma assinatura que pode estar em uso."
    echo "Se você já configurou uma chave, mantenha-a e não gere outra."
    exit 1
  fi
done

if [[ -e "$KEYSTORE" || -e "$CREDENTIALS" ]]; then
  echo "ERRO: já existe um backup em $BACKUP_DIR. Não vou sobrescrever a chave."
  exit 1
fi

mkdir -p "$BACKUP_DIR"
chmod 700 "$BACKUP_DIR"

STORE_PASSWORD="$(openssl rand -hex 24)"
KEY_PASSWORD="$(openssl rand -hex 24)"

echo "Gerando keystore permanente..."
keytool -genkeypair -noprompt \
  -alias "$KEY_ALIAS" \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storetype JKS \
  -keystore "$KEYSTORE" \
  -storepass "$STORE_PASSWORD" \
  -keypass "$KEY_PASSWORD" \
  -dname "CN=ZYN Launcher Release, OU=Android, O=ZYN Launcher, L=Unknown, ST=Unknown, C=BR"

chmod 600 "$KEYSTORE"
keytool -list -keystore "$KEYSTORE" -storepass "$STORE_PASSWORD" -alias "$KEY_ALIAS" >/dev/null

KEYSTORE_B64="$(base64 < "$KEYSTORE" | tr -d '\r\n')"

# Save the only copy of the generated passwords before contacting GitHub. If
# any secret upload fails halfway through, the key can still be recovered.
cat > "$CREDENTIALS" <<EOF
ZYN LAUNCHER — ANDROID RELEASE SIGNING BACKUP
Repository: $REPO
Keystore: $KEYSTORE
Alias: $KEY_ALIAS

Keystore password: $STORE_PASSWORD
Key password: $KEY_PASSWORD

IMPORTANT:
- Keep this file and zyn-release.jks in at least two secure, private backups.
- Never commit either file or send them to anyone.
- Reuse this exact keystore for every future release.
- Losing this key prevents in-place updates for apps signed with it.
EOF
chmod 600 "$CREDENTIALS"

echo "Cadastrando os quatro GitHub Actions Secrets..."
printf '%s' "$KEYSTORE_B64" | gh secret set ZYN_KEYSTORE_BASE64 --repo "$REPO"
printf '%s' "$STORE_PASSWORD" | gh secret set ZYN_KEYSTORE_PASSWORD --repo "$REPO"
printf '%s' "$KEY_ALIAS" | gh secret set ZYN_KEY_ALIAS --repo "$REPO"
printf '%s' "$KEY_PASSWORD" | gh secret set ZYN_KEY_PASSWORD --repo "$REPO"

echo
echo "Concluído: os quatro secrets foram cadastrados em $REPO."
echo "Backup privado: $BACKUP_DIR"
echo "Faça uma segunda cópia offline e segura dessa pasta."
echo
echo "O workflow de release exige esses secrets e recusará builds sem assinatura."
