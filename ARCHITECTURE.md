# Architektur

## Module

| Modul | Aufgabe | Darf kennen |
|---|---|---|
| `:app` | Start, Navigation, Zusammenbau (Metro-Graph) | alle |
| `:core:domain` | Reines Kotlin: Modelle, Regeln, Katalog und Suche der Icons, Schnittstellen | nichts |
| `:core:data` | Room-Datenbank, Sicherungsdatei, automatische Sicherung, Einstellungen (DataStore) und Kalendertag des Handys, setzt die Schnittstellen um | `:core:domain` |
| `:core:designsystem` | Theme, eigene Bausteine und die Zeichnungen der Icons | nichts |
| `:feature:tasks` | Bildschirme rund um Aufgaben, samt Einstellungen und Sicherung | `:core:domain`, `:core:designsystem` |
| `:benchmark` | Misst Start und Scrollen, erzeugt das Startprofil. Nicht Teil der App | `:app` (nur von außen) |
| `:devicetest` | Bedient die fertige App im Emulator von außen: Dateiauswahl, Neuinstallation, Neustart. Nicht Teil der App | `:app` (nur von außen) |

`build-logic` enthält die gemeinsamen Build-Regeln (`regu.*`-Plugins). `scripts/check-rules.sh`
prüft die Spalte "Darf kennen" automatisch.

## Datenfluss

```
Room -> TaskRepository (Schnittstelle in domain, Umsetzung in data)
     -> ViewModel -> ein UiState je Bildschirm -> Oberfläche
Oberfläche -> benannte Action -> onAction im ViewModel -> Repository
```

Kein zweites Muster daneben.

## Wie die Teile zusammenfinden

- **Metro** baut den `AppGraph` in `ReguApplication.kt`. Module melden sich selbst an:
  `:core:data` über `DataBindings`, ViewModels über `@ContributesIntoMap(AppScope::class)`.
- **Activity:** `MetroAppComponentFactory` erzeugt `MainActivity` mit ihren Abhängigkeiten.
- **Navigation:** Jedes Feature stellt eine Funktion wie `tasksEntries()` bereit.
  `ReguNavigation.kt` ruft sie auf. ViewModels leben so lange wie ihr Bildschirm.

## Neues Feature anlegen

1. Modul mit `id("regu.android.feature")`, in `settings.gradle.kts` eintragen.
2. NavKey und `xyzEntries()` im Modul, ein Aufruf in `ReguNavigation.kt`, Abhängigkeit in `:app`.
3. Hier in die Modultabelle eintragen.

Muss dafür ein anderes Feature geändert werden, stimmt der Schnitt nicht: dem Nutzer melden.
Module für spätere Ideen (Widget, Erinnerungen) nicht vorab leer anlegen.

## App-Varianten

| Variante | Kennung | Schlüssel | Zweck |
|---|---|---|---|
| `debug` | `io.github.justify87.regu` | lokaler Debug-Schlüssel | Tests am PC |
| `dev` | `….regu.dev`, "Regu Dev" | aus der CI (D009), lokal Debug-Schlüssel | Ausprobieren, Vorab-Release |
| `probe` | `….regu.probe`, "Regu Probe" | lokaler Debug-Schlüssel | Schnell ausprobieren, am PC gebaut, kommt als Datei im Chat. Daten dürfen gelöscht werden |
| `benchmark` | `….regu.benchmark`, "Regu Messung" | lokaler Debug-Schlüssel | Tempo messen, nur am PC gebaut |
| `release` | `io.github.justify87.regu` | noch keiner | erste echte Version |

## Emulator und Maestro

Laufen nur am PC, nicht in der CI. Der Emulator `regu` ist x86_64 mit Android 16 (API 36) in der
Auflösung des OnePlus 12 (1440 x 3168). `:devicetest` (UI Automator von Google) bedient darin die Variante
`dev` rund um Dateiauswahl, Neuinstallation und Neustart, Maestro die übrigen Wege (D064). Maestro bedient darin die Variante `dev` wie ein Nutzer, die
Abläufe liegen in `.maestro/`. `.mcp.json` bindet den MCP-Server von Maestro an, damit Claude den
Bildschirm direkt lesen kann. Werkzeuge und Daten liegen unter `E:\Android`.

## CI

`.github/workflows/build.yml`, bei jedem Push außer auf `werkstatt/...`:

- **Arbeitszweig:** Regeln, dann nebeneinander Tests mit Lint und der Bau der APK samt Prüfung (Signatur, kein Internet).
  Nur Texte geändert: nur die Regeln.
- **`main`:** War derselbe Inhalt schon grün, wird nicht noch einmal getestet. Dann "Regu Dev" bauen und das Vorab-Release `dev` ersetzen.
