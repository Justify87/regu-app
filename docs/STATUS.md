**Meilenstein:** M01 bis M16 sind abgenommen und in `main` (M05 ohne Handy-Messung). **M18 läuft** (`docs/milestones/M18.md`),
Zweig `m18-werkstatt`. Schritt 1 ("Regu Probe", `scripts/probe.sh`) ist gebaut. Die App geht als Datei im Chat an den Nutzer (`SendUserFile`), nie per ADB aufs Handy.

**Als Nächstes:** M18 Schritt 2 (Arbeitsregeln). Nach M18 auf Zustimmung M17 (Testmodus, `docs/milestones/M17.md`, fertig geplant).

**Icons:** Katalog `Motifs.kt` und Suche `IconSearch.kt` (domain), Zeichnungen `MotifDrawing` und `SoftColor` (designsystem), Seiten in
`feature/tasks/icons`. Aussehen der Kategorien steht je Name in `TaskRepository.looks`, geändert wird es nur über `TaskUndo.changeCategory`.

**Pause:** Regeln in `Pause.kt` (domain), gerechnet in `planFrom`, `urgencyOn`, `missedOn` und beim Abhaken in `TaskDao.complete`.
Gespeichert bleibt der alte Termin (D051). Wer `dueOn` zeigt, muss vorher `afterPauses` anwenden. Seite: `pause/PauseScreen.kt`.

**Tagesbeginn:** `SystemToday` (data). Alle Seiten fragen `Today`.

**Sicherung:** `FolderBackup` (automatisch), `FileBackup` (von Hand), Aufbau in `BackupFormat` und `SettingsFormat`.

**Einstellungen:** `UserSettings` im Modul `:core:domain`, geändert nur über `Settings.change`. Neue Zeile: dort ergänzen,
in `StoredSettings` speichern, in `SettingsScreen` zeigen.

**Farben:** Regeln in `TaskColors` (domain), Zeichnen mit `signal()` und `SignalSets` (designsystem), dazwischen `TaskPaint`
(`feature/tasks/colors`). Seite: `TaskColorsScreen`. **Bilder am PC:** neue Seite von `PicturesTest` ableiten.

**M05 (Tempo):** aufgeschoben, bis der Nutzer selbst damit anfängt. **Nicht danach fragen.** Dann:
`scripts/tempo.sh <Gerät> build/m05/vorher/app.apk vorher`, ebenso `nachher` (neu bauen), abwechselnd (L027),
danach beide Mess-Apps vom Handy entfernen. Das Startprofil vorher neu aufzeichnen (`scripts/startprofil.sh`).

**Termine und Namen:** Regel einer Aufgabe ist `Recurrence` (D035), Termine sind fest (D033). Was im Namen steht, liest `edit/NameRhythm.kt`.

**Erinnerungen:** noch nicht gebaut. Der Nutzer entscheidet später, getrennt von der Aufgabe.

**Ungeprüft:** echtes Handy, Vorlesehilfe (TalkBack).
