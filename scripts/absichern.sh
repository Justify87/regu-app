#!/usr/bin/env bash
# Prüft einen eingecheckten Stand vollständig, in einer eigenen Kopie. Im Projektordner darf dabei weitergearbeitet werden.
# Mergt nie selbst: Der Merge ist ein eigener Befehl, den Haiku nach "GRÜN" ausführt (Skill "absichern").
# Aufruf: scripts/absichern.sh <Zweig>                nur prüfen: Regeln, alle PC-Tests, Lint, CI
#         scripts/absichern.sh <Zweig> "<PR-Titel>"   danach den Pull-Request anlegen, falls es noch keinen gibt
# Ausgabe ist kurz: "GRÜN" mit dem Merge-Befehl oder "ROT" mit der Fehlerstelle.
set -uo pipefail
cd "$(dirname "$0")/.."

branch="$1" title="${2:-}"
copy=build/absichern
log="$PWD/build/absichern.log"
red() { echo "ROT: $1"; exit 1; }

[[ "$branch" != main ]] || red "main wird nicht abgesichert, nur Arbeitszweige."
sha=$(git rev-parse --verify --quiet "refs/heads/$branch") || red "Zweig $branch gibt es nicht."
mkdir -p build

# --- Eigene Kopie, sonst stören sich zwei Gradle-Aufrufe (L014). Sie bleibt liegen, damit der nächste Lauf schnell ist.
git worktree prune
if [[ -e "$copy/.git" ]]; then
  git -C "$copy" checkout -q --force --detach "$sha" || red "Kopie $copy lässt sich nicht umstellen."
else
  git worktree add -q --detach "$copy" "$sha" || red "Kopie $copy lässt sich nicht anlegen."
fi

# --- Am PC
(cd "$copy" && scripts/check-rules.sh) > "$log" 2>&1 || { cat "$log"; red "Regeln verletzt."; }
if ! (cd "$copy" && ./gradlew :core:domain:test testDebugUnitTest :app:lintDebug --continue --console=plain) > "$log" 2>&1; then
  grep -E '^e: |FAILED$|^Lint found|: Error: ' "$log" | sort -u | head -20
  red "Tests oder Lint am PC. Alles steht in build/absichern.log"
fi
echo "PC: alle Tests und Lint grün."

# --- CI
git push -q -u origin "$sha:refs/heads/$branch" 2> "$log" || { tail -5 "$log"; red "Hochladen gescheitert."; }
run=""
for _ in {1..30}; do
  run=$(gh run list --workflow build.yml --commit "$sha" --limit 1 --json databaseId --jq '.[0].databaseId // empty')
  [[ -n "$run" ]] && break
  sleep 4
done
[[ -n "$run" ]] || red "Für $sha ist kein CI-Lauf entstanden."
if ! gh run watch "$run" --exit-status --interval 15 > /dev/null 2>&1; then
  gh run view "$run" --log-failed 2> /dev/null | grep -E 'e: |FAILED|FEHLER|##\[error\]' | cut -f3- | head -20
  red "CI-Lauf $run ist nicht grün."
fi
echo "CI: grün (Lauf $run)."

# Die Sicherheitskopie der Werkstatt ist überflüssig, sobald alles daraus im geprüften Stand steckt.
if git fetch -q origin "werkstatt/$branch" 2> /dev/null && git merge-base --is-ancestor FETCH_HEAD "$sha"; then
  git push -q origin --delete "werkstatt/$branch" 2> /dev/null || true
fi

# --- Pull-Request
if [[ -z "$title" ]]; then echo "GRÜN: $branch, $sha. Kein Pull-Request gewünscht."; exit 0; fi
pr=$(gh pr list --head "$branch" --state open --json number --jq '.[0].number // empty')
if [[ -z "$pr" ]]; then
  body=$(git log --format='- %s' "origin/main..$sha"; printf '\nAlle PC-Tests, Lint und CI grün.\n\n🤖 Generated with [Claude Code](https://claude.com/claude-code)\n')
  gh pr create --base main --head "$branch" --title "$title" --body "$body" > "$log" 2>&1 || { tail -5 "$log"; red "Pull-Request lässt sich nicht anlegen."; }
  pr=$(gh pr list --head "$branch" --state open --json number --jq '.[0].number')
fi
echo "GRÜN: PR $pr. Merge-Befehl:"
echo "gh pr merge $pr --merge --match-head-commit $sha"
