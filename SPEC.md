# Regu: Spezifikation

Stand der Versionen und Quellen: 01.01.2027

## Ziel

Eine schlanke, sehr flüssige Android-App für Dinge, die **regelmäßig, aber ohne festen Termin**
anfallen. Vorbild ist die eingestellte App "Regularly".

**Kern:** Überfällige Aufgaben wechseln langsam die Farbe von Gelb über Orange zu Rot. So ist auf
einen Blick klar, was am dringendsten ist.

**Nicht-Ziele für Version 1:** Konto, Cloud, Werbung, Tracking, iOS, Desktop, feste
Kalendertermine, Unteraufgaben, Rust. Die App bekommt keine Internet-Berechtigung.

Zielgerät: OnePlus 12. `minSdk 33`, `targetSdk 37`, `compileSdk 37.1`.

## Dringlichkeit

`Dringlichkeit = Tage seit dem vorigen Termin / üblicher Abstand in Tagen`, danach ist "Heute" geordnet.

Der übliche Abstand zählt einen Monat als 30 und ein Jahr als 365 Tage. Bei mehreren Tagen je Woche oder Monat wird
entsprechend geteilt. Der Termin selbst folgt immer der genauen Regel (`Recurrence`, D035).

Die Farbe richtet sich nach `Tage zu spät × 7 / üblicher Abstand`, also nach einer wöchentlichen Aufgabe. Voreingestellt (D043):

| Umgerechnet zu spät | Farbe | wöchentlich | alle 10 Tage |
|---|---|---|---|
| noch nicht dran | neutral (Farbe des Themes) | davor | bis Tag 9 |
| 0 Tage | Gelb | am Termin | Tag 10 |
| 2 Tage | Orange | 2 Tage zu spät | ab Tag 13 |
| 4 Tage und mehr | Rot | 4 Tage zu spät | ab Tag 16 |

- Zwischen den Stufen fließt die Farbe weich über. Farben, Tempo und Wirkung sind einstellbar ([M12](docs/milestones/M12.md)),
  gerechnet wird an **einer** Stelle im Code (`TaskColors`). Auf Wunsch zählt jeder Tag gleich, dann ordnet sich auch "Heute" danach (D044).
- Gezeigt wird nach Tagen ([M08](docs/milestones/M08.md)): Überfälliges und heute Fälliges unter "Heute", höchste
  Dringlichkeit oben. Kommende Tage bekommen nur Farbe, wenn "Noch nicht dran" eine hat.
- Zähler: wie oft die Aufgabe seit der letzten Erledigung fällig war, sichtbar sobald sie überfällig ist.
- Tage in einer Pause zählen nicht als Verspätung, für Farbe, Reihenfolge und Zähler ([M16](docs/milestones/M16.md), D051).
- Der Takt ist fest (D033): Freitags fällig und erst am Sonntag erledigt heißt wieder Freitag. Vorziehen erledigt den
  nächsten Termin. Verschieben lässt er sich beim Bearbeiten über "Ab".
- Gerechnet wird in Kalendertagen der Zeitzone des Handys. Um Mitternacht, auf Wunsch bis 4 Uhr, beginnt der neue Tag (M16).
- Neue Aufgabe: Der Beginn ist wählbar, Vorschlag ist der Tag der offenen Registerkarte. Der erste Termin ist der
  erste Tag ab dem Beginn, der zur Regel passt.
- Farbe ist nie das einzige Signal. Überfälliges trägt den Zähler.

Pflicht-Testfälle:

1. Wöchentlich, 4 Tage zu spät (11/7, rund 157 %) steht **über** jährlich, 1 Woche zu spät
   (372/365, rund 102 %).
2. Alle 10 Tage: Tag 9 neutral, Tag 10 gelb, Tag 13 mindestens orange, Tag 16 rot (bis M12: Tag 15).
3. Sommer-/Winterzeit und Zeitzonenwechsel verändern die Tageszahl nicht falsch.
4. Abhaken und Rückgängig stellt exakt den alten Zustand her.

## Meilensteine

Status: TODO, DOING, IMPLEMENTED (Nachweis offen), VERIFIED, BLOCKED.

| ID | Inhalt | Fertig, wenn | Status |
|---|---|---|---|
| M01 | Fundament: Module, feste Versionen, Mini-Weg Speichern bis Anzeigen, CI mit installierbarer APK | CI grün; APK auf dem OnePlus 12 installiert, Aufgabe angelegt, App beendet und neu geöffnet, Aufgabe noch da | VERIFIED (31.12.2026: CI grün, Test auf dem OnePlus 12 durch den Nutzer) |
| [M02](docs/milestones/M02.md) | Kernlogik | Aufgabe "vor 15 Tagen, alle 10 Tage" steht rot ganz oben, nach Abhaken neutral, nach Rückgängig wieder rot | VERIFIED (31.12.2026: Tests, Maestro-Ablauf mit Gegenprobe und Update alter Daten im Emulator) |
| [M03](docs/milestones/M03.md) | Design und Bewegung | Screenshots und App abgenommen, auch mit großer Systemschrift lesbar | VERIFIED (31.12.2026: Aussehen und Bewegungen vom Nutzer abgenommen, 200 % Schrift im Emulator geprüft) |
| [M04](docs/milestones/M04.md) | Alltagstauglich: Bearbeiten, Löschen, Kategorien, Export und Import, Deutsch und Englisch | Export, Neuinstallation und Import bringen alle Aufgaben samt Verlauf zurück | VERIFIED (31.12.2026: Maestro-Ablauf mit Gegenprobe, dazu echte Neuinstallation im Emulator) |
| [M05](docs/milestones/M05.md) | Tempo | Messwerte vorher und nachher liegen vor, kein sichtbares Ruckeln auf dem OnePlus 12 | DOING (aufgeschoben durch den Nutzer, 01.01.2027) |
| [M06](docs/milestones/M06.md) | Liste aufräumen | Mindestens 11 Karten sichtbar, Haken durch erneutes Antippen zurücknehmbar | VERIFIED (31.12.2026: 11 Karten im Emulator gezählt, Tests und Maestro-Abläufe mit Gegenprobe, vom Nutzer abgenommen) |
| [M07](docs/milestones/M07.md) | Blatt statt Formular und Detailseite, Tag nachtragen | Anlegen mit 2, Ändern mit 3 Handgriffen, nichts Getipptes geht verloren | VERIFIED (31.12.2026: Tests und fünf Maestro-Abläufe mit Gegenproben, vom Nutzer abgenommen. Rhythmus ändern braucht 4 Handgriffe) |
| [M08](docs/milestones/M08.md) | Tage als Registerkarten, schlanke Karten, Einstellungsseite | Tage, Nachrücken, Zähler, Einstellung und Sicherung belegt, vom Nutzer abgenommen | VERIFIED (01.01.2027: Tests und Maestro-Abläufe, vom Nutzer abgenommen) |
| [M09](docs/milestones/M09.md) | Ganze Seite "Neue Aufgabe" mit echten Wiederholungsregeln und Notiz | Terminregeln, Umstellung alter Daten, Umentscheiden und Bearbeiten belegt, vom Nutzer abgenommen | VERIFIED (01.01.2027: Tests, sieben Maestro-Abläufe, zwei Gegenproben, Update von Build 29 auf 30, vom Nutzer abgenommen) |
| [M10](docs/milestones/M10.md) | Ruhige Aufgabenseite: Werte zeigen, Auswahl beim Antippen | Anlegen mit 2 Handgriffen, alle Regeln weiter erreichbar, Aussehen wie die Liste, vom Nutzer abgenommen | VERIFIED (01.01.2027: Tests, sieben Maestro-Abläufe, hell, dunkel und 200 % Schrift angesehen, vom Nutzer abgenommen) |
| [M11](docs/milestones/M11.md) | Neue Einstellungsseite: Erledigtes, Hell und Dunkel, Farbe der App, Namen lesen, Kategorien, Über Regu | Jede Einstellung wirkt und übersteht den Neustart, vom Nutzer abgenommen | VERIFIED (01.01.2027: 95 Tests, neun Maestro-Abläufe, zwei Gegenproben, hell, dunkel und 200 % Schrift angesehen, vom Nutzer abgenommen) |
| [M12](docs/milestones/M12.md) | Farben der Aufgaben selbst einstellen: Vorlagen, eigener Verlauf, Tempo, Wirkung, Vorschau | Jede Einstellung wirkt in der Liste und übersteht den Neustart, Schrift immer mindestens 4,5 zu 1, vom Nutzer abgenommen | VERIFIED (02.01.2027: 199 Tests, drei Maestro-Abläufe, sieben Gegenproben, hell, dunkel und 200 % Schrift angesehen, vom Nutzer abgenommen) |
| [M13](docs/milestones/M13.md) | Automatische Sicherung, samt Einstellungen | Änderungen landen von selbst im gewählten Ordner und lassen sich einspielen, Fehler werden gemeldet, vom Nutzer abgenommen | VERIFIED (02.01.2027: 217 Tests, vier Maestro-Abläufe, acht Gegenproben, hell, dunkel und 200 % Schrift angesehen, vom Nutzer abgenommen) |
| [M14](docs/milestones/M14.md) | Schneller testen: mehr am PC, drei Abläufe im Emulator | Prüfung am Meilensteinende höchstens 7 Minuten, keine Prüfung ersatzlos weg, vom Nutzer abgenommen | VERIFIED (02.01.2027: 122 Tests am PC, drei Maestro-Abläufe in 3:50 min, 19 eingebaute Fehler gefunden, CI grün, vom Nutzer abgenommen) |
| [M15](docs/milestones/M15.md) | Icons für Aufgaben und Kategorien: ein Katalog, vier Stile, Suche | Icons suchen, wählen und behalten, auch nach Neustart, Rückgängig und Sicherung, 95 % der Testanfragen treffen, vom Nutzer abgenommen | VERIFIED (02.01.2027: 324 Tests, sechs Maestro-Abläufe mit Gegenprobe, 124 von 124 Testanfragen, hell, dunkel und 200 % Schrift angesehen, vom Nutzer abgenommen) |
| [M16](docs/milestones/M16.md) | Pause und Tagesbeginn | Nach einer Pause ist nichts zusätzlich überfällig, der Tag wechselt zur gewählten Stunde, vom Nutzer abgenommen | VERIFIED (02.01.2027: 261 Tests, fünf Maestro-Abläufe, sieben Gegenproben, Uhr im Emulator auf 3:59 und 4:00 gestellt, hell, dunkel und 200 % Schrift angesehen, vom Nutzer abgenommen) |
| [M17](docs/milestones/M17.md) | Testmodus: Beispielaufgaben auf Knopfdruck, getrennt von den echten, Tag vorstellen (nach M15) | Nach dem Ausschalten ist alles wie vorher, keine Sicherung wird berührt, an jedem Tag sind alle Farben zu sehen, vom Nutzer abgenommen | TODO |
| [M18](docs/milestones/M18.md) | Schneller ausprobieren: Werkstatt, Absichern, Version | Vom fertigen Code bis zur Datei im Chat höchstens 2 Minuten, Gerätetests höchstens 3, vom Nutzer abgenommen | DOING |

Danach einzeln zu entscheiden: [Ideen für später](docs/milestones/SPAETER.md).
Umfang, Quellen und offene Fragen stehen in der jeweiligen Datei. Design: [DESIGN.md](docs/DESIGN.md).
