#!/usr/bin/env bash
set -euo pipefail

app=io.github.vivekkumar9798.badge.sample
out=build/release-check
tools=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)

mkdir -p "$out"
rm -f "$out"/*
keytool -genkeypair -keystore "$out/test.jks" -storepass android -keypass android -alias test \
  -keyalg RSA -validity 2 -dname "CN=Test" 2>/dev/null
"$tools/zipalign" -P 16 4 app/build/outputs/apk/release/app-release-unsigned.apk "$out/aligned.apk"
"$tools/apksigner" sign --ks "$out/test.jks" --ks-pass pass:android --out "$out/release.apk" "$out/aligned.apk"

adb root >/dev/null || true
adb wait-for-device
screens=(ui.xml.XmlSampleActivity)
if [ "$(adb shell id -u | tr -d '\r')" = 0 ]; then
  screens+=(ui.compose.ComposeSampleActivity)
else
  echo "No root on this device, so only the first screen is checked"
fi
adb uninstall "$app" >/dev/null 2>&1 || true
adb install "$out/release.apk"
adb logcat -c

for screen in "${screens[@]}"; do
  adb shell am start -W -n "$app/$app.$screen" | tee "$out/start.txt"
  grep -q "Status: ok" "$out/start.txt"
  sleep 8
  adb logcat -d -v brief >"$out/logcat.txt"
  if grep -A 20 "FATAL EXCEPTION" "$out/logcat.txt" || [ -z "$(adb shell pidof "$app")" ]; then
    echo "The release app stopped on $screen"
    exit 1
  fi
done

echo "The release app opened: ${screens[*]}"
