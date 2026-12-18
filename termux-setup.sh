#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

REPO_NAME="PayFX"
ZIP_NAME="PayFX-26.3-Termux-Ready.zip"
DOWNLOADS="$HOME/storage/downloads"

clear || true
echo "======================================"
echo "       PayFX - Termux Auto Setup      "
echo "======================================"

if [ ! -d "$HOME/storage" ]; then
  termux-setup-storage || true
fi

pkg update -y
pkg install -y git unzip gh

ZIP_PATH="$DOWNLOADS/$ZIP_NAME"
if [ ! -f "$ZIP_PATH" ]; then
  echo
  echo "ERROR: Could not find: $ZIP_PATH"
  echo "Move $ZIP_NAME into your phone's Download folder, then run this script again."
  exit 1
fi

WORKDIR="$HOME/PayFX-build"
rm -rf "$WORKDIR"
mkdir -p "$WORKDIR"
unzip -q "$ZIP_PATH" -d "$WORKDIR"

PROJECT="$WORKDIR/payfx"
if [ ! -f "$PROJECT/build.gradle" ] || [ ! -d "$PROJECT/.github/workflows" ]; then
  echo "ERROR: ZIP contents are incomplete or unexpected."
  exit 1
fi

cd "$PROJECT"
git init
git branch -M main
git config user.name "PayFX Builder"
git config user.email "payfx-builder@users.noreply.github.com"
git add .
git commit -m "Initial PayFX source for Minecraft 26.3"

echo
echo "Now sign in to GitHub in the browser when prompted."
gh auth login

echo
echo "Creating GitHub repository and pushing source..."
gh repo create "$REPO_NAME" --source=. --remote=origin --push

echo
echo "======================================"
echo " SUCCESS: PayFX uploaded to GitHub!   "
echo "======================================"
echo "Open your repository, then Actions to monitor the build."
gh repo view --web
