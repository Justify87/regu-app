---
titel: Design-Wissen für Regu
zweck: Belegte Regeln zur Bedienung, dazu was der Nutzer daraus entschieden hat
stand: 2027-01-01
gilt_fuer: Oberfläche in :feature:tasks und :core:designsystem
aussehen: docs/DESIGN.md
umsetzung: [docs/milestones/M06.md, docs/milestones/M07.md, docs/milestones/M08.md, docs/milestones/M09.md, docs/milestones/M10.md]
---

# Design-Wissen

**So lesen:** `docs/DESIGN.md` sagt, wie Regu aussieht. Diese Datei sagt, wie es sich bedient und warum.

| Wort | Bedeutung |
|---|---|
| MUSS / DARF NICHT | Verbindlich. Abweichen nur nach Rückfrage beim Nutzer |
| SOLL | Normalfall. Abweichen mit Begründung in `DECISIONS.md` |
| `[Q1]` | Beleg, siehe [Quellen](#quellen) |
| `[Regu]` | Eigene Ableitung oder Entscheidung, keine fremde Quelle |

**Leitsatz:** Erst fragen, was man im Kopf hat ("sonntags"), dann rechnen. Immer nur die eine Auswahl, die gerade passt.

| Aufgabe | Handgriffe vorher | Ziel |
|---|---|---|
| "Pflanzen gießen, sonntags" anlegen, ohne Tippen gezählt | 6 | 3: Plus, So, Hinzufügen (D038) |
| Rhythmus einer Aufgabe ändern | 3 | 4, dafür ruhige Seite (D037) |
| Abhaken | 1 | 1 |
| Abhaken zurücknehmen, nach dem Hinweis | nur über das Datum | 1 |
| Nach Kategorie filtern | 1 | 1 |

## F1 Anlegen: eine ruhige Seite

**Befund des Nutzers (01.01.2027):** Zu viele Knöpfe auf einmal, man wird erschlagen. Die Seite muss trotzdem
aussehen wie der Rest der App. Ein Reiter ohne weitere Reiter ist sinnlos, kleine Beschriftung über jedem Wert wirkt
wie eine Excel-Tabelle. Eine Liste fertiger Rhythmen verwirrt: "Alle 2 Wochen, ab wann denn?" Gedacht wird in Tagen: "immer sonntags".

- Plus MUSS eine ganze Seite öffnen, Cursor im Namen, Tastatur offen. `[Regu]`
- Der Name steht groß im blauen Kopf, dort wo in der Liste "Aufgaben" steht. Er ist selbst das Eingabefeld. `[Regu]`
- Jede Angabe MUSS für sich verständlich sein: Symbol und Klartext ("Nächstes Mal am Montag"), ohne Kasten und ohne
  Beschriftung darüber. Sinnvoll vorbelegt. Abweichung von `[Q9]`, das Bezeichnung und Wert untereinander stellt. `[Regu]`
- Angaben stehen untereinander, NICHT als Lückentext in einem Satz. `[Q14]`
- Der Rhythmus wird beim Anlegen direkt auf der Seite gefragt, in dieser Reihenfolge: Tag, Woche, Monat oder Jahr,
  dann welcher Tag, dann ab wann. Zu sehen ist nur die Auswahl zur gewählten Einheit. `[Q2]` `[Q10]` `[Q15]`
- "Ab wann" MUSS immer als Datum dastehen. Bei größerem Abstand stehen die beiden Termine danach dabei. `[Regu]`
- Ein Tag ist NICHT Pflicht. Ohne Wahl steht ausgeschrieben da, was gilt ("Ab heute, immer freitags"). `[Regu]`
- Ein Rhythmus im Namen ("dienstags und donnerstags") wird erkannt und sichtbar übernommen. Uhrzeiten bleiben im
  Namen stehen, weil die App keine kennt. `[Q16]`
- Beim Bearbeiten steht die Regel zuerst nur als Satz da und öffnet sich beim Antippen. `[Regu]`
- Alle anderen Auswahlen erscheinen erst beim Antippen, immer nur eine zugleich, als Blatt von unten. `[Q3]`
- Blätter DARF man NICHT stapeln. "Mehr Möglichkeiten" ist darum eine eigene Seite: genauer Monatstag, nur bestimmte
  Monate, Ende. `[Q3]`
- Der Name DARF den Vorschlag bestimmen, solange nichts selbst gewählt ist. Die Reihenfolge bleibt gleich. `[Regu]`
- Freiwilliges (Kategorie, Notiz) ist sichtbar, aber grau, bis es ausgefüllt ist. `[Regu]`
- "Nächstes Mal" bietet nur Tage an, die zur Regel passen. `[Regu]`
- Bei "Mehr Möglichkeiten" ist die Überschrift die Regel als Satz und ändert sich beim Einstellen mit. `[Regu]`
- Der Hauptknopf MUSS immer unten rechts sichtbar sein, am Platz des Plus, auch über der Tastatur. `[Q1]` `[Q13]`
- Höchstens ein Hauptknopf, zwei Schriftgrößen (22 und 16 sp) und eine offene Auswahl zugleich. `[Q11]`
- Selbst Gewähltes DARF beim Umentscheiden NICHT verloren gehen. `[Regu]`
- Schließen DARF Getipptes NICHT verlieren: Bei Änderungen nachfragen, sonst sofort schließen. `[Regu]`
- Nach dem Speichern springt die Liste zu dem Tag, an dem die Aufgabe steht. `[Regu]`

**Verworfen:** Blatt für die ganze Aufgabe (D027). Schritte mit "Weiter" (D034), bei häufiger Nutzung lästig `[Q12]`.
Knopfreihen zum Wischen und Ideen als Knöpfe. Gestrichelte Vorschläge. Schlichte Seite ohne blauen Kopf, sie wirkte
wie eine fremde App. Registerkarte als Titel, Angaben in Kästen mit Beschriftung, Kacheln im Raster, Satz mit Lücken. Liste fertiger
Rhythmen samt "zuletzt benutzt", sie verdrängte die Wochentage und ließ den Start offen.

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

- Antippen einer Karte MUSS die ausgefüllte Seite öffnen, die Tastatur bleibt zu. `[Regu]`
- "Verlauf" steht als letzte Zeile unter den Angaben, "Löschen" im Menü mit den drei Punkten. `[Regu]`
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

- Beim Bearbeiten: vorhandene Kategorien als Liste im Blatt, zuletzt "Neue Kategorie". Erst dann erscheint ein Textfeld. `[Q2]`
- Die Filterleiste bleibt sichtbar, der aktive Filter ist immer erkennbar. `[Q2]`

- Umbenennen, Zusammenlegen und Entfernen geht für alle Aufgaben auf einmal unter Einstellungen, Kategorien. Entfernen löscht
  nie Aufgaben. `[Regu]`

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
- [ ] Hell, dunkel und 200 % Schrift auf den Bildern vom PC angesehen
- [ ] TalkBack liest jeden Knopf mit Namen und Zustand vor

## Quellen

Gelesen am 31.12.2026, ab Q9 am 01.01.2027. Bei Q1 bis Q3, Q6, Q7 und ab Q9 liegt eine Zusammenfassung zugrunde.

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
| Q9 | [Android, Settings](https://developer.android.com/design/ui/mobile/guides/patterns/settings) | Name als Haupttext, aktueller Wert darunter, Auswahl im Fenster oder auf einer Unterseite | Offizielle Richtlinie |
| Q10 | [NN/g, Simplicity vs. Choice](https://www.nngroup.com/articles/simplicity-vs-choice/) | Jede zusätzliche Option kostet Zeit und verdeckt die gesuchte | Unabhängig |
| Q11 | [NN/g, Visual Hierarchy](https://www.nngroup.com/articles/visual-hierarchy-ux-definition/) | Höchstens drei Schriftgrößen und drei Kontraststufen | Unabhängig |
| Q12 | [NN/g, Wizards](https://www.nngroup.com/articles/wizards/) | Schritt für Schritt passt zu Seltenem, bei häufiger Nutzung stört es | Unabhängig, von 2017 |
| Q13 | [Google Design, Expressive](https://design.google/library/expressive-material-design-google-research) | Ein größerer Hauptknopf wird schneller gefunden, Vertrautes muss dabei erhalten bleiben | Eigene Studie von Google |
| Q14 | [Adam Silver](https://www.adamsilver.io/blog/why-anthony-hobdays-sentence-style-form-is-bad-ux-and-what-to-do-instead/), [Adrian Roselli](https://adrianroselli.com/2021/08/sentence-forms-not-mad-libs.html) | Eingabe als Satz ist schwer bedienbar und vorzulesen | Fachautoren, Webseiten statt Apps |
| Q15 | [NCI zu Wenn-dann-Plänen](https://cancercontrol.cancer.gov/brp/research/constructs/implementation-intentions) | Ein konkreter Zeitpunkt hilft beim Umsetzen (94 Studien, mittlerer bis großer Effekt) | Forschung, nicht speziell Haushalt, Seite nicht mehr gepflegt |
| Q16 | [Todoist](https://www.todoist.com/help/articles/introduction-to-recurring-dates) | Erkennt "every Monday" beim Tippen, Start ist ohne Angabe heute | Hersteller |
