# Design

Wie sich Regu bedient und warum: `docs/DESIGN-WISSEN.md`.

Ausgangspunkt war Grit (nur Screenshots ansehen, GPL, siehe D006). Übernommen sind daraus (angesehen am 01.01.2027): große Überschrift
ohne Rahmen, viel Luft, runde Symbolflächen, gewählt = eckiger, ein einziger auffälliger Knopf. Seit M08 eigene Linie: **Karteikasten**.

## Aussehen

- **Registerkarten:** Kopf in der Farbe des Handys (`RegisterColors`). Die gewählte Karte und die Seite
  darunter sind ein Stück Papier, mit geschwungenem Übergang.
- **Auf der Aufgabe steht ihr Name, auf Wunsch davor ein Icon** in derselben Farbe (D047), in normaler Stärke und Lesegröße (16 sp). Rechts höchstens der
  Zähler. Keine Fälligkeit, kein Rhythmus, keine Kategorie (Nutzer, 01.01.2027).
- **Unsere Note: Die Kartenfläche selbst trägt die Dringlichkeitsfarbe.** Was nicht dringend ist, hat keine
  Fläche und steht direkt auf der Seite. Voreingestellt gibt es Farbe nur unter "Heute".
- Heute Erledigtes steht unten, mit Haken und blasserem Namen.
- Blasser Ring: nur Ausblick, hier lässt sich noch nichts abhaken.

- **Jede Seite:** blauer Kopf mit Überschrift, darunter Papier mit runden oberen Ecken. **Registerkarten nur, wo man
  zwischen mehreren wechselt** (Nutzer, 01.01.2027). Blätter von unten sind Papier ohne blauen Kopf.
- **Angaben** sind Zeilen mit Symbol im runden Farbfeld, ohne Kasten und Trennlinie. Grau heißt: noch leer.
- **Einstellungen:** Zusammengehöriges liegt auf einer ruhigen Fläche (`GroupShape`, `RegisterColors.group`) mit Überschrift in
  16 sp. Der Stand steht unter dem Namen, bei Ja oder Nein genügt der Schalter. Alles gilt sofort.
- **Farbseite:** Vorschau im Kopf, sie bleibt auch über einem offenen Blatt sichtbar. Gestrichelt umrandet heißt: ohne Farbe.
- **Pause:** Kalender direkt auf der Seite, die Tage als Band in der Farbe des Kopfes, erster und letzter kräftig.
- **Icons:** einfarbig auf und bei Aufgaben, auch im Stil "Bunt". Farbe (`SoftColor`) nur an Kategorien. Trägt an einem Tag eine
  Aufgabe ein Icon, rücken alle Namen gleich weit ein. Auswahl, Kategorie und Stil sind eigene Seiten, keine Blätter.
- **Gewählt:** Knöpfe wie "Alle" im Filter, Listenzeilen in der Farbe des Kopfes mit Haken.

## Farbe

- Grundfarben aus Material You (Farben des Handys). Wer will, wählt dafür Türkis, Grün, Violett oder Grau (D040).
- Aufgabenfarben stellt der Nutzer ein, voreingestellt Gelb, Orange, Rot (`SignalSets`). Gezeichnet werden sie nur über `signal()`:
  im Dunkeln etwas satter, Schrift darauf immer mindestens 4,5 zu 1. Nie eine Aufgabenfarbe daran vorbei verwenden.
- Farbe ist nie das einzige Signal: Überfälliges trägt den Zähler, heute Fälliges steht unter "Heute".

## Bewegung

- `MaterialExpressiveTheme` mit `MotionScheme.expressive()`, Federn statt fester Zeiten.
- Abhaken: Symbol verformt sich, kurzes haptisches Feedback, Karte wird neutral und gleitet nach unten.
- Plus: Die Seite wächst aus dem Knopf heraus. Auswahlblätter gleiten von unten ins Bild (D037).
- Tage wechseln per Tipp oder Wischen.
- Systemeinstellung "Animationen reduzieren" beachten.

## Schrift

Google Sans Flex, überall dieselbe Breite, nur zwei Stärken: normal zum Lesen, mittel für Titel und Knöpfe
(D019, D031). Auf einer Seite höchstens zwei Größen: 22 sp für die Überschrift, 16 sp für alles andere. Keine breiten oder fetten Sonderschnitte.
