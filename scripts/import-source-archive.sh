#!/usr/bin/env bash
set -euo pipefail

REPO="sharkzzkk/ZYN-Launcher"
ROOT="$(git rev-parse --show-toplevel 2>/dev/null || pwd)"
ARCHIVE="${1:-}"

if [[ -z "$ARCHIVE" || ! -f "$ARCHIVE" ]]; then
  echo "Uso: bash scripts/import-source-archive.sh /caminho/ZYN-Launcher-GIF-wallpaper.zip"
  exit 1
fi
ARCHIVE="$(cd "$(dirname "$ARCHIVE")" && pwd)/$(basename "$ARCHIVE")"
for cmd in git unzip gh; do
  command -v "$cmd" >/dev/null 2>&1 || { echo "Instale '$cmd' e tente novamente."; exit 1; }
done
cd "$ROOT"

if [[ "$(git remote get-url origin 2>/dev/null || true)" != *"$REPO"* ]]; then
  echo "Este checkout não parece ser $REPO."
  exit 1
fi
if [[ "$(git branch --show-current)" != "main" ]]; then
  echo "Troque para a branch main antes de importar."
  exit 1
fi
if ! git diff --quiet || ! git diff --cached --quiet; then
  echo "Há alterações locais. Faça commit ou descarte-as antes de continuar."
  exit 1
fi
if ! gh auth status >/dev/null 2>&1; then
  echo "Autentique o GitHub: gh auth login -s repo"
  exit 1
fi

existing="$(gh secret list --repo "$REPO" 2>/dev/null || true)"
for name in ZYN_KEYSTORE_BASE64 ZYN_KEYSTORE_PASSWORD ZYN_KEY_ALIAS ZYN_KEY_PASSWORD; do
  if ! printf '%s\n' "$existing" | awk '{print $1}' | grep -Fxq "$name"; then
    echo "O secret $name não está cadastrado."
    echo "Execute primeiro: bash scripts/setup-release-signing.sh"
    exit 1
  fi
done

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
unzip -q "$ARCHIVE" -d "$TMP"
SOURCE="$(find "$TMP" -mindepth 1 -maxdepth 1 -type d -name 'ZYN-Launcher-*' -print -quit)"
if [[ -z "$SOURCE" || ! -f "$SOURCE/app/build.gradle.kts" || ! -f "$SOURCE/gradlew" ]]; then
  echo "O ZIP não contém a raiz esperada do projeto Android."
  exit 1
fi

echo "Copiando o projeto Android para o repositório..."
cp -a "$SOURCE/." "$ROOT/"

rm -rf .gradle .kotlin .idea build app/build
rm -f local.properties
find . -type f \( -name '*.jks' -o -name '*.keystore' -o -name 'keystore.properties' \) -not -path './.git/*' -delete

git checkout HEAD -- README.md README.en.md docs/DEVELOPMENT.md \
  scripts/setup-release-signing.sh scripts/import-source-archive.sh \
  .github/workflows/release.yml .github/workflows/ci.yml

# ZIP extraction drops the executable bit, so CI would fail with
# "./gradlew: Permission denied". Restore it for every entry point.
chmod 755 gradlew
find scripts -maxdepth 1 -type f -name '*.sh' -exec chmod 755 {} +

git add -A
if git diff --cached --quiet; then
  echo "Nenhuma alteração de código encontrada no ZIP."
  exit 0
fi

git commit -m "Import ZYN Launcher Android project"
git push origin main

echo
echo "Projeto enviado para https://github.com/$REPO"
echo "O CI de debug/testes será executado automaticamente."
echo "O workflow Release também começará a compilar a versão configurada."
