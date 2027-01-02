---
paths:
  - "core/designsystem/**"
  - "feature/**"
  - "app/src/**"
---
# Regeln für die Oberfläche

- Aufbau je Bildschirm: `XyzRoute` (holt das ViewModel) und `XyzScreen(state, onAction)` ohne
  ViewModel, damit er sich allein testen lässt.
- Ein `UiState` je Bildschirm, Aktionen als `sealed interface`, eine Funktion `onAction`.
- Farben, Formen und Bewegungen nur aus `:core:designsystem`. Keine festen Farbwerte in Features.
- Compose Styles API nicht verwenden, sie wird gerade umgebaut.
- Texte immer in `strings.xml`, mit dem Modul als Vorsilbe (`tasks_...`).
- Inhalt darf nicht unter Statusleiste, Navigationsleiste oder Tastatur liegen.
- Bedienelemente mindestens 48 dp groß, Symbole ohne Text mit `contentDescription`.
- Neue Seite: Bilder von `PicturesTest` ableiten und auch dunkel ansehen (L031). Weitere Oberflächentests erst beim Absichern.
- Vor dem Gestalten `docs/DESIGN.md` lesen.
