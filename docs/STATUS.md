**Meilenstein:** M01 bis M12 und M14 sind in `main` (M05 ohne Handy-Messung). M13 (automatische Sicherung) ist auf `m13-pause`
gebaut und geprüft, **wartet auf Abnahme und Freigabe zum Zusammenführen**.

**Als Nächstes:** nach der Abnahme M13 in `SPEC.md` auf VERIFIED setzen und zusammenführen. Danach auf Zustimmung
M16 (Pause, Tagesbeginn, neu geplant) oder M15 (Icons, fertig geplant). Die Reihenfolge entscheidet der Nutzer.

**Sicherung:** `FolderBackup` (automatisch), `FileBackup` (von Hand), Aufbau in `BackupFormat` und `SettingsFormat`.

**Einstellungen:** `UserSettings` im Modul `:core:domain`, geändert nur über `Settings.change`. Neue Zeile: dort ergänzen,
in `StoredSettings` speichern, in `SettingsScreen` zeigen.

**Farben:** Regeln in `TaskColors` (domain), Zeichnen mit `signal()` und `SignalSets` (designsystem), dazwischen `TaskPaint`
(`feature/tasks/colors`). Seite: `TaskColorsScreen`.

**Bilder am PC:** neue Seite von `PicturesTest` ableiten, Vorbild `TaskColorsPicturesTest`.

**M05 (Tempo):** aufgeschoben, bis der Nutzer selbst damit anfängt. **Nicht danach fragen.** Dann:
`scripts/tempo.sh <Gerät> build/m05/vorher/app.apk vorher`, ebenso `nachher` (neu bauen), abwechselnd (L027),
danach beide Mess-Apps vom Handy entfernen. Das Startprofil vorher neu aufzeichnen (`scripts/startprofil.sh`),
es stammt aus der Zeit vor M08.

**Termine:** Die Regel einer Aufgabe ist `Recurrence` (D035), Termine sind fest (D033).

**Aufgabenseite:** Was im Namen steht, liest `edit/NameRhythm.kt`. Neue Stichwörter kommen dort in `USUAL`.

**Erinnerungen:** noch nicht gebaut. Der Nutzer entscheidet später, getrennt von der Aufgabe.

**Ungeprüft:** echtes Handy, Vorlesehilfe (TalkBack).
