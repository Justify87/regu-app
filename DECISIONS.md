# Entscheidungen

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

## D009: Temporärer Dev-Schlüssel

- Der erste CI-Lauf erzeugt den Schlüssel und bewahrt ihn als privates Artefakt `regu-dev-key` auf.
  Jeder weitere Lauf verwendet ihn wieder. So lassen sich neue Versionen über alte installieren.
- Er steht nie im Repo. Wer Lesezugriff auf das private Repo hat, kann ihn aber herunterladen.
  **Bevor das Repo öffentlich wird, muss er weg.** Für echte Veröffentlichungen ist er ungeeignet.
- Läuft 90 Tage lang kein Build, geht er verloren. Dann muss "Regu Dev" einmal neu installiert
  werden, die Testdaten sind weg.
- Offen: endgültiger Schlüssel als GitHub-Secret, vor der ersten echten Version. "Regu" und
  "Regu Dev" sind getrennte Apps, Daten wandern per Export und Import (M04).
