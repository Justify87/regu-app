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
| L010 | pc | `sdkmanager` meldet "Package x86_64 not found", installiert Plattform und Abbild nicht | Windows trennt Argumente an .bat-Dateien am Strichpunkt | `android sdk install platforms/android-37.1`, Namen mit Schrägstrich |
| L011 | pc | `gradlew.bat` nach dem Klonen sofort geändert, Branchwechsel bricht ab | Lag mit CRLF im Repo, `.gitattributes` erwartet dort LF | `git add --renormalize gradlew.bat` und einchecken |
| L012 | pc | Android Studio bringt Java 25 mit, Projekt und CI nutzen Java 21 | Neue Studio-Version | Temurin 21 installieren, `JAVA_HOME` darauf setzen, nicht auf `jbr` |
| L013 | pc | `java`, `adb` und `maestro` in Claude Code nicht gefunden, obwohl installiert | Laufende Programme kennen neue Umgebungsvariablen nicht | Claude-App ganz beenden (auch im Infobereich) und neu öffnen |
| L014 | build | "Timeout waiting to lock Configuration Cache", Build scheitert nach grünen Aufgaben | Zwei Gradle-Aufrufe liefen gleichzeitig im selben Ordner | Alle Aufgaben in einen Aufruf packen, Gradle verteilt sie selbst |
| L015 | pc | Emulator bricht ab: "Inconsistent display size", `skin.name` passt nicht zu `hw.lcd` | Die `config.ini` des Emulators hatte noch die Größe des Pixel 8 Pro | In `E:\Android\avd\regu.avd\config.ini` `hw.lcd.width=1440` und `hw.lcd.height=3168` setzen |
| L016 | ui | Liste würde einer Karte nachlaufen, die beim Abhaken nach unten wandert | `LazyColumn` hält sich am Schlüssel der ersten sichtbaren Karte fest | `requestScrollToItem` in einem `SideEffect`, siehe `TaskListScreen.kt` |
| L017 | test | Maestro ändert das Datum im Textfeld des Material-Kalenders nicht, `eraseText` löscht nichts | Nach dem Antippen steht der Cursor am Anfang des Feldes | Den Tag im Kalenderblatt antippen, siehe `abhaken-und-rueckgaengig.yaml` |
| L018 | test | Maestro tippt nach "Speichern" das Falsche an | Das alte Formular blendet noch aus, sein Text ist noch da | Erst `assertNotVisible: "Speichern"`, dann weiter |
| L019 | pc | Maestro-Teil bricht mit `WindowsPathParser` ab | Der Name des Ablaufs wird zum Ordner, Windows verbietet darin Doppelpunkte | Kein `:` in `name` |
| L020 | data | KSP: "not a valid name: import" | Room lehnt Kotlin-Schlüsselwörter als Funktionsnamen im Dao ab | Anders nennen, z. B. `importRecords` |
| L021 | pc | Emulator ist nach dem Start wieder englisch, Abläufe scheitern | Er lädt einen alten Schnappschuss; das Speichern eines neuen ließ ihn abstürzen | Mit `-no-snapshot` starten, dann bleibt die Sprache erhalten |
| L022 | pc | Emulator taucht nicht in `adb devices` auf | Er wartet auf ein Fenster, das nach einem Absturzbericht fragt | `-crash-report-mode never` |
| L023 | tempo | Scrollen im Emulator mal 4, mal 8 ms je Bild, bei gleicher App | Der Emulator schwankt je nach Auslastung des PCs | Fassungen abwechselnd messen, gültig nur am Handy (D014) |
