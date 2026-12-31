#!/usr/bin/env bash
# Prüft die fertige APK: gültig signiert und ohne Internet-Berechtigung.
set -euo pipefail

apk="$1"
tools=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 | sort -V | tail -1)

"$tools/apksigner" verify --print-certs "$apk"

permissions=$("$tools/aapt2" dump permissions "$apk")
echo "$permissions"
if grep -q "android.permission.INTERNET" <<< "$permissions"; then
  echo "::error::Die App verlangt Internetzugriff. Das ist nicht erlaubt (SPEC.md)."
  exit 1
fi
