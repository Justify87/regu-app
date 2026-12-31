#!/usr/bin/env bash
# Nachweis für M04: sichern, App im Emulator wirklich deinstallieren, neu installieren, einspielen.
# Der Emulator muss laufen und auf Deutsch stehen. Berührt nur "Regu Dev" auf emulator-5554.
set -euo pipefail
cd "$(dirname "$0")/.."

device=emulator-5554
app=io.github.justify87.regu.dev
apk=app/build/outputs/apk/dev/app-dev.apk
datei="regu-test-$(date +%s).json"
run() { maestro --device "$device" test --test-output-dir build/maestro -e DATEI="$datei" ".maestro/teile/$1.yaml"; }

adb -s "$device" install -r "$apk"
run sichern
adb -s "$device" uninstall "$app"
if adb -s "$device" shell pm list packages | tr -d '\r' | grep -qx "package:$app"; then
  echo "FEHLER: App ist noch installiert"
  exit 1
fi
adb -s "$device" install "$apk"
run einspielen
echo "Nach der Neuinstallation ist alles wieder da."
