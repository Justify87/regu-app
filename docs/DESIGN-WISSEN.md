---
titel: Design-Wissen für Regu
zweck: Belegte Regeln zur Bedienung, dazu was der Nutzer daraus entschieden hat
stand: 2027-01-01
gilt_fuer: Oberfläche in :feature:tasks und :core:designsystem
aussehen: docs/DESIGN.md
umsetzung: [docs/milestones/M06.md, docs/milestones/M07.md, docs/milestones/M08.md, docs/milestones/M09.md]
---

# Design-Wissen

**So lesen:** `docs/DESIGN.md` sagt, wie Regu aussieht. Diese Datei sagt, wie es sich bedient und warum.

| Wort | Bedeutung |
|---|---|
| MUSS / DARF NICHT | Verbindlich. Abweichen nur nach Rückfrage beim Nutzer |
| SOLL | Normalfall. Abweichen mit Begründung in `DECISIONS.md` |
| `[Q1]` | Beleg, siehe [Quellen](#quellen) |
| `[Regu]` | Eigene Ableitung oder Entscheidung, keine fremde Quelle |

**Leitsatz:** Häufiges mit einem Tipp, Seltenes höchstens eine Ebene tiefer, nichts geht verloren.

| Aufgabe | Handgriffe vorher | Ziel |
|---|---|---|
| Wochenaufgabe anlegen, ohne Tippen gezählt | 4 | 6, mit einer Idee 3 (D034) |
| Aufgabe ändern | 4 | 3 |
| Abhaken | 1 | 1 |
| Abhaken zurücknehmen, nach dem Hinweis | nur über das Datum | 1 |
| Nach Kategorie filtern | 1 | 1 |

## F1 Anlegen: eine Seite, Schritt für Schritt

**Befund des Nutzers (01.01.2027):** Das kleine Blatt reicht nicht. Es fehlen Notiz und echte Regeln, und alles
auf einmal überflutet.

- Plus MUSS eine ganze Seite öffnen, Cursor im Namen, Tastatur offen. `[Regu]`
- Schritte MÜSSEN nacheinander erscheinen und danach stehen bleiben. Das Neue scrollt von selbst ins Bild. `[Regu]`
- Der Hauptknopf MUSS immer unten sichtbar sein, auch über der Tastatur. Nur er ist voll gefüllt. `[Q1]`
- Gestrichelt heißt Vorschlag, den "Weiter" übernimmt. Getönt mit Rand heißt gewählt. `[Regu]`
- Es DARF NUR zu sehen sein, was zur gewählten Einheit passt. Seltenes ist eingeklappt. `[Q2]`
- Selbst Gewähltes DARF beim Umentscheiden NICHT verloren gehen. Vorschläge folgen dem Datum. `[Regu]`
- Unten steht die Regel als Satz mit den nächsten drei Terminen. `[Regu]`
- Schließen DARF Getipptes NICHT verlieren: Bei Änderungen nachfragen, sonst sofort schließen. `[Regu]`
- Nach dem Speichern springt die Liste zu dem Tag, an dem die Aufgabe steht. `[Regu]`

**Verworfen:** Blatt über der Liste (bis M08, D027). Plus und Minus für den Abstand, zu viele Tipps.

## F2 Liste: mehr Aufgaben auf einen Blick

**Befund:** Die erste Aufgabe beginnt nach rund 25 % der Höhe, 7 bis 8 Karten sind sichtbar
(OnePlus-12-Größe, normale Schrift).

- Kleine Kopfzeile: nur Titel und Menü. `[Q4]`
- Karte nur mit dem Namen, rechts der Zähler (M08, D030). Das Übrige steht auf der Seite der Aufgabe. `[Regu]`
- Symbole und Texte stehen in jeder Karte an derselben Stelle. `[Q5]`
- Antippbares MUSS mindestens 48 dp groß sein. `[Q6]`
- Bei großer Schrift DARF nichts abgeschnitten werden, die Karte wächst mit. `[Regu]`
- Ziel: mindestens 11 Karten sichtbar.

**Verworfen:** große Überschrift, auch die beim Scrollen schrumpfende.

## F3 Bearbeiten und Löschen: dieselbe Seite

**Befund:** Die Detailseite ist ein Umweg. Stift und Papierkorb sind gleich auffällig und unbeschriftet.

- Antippen einer Karte MUSS die ausgefüllte Seite öffnen, alle Schritte offen, die Tastatur bleibt zu. `[Regu]`
- "Verlauf" und "Löschen" stehen beschriftet unter den Angaben, Löschen abgesetzt. `[Q1]`
- Verlauf MUSS eine eigene Seite sein, weil er lang wird. `[Q3]`
- Löschen ohne Sicherheitsfrage, dafür mit gut sichtbarem Rückgängig. `[Q7]`
- Wischen oder langes Drücken DARF NICHT der einzige Weg zu einer Aktion sein. `[Q7]`

**Abweichung:** Google öffnet aus Listen eine Seite mit Einzelheiten `[Q5]`. Bei Regu gibt es außer
dem Verlauf kaum welche.

**Verworfen:** Detailseite samt der Bewegung, mit der die Karte in sie hineinwächst.

## F4 Abhaken, Zurücknehmen, Nachtragen

**Befund:** Nach etwa 10 Sekunden lässt sich ein Haken nicht mehr zurücknehmen. Ein vergessener Tag
lässt sich nur eintragen, indem man den vorigen überschreibt.

- Der Ring bedeutet immer "heute erledigt": ein Tipp, Vibration, Karte gleitet an ihren Platz. `[Regu]`
- Noch einmal antippen MUSS den heutigen Haken zurücknehmen, den ganzen Tag. `[Q8]`
- Auch der allererste Haken lässt sich so zurücknehmen, die Aufgabe ist dann wieder fällig (D030). `[Regu]`
- Der Verlauf bekommt "Tag nachtragen". Das ergänzt einen Tag und DARF NICHTS überschreiben. `[Regu]`

**Abweichung:** Der Hinweis mit "Rückgängig" verschwindet weiter von selbst, obwohl Google davon
abrät `[Q8]`. Beim Abhaken gibt es den zweiten Weg über den Haken. **Beim Löschen gibt es ihn nicht.**

## F5 Kategorien und Menü

**Befund:** Fürs Wählen einer vorhandenen Kategorie steht ein großes Textfeld im Weg.

- Vorhandene Kategorien als Knöpfe, dahinter "Neu". Erst dann erscheint ein Textfeld. `[Q2]`
- Die Filterleiste bleibt sichtbar, der aktive Filter ist immer erkennbar. `[Q2]`

**Abweichung:** Das Drei-Punkte-Menü bleibt, obwohl Google es in der Kopfzeile möglichst vermeidet
`[Q4]`. Es führt zu den Einstellungen mit Sicherung und Zahl der Tage (Nutzer, 01.01.2027).

**Verworfen:** Filter als Symbol in der Kopfzeile. Zwei Tipps, aktiver Filter leicht übersehen.

## F6 Tage als Registerkarten

**Befund des Nutzers (01.01.2027):** Die Gesamtliste wirkt beliebig, Untertitel lenken ab.

- Man sieht immer nur einen Tag. Überfälliges MUSS unter "Heute" stehen. `[Regu]`
- Heute heißt "Heute (Freitag)", alle anderen nach dem Wochentag, nie "morgen". `[Regu]`
- Jede Aufgabe MUSS über eine Karte erreichbar sein, darum steht am Ende "Später". `[Regu]`
- Neu Angelegtes ist für den Tag der offenen Karte vorgeschlagen. `[Regu]`
- Beendetes steht blass am Ende von "Später" (D036). `[Regu]`
- Der Zähler sagt, wie oft die Aufgabe seit der letzten Erledigung fällig war. `[Regu]`

## Prüfliste für jede neue Oberfläche

- [ ] Handgriffe gezählt, nicht mehr als in der Tabelle oben
- [ ] Hauptknopf auch bei offener Tastatur sichtbar
- [ ] Symbole beschriftet, außer Plus, Zurück, Schließen und Drei Punkte
- [ ] Jede Geste hat einen sichtbaren zweiten Weg
- [ ] Rückgängig oder Nachfrage, bevor etwas verloren geht
- [ ] Hell, dunkel und 200 % Schrift im Emulator angesehen
- [ ] TalkBack liest jeden Knopf mit Namen und Zustand vor

## Quellen

Gelesen am 31.12.2026. Bei Q1 bis Q3, Q6 und Q7 liegt eine Zusammenfassung zugrunde.

| Nr. | Quelle | Aussage | Einordnung |
|---|---|---|---|
| Q1 | [Google Design, Expressive Research](https://design.google/library/expressive-material-design-google-research) | Größerer Senden-Knopf über der Tastatur wurde viermal schneller entdeckt. Fehlende Beschriftungen schadeten | Studie des Anbieters selbst |
| Q2 | [NN/g, Progressive Disclosure](https://www.nngroup.com/articles/progressive-disclosure/) | Häufiges sofort zeigen, Seltenes klar beschriftet dahinter, höchstens zwei Ebenen | Unabhängig, von 2006 |
| Q3 | [NN/g, Bottom Sheets](https://www.nngroup.com/articles/bottom-sheet/) | Für Kurzes, nicht stapeln, sichtbar schließbar | Unabhängig, von 2023 |
| Q4 | [Material 3, App bars](https://m3.material.io/components/app-bars/guidelines) | Kleine Leiste für dichte Seiten, höchstens zwei Aktionen, Menü möglichst vermeiden | Offizielle Richtlinie |
| Q5 | [Material 3, Lists](https://m3.material.io/components/lists/guidelines) | Gleiche Stelle je Zeile, höchstens drei Zeilen Zusatztext, Antippen öffnet Einzelheiten | Offizielle Richtlinie |
| Q6 | [Android, Core app quality](https://developer.android.com/docs/quality-guidelines/core-app-quality) | Mindestens 48 dp, Kontrast 4,5 zu 1, kein Datenverlust bei Zurück | Offizielle Richtlinie |
| Q7 | [NN/g, Contextual Swipe](https://www.nngroup.com/articles/contextual-swipe/) | Wischgesten werden übersehen und lösen versehentlich aus | Unabhängig, von 2017 |
| Q8 | [Material 3, Snackbar](https://m3.material.io/components/snackbar/guidelines) | Hinweis mit Knopf soll stehen bleiben und nie der einzige Weg sein | Offizielle Richtlinie |
