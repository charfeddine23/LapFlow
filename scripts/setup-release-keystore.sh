#!/usr/bin/env bash
set -euo pipefail

# Generates a permanent release upload keystore matching app/build.gradle.kts (keyAlias = "upload").
# Never commit the generated .jks file to Git. Upload its Base64 output to GitHub Secrets:
#   - SIGNING_KEYSTORE_BASE64
#   - STORE_PASSWORD
#   - KEY_PASSWORD

KEYSTORE_FILE="${1:-my-upload-key.jks}"

if [ -f "$KEYSTORE_FILE" ]; then
  echo "Keystore already exists at $KEYSTORE_FILE"
  exit 1
fi

read -rsp "Enter keystore store password (min 6 chars): " STORE_PW
echo
read -rsp "Enter key password (press Enter to reuse store password): " KEY_PW
echo
KEY_PW="${KEY_PW:-$STORE_PW}"

keytool -genkeypair -v \
  -keystore "$KEYSTORE_FILE" \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass "$STORE_PW" \
  -keypass "$KEY_PW" \
  -dname "CN=Lap Flow, OU=Mobile, O=Lap Flow, L=London, ST=London, C=GB"

echo ""
echo "Keystore created: $KEYSTORE_FILE"
echo "Add these GitHub Repository Secrets (Settings -> Secrets and variables -> Actions):"
echo "  STORE_PASSWORD = <your store password>"
echo "  KEY_PASSWORD   = <your key password>"
echo "  SIGNING_KEYSTORE_BASE64 ="
base64 -w 0 "$KEYSTORE_FILE" 2>/dev/null || base64 "$KEYSTORE_FILE" | tr -d '\n'
echo ""
