**Meilenstein:** M08 (Tage als Registerkarten) auf Zweig `m08-tage`, aufgebaut auf `m05-tempo`.
Umgesetzt, Abnahme durch den Nutzer offen. Weitere Überarbeitung der Oberfläche ist angekündigt.

**M05 (Tempo):** aufgeschoben, bis der Nutzer selbst damit anfängt. **Nicht danach fragen.** Dann:
`scripts/tempo.sh <Gerät> build/m05/vorher/app.apk vorher`, ebenso `nachher` (neu bauen), abwechselnd (L027),
danach beide Mess-Apps vom Handy entfernen. Das Startprofil vorher neu aufzeichnen (`scripts/startprofil.sh`),
es stammt aus der Zeit vor M08.

**Wichtig:** Robolectric-Tests liefen bis M07 nie (L028). Seit M08 laufen sie wirklich.

**Takt:** Termine sind fest (D033). Monate zählen weiter als 30 Tage (D017), sie wandern also im Kalender.

**Nächster Schritt:** Rückmeldung zu M08 einarbeiten.
