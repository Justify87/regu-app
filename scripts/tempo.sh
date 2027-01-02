#!/usr/bin/env bash
# Misst Start und Scrollen mit 500 Testaufgaben in der eigenen App "Regu Messung".
# Aufruf: scripts/tempo.sh <Gerät aus "adb devices"> <APK der Mess-Variante> <Name, z. B. vorher>
# Vorher bauen: ./gradlew :app:assembleBenchmark :benchmark:assembleBenchmark
# Nur eines messen: als viertes Wort "start" oder "scrollen" anhängen.
# Berührt "Regu" und "Regu Dev" nicht. Ergebnis: build/m05/<Name>.txt und .json
set -euo pipefail
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")/.."

device="$1" apk="$2" name="$3" only="${4:+#$4}"
app=io.github.justify87.regu.benchmark
runner=io.github.justify87.regu.messung
on() { adb -s "$device" "$@"; }

suppress=NONE
[[ "$device" == emulator-* ]] && suppress=EMULATOR,LOW-BATTERY,UNLOCKED

on install -r "$apk" > /dev/null
on install -r benchmark/build/outputs/apk/benchmark/benchmark-benchmark.apk > /dev/null
mkdir -p build/m05
on shell am instrument -w -e class "$app.TempoTest$only" -e androidx.benchmark.suppressErrors "$suppress" \
  "$runner/androidx.test.runner.AndroidJUnitRunner" > "build/m05/$name.log"
grep -q '^OK' "build/m05/$name.log" || { grep -m3 -A3 -E "^Error in|FAILED" "build/m05/$name.log"; exit 1; }
on pull "/sdcard/Android/media/$runner/$runner-benchmarkData.json" "build/m05/$name.json" > /dev/null
grep -E '^ +(timeTo|frame)|^TempoTest' "build/m05/$name.log" | sed -E 's/\(file[^)]*\)//g' | awk '!seen[$0]++' \
  | tee "build/m05/$name.txt"
