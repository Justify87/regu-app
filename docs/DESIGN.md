# Design

Wie sich Regu bedient und warum: `docs/DESIGN-WISSEN.md`.

Ausgangspunkt war Grit (nur Screenshots ansehen, GPL, siehe D006). Seit M08 eigene Linie: **Karteikasten**.

## Aussehen

- **Registerkarten:** Kopf in der Farbe des Handys (`RegisterColors`). Die gewählte Karte und die Seite
  darunter sind ein Stück Papier, mit geschwungenem Übergang.
- **Auf der Aufgabe steht nur ihr Name**, in normaler Stärke und Lesegröße (16 sp). Rechts höchstens der
  Zähler. Keine Fälligkeit, kein Rhythmus, keine Kategorie (Nutzer, 01.01.2027).
- **Unsere Note: Die Kartenfläche selbst trägt die Dringlichkeitsfarbe.** Was nicht dringend ist, hat keine
  Fläche und steht direkt auf der Seite. Farbe gibt es nur unter "Heute".
- Heute Erledigtes steht unten, mit Haken und blasserem Namen.
- Blasser Ring: nur Ausblick, hier lässt sich noch nichts abhaken.

- **Jede Seite ist Karteikasten:** blauer Kopf, eine Registerkarte mit dem Titel, darunter Papier. Das gilt auch für
  Blätter von unten und neue Seiten (Nutzer, 01.01.2027). Nichts darf wie eine fremde App aussehen.
- **Angaben** stehen auf Karten in Form und Abstand der Aufgabenkarten, in neutraler Farbe.
- **Gewählt** sieht überall gleich aus: Knöpfe wie "Alle" im Filter, Listenzeilen in der Farbe des Kopfes mit Haken.
  Einen eigenen Stil für Vorschläge gibt es nicht.

## Farbe

- Grundfarben aus Material You (Farben des Handys).
- Gelb, Orange und Rot sind feste, darauf abgestimmte Signalfarben in Hell und Dunkel, Text darauf
  gut lesbar (Kontrast mindestens 4,5 zu 1).
- Farbe ist nie das einzige Signal: Überfälliges trägt den Zähler, heute Fälliges steht unter "Heute".

## Bewegung

- `MaterialExpressiveTheme` mit `MotionScheme.expressive()`, Federn statt fester Zeiten.
- Abhaken: Symbol verformt sich, kurzes haptisches Feedback, Karte wird neutral und gleitet nach unten.
- Plus: Die Seite wächst aus dem Knopf heraus. Auswahlblätter gleiten von unten ins Bild (D037).
- Tage wechseln per Tipp oder Wischen.
- Systemeinstellung "Animationen reduzieren" beachten.

## Schrift

Google Sans Flex, überall dieselbe Breite, nur zwei Stärken: normal zum Lesen, mittel für Titel und Knöpfe
(D019, D031). Keine breiten oder fetten Sonderschnitte.
