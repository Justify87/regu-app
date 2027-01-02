---
paths:
  - "devicetest/**"
---
# Regeln für Gerätetests

- Nur für das, was der PC nicht zeigen kann: Dateiauswahl von Android, Neuinstallation, echter Neustart, verkleinerte App, Tastatur.
- Start immer über `scripts/geraetetest.sh`. Es baut die App aus dem aktuellen Stand, nie gegen eine alte prüfen.
- Jeder Test beginnt mit `openEmpty()`, hängt von keinem anderen ab und räumt nur seine eigenen Dateien weg.
- Bedient wird über sichtbaren Text mit den Funktionen aus `Phone`. Keine Koordinaten, keine festen Wartezeiten im Test.
- Neuer Test: dreimal hintereinander grün, dazu einen echten Fehler in die App einbauen, den er finden muss. Danach zurücksetzen.
