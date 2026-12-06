#!/usr/bin/env bash
# Rebuilds dist/qabl-ma-tishtri.apk from source. Needs JDK 17+ and an Android SDK
# with build-tools 34.0.0 and platforms/android-34 (aapt2, d8, zipalign, apksigner).
#
# Signing: the keystore is NOT in this repo. Put it at signing/ks.jks (from the private
# repo qabl-ma-tishtri-key) and pass its passwords in the environment:
#   KS_PASS=... KEY_PASS=... JAVA_HOME=... ANDROID_SDK=... ./build.sh
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
: "${JAVA_HOME:?set JAVA_HOME to a JDK 17}"
: "${ANDROID_SDK:?set ANDROID_SDK to your Android SDK folder}"
: "${KS_PASS:?set KS_PASS to the keystore password}"
: "${KEY_PASS:?set KEY_PASS to the key password}"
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
  -d "$OUT/classes" "$OUT/gen/com/moazy/qablamma/R.java" src/com/moazy/qablamma/*.java
"$BT/d8" --release --lib "$AJ" --min-api 21 --output "$OUT" $(find "$OUT/classes" -name '*.class')
cd "$OUT/apk" && unzip -q ../base.apk && cp ../classes.dex .
# resources.arsc must be STORED (uncompressed) on Android 11+, else install fails
zip -q -r -X ../unsigned.apk . -x resources.arsc && zip -q -X -0 ../unsigned.apk resources.arsc && cd "$OUT"
"$BT/zipalign" -f 4 unsigned.apk aligned.apk
"$BT/apksigner" sign --ks "$ROOT/signing/ks.jks" --ks-pass "pass:$KS_PASS" \
  --key-pass "pass:$KEY_PASS" --out "$ROOT/dist/qabl-ma-tishtri.apk" aligned.apk
"$BT/apksigner" verify "$ROOT/dist/qabl-ma-tishtri.apk"
echo "built: $ROOT/dist/qabl-ma-tishtri.apk"
