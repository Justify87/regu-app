#!/usr/bin/env bash
# Maestro-Abläufe im Emulator, ohne Animationen: gemessen 8 % schneller (M14). Danach sind sie wieder an.
# Aufruf: scripts/ablaeufe.sh                     alle Abläufe
#         scripts/ablaeufe.sh [-e X=Y] <Datei>    einzelne Abläufe oder Gegenprobe
set -euo pipefail
cd "$(dirname "$0")/.."

device=emulator-5554
animationen() {
  local name
  for name in window_animation_scale transition_animation_scale animator_duration_scale; do
    adb -s "$device" shell settings put global "$name" "$1"
  done
}

(( $# )) || set -- .maestro
trap 'animationen 1' EXIT
animationen 0
maestro --device "$device" test --test-output-dir build/maestro "$@"
