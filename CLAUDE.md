# Regu: Arbeitsregeln

Android-App für wiederkehrende Aufgaben ohne festen Termin. Was gebaut wird, steht in `SPEC.md`,
warum etwas so ist, in `DECISIONS.md`. Lies nur, was die aktuelle Aufgabe braucht.

## Zusammenarbeit

- Der Nutzer ist Anwender, kein Entwickler. Auf Deutsch und in Alltagssprache erklären.
  Bei echten Weichenstellungen 2 bis 3 Optionen mit Empfehlung nennen.
- Immer nur ein Meilenstein. Danach stoppen, Ergebnis zeigen, auf Freigabe warten.
- Merge und Release nur nach ausdrücklicher Freigabe.
- Routine mit Git und GitHub nach größerer Arbeit gehört in eine frische Haiku-Sitzung.
  Dafür einen kurzen Übergabetext schreiben (Repo, PR-Nummer, Stand).
- Meilensteine erst mit Beleg auf VERIFIED setzen.

## Aufbau

| Modul | Aufgabe |
|---|---|
| `:app` | Start, Navigation, Zusammenbau (Metro-Graph) |
| `:core:domain` | Reines Kotlin: Modelle, Regeln, Schnittstellen |
| `:core:data` | Room-Datenbank, setzt die Schnittstellen um |
| `:core:designsystem` | Theme und eigene Bausteine |
| `:feature:tasks` | Bildschirme rund um Aufgaben |
| `build-logic` | Gemeinsame Build-Regeln (`regu.*`-Plugins) |

- Abhängigkeiten zeigen nach innen zu `:core:domain`. Features kennen weder `:core:data` noch
  andere Features. Muss ein neues Feature ein anderes ändern, stimmt der Schnitt nicht: melden.
- Datenfluss: Datenbank -> Repository -> ViewModel -> ein `UiState` je Bildschirm -> Oberfläche.
  Zurück nur über benannte `Action`s an `onAction`.
- Neues Feature: Modul mit `id("regu.android.feature")`, in `settings.gradle.kts` eintragen,
  seine Einträge in `ReguNavigation.kt` aufrufen.

## Technikregeln

- Versionen nur in `gradle/libs.versions.toml`, fest, ohne `+`. Neue Bibliothek nur, wenn der
  aktuelle Meilenstein sie braucht.
- Alpha-Bibliotheken nur gekapselt in `:core:designsystem`, nie in `:core:domain` oder im
  Datenbankschema. Vorher prüfen, ob sie andere Bibliotheken auf Alpha mitziehen (siehe D005).
- Compose Styles API nicht verwenden.
- Keine Internet-Berechtigung. Die CI prüft das.
- Schemaänderung: Datenbankversion erhöhen, Migration schreiben und testen. Dateien in
  `core/data/schemas` einchecken. Nie `fallbackToDestructiveMigration`.
- Signierschlüssel nie ins Repo.
- Aus GPL-Projekten (Grit, Tomato, VerveDo, android-turnus) keine Kotlin-Dateien öffnen.

## Befehle

```
./gradlew :core:domain:test testDebugUnitTest :app:lintDebug   # Tests und Prüfungen
./gradlew :app:assembleDev                   # APK "Regu Dev"
```

Bei Fehler 429 von Maven Central in Cloud-Sitzungen: Googles Spiegel
`https://maven-central.storage-download.googleapis.com/maven2` lokal in `~/.gradle/init.d` eintragen.
