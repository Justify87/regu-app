#!/usr/bin/env bash
# Prüft, was sich an Architektur- und Harness-Regeln automatisch prüfen lässt.
set -uo pipefail
cd "${1:-$(dirname "$0")/..}" || exit 2

failed=0
fail() { echo "FEHLER: $1"; failed=1; }

# --- Architektur ---
# Erlaubte Modul-Abhängigkeiten. Features bekommen domain und designsystem über build-logic.
check_deps() { # Build-Datei, erlaubte Module als Regex
  local dep
  while read -r dep; do
    [[ -n "$dep" && ! "$dep" =~ ^($2)$ ]] && fail "$1 darf $dep nicht kennen (ARCHITECTURE.md)"
  done < <(grep -oE 'project\(":[^"]+"\)' "$1" | sed -E 's/.*"(.*)".*/\1/')
}
check_deps core/domain/build.gradle.kts "-"
check_deps core/designsystem/build.gradle.kts "-"
check_deps core/data/build.gradle.kts ":core:domain"
for f in feature/*/build.gradle.kts; do check_deps "$f" ":core:domain|:core:designsystem"; done
check_deps build-logic/src/main/kotlin/regu.android.feature.gradle.kts ":core:domain|:core:designsystem"

forbid() { # Meldung, Regex, Pfade
  local message="$1" pattern="$2" hits
  shift 2
  hits=$(grep -rnE --include='*.kt' --include='*.kts' --include='*.toml' --exclude-dir=build -- "$pattern" "$@")
  [[ -n "$hits" ]] && fail "$message"$'\n'"$hits"
}
forbid "domain muss reines Kotlin bleiben" '^import (android|androidx|dev\.zacsweers)\.' core/domain
forbid "domain darf 'heute' nicht selbst bestimmen" '(LocalDate|LocalDateTime|Instant|ZonedDateTime)\.now\(\)' core/domain/src/main
forbid "Datenverlust: keine zerstörende Migration" 'fallbackToDestructiveMigration' core app feature
forbid "Compose Styles API ist gesperrt" '^import androidx\.compose\.foundation\.style\.' core app feature
forbid "Feste Farbwerte gehören ins Designsystem" 'Color\(0x' feature app/src/main
forbid "Versionen fest angeben, ohne +" '= *"[^"]*\+"' gradle/libs.versions.toml
grep -rq 'android.permission.INTERNET' --include=AndroidManifest.xml app core feature \
  && fail "Keine Internet-Berechtigung (SPEC.md)"
[[ -n "$(git ls-files '*.p12' '*.jks' '*.keystore' 2>/dev/null)" ]] && fail "Signierschlüssel im Repo"
# Windows kennt die Markierung nicht, unter Linux startet die CI das Skript sonst nicht (L047).
plain=$(git ls-files -s 'scripts/*.sh' 2>/dev/null | grep -v '^100755' | cut -f2)
[[ -n "$plain" ]] && fail "Skript nicht ausführbar, Abhilfe: git update-index --chmod=+x <Datei>"$'\n'"$plain"

while read -r module; do
  grep -qF "\`$module\`" ARCHITECTURE.md || fail "Modul $module fehlt in ARCHITECTURE.md"
done < <(grep -oE 'include\(":[^"]+"\)' settings.gradle.kts | sed -E 's/.*"(.*)".*/\1/')

# --- Harness: klein bleiben und zusammenpassen ---
limit() { # Datei, höchstens Zeilen, Abhilfe
  local lines
  lines=$(wc -l < "$1")
  (( lines <= $2 )) || fail "$1 hat $lines Zeilen, erlaubt sind $2. $3"
}
limit CLAUDE.md 80 "Teilregeln nach .claude/rules/ verschieben."
limit docs/STATUS.md 30 "Überschreiben statt anhängen."
limit ARCHITECTURE.md 120 "Einzelheiten zu einem Modul nach .claude/rules/."
limit LESSONS.md 150 "Überholtes löschen oder nach Bereich aufteilen."
limit DECISIONS.md 150 "Lange Begründungen kürzen."
for f in .claude/rules/*.md; do limit "$f" 40 "Aufteilen oder kürzen."; done
for f in docs/milestones/*.md; do limit "$f" 60 "Kürzen."; done

# Jede Regeldatei braucht einen Pfad, der noch existiert. Sonst lädt sie nie oder immer.
for f in .claude/rules/*.md; do
  globs=$(sed -n '2,/^---$/s/^  - "\(.*\)"$/\1/p' "$f")
  [[ -z "$globs" ]] && fail "$f hat kein paths-Feld und würde immer geladen"
  while read -r glob; do
    [[ -z "$glob" ]] && continue
    [[ -n "$(git ls-files -co --exclude-standard -- ":(glob)$glob" | head -1)" ]] \
      || fail "$f: Pfad $glob trifft keine Datei mehr"
  done <<< "$globs"
done

# IDs eindeutig, Verweise gültig.
docs=(CLAUDE.md SPEC.md ARCHITECTURE.md DECISIONS.md LESSONS.md docs .claude scripts .github)
for spec in "D DECISIONS.md" "L LESSONS.md"; do
  read -r letter file <<< "$spec"
  ids=$(grep -oE "^\| $letter[0-9]{3} " "$file" | tr -d '| ')
  dup=$(sort <<< "$ids" | uniq -d)
  [[ -n "$dup" ]] && fail "$file: doppelte ID $dup"
  while read -r ref; do
    grep -qx "$ref" <<< "$ids" || fail "Verweis auf $ref, aber $file kennt ihn nicht"
  done < <(grep -rhoE --exclude=check-rules-test.sh "\b$letter[0-9]{3}\b" "${docs[@]}" | sort -u)
done
while read -r path; do
  [[ -e "$path" ]] || fail "Verweis auf $path, Datei fehlt"
done < <(grep -rhoE '`(docs/|\.claude/|scripts/)?[A-Za-z0-9_./-]+\.(md|sh)`' CLAUDE.md SPEC.md ARCHITECTURE.md docs .claude \
  | tr -d '`' | grep -vE 'SKILL\.md$' | sort -u)

(( failed == 0 )) && echo "Alle Regeln eingehalten."
exit "$failed"
