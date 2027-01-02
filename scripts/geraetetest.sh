#!/usr/bin/env bash
# Gerätetests: baut die verkleinerte App "Regu Dev" aus dem aktuellen Stand und bedient sie im Emulator wie ein Nutzer.
# Der Emulator muss laufen und auf Deutsch stehen. "Regu Dev" wird dabei geleert und neu installiert.
# Aufruf: scripts/geraetetest.sh                                  alle
#         scripts/geraetetest.sh BackupDeviceTest                 eine Klasse, mit "#name" dahinter ein einzelner Test
set -euo pipefail
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")/.."

device=emulator-5554 # nie ein echtes Handy (D061)
tests=io.github.justify87.regu.devicetest
on() { adb -s "$device" "$@"; }
animations() {
  on shell "for s in window_animation_scale transition_animation_scale animator_duration_scale; do settings put global \$s $1; done"
}

./gradlew :app:assembleDev :devicetest:assembleDev --console=plain -q
on push app/build/outputs/apk/dev/app-dev.apk /data/local/tmp/regu-dev.apk > /dev/null 2>&1
on install -r app/build/outputs/apk/dev/app-dev.apk > /dev/null
on install -r devicetest/build/outputs/apk/dev/devicetest-dev.apk > /dev/null

trap 'animations 1' EXIT
animations 0
log=build/geraetetest.log
on shell am instrument -w ${1:+-e class "$tests.$1"} "$tests/androidx.test.runner.AndroidJUnitRunner" | tr -d '\r' > "$log"

# "am instrument" meldet auch bei roten Tests Erfolg, und ein Absturz hat keine Fehlerzeile. Darum zählt nur das "OK".
if grep -qE '^OK \([1-9]' "$log"; then
  grep -E '^(Time:|OK)' "$log"
else
  grep -vE '^\s+at |^$' "$log" | head -30
  echo "ROT: Einzelheiten in $log"
  exit 1
fi
