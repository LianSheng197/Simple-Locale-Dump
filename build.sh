#!/usr/bin/env bash
set -e

SDK_ROOT="$HOME/Android"
PLATFORM_JAR="$SDK_ROOT/platforms/android-34/android.jar"
BUILD_TOOLS="$SDK_ROOT/build-tools/34.0.0"

echo "[INFO] SDK_ROOT = $SDK_ROOT"
echo "[INFO] PLATFORM_JAR = $PLATFORM_JAR"
echo "[INFO] BUILD_TOOLS = $BUILD_TOOLS"

rm -rf obj out
mkdir -p obj out res

echo "[STEP] javac"
javac \
  -classpath "$PLATFORM_JAR" \
  -d obj \
  src/com/example/localedump/MainActivity.java

echo "[STEP] d8"
"$BUILD_TOOLS/d8" \
  --min-api 24 \
  --output out \
  $(find obj -name '*.class')

echo "[STEP] aapt package"
"$BUILD_TOOLS/aapt" package -f \
  -M AndroidManifest.xml \
  -I "$PLATFORM_JAR" \
  -F locale_dump_unsigned.apk \
  res

echo "[STEP] zip classes.dex"
(
  cd out
  zip -u ../locale_dump_unsigned.apk classes.dex
)

if [ ! -f debug.keystore ]; then
  echo "[STEP] generate debug.keystore"
  keytool -genkeypair -v \
    -keystore debug.keystore \
    -alias debug \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -storepass android \
    -keypass android \
    -dname "CN=Android Debug,O=Android,C=US"
fi

echo "[STEP] apksigner"
"$BUILD_TOOLS/apksigner" sign \
  --ks debug.keystore \
  --ks-pass pass:android \
  --key-pass pass:android \
  --out locale_dump.apk \
  locale_dump_unsigned.apk

echo "[DONE] locale_dump.apk built"
