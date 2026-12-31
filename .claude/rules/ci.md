---
paths:
  - ".github/**"
  - "scripts/**"
---
# Regeln für CI und Skripte

- Das Repo ist öffentlich: Protokolle, Releases und Artefakte kann jeder lesen.
- Der Release-Entwurf "Dev-Schlüssel (nicht löschen)" bleibt Entwurf und wird nie gelöscht (D009).
- Workflow nur bei `push` und von Hand starten, nie `pull_request_target`. Er hat Schreibrechte.
- `scripts/check-rules.sh` nicht lockern, um grün zu werden. Neue Prüfung: auch in
  `scripts/check-rules-test.sh` beweisen, dass sie anschlägt.
- Skripte müssen unter Linux und in Git Bash (Windows) laufen. Zeilenenden regelt `.gitattributes`.
