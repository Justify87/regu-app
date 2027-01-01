#!/usr/bin/env bash
# Für die CI: Gibt "ja" aus, wenn sich seit dem letzten grün geprüften Stand nur .md-Dateien geändert haben.
# Verglichen wird mit dem letzten grünen Lauf, nicht mit dem letzten Push. Sonst würde ein Text nach
# einem gescheiterten oder abgebrochenen Lauf ungeprüften Code grün aussehen lassen.
# Im Zweifel "nein", dann wird alles geprüft und gebaut. Braucht die ganze Git-Geschichte.
set -uo pipefail

green=$(gh run list --workflow build.yml --status success --limit 100 --json headSha --jq '.[].headSha') || green=""
while read -r sha; do
  [[ -n "$sha" ]] || continue
  git merge-base --is-ancestor "$sha" HEAD 2>/dev/null || continue
  if git diff --quiet "$sha" HEAD -- . ':(exclude,glob)**/*.md'; then echo ja; else echo nein; fi
  exit 0
done <<< "$green"
echo nein
