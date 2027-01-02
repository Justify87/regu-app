---
paths:
  - ".github/**"
  - "scripts/**"
---
# Regeln für CI und Skripte

- Das Repo ist öffentlich: Protokolle, Releases und Artefakte kann jeder lesen.
- Der Release-Entwurf "Dev-Schlüssel (nicht löschen)" bleibt Entwurf und wird nie gelöscht (D009).
- Workflow nur bei `push` und von Hand starten, nie `pull_request_target`. Schreibrechte hat nur der Teil `regu-dev`, und der läuft nur auf `main`.
- `scripts/check-rules.sh` nicht lockern, um grün zu werden. Neue Prüfung: auch in
  `scripts/check-rules-test.sh` beweisen, dass sie anschlägt.
- `scripts/absichern.sh` mergt nie selbst. Der Merge bleibt ein eigener Befehl, damit die Nachfrage aus den Einstellungen greift.
- Kein Skript greift auf das Handy des Nutzers zu (D061), außer der Messung `scripts/tempo.sh` auf seinen Wunsch.
- Skripte müssen unter Linux und in Git Bash (Windows) laufen. Zeilenenden regelt `.gitattributes`.
