# Regu: Arbeitsregeln

Android-App für wiederkehrende Aufgaben ohne festen Termin. Aktueller Stand und nächster Schritt:

@docs/STATUS.md

## Zusammenarbeit

- Der Nutzer ist Anwender, kein Entwickler. Auf Deutsch und in Alltagssprache erklären.
  Bei echten Weichenstellungen 2 bis 3 Optionen mit Empfehlung nennen.
- "Passt so" gibt ein Feature samt Merge frei. Eine Version herausgeben und Installationen auf dem PC
  brauchen eine eigene Freigabe.
- Alles mit Nachdenken hier, reine Befehle (voller Prüflauf, CI, Merge) in einer kleinen Haiku-Sitzung.
  Die startest du selbst.
- Größeres Feature beginnen: dem Nutzer eine frische Hauptsitzung vorschlagen, das schont sein Limit.
- Nichts behaupten, was nicht geprüft ist. VERIFIED nur mit Beleg.

## Drei Stufen

**1. Werkstatt**, bei jeder Änderung. Ziel: nach 5 bis 10 Minuten hat der Nutzer etwas zum Ausprobieren.
- Den kleinsten sichtbaren Schritt bauen, dann stoppen. Mehrere Schritte nie ohne Zwischenstand aneinanderhängen.
- Bei offenen Gestaltungsfragen zuerst 2 bis 3 Bilder zeigen.
- `scripts/probe.sh` mit den betroffenen Tests, Bilder geänderter Seiten ansehen (auch dunkel), Datei aus
  `build/probe` mit `SendUserFile` schicken. Dazu sagen, was neu ist und was noch nicht abgesichert ist.
- Sofort getestet wird nur, was man beim Ausprobieren nicht sieht: Terminregeln und drohender Datenverlust.
- Kein voller Testlauf, kein Lint, kein Emulator, keine Unterlagen. Zwischenstände committen
  und mit `git push origin HEAD:refs/heads/werkstatt/<Zweig>` aufbewahren, das löst keine Prüfung aus.

**2. Absichern**, wenn der Nutzer "passt so" sagt: Skill `absichern`. Der Nutzer wartet nicht darauf.

**3. Version**, nur auf ausdrücklichen Wunsch: Skill `version`.

Meilensteine gibt es nur für größere Vorhaben. Ihr Plan nennt Schritte, nach denen der Nutzer jeweils etwas sieht.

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
| Feature abgesichert oder Sitzung endet | `docs/STATUS.md` **überschreiben**, nicht anhängen |
| Regel gilt nur für einen Teil des Codes | passende Datei in `.claude/rules/`, nicht hier |

## Befehle

```
scripts/probe.sh :feature:tasks:testDebugUnitTest --tests '*.list.*'  # Werkstatt: Tests und "Regu Probe" als Datei
scripts/absichern.sh <Zweig> "<PR-Titel>"                    # Absichern: alles prüfen, in eigener Kopie (Haiku)
scripts/check-rules.sh                                       # Architektur- und Harness-Regeln

emulator -avd regu -no-window -no-snapshot -no-metrics -crash-report-mode never  # Emulator im Hintergrund, mit Fenster viel langsamer
scripts/geraetetest.sh                                       # Ende des Arbeitstags: Gerätetests, baut und installiert selbst
./gradlew :app:assembleDev                                   # vor den Abläufen: "Regu Dev" bauen und installieren
adb -s emulator-5554 install -r app/build/outputs/apk/dev/app-dev.apk
scripts/ablaeufe.sh                                          # Ende des Arbeitstags: Abläufe im Emulator ("Regu Dev")
scripts/startprofil.sh                                       # Version: Startprofil neu aufzeichnen (Emulator)
scripts/tempo.sh <Gerät> <APK> <Name>                        # Start und Scrollen messen (echtes Handy)
adb -s emulator-5554 emu kill                                # Emulator beenden
```

Bilder der Seiten (hell, dunkel, große Schrift) liegen nach den Tests in `feature/tasks/build/bilder`.
Nie per ADB aufs Handy des Nutzers (D061). Immer `emulator-5554` angeben.
Der Emulator steht auf Deutsch, die Maestro-Abläufe erwarten deutsche Texte.
