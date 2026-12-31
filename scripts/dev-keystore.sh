#!/usr/bin/env bash
# Holt den temporären Dev-Schlüssel aus dem jüngsten Lauf, der ihn aufbewahrt hat.
# Nur wenn es nachweislich keinen gibt, entsteht ein neuer. Ein Fehler beim Abruf bricht ab,
# denn ein stillschweigend neuer Schlüssel würde Updates auf dem Handy verhindern.
set -euo pipefail

target="$1"

artifact_id=$(gh api "repos/$GITHUB_REPOSITORY/actions/artifacts?name=regu-dev-key&per_page=100" \
  --jq '[.artifacts[] | select(.expired | not)] | sort_by(.created_at) | last | .id // empty')

if [[ -n "$artifact_id" ]]; then
  gh api "repos/$GITHUB_REPOSITORY/actions/artifacts/$artifact_id/zip" > "$target.zip"
  unzip -p "$target.zip" regu-dev.p12 > "$target"
  rm "$target.zip"
  echo "Vorhandener Dev-Schlüssel wird weiterverwendet."
else
  # Das Passwort ist kein Geheimnis. Geschützt ist der Schlüssel dadurch, dass das Repo privat ist.
  keytool -genkeypair -keystore "$target" -storetype PKCS12 -storepass regu-dev \
    -alias regu-dev -keyalg RSA -keysize 3072 -validity 3650 -dname "CN=Regu Dev"
  echo "::warning::Neuer Dev-Schlüssel erzeugt. Eine ältere Regu-Dev-Version muss vor der Installation deinstalliert werden."
fi

keytool -list -keystore "$target" -storepass regu-dev -alias regu-dev
