**Meilenstein:** M05 (Tempo) DOING auf Zweig `m05-tempo`. M07 ist in main (PR 7) und hier eingearbeitet.

**Fertig:** R8 (App 28 -> 5 MB), Startprofil neu aufgezeichnet mit Blatt und Verlauf, Häkchen-Form
einmal für alle Karten, Mess-App mit 500 Aufgaben. Tests, Lint und alle fünf Maestro-Abläufe grün
gegen den verkleinerten Build. Messung im Emulator probeweise gelaufen, dort kein Unterschied beim
Scrollen erkennbar (Emulator zählt nicht, D014, L027).

**Offen:** Messung am OnePlus 12, nur mit Zustimmung des Nutzers:
- `scripts/tempo.sh <Gerät> build/m05/vorher/app.apk vorher`, ebenso mit `nachher`, abwechselnd (L027).
- "vorher" ist M07 (ac6365f) ohne R8, Profil und Listen-Änderungen, nur lokal in `build/m05/`.
- Danach beide Mess-Apps (`...regu.benchmark`, `...regu.messung`) vom Handy entfernen.

**Bekannt:** Ein falsch nachgetragener Tag lässt sich nur über "Rückgängig" direkt danach entfernen.

**Nächster Schritt:** Handy anschließen lassen und messen, dann Sichtprüfung und Abnahme.
