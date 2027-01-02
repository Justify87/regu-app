#!/usr/bin/env bash
# Baut "Regu Probe" als Datei, die im Chat an den Nutzer geht (D061). Kein Zugriff auf sein Handy.
# Aufruf: scripts/probe.sh                                  bauen, Datei liegt danach in build/probe
#         scripts/probe.sh :feature:tasks:testDebugUnitTest --tests '*.list.*'   dazu Tests, rot heißt: keine Datei
#         EMULATOR=ja scripts/probe.sh                      zusätzlich im Emulator installieren und öffnen
#         EMULATOR=ja LEEREN=ja scripts/probe.sh            dort vorher alle Daten von "Regu Probe" löschen
set -euo pipefail
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")/.."

app=io.github.justify87.regu.probe
apk=app/build/outputs/apk/probe/app-probe.apk

rm -rf build/probe # nie versehentlich eine alte Datei verschicken
./gradlew :app:assembleProbe "$@" --console=plain -q

tools=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 | sort -V | tail -1)
name=$("$tools/aapt2" dump packagename "$apk" | tr -d '\r')
[[ "$name" == "$app" ]] || { echo "FEHLER: $apk ist $name, nicht $app"; exit 1; }

mkdir -p build/probe
file="build/probe/regu-probe-$(date +%m%d-%H%M).apk"
cp "$apk" "$file"
echo "Zum Verschicken: $file"

if [[ "${EMULATOR:-}" == ja ]]; then
  device=emulator-5554
  adb -s "$device" install -r "$apk"
  if [[ "${LEEREN:-}" == ja ]]; then adb -s "$device" shell pm clear "$app"; fi
  adb -s "$device" shell am start -n "$app/io.github.justify87.regu.MainActivity" > /dev/null
  echo "Regu Probe läuft im Emulator."
fi
