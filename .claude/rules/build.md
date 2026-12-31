---
paths:
  - "**/*.gradle.kts"
  - "gradle/**"
  - "build-logic/**"
  - "gradle.properties"
---
# Regeln für den Build

- Versionen nur in `gradle/libs.versions.toml`, fest, ohne `+`.
- Neue Bibliothek nur, wenn der aktuelle Meilenstein sie braucht. DataStore 1.3.0 ist dafür
  vorgemerkt, sobald es Einstellungen gibt.
- Kotlin, KSP und Metro hängen zusammen. Vor einem Kotlin-Update die Metro-Tabelle prüfen:
  https://github.com/ZacSweers/metro/blob/main/docs/compatibility.md
- Material 3 kommt aus der Compose BOM. Alpha-Versionen ziehen die ganze App mit (L002, D005).
- Gemeinsames gehört in `build-logic`, Modul-Builds bleiben kurz.
- Scheitert eine Version: erst Ursache nennen, dann Rückfallweg. Metro -> Hilt und Room 3 -> Room 2.8.5
  nur nach Rücksprache.
