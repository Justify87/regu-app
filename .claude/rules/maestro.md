---
paths:
  - ".maestro/**"
---
# Regeln für Maestro-Abläufe

Die vier Abläufe bleiben (D064). Dateiauswahl, Neuinstallation und Neustart mit Sicherung prüft `devicetest/`.

- Verhalten und Aussehen prüft der PC (`app/src/test`, D042). Ein neuer Ablauf nur für das, was dort nicht geht:
  echter Neustart, verkleinerte App, Dateiauswahl, Tastatur.
- `appId` ist immer `io.github.justify87.regu.dev`. Vorher die aktuelle APK installieren, sonst
  prüft der Ablauf alten Code.
- Jeder Ablauf beginnt mit `launchApp` und `clearState: true` und hängt von keinem anderen ab.
- Elemente über den sichtbaren Text ansprechen, nicht über Koordinaten.
- App ganz beenden: `stopApp`, dann `launchApp` mit `clearState: false`.
- Texte in `assertVisible` sind reguläre Ausdrücke und müssen den ganzen Text treffen: `"Noch keine.*"`.
- Keine festen Wartezeiten. `assertVisible` wartet selbst.
- Screenshots mit `takeScreenshot`, Ausgabe nach `build/maestro` (nicht im Repo).
- Neuer Ablauf: einmal grün, dazu eine Gegenprobe, die scheitern muss. Vorlage steht oben in
  `alltag.yaml`. Zweimal grün nur, wenn der Ablauf schon einmal grundlos gescheitert ist.
- Vor `inputText` auf der frisch geöffneten Seite `waitForAnimationToEnd` (L030).
