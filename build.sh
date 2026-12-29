#!/bin/sh
set -eu
cd "$(dirname "$0")"
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Android/Sdk}}"
BT="$SDK/build-tools/35.0.0"
ANDROID="$SDK/platforms/android-35/android.jar"
mkdir -p build/classes build/dex
"$BT/aapt" package -f -M AndroidManifest.xml -S res -I "$ANDROID" -F build/unsigned.apk
javac --release 8 -classpath "$ANDROID" -d build/classes $(find src -name '*.java')
"$BT/d8" --min-api 26 --lib "$ANDROID" --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [ ! -f build/debug.keystore ]; then keytool -genkeypair -keystore build/debug.keystore -storepass android -keypass android -alias timer -dname 'CN=GVFRS Timer Prototype' -keyalg RSA -keysize 2048 -validity 3650 >/dev/null 2>&1; fi
"$BT/apksigner" sign --ks build/debug.keystore --ks-pass pass:android --key-pass pass:android --out build/standby-timer-for-sleep.apk build/aligned.apk
"$BT/apksigner" verify build/standby-timer-for-sleep.apk
