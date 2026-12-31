**Meilenstein:** M05 DOING auf dem Zweig `m05-tempo`. M04 ist in main.

**Fertig:** R8 (App 28 -> 5 MB), Startprofil, Häkchen-Form einmal für alle Karten statt je Karte,
Mess-App mit 500 Aufgaben. Tests, Lint, alle Maestro-Abläufe und `scripts/neuinstallation.sh` laufen
gegen den verkleinerten Build. Update von der alten Fassung behält die Daten.

**Offen:** Messung am OnePlus 12, nur mit Zustimmung des Nutzers. Die Fassungen liegen am PC bereit:
- `scripts/tempo.sh <Gerät> build/m05/vorher/app.apk vorher` (Stand M04, plus Meldung "Liste ist da")
- `scripts/tempo.sh <Gerät> build/m05/nachher/app.apk nachher`
- Abwechselnd messen (L023), danach beide Mess-Apps vom Handy entfernen.

**Nächster Schritt:** Messen, Nutzer schaut selbst auf Ruckeln, Werte hier und in `SPEC.md` eintragen.
