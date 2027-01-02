# Entscheidungen

Zum Durchsuchen nach ID oder Stichwort. Eine Zeile je Entscheidung, neue unten. Überholte Einträge
bleiben stehen und bekommen "ersetzt durch Dxxx".

| ID | Entscheidung | Grund |
|---|---|---|
| D001 | Kotlin ohne Rust | Eine To-do-App rechnet kaum, Rust macht jedes Feature aufwendiger |
| D002 | Nur Android statt Multiplattform | Weniger Teile, iOS und Desktop sind kein Ziel |
| D003 | Metro statt Hilt | Moderner, schnellerer Build. Rückfallweg: Hilt, nach Rücksprache |
| D004 | Navigation 3 mit ViewModel statt Circuit | Näher an Googles Vorlagen, mehr Beispiele |
| D005 | Material 3 **1.5.0 stabil** statt 1.6.0-alpha03 (31.12.2026) | Die Alpha zieht ganz Compose auf 1.14.0-alpha03, also in der ganzen App. Expressive-Theme, Federbewegungen und Formen sind in 1.5.0 schon enthalten |
| D006 | GPL-Projekte nur ansehen | Eigene Lizenz bleibt frei wählbar |
| D007 | Farbschwellen 100/125/150 % (Vorschlag) | Originalformel ist nicht veröffentlicht |
| D008 | App-Kennung `io.github.justify87.regu` | Bleibt für immer. Eine andere Kennung wäre für Android eine andere App |
| D009 | Vorerst temporärer Dev-Schlüssel, eigene App "Regu Dev" (`….regu.dev`) | Endgültige Signierung ist verschoben. Details unten |
| D010 | Keine Cloud-Sicherung durch Android, Umzug von Handy zu Handy erlaubt | Cloud ist kein Ziel. Export und Import kommen in M04 |
| D011 | Gebaut wird gegen Android 37.1 statt 37.0 | Compose 1.13.1 verlangt es. `targetSdk 37` und `minSdk 33` bleiben |
| D012 | APK als fortlaufendes Vorab-Release `dev` statt als Actions-Artefakt | Der Actions-Speicher des Kontos war voll. Fester Link fürs Handy, vom Nutzer freigegeben am 31.12.2026. Gilt nicht für echte Releases |
| D013 | Google-Skills einzeln lesen statt als Plugin installieren (Vorschlag) | Das Plugin lädt in jeder Sitzung rund 30.000 Zeichen Beschreibungen, auch für Auto, TV und Brillen. Die passende Datei steht im jeweiligen Meilenstein |
| D014 | Tests im Emulator mit Maestro, OnePlus 12 erst wieder in M05 | Wiederholbar und ohne Handarbeit. Nur Tempo und Haptik brauchen das echte Gerät. Seit D060 probiert der Nutzer jeden Schritt auf seinem Handy |
| D015 | Regeln laden nach Pfad (`.claude/rules/`), Lehren und Entscheidungen werden durchsucht statt gelesen | Der Kontext bleibt klein, auch wenn das Projekt wächst |
| D016 | Aufgaben aus M01 bekommen beim Update alle 7 Tage, zuletzt erledigt heute | Vom Nutzer gewählt am 31.12.2026. Ändern lässt es sich ab M04 |
| D017 | Rhythmus in Tagen, Wochen oder Monaten eingeben, gespeichert in Tagen (Monat = 30) | Vom Nutzer gewählt am 31.12.2026. Hält die Rechnung einfach, 12 Monate sind dadurch 360 Tage |
| D018 | Eine Erledigung je Aufgabe und Kalendertag, "zuletzt erledigt" ist der jüngste Eintrag | Rückgängig löscht genau einen Eintrag, der Verlauf entsteht nebenbei |
| D019 | Schrift Google Sans Flex, fest eingebaut (OFL 1.1, Text in `LICENSES/`) | Vom Nutzer gewählt am 31.12.2026. Eine Datei für alle Stärken und Breiten, macht die APK rund 2 MB größer |
| D020 | "Zuletzt erledigt" per Heute, Gestern oder Kalender statt als Zahl | Vom Nutzer gewählt am 31.12.2026 |
| D021 | Ersetzt durch D027. Übergang ins Detail: Fläche und Inhalt sind getrennt geteilte Elemente (`SharedCard`) | Als ein Element wurde die Karte unterwegs durchsichtig und beide Texte lagen übereinander |
| D022 | Kategorie ist ein freier Text an der Aufgabe, höchstens eine (Nutzer, 31.12.2026) | Keine Verwaltung nötig: Ohne Aufgabe verschwindet die Kategorie von selbst |
| D023 | Import fragt jedes Mal: ersetzen oder hinzufügen (Nutzer, 31.12.2026). In der leeren App ohne Rückfrage | Dort machen beide Wege keinen Unterschied |
| D024 | Sicherung als JSON mit Versionsnummer, gelesen mit dem `org.json` von Android | Keine neue Bibliothek, Datei bleibt von Hand lesbar |
| D025 | Startprofil als feste Datei in `app/src/main/baselineProfiles`, ohne das Baseline-Profile-Plugin | Android liest sie von selbst, ein Build-Plugin weniger. Neu aufzeichnen mit `scripts/startprofil.sh` |
| D026 | Gemessen wird in einer eigenen App "Regu Messung" mit 500 Testaufgaben | Echte Aufgaben auf dem Handy bleiben unberührt |
| D027 | Ein Blatt über der Liste zum Anlegen und Bearbeiten statt Formular- und Detailseite (Nutzer, 31.12.2026) | Weniger Handgriffe, siehe F1 und F3 in `docs/DESIGN-WISSEN.md`. |
| D028 | Kleine Kopfzeile und zweizeilige Karten ohne Kategorie statt großer Überschrift (Nutzer, 31.12.2026) | Mehr Aufgaben auf einen Blick, siehe F2 |
| D029 | Haken erneut antippen nimmt ihn zurück, "Tag nachtragen" im Verlauf (Nutzer, 31.12.2026) | Rückgängig war nach 10 Sekunden weg, Nachtragen überschrieb Einträge, siehe F4 |
| D030 | Liste nach Tagen mit Registerkarten und "Später", neue Aufgaben haben einen ersten Termin statt einer erfundenen Erledigung (Nutzer, 01.01.2027) | Nur der heutige Tag zählt. Ohne echten Termin stünde im Verlauf etwas, das nie geschehen ist. Ersetzt den zweizeiligen Teil von D028 |
| D031 | Eine Breite und zwei Stärken in der ganzen App (Nutzer, 01.01.2027) | Der breite, fette Titel wirkte wie eine andere Schrift |
| D032 | Einstellungen in DataStore 1.3.0. Anfangs nicht Teil der Sicherung, seit M13 doch (D048) | Sie gehören zum Handy, nicht zu den Aufgaben |
| D033 | Fester Takt: Der nächste Termin bleibt auf seinem Wochentag, egal wann abgehakt wird (Nutzer, 01.01.2027). Die Aufgabe merkt sich ihren nächsten Termin | Vorher zählte der Rhythmus ab dem Erledigungstag. Aus dem Verlauf allein ließe sich der Takt nicht zuverlässig errechnen |
| D034 | Ganze Seite zum Anlegen und Bearbeiten, Schritt für Schritt (Nutzer, 01.01.2027) | Ersetzt D027. Mit Notiz, Kategorie, Beginn und Regeln wird ein Blatt zu eng. Mehr Handgriffe, dafür ist immer nur der nächste Schritt zu überlegen |
| D035 | Echte Wiederholungsregeln (`Recurrence`) statt einer Zahl von Tagen (Nutzer, 01.01.2027) | Ersetzt D017. "Jeden Monat am 15." und "3. Dienstag" lassen sich in Tagen nicht ausdrücken. Die Dringlichkeit misst sich am üblichen Abstand, damit die Farben wie gewohnt wandern |
| D036 | Beendete Aufgaben stehen blass am Ende von "Später" | Sonst wären sie unauffindbar und ließen sich weder löschen noch neu starten |
| D037 | Ruhige Seite: Name im blauen Kopf, Angaben als Zeilen mit Symbol, Auswahl erst beim Antippen (Nutzer, 01.01.2027) | Ersetzt die Schritte aus D034, die ganze Seite bleibt. Alle Knöpfe auf einmal haben erschlagen, Reiter und Kästen wirkten wie eine Tabelle. Rhythmus ändern kostet einen Tipp mehr |
| D038 | Rhythmus in drei kleinen Fragen auf der Seite: Einheit, Tag, ab wann (Nutzer, 01.01.2027) | Ersetzt die Liste fertiger Rhythmen aus D037. Menschen denken "sonntags", nicht "alle 7 Tage ab heute". "Zuletzt benutzt" entfällt, weil die direkte Wahl kürzer ist |
| D039 | Mehr Einstellungen in drei Schritten: Seite (M11), Farben der Aufgaben (M12), Pause, Tagesbeginn und automatische Sicherung (M13) (Nutzer, 01.01.2027) | Jeder Schritt ist für sich nützlich. Pause und Tagesbeginn greifen in die Terminrechnung ein und kommen deshalb zuletzt |
| D040 | Vier feste Farben für die App, errechnet aus dem Violett von Material: nur der Farbton wird gedreht (`Tint.kt`) | Helligkeit und damit Lesbarkeit bleiben, ohne weitere Bibliothek. Gelb, Orange und Rot gehören den Aufgaben |
| D041 | Hell und Dunkel stellt `UiModeManager.setApplicationNightMode`, die Seite bleibt dabei stehen (`configChanges="uiMode"`) | So passt auch der Startbildschirm von Android. Nachteil: Statusleiste muss selbst angestoßen werden |
| D042 | Testen in Stufen: Verhalten und Aussehen am PC, im Emulator nur drei Abläufe (M14) (Nutzer, 01.01.2027) | 70 % der Maestro-Zeit ist Warten beim Antippen, vieles wird doppelt geprüft. Ergänzt D014. Wann was läuft, regelt seither D060 |
| D043 | Farbschwellen sind einstellbar und liegen auf ganzen Tagen, gerechnet auf eine wöchentliche Aufgabe: Gelb am Termin, Orange nach 2, Rot nach 4 Tagen (M12). Ersetzt D007 | Wöchentlich wie bisher, in Tagen verständlicher als in Prozent. Alle 10 Tage wird es einen Tag später rot |
| D044 | Mit "In festen Tagen" ordnet sich auch "Heute" nach Tagen zu spät statt nach Anteil am Rhythmus | Sonst stünde Gelb über Rot |
| D045 | Eigene Farben in Oklch gespeichert (`Shade`), fertige Vorlagen im Designsystem (`SignalSets`), Schrift und Hell oder Dunkel rechnet `signal()` | Regler verlieren beim Schieben nichts, und unlesbare Farben sind unmöglich |
| D046 | Vier Icon-Sets als vier Stile eines gemeinsamen Katalogs, gespeichert wird das Motiv (M15) (Nutzer, 02.01.2027) | Gesucht wird die Sache, nicht das Set. Frei gemischt stünde jedes Motiv bis zu viermal in der Suche und die Liste wirkte unruhig |
| D047 | Icon auf der Aufgabe erlaubt, freiwillig und einfarbig (M15) (Nutzer, 02.01.2027) | Ändert "nur ihr Name". Farbe bleibt der Dringlichkeit vorbehalten |
| D048 | Einstellungen stehen in der Sicherung und gelten beim Ersetzen oder in der leeren App (Nutzer, 02.01.2027). Die Dateiversion bleibt 4 | Selbst gemischte Farben (M12) wären sonst weg. Ältere Versionen lesen über den Zusatz hinweg |
| D049 | Automatisch sichern ohne Hintergrunddienst: beim Pausieren der App, Verpasstes beim nächsten Start (`FolderBackup`) | Daten ändern sich nur in der App. Spart WorkManager und dessen Berechtigungen |
| D050 | Die Datei von heute wird nie überschrieben: neue anlegen, fertig schreiben, dann die alte löschen | Wird die App beim Wegwischen beendet, war die gute Datei sonst leer |
| D051 | Eine Pause verschiebt nur die Anzeige (`dueAfter`), gespeichert bleibt der alte Termin (M16) | Früher beenden, Ändern und Rückgängig wirken sofort richtig, keine Aufgabe wird umgeschrieben. Abhaken muss die Pausen deshalb kennen (`TaskDao.complete`) |
| D052 | "Wöchentlich oder öfter" heißt: üblicher Abstand höchstens 7 Tage (M16) | Solche Termine kommen nach der Pause bald von selbst, Selteneres fiele sonst für Wochen aus |
| D053 | Beginnt der Tag nach Mitternacht, hört Regu auf das Minutensignal von Android (`ACTION_TIME_TICK`), nur bei offener App (M16) | Den neuen Tag meldet Android nur um Mitternacht. Kein eigener Wecker nötig |
| D054 | Urlaub oder Pause ist eine eigene Seite mit Kalender darin, kein Blatt (M16) (Nutzer, 02.01.2027) | Ein Blatt mit Kalenderfenster darüber stapelt Fenster. Gewählt wird der letzte freie Tag, "Weiter am" steht als Ergebnis im Kopf. Eine neue Pause gilt erst mit dem Hauptknopf, Änderungen sofort |
| D055 | Testdaten liegen getrennt von den echten Aufgaben und Einstellungen, nicht dazwischen (M17) (Nutzer, 02.01.2027) | Ein Fehler im Testmodus kann so keine echte Aufgabe treffen |
| D056 | Zeichnungen liegen als eine Textdatei je Stil in `assets/motifs`, gezeichnet von `MotifDrawing` (M15) | Über 700 einzelne Symboldateien wären langsam zu bauen und nur über ihren Namen erreichbar. Gelesen wird eine Datei erst, wenn ihr Stil zu sehen ist |
| D057 | Beim Zusammenlegen gewinnt das Icon der Zielkategorie. Hat sie keins oder wurde eben eins gewählt, zieht das andere mit um (M15) | Vorschlag aus dem Plan, ergänzt: Es geht nichts verloren |
| D058 | Gespeichert wird der deutsche Name des Motivs. Die Sicherung bleibt Version 4, Icons kommen nur dazu (M15) | Lesbar in der Datei. Ältere Versionen von Regu können sie weiter einspielen, nur ohne Icons |
| D059 | Eine Kategorie wird auf einer eigenen Seite geändert, "Speichern" gilt für Name, Icon und Farbe zusammen (M15) | Wie bei der Aufgabe. Das Blatt von M11 hätte für die Icons ein zweites Fenster gebraucht |
| D060 | Drei Stufen: Werkstatt, Absichern, Version (M18). "Passt so" gibt auch den Merge frei (Nutzer, 02.01.2027) | Gründlich geprüft wird, was bleibt. Vorher lag ein Feature erst nach 21 bis 41 Minuten auf dem Handy |
| D061 | "Regu Probe" als eigene App, am PC gebaut und als Datei im Chat verschickt, kein ADB-Zugriff aufs Handy. Ihre Daten dürfen gelöscht werden (M18) (Nutzer, 02.01.2027) | Der lokale Schlüssel passt nicht zu "Regu Dev" (L009). Kein Warten auf GitHub, keine Umstellung alter Daten bei jedem Versuch |
| D062 | Reine Befehle (Prüflauf, CI, Merge) laufen in einer kleinen Haiku-Sitzung, alles mit Nachdenken in der Hauptsitzung (M18) (Nutzer, 02.01.2027) | Ein Schritt in der großen Sitzung liest rund dreimal so viel mit, auf dem teureren Modell |
| D063 | "Regu Dev" entsteht nur noch aus `main`, Zwischenstände der Werkstatt prüft die CI nicht (M18) (Nutzer, 02.01.2027) | Bisher landete auch Halbfertiges in "Regu Dev". Nach dem Merge wird derselbe Inhalt nicht ein zweites Mal getestet |
| D064 | Dateiauswahl, Neuinstallation und Neustart prüft UI Automator (`:devicetest`), die vier übrigen Abläufe bleiben bei Maestro (M18) (Nutzer, 02.01.2027) | Der Ersatz fand einen Fehler, den Maestro übersah. Alles umzubauen kostet Stunden und bringt dem Nutzer nichts, weil er auf die Abläufe nicht wartet |

## D009: Temporärer Dev-Schlüssel

- Er liegt als Datei am unveröffentlichten Release-Entwurf "Dev-Schlüssel (nicht löschen)". Jeder
  CI-Lauf verwendet ihn. So lassen sich neue Versionen über alte installieren.
- Er steht nie im Repo. Das Repo ist öffentlich, den Entwurf sehen trotzdem nur Personen mit
  Schreibrecht (ohne Anmeldung geprüft am 31.12.2026). **Den Entwurf nie veröffentlichen.** Für echte
  Veröffentlichungen ist der Schlüssel ungeeignet.
- Wird der Entwurf gelöscht, erzeugt die CI einen neuen Schlüssel. Dann muss "Regu Dev" einmal neu
  installiert werden, die Testdaten sind weg.
- Offen: endgültiger Schlüssel als GitHub-Secret, vor der ersten echten Version. "Regu" und
  "Regu Dev" sind getrennte Apps, Daten wandern per Export und Import (M04).
