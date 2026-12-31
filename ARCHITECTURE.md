# Architektur

## Module

| Modul | Aufgabe | Darf kennen |
|---|---|---|
| `:app` | Start, Navigation, Zusammenbau (Metro-Graph) | alle |
| `:core:domain` | Reines Kotlin: Modelle, Regeln, Schnittstellen | nichts |
| `:core:data` | Room-Datenbank, setzt die Schnittstellen um | `:core:domain` |
| `:core:designsystem` | Theme und eigene Bausteine | nichts |
| `:feature:tasks` | Bildschirme rund um Aufgaben | `:core:domain`, `:core:designsystem` |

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
| `release` | `io.github.justify87.regu` | noch keiner | erste echte Version |

## CI

`.github/workflows/build.yml`: Regeln, Tests, Lint, APK bauen, APK prüfen (Signatur, kein
Internet), Vorab-Release `dev` ersetzen. Läuft bei jedem Push auf jeden Zweig.
