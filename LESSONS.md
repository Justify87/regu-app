# Was nicht funktioniert hat

Zum Durchsuchen, nicht zum Durchlesen: Bei einem Fehler nach einem Wort aus der Meldung suchen.
Eine Zeile je Eintrag, neue unten. Nur eintragen, was wirklich passiert ist. Überholtes löschen.
Bereiche: build, data, ui, test, ci, cloud, pc.

| ID | Bereich | Was passiert ist | Ursache | So geht es |
|---|---|---|---|---|
| L001 | build | `checkDebugAarMetadata FAILED`, "requires ... to compile against version 37.1" | Compose 1.13.1 verlangt Android 37.1 | `compileSdkMinor = "1"` im Versionskatalog. Bei Compose-Updates zuerst hier nachsehen |
| L002 | build | Material 3 1.6.0-alpha03 hätte ganz Compose auf 1.14.0-alpha03 gezogen | Abhängigkeiten der Alpha gelten für die ganze App | Vor jeder Alpha die `.pom` auf mitgezogene Versionen prüfen (D005) |
| L003 | build | Lint `Instantiatable`: "should provide a default constructor" an `MainActivity`, `lintVitalDev` bricht ab | Fehlalarm, Metro erzeugt die Activity | `tools:ignore` nur an dieser Activity, Regel nicht global abschalten |
| L004 | cloud | `429 Too Many Requests` von Maven Central | Viele Cloud-Sitzungen teilen sich eine Adresse, kein Versionsproblem | Spiegel `maven-central.storage-download.googleapis.com/maven2` lokal in `~/.gradle/init.d`, nie im Repo |
| L005 | test | Tests in `:core:domain` wären in der CI nie gelaufen | `testDebugUnitTest` gibt es nur in Android-Modulen | Immer `:core:domain:test` mit angeben |
| L006 | ci | "Artifact storage quota has been hit", Upload scheitert | Actions-Speicher des Kontos war durch ein anderes Repo verbraucht | APK als Vorab-Release statt als Artefakt (D012) |
| L007 | cloud | Release oder Secret anlegen: HTTP 403 "not permitted" | Cloud-Sitzungen dürfen das nicht | Über die CI erledigen oder am PC |
| L008 | cloud | `curl` ohne Anmeldung an api.github.com zeigte trotzdem den privaten Entwurf | Der Proxy der Cloud hängt die Anmeldung an | Öffentliche Sichtbarkeit über github.com prüfen, nicht über die API |
| L009 | pc | Lokal gebaute "Regu Dev" lässt sich nicht über die von GitHub installieren | Verschiedene Signierschlüssel | Lokal nur im Emulator. Auf dem Handy die APK aus dem Vorab-Release |
