**Meilenstein:** M05 PAUSIERT auf dem Zweig `m05-tempo` (Nutzer, 31.12.2026: auf später verschoben).
M04 ist in main.

**Fertig:** R8 (App 28 -> 5 MB), Startprofil, Häkchen-Form einmal für alle Karten, Mess-App mit 500
Aufgaben. Tests, Lint, alle Maestro-Abläufe und `scripts/neuinstallation.sh` grün gegen den
verkleinerten Build. Die APK "Regu Dev" auf GitHub enthält diesen Stand.

**Offen für M05:** Messung am OnePlus 12, nur mit Zustimmung des Nutzers:
- `scripts/tempo.sh <Gerät> build/m05/vorher/app.apk vorher`, ebenso mit `nachher`, abwechselnd (L023).
- Fehlen die APKs, "vorher" aus Commit a4fc63e plus Mess-Variante neu bauen.
- Danach beide Mess-Apps vom Handy entfernen. Nach Umbauten der Liste das Startprofil neu aufzeichnen.

**Nächster Schritt:** Bedienung prüfen und mit dem Nutzer besprechen, auf eigenem Zweig von main.
