---
name: version
description: Bereitet eine echte Version von Regu zum Herausgeben vor. Nur verwenden, wenn der Nutzer ausdrücklich eine Version oder ein Release will.
---
# Version herausgeben

Jeder Schritt mit dem Nutzer, Veröffentlichen nur nach eigener Freigabe. "Passt so" zu einem Feature reicht dafür nicht.

1. **Klären:** Was ist seit der letzten Version neu, wer bekommt sie, auf welchem Weg?
2. **Signierschlüssel:** Ohne endgültigen Schlüssel keine echte Version (D009). Er entscheidet für immer, ob Updates möglich sind.
3. **Voller Emulator-Lauf** (`scripts/geraetetest.sh`, `scripts/ablaeufe.sh`), samt Neuinstallation mit Einspielen der Sicherung.
4. **Auf dem echten Handy, durch den Nutzer:** Update über die vorige Version mit echten alten Daten, Sichern und Einspielen,
   Alltag, TalkBack. Eine kurze Liste zum Abhaken geben.
5. **Tempo:** Startprofil neu aufzeichnen (`scripts/startprofil.sh`). Die Messung am Handy nur, wenn der Nutzer sie will (M05).
6. **Lizenzen** unter "Über Regu" und Texte auf Deutsch und Englisch vollständig?
7. Befehle zum Bauen und Veröffentlichen führt eine Haiku-Sitzung aus, Entscheidungen fallen hier.
