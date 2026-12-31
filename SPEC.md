# Regu: Spezifikation

Stand der Versionen und Quellen: 31.12.2026

## Ziel

Eine schlanke, sehr flüssige Android-App für Dinge, die **regelmäßig, aber ohne festen Termin**
anfallen. Vorbild ist die eingestellte App "Regularly".

**Kern:** Überfällige Aufgaben wechseln langsam die Farbe von Gelb über Orange zu Rot. So ist auf
einen Blick klar, was am dringendsten ist.

**Nicht-Ziele für Version 1:** Konto, Cloud, Werbung, Tracking, iOS, Desktop, feste
Kalendertermine, Unteraufgaben, Rust. Die App bekommt keine Internet-Berechtigung.

Zielgerät: OnePlus 12. `minSdk 33`, `targetSdk 37`, `compileSdk 37.1`.

## Dringlichkeit

`Dringlichkeit = Tage seit letzter Erledigung / Rhythmus in Tagen`

| Dringlichkeit | Farbe | Beispiel: alle 10 Tage |
|---|---|---|
| unter 100 % | neutral (Farbe des Themes) | bis Tag 9 |
| 100 % | Gelb | Tag 10 |
| 125 % | Orange | ab Tag 13 |
| 150 % und mehr | Rot | ab Tag 15 |

- Zwischen den Stufen fließt die Farbe weich über. Die Schwellen stehen an **einer** Stelle im Code.
- Sortierung: höchste Dringlichkeit oben.
- Beim Abhaken startet der Rhythmus ab dem Erledigungstag neu, egal ob früh oder spät.
- Gerechnet wird in Kalendertagen der Zeitzone des Handys. Um Mitternacht aktualisiert sich die Anzeige.
- Neue Aufgabe: "Zuletzt erledigt" ist wählbar, Standard ist heute.
- Farbe ist nie das einzige Signal. Auf jeder Karte steht auch Text, z. B. "3 Tage überfällig".

Pflicht-Testfälle:

1. Wöchentlich, 4 Tage zu spät (11/7, rund 157 %) steht **über** jährlich, 1 Woche zu spät
   (372/365, rund 102 %).
2. Alle 10 Tage: Tag 9 neutral, Tag 10 gelb, Tag 13 mindestens orange, Tag 15 rot.
3. Sommer-/Winterzeit und Zeitzonenwechsel verändern die Tageszahl nicht falsch.
4. Abhaken und Rückgängig stellt exakt den alten Zustand her.

## Design (M03)

Richtung: Grit (nur Screenshots ansehen, GPL), eigenständig umgesetzt.

- Sehr große, breite, fette Überschrift, darunter eine kurze Statuszeile, z. B. "3 überfällig".
- Aufgaben als farbige, vollflächige Karten mit sehr kleinem Abstand, außen stark gerundet, innen
  kaum. **Die Kartenfläche selbst trägt die Dringlichkeitsfarbe.**
- Filter als Chips, die beim Auswählen ihre Form ändern. Großer, runder Plus-Knopf unten rechts.
- Dunkler, ruhiger Hintergrund; helles Theme gibt es auch. Verlauf später als Heatmap.
- Grundfarben aus Material You. Gelb, Orange, Rot sind feste, abgestimmte Signalfarben in Hell und
  Dunkel mit gut lesbarem Text.
- `MaterialExpressiveTheme` mit `MotionScheme.expressive()`, Federbewegungen.
- Abhaken: Symbol verformt sich, kurzes haptisches Feedback, Karte wird neutral und gleitet an
  ihren Platz. Antippen: Karte wächst als gemeinsames Element in die Detailansicht.
- "Animationen reduzieren" beachten.
- Eine variable Schrift mit offener Lizenz (Kandidaten: Google Sans Flex, Roboto Flex), Lizenz
  prüfen und ablegen.

## Meilensteine

Status: TODO, DOING, IMPLEMENTED (Nachweis offen), VERIFIED, BLOCKED.

| ID | Inhalt | Fertig, wenn | Status |
|---|---|---|---|
| M01 | Fundament: Module, feste Versionen, Mini-Weg Speichern bis Anzeigen, CI mit installierbarer APK | CI grün; APK auf dem OnePlus 12 installiert, Aufgabe angelegt, App beendet und neu geöffnet, Aufgabe noch da | VERIFIED (31.12.2026: CI grün, Test auf dem OnePlus 12 durch den Nutzer) |
| M02 | Kernlogik: Rhythmus, Dringlichkeit, Sortierung, Abhaken, Rückgängig, Verlauf, Pflicht-Testfälle | Aufgabe "vor 15 Tagen, alle 10 Tage" steht rot ganz oben, nach Abhaken neutral, nach Rückgängig wieder rot | TODO |
| M03 | Design und Bewegung. Zuerst Screenshots von Liste, Anlegen und Detail in Hell und Dunkel, dann Bewegung | Screenshots und APK abgenommen, auch mit großer Systemschrift lesbar | TODO |
| M04 | Bearbeiten, Löschen mit Rückgängig, Kategorien als Filter, Export und Import, Deutsch und Englisch | Export, Neuinstallation und Import bringen alle Aufgaben samt Verlauf zurück | TODO |
| M05 | Tempo: R8, Baseline Profile, Messung mit 500 Testaufgaben im Release-Build | Messwerte vorher und nachher liegen vor, kein sichtbares Ruckeln auf dem OnePlus 12 | TODO |

Danach einzeln zu entscheiden: Erinnerungen, Widget (Glance oder Remote Compose), AppFunctions,
Navigation 3 mit Deferred-Animationen, Mesh Gradients.

Offen aus M01: endgültiger Signierschlüssel (D009), spätestens vor der ersten echten Version.

## Quellen je Meilenstein

Code als Vorlage erlaubt (Apache 2.0, Lizenzhinweise beibehalten):

| Quelle | Wofür | Meilenstein |
|---|---|---|
| android/architecture-templates, Zweig `multimodule` | Modulaufbau | M01 |
| ZacSweers/metro (`samples/compose-viewmodels`, `docs/compatibility.md`) | Metro mit ViewModels | M01 |
| android/nowinandroid (`build-logic`) | Build-Regeln, Tests | M01 |
| android/nav3-recipes (`modular`, `animations`, `results`) | Navigation, Übergänge | M01, M03 |
| android/androidify | Expressive-Formen, gemeinsame Elemente. Firebase und KI ignorieren | M03 |
| skydoves/pokedex-compose | Baseline Profiles | M05 |
| android/platform-samples (`samples/user-interface/appwidgets`) | Widgets | später |
| android/snippets | Offizielle Codebeispiele | bei Bedarf |

Nur ansehen, keinen Code übernehmen (GPL-3.0): shub39/Grit und nsh07/Tomato (Screenshots),
Super12138/VerveDo (Versionskombination), hurik/android-turnus (README).
