**Meilenstein:** M01 bis M11 sind in `main` (M05 ohne Handy-Messung).

**Abgenommen:** M14 (schneller testen), Zweig `m14-schneller-testen`, Merge nach `main` ist freigegeben.
Danach M12 (Farben der Aufgaben, `docs/milestones/M12.md`). Entwurf zu M12 mit Begründung: https://claude.ai/artifact/XrfWDt4geh7Fn58K18bG2q, lokal `build/einstellungen/index.html`.

**Einstellungen:** `UserSettings` im Modul `:core:domain`, geändert nur über `Settings.change`. Neue Zeile: dort ergänzen,
in `StoredSettings` speichern, in `SettingsScreen` zeigen.

**M05 (Tempo):** aufgeschoben, bis der Nutzer selbst damit anfängt. **Nicht danach fragen.** Dann:
`scripts/tempo.sh <Gerät> build/m05/vorher/app.apk vorher`, ebenso `nachher` (neu bauen), abwechselnd (L027),
danach beide Mess-Apps vom Handy entfernen. Das Startprofil vorher neu aufzeichnen (`scripts/startprofil.sh`),
es stammt aus der Zeit vor M08.

**Termine:** Die Regel einer Aufgabe ist `Recurrence` (D035), Termine sind fest (D033).

**Aufgabenseite:** Was im Namen steht, liest `edit/NameRhythm.kt`. Neue Stichwörter kommen dort in `USUAL`.

**Erinnerungen:** noch nicht gebaut. Der Nutzer entscheidet später, getrennt von der Aufgabe.

**Ungeprüft:** echtes Handy, Vorlesehilfe (TalkBack).

**Nächster Schritt:** M14 in frischer Haiku-Sitzung nach `main` mergen, dann M12 beginnen. Dort auch Bilder für Liste und Aufgabenseite ergänzen (Vorbild `SettingsPicturesTest`).
