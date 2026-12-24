#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TOOLCHAIN_DIR="${TOOLCHAIN_DIR:-$PROJECT_DIR/../android-toolchain}"
JAVA_HOME="${JAVA_HOME:-$TOOLCHAIN_DIR/jdk17}"
SDK_DIR="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$TOOLCHAIN_DIR/sdk}}"
BUILD_TOOLS="${BUILD_TOOLS:-$SDK_DIR/build-tools/35.0.0}"
ANDROID_JAR="${ANDROID_JAR:-$SDK_DIR/platforms/android-35/android.jar}"

export PATH="$JAVA_HOME/bin:$BUILD_TOOLS:$PATH"

cd "$PROJECT_DIR"
rm -rf build
mkdir -p build/gen build/classes build/dex

echo "[1/6] Compiling resources..."
aapt2 compile --dir res -o build/res.zip

echo "[2/6] Linking resources..."
aapt2 link \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java build/gen \
  -o build/unsigned.apk \
  build/res.zip

echo "[3/6] Compiling Java sources..."
find src build/gen -name "*.java" > build/sources.txt
javac --release 11 \
  -classpath "$ANDROID_JAR" \
  -d build/classes \
  @build/sources.txt

echo "[4/6] Converting bytecode to DEX..."
find build/classes -name "*.class" > build/classes.txt
"$BUILD_TOOLS/d8" \
  --min-api 29 \
  --lib "$ANDROID_JAR" \
  --output build/dex \
  $(cat build/classes.txt)

echo "[5/6] Packaging DEX into APK..."
cp build/unsigned.apk build/unaligned.apk
(cd build/dex && "$JAVA_HOME/bin/jar" uf "$PROJECT_DIR/build/unaligned.apk" classes.dex)

"$BUILD_TOOLS/zipalign" -f -p 4 build/unaligned.apk build/aligned.apk

echo "[6/6] Signing APK..."
KEYSTORE="${KEYSTORE:-$PROJECT_DIR/escudo-spam.keystore}"
if [ -z "${KEYSTORE_PASS:-}" ]; then
  echo "Error: KEYSTORE_PASS environment variable is required." >&2
  echo "Example: KEYSTORE_PASS='your-password' ./build.sh" >&2
  exit 1
fi
KEY_PASS="${KEY_PASS:-$KEYSTORE_PASS}"
KEY_ALIAS="${KEY_ALIAS:-escudo}"

if [ ! -f "$KEYSTORE" ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair \
    -v \
    -keystore "$KEYSTORE" \
    -storepass "$KEYSTORE_PASS" \
    -keypass "$KEY_PASS" \
    -alias "$KEY_ALIAS" \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=EscudoSpam, OU=Local, O=Rixus, L=BR, S=BR, C=BR"
fi

"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-pass "pass:$KEYSTORE_PASS" \
  --key-pass "pass:$KEY_PASS" \
  --ks-key-alias "$KEY_ALIAS" \
  --out build/escudo-spam.apk \
  build/aligned.apk

"$BUILD_TOOLS/apksigner" verify build/escudo-spam.apk
ls -lh build/escudo-spam.apk
echo "Build succeeded: $PROJECT_DIR/build/escudo-spam.apk"
