#!/usr/bin/env bash
# Rebuilds qabl-ma-tishtri.apk from source. Needs a JDK 17+ and an Android SDK
# with build-tools 34.0.0 and platforms/android-34 (aapt2, d8, zipalign, apksigner).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
: "${JAVA_HOME:?set JAVA_HOME to a JDK 17}"
: "${ANDROID_SDK:?set ANDROID_SDK to your Android SDK folder}"
BT="$ANDROID_SDK/build-tools/34.0.0"
AJ="$ANDROID_SDK/platforms/android-34/android.jar"
OUT="$ROOT/build"
rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/apk"
cd "$ROOT/app"
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$AJ" --manifest AndroidManifest.xml \
  -R "$OUT/res.zip" -A assets --java "$OUT/gen" \
  --min-sdk-version 21 --target-sdk-version 33 --auto-add-overlay
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -Xlint:-options -classpath "$AJ" \
  -d "$OUT/classes" "$OUT/gen/com/moazy/qablamma/R.java" \
  src/com/moazy/qablamma/Core.java src/com/moazy/qablamma/MainActivity.java
"$BT/d8" --release --lib "$AJ" --min-api 21 --output "$OUT" $(find "$OUT/classes" -name '*.class')
cd "$OUT/apk" && unzip -q ../base.apk && cp ../classes.dex . && zip -q -r -X ../unsigned.apk . && cd "$OUT"
"$BT/zipalign" -f 4 unsigned.apk aligned.apk
"$BT/apksigner" sign --ks "$ROOT/signing/ks.jks" --ks-pass pass:moazy123 \
  --key-pass pass:moazy123 --out "$ROOT/dist/qabl-ma-tishtri.apk" aligned.apk
"$BT/apksigner" verify "$ROOT/dist/qabl-ma-tishtri.apk"
echo "built: $ROOT/dist/qabl-ma-tishtri.apk"
