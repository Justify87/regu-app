---
name: abschluss
description: Schließt ein Arbeitspaket oder einen Meilenstein in Regu ab. Verwenden, wenn die Umsetzung fertig ist, die Sitzung endet oder der Nutzer "Abschluss", "Übergabe" oder "mach Schluss für heute" sagt.
---
# Abschluss

1. **Prüfen:** `scripts/check-rules.sh`, dann Tests und Lint (Befehle in `CLAUDE.md`). Hat sich die
   Oberfläche geändert, die Bilder in `feature/tasks/build/bilder` ansehen. Am Ende eines Meilensteins
   auch die fünf Maestro-Abläufe (`scripts/ablaeufe.sh`). Bei Fehlern: beheben oder ehrlich melden.
2. **Gelerntes sichern:** Hat etwas nicht funktioniert und Zeit gekostet? Eine Zeile in `LESSONS.md`.
   Gilt es dauerhaft für einen Teil des Codes, zusätzlich als Regel in `.claude/rules/`.
3. **Entscheidungen sichern:** Neue Weichenstellung? Eine Zeile in `DECISIONS.md`.
4. **Stand überschreiben:** `docs/STATUS.md` neu schreiben, höchstens 30 Zeilen: Meilenstein, was
   offen ist, nächster Schritt. Alten Text löschen, die Geschichte steht in Git.
5. **Status in `SPEC.md`:** IMPLEMENTED, wenn der Nachweis noch fehlt. VERIFIED nur mit Beleg.
6. **Commit und Push** auf den Arbeitszweig. Kein Merge.
7. **Dem Nutzer zeigen:** Ergebnis in Alltagssprache, Screenshots, was er prüfen soll, offene Fragen.
   Dann stoppen.
8. **Übergabe:** Steht nur noch Merge oder CI-Prüfung an, nach Freigabe
   selbst eine frische Haiku-Sitzung mit diesem Auftrag starten, nie den Nutzer darum bitten:

   ```
   Repo: Justify87/regu-app, PR Nr. <n>, Zweig <name>, letzter Commit <sha>.
   Stand: <ein Satz>. Freigabe des Nutzers für den Merge: <ja/nein>.
   Aufgabe: CI prüfen. Nur bei grün und Freigabe: PR auf bereit setzen und nach main mergen.
   Klappt es in 3 Anläufen nicht, stoppen und ein stärkeres Modell vorschlagen.
   ```
