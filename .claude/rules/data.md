---
paths:
  - "core/data/**"
---
# Regeln für :core:data

- Room 3 heißt `androidx.room3.*`, nicht `androidx.room.*`. Beispiele im Netz meinen meist Room 2.
- Nach außen sichtbar ist nur, was `DataBindings` anbietet. Entity, Dao und Datenbank bleiben `internal`.
- Tabellen ändern: Version erhöhen, Migration schreiben, Migration mit echten alten Daten testen,
  neue Datei in `schemas/` einchecken. Alte Schemadateien nie ändern.
- **In der Werkstatt** darf sich eine Version, die noch nicht in `main` ist, samt ihrer Schemadatei beliebig ändern. Die Migration
  entsteht einmal beim Absichern. Passen die Daten nicht mehr, dem Nutzer sagen, dass er "Regu Probe" vorher löschen muss.
- Nie `fallbackToDestructiveMigration`. Die Daten des Nutzers sind wichtiger als ein bequemer Build.
- Keine Alpha-Bibliotheken in diesem Modul.
