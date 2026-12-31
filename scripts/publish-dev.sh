#!/usr/bin/env bash
# Ersetzt die APK im fortlaufenden Vorab-Release "Regu Dev" (siehe D012 in DECISIONS.md).
set -euo pipefail

tag="dev"
apk="$(dirname "$1")/regu-dev.apk"
cp "$1" "$apk"
notes="Build $GITHUB_RUN_NUMBER vom $(TZ=Europe/Berlin date '+%d.%m.%Y, %H:%M Uhr'), Zweig $GITHUB_REF_NAME, Stand ${GITHUB_SHA:0:7}"
repo=(--repo "$GITHUB_REPOSITORY")

existing=$(gh api "repos/$GITHUB_REPOSITORY/releases?per_page=100" \
  --jq "[.[] | select(.tag_name == \"$tag\" and (.draft | not))] | first | .id // empty")

if [[ -n "$existing" ]]; then
  gh api -X PATCH "repos/$GITHUB_REPOSITORY/git/refs/tags/$tag" -f sha="$GITHUB_SHA" -F force=true --silent
  gh release upload "$tag" "$apk" "${repo[@]}" --clobber
  gh release edit "$tag" "${repo[@]}" --notes "$notes" --prerelease
else
  gh release create "$tag" "$apk" "${repo[@]}" --target "$GITHUB_SHA" --prerelease \
    --title "Regu Dev" --notes "$notes"
fi
