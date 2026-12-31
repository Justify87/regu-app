# Nach Version 1, einzeln zu entscheiden

Erst lesen, wenn der Nutzer eines davon anstößt. Jedes wird ein eigener Meilenstein.

| Idee | Version (Stand 31.12.2026) | Grenze |
|---|---|---|
| Endgültiger Signierschlüssel | – | Pflicht vor der ersten echten Version (D009) |
| Erinnerungen | – | Eigenes Modul `:feature:reminders` |
| Widget mit Glance | 1.3.0-alpha02 | Normaler Weg. Skill `system/glance-canonical-layouts/SKILL.md` |
| Widget mit Remote Compose | 1.0.0-alpha25 | Unter Android 16 gar nicht, am besten ab Android 17 |
| AppFunctions: Assistent hakt Aufgaben ab | 1.1.0-alpha01 | Ab Android 16. Offen, ob ein Assistent es auf dem Gerät nutzt. Skill `device-ai/appfunctions/SKILL.md` |
| Navigation 3 mit Deferred-Animationen | 1.3.0-alpha07 | Hängt an Compose Animation 1.14 (Alpha), betrifft damit die ganze App (L002) |
| Mesh Gradients als Hintergrund | in Compose ab 1.12 | Nur, wenn das Scrollen flüssig bleibt |

Vorlage für Widgets: https://github.com/android/platform-samples (`samples/user-interface/appwidgets`).
