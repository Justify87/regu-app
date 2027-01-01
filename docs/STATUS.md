**Meilenstein:** M01 bis M10 sind in `main` (M05 ohne Handy-Messung).

**In Arbeit:** Konzept für mehr Einstellungen (Zweig `m11-einstellungen`), noch nichts eingebaut. Entwurf:
`build/einstellungen/index.html`, https://claude.ai/artifact/XrfWDt4geh7Fn58K18bG2q. Der Meilenstein M11 entsteht erst nach der Zustimmung.

**M05 (Tempo):** aufgeschoben, bis der Nutzer selbst damit anfängt. **Nicht danach fragen.** Dann:
`scripts/tempo.sh <Gerät> build/m05/vorher/app.apk vorher`, ebenso `nachher` (neu bauen), abwechselnd (L027),
danach beide Mess-Apps vom Handy entfernen. Das Startprofil vorher neu aufzeichnen (`scripts/startprofil.sh`),
es stammt aus der Zeit vor M08.

**Termine:** Die Regel einer Aufgabe ist `Recurrence` (D035), Termine sind fest (D033).

**Aufgabenseite:** Was im Namen steht, liest `edit/NameRhythm.kt`. Neue Stichwörter kommen dort in `USUAL`.

**Erinnerungen:** noch nicht gebaut. Der Nutzer entscheidet später, getrennt von der Aufgabe.

**Ungeprüft:** echtes Handy, Vorlesehilfe (TalkBack).

**Nächster Schritt:** Der Nutzer sieht sich den Entwurf an und sagt, was davon gebaut wird.
