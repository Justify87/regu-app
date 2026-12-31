# Design

Wie sich Regu bedient und warum: `docs/DESIGN-WISSEN.md`.

Richtung: Grit, eigenständig umgesetzt. Nur Screenshots ansehen (GPL, siehe D006):
https://github.com/shub39/Grit/tree/master/fastlane/metadata/android/en-US/images/phoneScreenshots

## Aussehen

- Kleine Kopfzeile: Titel und kurzer Status, z. B. "3 überfällig", in einer Zeile (D028, ab M06).
- Aufgaben als farbige, vollflächige Karten mit sehr kleinem Abstand. Außen stark gerundet, innen
  kaum, sodass die Liste wie ein zusammenhängender Block wirkt.
- **Unsere Note: Die Kartenfläche selbst trägt die Dringlichkeitsfarbe.**
- Filter als Chips, die beim Auswählen ihre Form ändern. Großer, runder Plus-Knopf unten rechts.
- Dunkler, ruhiger Hintergrund, damit die Farben leuchten. Helles Theme gibt es auch.
- Verlauf später als Heatmap mit kleinen Kacheln.

## Farbe

- Grundfarben aus Material You (Farben des Handys).
- Gelb, Orange und Rot sind feste, darauf abgestimmte Signalfarben in Hell und Dunkel, Text darauf
  gut lesbar (Kontrast mindestens 4,5 zu 1).
- Farbe ist nie das einzige Signal, auf jeder Karte steht auch Text.

## Bewegung

- `MaterialExpressiveTheme` mit `MotionScheme.expressive()`, Federn statt fester Zeiten.
- Abhaken: Symbol verformt sich, kurzes haptisches Feedback, Karte wird neutral und gleitet an
  ihren neuen Platz.
- Antippen: Blatt gleitet von unten über die Liste (D027, ab M07).
- Systemeinstellung "Animationen reduzieren" beachten.

## Schrift

Eine variable Schrift mit offener Lizenz. Kandidaten: Google Sans Flex, Roboto Flex. Lizenz vor dem
Einbinden prüfen und in `LICENSES/` ablegen.
