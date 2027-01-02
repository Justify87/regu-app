#!/usr/bin/env bash
# Baut "Regu Probe", installiert sie per WLAN auf dem Handy und öffnet sie. Einziger Weg vom PC aufs Handy (D061).
# Berührt nur "Regu Probe", nie "Regu" oder "Regu Dev".
# Aufruf: scripts/probe.sh                                  bauen und aufs Handy
#         scripts/probe.sh :feature:tasks:testDebugUnitTest --tests '*.list.*'   dazu Tests, rot heißt: nichts wird installiert
#         GERAET=emulator-5554 scripts/probe.sh             in den Emulator
#         LEEREN=ja scripts/probe.sh                        vorher alle Daten von "Regu Probe" löschen
set -euo pipefail
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")/.."

app=io.github.justify87.regu.probe
apk=app/build/outputs/apk/probe/app-probe.apk

./gradlew :app:assembleProbe "$@" --console=plain -q

# Nie etwas anderes installieren als "Regu Probe".
tools=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 | sort -V | tail -1)
name=$("$tools/aapt2" dump packagename "$apk" | tr -d '\r')
[[ "$name" == "$app" ]] || { echo "FEHLER: $apk ist $name, nicht $app"; exit 1; }

device="${GERAET:-}"
if [[ -z "$device" ]]; then
  # Gekoppelte Handys verbinden sich im WLAN von selbst, das dauert manchmal ein paar Sekunden.
  for _ in {1..10}; do
    mapfile -t phones < <(adb devices | tr -d '\r' | awk '$2 == "device" && $1 !~ /^emulator-/ { print $1 }')
    (( ${#phones[@]} )) && break
    sleep 1
  done
  if (( ${#phones[@]} != 1 )); then
    echo "FEHLER: ${#phones[@]} Handys gefunden, erwartet ist genau eins. Am Handy muss Debugging über WLAN an sein."
    echo "Die App ist gebaut: $apk"
    exit 3
  fi
  device="${phones[0]}"
fi

adb -s "$device" install -r "$apk"
if [[ "${LEEREN:-}" == ja ]]; then adb -s "$device" shell pm clear "$app"; fi
adb -s "$device" shell am start -n "$app/io.github.justify87.regu.MainActivity" > /dev/null
echo "Regu Probe läuft auf $device."
