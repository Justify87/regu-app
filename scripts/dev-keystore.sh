#!/usr/bin/env bash
# Holt den temporären Dev-Schlüssel aus dem Release-Entwurf (siehe D009 in DECISIONS.md).
# Nur wenn es nachweislich keinen Entwurf gibt, entsteht ein neuer. Jeder andere Fehler bricht ab,
# denn ein stillschweigend neuer Schlüssel würde Updates auf dem Handy verhindern.
set -euo pipefail

target="$1"
name="regu-dev.p12"
title="Dev-Schlüssel (nicht löschen)"

release_id=$(gh api "repos/$GITHUB_REPOSITORY/releases?per_page=100" \
  --jq "[.[] | select(.draft and .name == \"$title\")] | first | .id // empty")

if [[ -n "$release_id" ]]; then
  asset_id=$(gh api "repos/$GITHUB_REPOSITORY/releases/$release_id/assets" \
    --jq ".[] | select(.name == \"$name\") | .id")
  if [[ -z "$asset_id" ]]; then
    echo "::error::Der Entwurf \"$title\" enthält keinen Schlüssel."
    exit 1
  fi
  gh api -H "Accept: application/octet-stream" \
    "repos/$GITHUB_REPOSITORY/releases/assets/$asset_id" > "$target"
  echo "Vorhandener Dev-Schlüssel wird weiterverwendet."
else
  # Das Passwort ist kein Geheimnis. Geschützt ist der Schlüssel dadurch, dass nur Personen mit Schreibrecht den Entwurf sehen.
  keytool -genkeypair -keystore "$target" -storetype PKCS12 -storepass regu-dev \
    -alias regu-dev -keyalg RSA -keysize 3072 -validity 3650 -dname "CN=Regu Dev"
  gh release create dev-key "$target#$name" --repo "$GITHUB_REPOSITORY" --draft --title "$title" \
    --notes "Temporärer Signierschlüssel für Regu Dev. Nicht veröffentlichen, nicht löschen."
  echo "::warning::Neuer Dev-Schlüssel erzeugt. Eine ältere Regu-Dev-Version muss vor der Installation deinstalliert werden."
fi

keytool -list -keystore "$target" -storepass regu-dev -alias regu-dev
