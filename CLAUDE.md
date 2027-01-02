# Regu: Arbeitsregeln

Android-App für wiederkehrende Aufgaben ohne festen Termin. Aktueller Stand und nächster Schritt:

@docs/STATUS.md

## Zusammenarbeit

- Der Nutzer ist Anwender, kein Entwickler. Auf Deutsch und in Alltagssprache erklären.
  Bei echten Weichenstellungen 2 bis 3 Optionen mit Empfehlung nennen.
- Immer nur ein Meilenstein. Danach stoppen, Ergebnis zeigen, auf Freigabe warten.
- Merge, Release und Installationen auf dem PC nur nach ausdrücklicher Freigabe.
- Merge, CI-Prüfung und Release nach größerer Arbeit gehören in eine frische Haiku-Sitzung.
  Commit und Push auf den Arbeitszweig machst du selbst.
- Nichts behaupten, was nicht geprüft ist. VERIFIED nur mit Beleg.

## Was wann lesen

Nichts auf Vorrat lesen. Regeln zu einem Modul lädt Claude Code selbst aus `.claude/rules/`,
sobald dort eine Datei gelesen wird.

| Anlass | Lesen |
|---|---|
| Meilenstein beginnen | `docs/milestones/<ID>.md`, sonst keinen anderen Meilenstein |
| Fachliche Regel unklar (Dringlichkeit, Ziele) | `SPEC.md` |
| Oberfläche gestalten | `docs/DESIGN.md` (Aussehen), `docs/DESIGN-WISSEN.md` (Bedienung) |
| Neues Modul, neue Abhängigkeit, Datenfluss | `ARCHITECTURE.md` |
| Fehler, Build-Problem, etwas klappt nicht | zuerst `LESSONS.md` nach Stichwort durchsuchen, nicht ganz lesen |
| "Warum ist das so?" oder etwas umwerfen | `DECISIONS.md` nach ID oder Stichwort durchsuchen |

## Was wann schreiben

| Ereignis | Wohin |
|---|---|
| Etwas hat nicht funktioniert und Zeit gekostet | eine Zeile in `LESSONS.md` |
| Weichenstellung getroffen | eine Zeile in `DECISIONS.md` |
| Arbeit unterbrochen oder fertig | `docs/STATUS.md` **überschreiben**, nicht anhängen |
| Regel gilt nur für einen Teil des Codes | passende Datei in `.claude/rules/`, nicht hier |

Am Ende eines Arbeitspakets den Skill `abschluss` ausführen.

## Befehle

```
scripts/check-rules.sh                                       # Architektur- und Harness-Regeln
./gradlew :feature:tasks:testDebugUnitTest                   # beim Bauen: nur das betroffene Modul
./gradlew :core:domain:test testDebugUnitTest :app:lintDebug # am Ende: alle Tests und Lint
./gradlew :app:assembleDev                                   # APK "Regu Dev"

emulator -avd regu -no-snapshot -no-metrics -crash-report-mode never  # Emulator starten (im Hintergrund)
adb -s emulator-5554 install -r app/build/outputs/apk/dev/app-dev.apk
scripts/ablaeufe.sh                                          # am Ende: sechs Maestro-Abläufe, einzelne als Dateiname dahinter
scripts/neuinstallation.sh                                   # sichern, neu installieren, einspielen
scripts/startprofil.sh                                      # Startprofil neu aufzeichnen (Emulator)
scripts/tempo.sh <Gerät> <APK> <Name>                        # Start und Scrollen messen (echtes Handy)
adb -s emulator-5554 emu kill                                # Emulator beenden
```

Bilder der Seiten (hell, dunkel, große Schrift) liegen nach den Tests in `feature/tasks/build/bilder`.
Immer `emulator-5554` angeben, damit nie das echte Handy getroffen wird.
Der Emulator steht auf Deutsch, die Maestro-Abläufe erwarten deutsche Texte.
