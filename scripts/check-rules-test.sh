#!/usr/bin/env bash
# Beweist, dass check-rules.sh anschlägt: baut Verstöße in eine Kopie ein und erwartet je einen Fehler.
set -euo pipefail
cd "$(dirname "$0")/.."
root=$PWD
work=$(mktemp -d)
trap 'rm -rf -- "${work:?}"' EXIT

git ls-files -co --exclude-standard -z | tar --null -T - -cf "$work/base.tar"
bad=0

# Ohne Verstoß muss die Prüfung grün sein, sonst beweist der Rest nichts.
bash scripts/check-rules.sh

check_case() { # erwarteter Text, Befehl für den Verstoß
  local copy
  copy=$(mktemp -d -p "$work")
  tar -xf "$work/base.tar" -C "$copy"
  (cd "$copy" && git init -q && eval "$2" && git add -A 2>/dev/null)
  local output
  if output=$(bash "$root/scripts/check-rules.sh" "$copy" 2>&1); then
    echo "NICHT ERKANNT: $1"; return 1
  elif ! grep -qF "$1" <<< "$output"; then
    echo "FALSCHER GRUND für '$1': $output"; return 1
  else
    echo "erkannt: $1"
  fi
}

# Jeder Fall hat seine eigene Kopie, deshalb laufen je 8 gleichzeitig (unter Windows sonst 1 Minute).
pids=()
collect() {
  local pid
  for pid in "${pids[@]}"; do wait "$pid" || bad=1; done
  pids=()
}
expect_failure() {
  check_case "$@" &
  pids+=("$!")
  if (( ${#pids[@]} == 8 )); then collect; fi
}

kt=src/main/kotlin/io/github/justify87/regu
expect_failure "darf :core:data nicht kennen" \
  'echo "dependencies { implementation(project(\":core:data\")) }" >> feature/tasks/build.gradle.kts'
expect_failure "domain muss reines Kotlin bleiben" \
  "echo 'import android.content.Context' >> core/domain/$kt/core/domain/Task.kt"
expect_failure "darf 'heute' nicht selbst bestimmen" \
  "echo 'val x = LocalDate.now()' >> core/domain/$kt/core/domain/Task.kt"
expect_failure "keine zerstörende Migration" \
  "echo '// .fallbackToDestructiveMigration(true)' >> core/data/$kt/core/data/ReguDatabase.kt"
expect_failure "Feste Farbwerte" \
  "echo 'val rot = Color(0xFFFF0000)' >> feature/tasks/$kt/feature/tasks/TasksNavigation.kt"
expect_failure "Versionen fest angeben" "echo 'x = \"1.+\"' >> gradle/libs.versions.toml"
expect_failure "Keine Internet-Berechtigung" \
  "echo '<!-- android.permission.INTERNET -->' >> app/src/main/AndroidManifest.xml"
expect_failure "Signierschlüssel im Repo" "touch a.p12 && git add -f a.p12"
expect_failure "Skript nicht ausführbar" "git add -A && git update-index --chmod=-x scripts/probe.sh"
expect_failure "fehlt in ARCHITECTURE.md" "echo 'include(\":feature:neu\")' >> settings.gradle.kts"
expect_failure "CLAUDE.md hat" "seq 100 >> CLAUDE.md"
expect_failure "docs/STATUS.md hat" "seq 40 >> docs/STATUS.md"
expect_failure "kein paths-Feld" "echo '# Regel' > .claude/rules/neu.md"
expect_failure "trifft keine Datei mehr" "sed -i 's#core/data/#core/weg/#' .claude/rules/data.md"
expect_failure "doppelte ID D001" "echo '| D001 | x | y |' >> DECISIONS.md"
expect_failure "Verweis auf L999" "echo 'siehe L999' >> SPEC.md"
expect_failure "Datei fehlt" "rm docs/DESIGN.md"

collect
(( bad == 0 )) && echo "Alle Prüfungen schlagen an."
exit "$bad"
