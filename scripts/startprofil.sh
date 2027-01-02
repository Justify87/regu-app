#!/usr/bin/env bash
# Zeichnet im Emulator auf, welchen Code Start und Alltag brauchen. Android übersetzt ihn dann schon
# bei der Installation. Wiederholen, wenn sich Start oder Liste stark ändern.
set -euo pipefail
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")/.."

device=emulator-5554
runner=io.github.justify87.regu.messung
media="/sdcard/Android/media/$runner"
target=app/src/main/baselineProfiles
on() { adb -s "$device" "$@"; }

./gradlew :app:assembleBenchmark :benchmark:assembleBenchmark -Pregu.shrink=false
on install -r app/build/outputs/apk/benchmark/app-benchmark.apk
on install -r benchmark/build/outputs/apk/benchmark/benchmark-benchmark.apk
on shell "rm -f $media/*-prof*.txt"
on shell am instrument -w -e class io.github.justify87.regu.benchmark.ProfileGenerator \
  "$runner/androidx.test.runner.AndroidJUnitRunner" | tee build/startprofil.log | tail -5
grep -q '^OK' build/startprofil.log

mkdir -p "$target"
latest() { on shell "ls -t $media/ProfileGenerator_$1-prof*.txt" | tr -d '\r' | grep -v -- '-202' | head -1; }
{ on exec-out cat "$(latest start-startup)"; echo; on exec-out cat "$(latest alltag-baseline)"; } | grep -v -e "regu/Seed" -e "^$" | sort -u > "$target/baseline-prof.txt"
on exec-out cat "$(latest start-startup)" | grep -v -e "regu/Seed" -e "^$" | sort -u > "$target/startup-prof.txt"
wc -l "$target"/*.txt
