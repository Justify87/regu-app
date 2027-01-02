#!/usr/bin/env bash
# Für die CI: Gibt "ja" aus, wenn genau derselbe Inhalt schon in einem grünen Lauf geprüft wurde. Das ist nach einem Merge
# der Normalfall. Verglichen wird der ganze Dateistand, nicht die Commit-Nummer. Hat sich main inzwischen anders
# weiterbewegt, ist der Inhalt neu und alles wird geprüft. Im Zweifel "nein". Braucht die ganze Git-Geschichte.
# Aufruf: scripts/schon-gruen.sh [Commit]   ohne Angabe HEAD
set -uo pipefail

tree=$(git rev-parse --verify --quiet "${1:-HEAD}^{tree}") || { echo nein; exit 0; }
green=$(gh run list --workflow build.yml --status success --limit 100 --json headSha --jq '.[].headSha') || green=""
while read -r sha; do
  [[ -n "$sha" ]] || continue
  if [[ "$(git rev-parse --verify --quiet "$sha^{tree}")" == "$tree" ]]; then echo ja; exit 0; fi
done <<< "$green"
echo nein
