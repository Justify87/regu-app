---
paths:
  - "core/domain/**"
---
# Regeln für :core:domain

- Reines Kotlin. Keine Android-, Compose-, Room- oder Metro-Importe.
- "Heute" wird immer hereingereicht, nie im Inneren `LocalDate.now()` aufgerufen. Sonst sind
  Zeitzonen- und Mitternachtsfälle nicht testbar.
- Gerechnet wird in Kalendertagen, nicht in Stunden oder Millisekunden.
- Jede fachliche Regel bekommt sofort einen Test, auch in der Werkstatt. Testnamen auf Deutsch, als ganzer Satz.
