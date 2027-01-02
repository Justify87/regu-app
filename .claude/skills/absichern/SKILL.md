---
name: absichern
description: Sichert ein ausprobiertes Feature in Regu ab und bringt es nach main. Verwenden, wenn der Nutzer "passt so", "abgenommen", "sichere ab" oder "Abschluss" sagt.
---
# Absichern

"Passt so" gibt auch den Merge frei (D060). Nicht noch einmal fragen.

## Hier in der Hauptsitzung

1. **Fehlende Tests schreiben.** Für das, was geblieben ist, nicht für verworfene Versuche. Gegenprobe (Fehler einbauen,
   Test muss rot werden) nur bei Terminregeln, Daten und Gerätetests.
2. **Speicher geändert?** Jetzt die eine Migration mit Test und neuer Schemadatei (`.claude/rules/data.md`).
3. **Bilder** der geänderten Seiten hell, dunkel und mit 200 % Schrift ansehen.
4. **Unterlagen, knapp:** `docs/STATUS.md` überschreiben (höchstens 30 Zeilen). Nur wenn es etwas gibt: eine Zeile in
   `DECISIONS.md` oder `LESSONS.md`. Meilenstein fertig: in `SPEC.md` nur `VERIFIED (Datum, vom Nutzer abgenommen)`.
5. **Commit** auf den Arbeitszweig. Die volle Prüfung nicht hier laufen lassen.
6. **Haiku-Sitzung selbst starten** (`start_session`: `user_asked`, `fresh`, Modell Haiku, `use_worktree: false`) mit dem Auftrag unten.
   Dem Nutzer den Link geben: Beim Merge kann dort ein Klick von ihm nötig sein.
7. **Gleich weitermachen.** Neues Feature auf neuem Zweig, abgezweigt vom eben gesicherten Commit.
   Kommt "ROT" zurück: hier beheben, committen, neue Haiku-Sitzung.

## Auftrag für Haiku

```
Regu, Ordner E:\VibeCoding\Apps\Regu, Zweig <name>. Der Nutzer hat abgenommen und den Merge freigegeben: "<Wortlaut>".
1. Im Hintergrund starten und auf das Ende warten, nicht zwischendurch nachsehen: scripts/absichern.sh <name> "<PR-Titel>"
2. Endet es mit "GRÜN": den ausgegebenen Merge-Befehl unverändert als eigenen Befehl ausführen. Sonst nichts mergen.
3. In einem Satz melden: gemergt mit PR-Nummer, oder "ROT" mit den ausgegebenen Fehlerzeilen.
Nichts lesen, reparieren, ändern oder wiederholen. Keine Dateien bearbeiten, keinen Zweig wechseln.
```

## Am Ende des Arbeitstags

Einmal der Emulator-Lauf für alles Neue (`scripts/geraetetest.sh`, dann `scripts/ablaeufe.sh`), ebenfalls durch Haiku. Dabei auch
nachsehen, ob der letzte Lauf auf `main` grün ist (`gh run list --branch main --limit 1`), denn darauf wartet sonst niemand. Sofort nach dem Absichern nur, wenn
Speicher, Sicherung oder Start der App geändert wurden.
