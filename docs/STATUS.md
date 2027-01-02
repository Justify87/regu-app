**Meilenstein:** M01 bis M14 sind abgenommen (M05 ohne Handy-Messung). M13 (automatische Sicherung) kommt mit dem
Pull-Request von `m13-pause` nach `main`, Freigabe erteilt am 02.01.2027.

**Als Nächstes:** auf Zustimmung M16 (Pause, Tagesbeginn, `docs/milestones/M16.md`, neu geplant) oder M15 (Icons,
`docs/milestones/M15.md`, fertig geplant). Die Reihenfolge entscheidet der Nutzer.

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
