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
| L009 | pc | Lokal gebaute "Regu Dev" lässt sich nicht über die von GitHub installieren | Verschiedene Signierschlüssel | Lokal nur im Emulator. Auf dem Handy "Regu Dev" aus dem Vorab-Release, Lokales als "Regu Probe" (D061) |
| L010 | pc | `sdkmanager` meldet "Package x86_64 not found", installiert Plattform und Abbild nicht | Windows trennt Argumente an .bat-Dateien am Strichpunkt | `android sdk install platforms/android-37.1`, Namen mit Schrägstrich |
| L011 | pc | `gradlew.bat` nach dem Klonen sofort geändert, Branchwechsel bricht ab | Lag mit CRLF im Repo, `.gitattributes` erwartet dort LF | `git add --renormalize gradlew.bat` und einchecken |
| L012 | pc | Android Studio bringt Java 25 mit, Projekt und CI nutzen Java 21 | Neue Studio-Version | Temurin 21 installieren, `JAVA_HOME` darauf setzen, nicht auf `jbr` |
| L013 | pc | `java`, `adb` und `maestro` in Claude Code nicht gefunden, obwohl installiert | Laufende Programme kennen neue Umgebungsvariablen nicht | Claude-App ganz beenden (auch im Infobereich) und neu öffnen |
| L014 | build | "Timeout waiting to lock Configuration Cache", Build scheitert nach grünen Aufgaben | Zwei Gradle-Aufrufe liefen gleichzeitig im selben Ordner | Alle Aufgaben in einen Aufruf packen, Gradle verteilt sie selbst. Gleichzeitig geht es nur in einer eigenen Kopie (`scripts/absichern.sh`) |
| L015 | pc | Emulator bricht ab: "Inconsistent display size", `skin.name` passt nicht zu `hw.lcd` | Die `config.ini` des Emulators hatte noch die Größe des Pixel 8 Pro | In `E:\Android\avd\regu.avd\config.ini` `hw.lcd.width=1440` und `hw.lcd.height=3168` setzen |
| L016 | ui | Liste würde einer Karte nachlaufen, die beim Abhaken nach unten wandert | `LazyColumn` hält sich am Schlüssel der ersten sichtbaren Karte fest | `requestScrollToItem` in einem `SideEffect`, siehe `TaskListScreen.kt` |
| L017 | test | Maestro ändert das Datum im Textfeld des Material-Kalenders nicht, `eraseText` löscht nichts | Nach dem Antippen steht der Cursor am Anfang des Feldes | Den Tag im Kalenderblatt antippen, siehe `teile/tag-waehlen.yaml` |
| L018 | test | Maestro tippt nach "Speichern" das Falsche an | Das alte Formular blendet noch aus, sein Text ist noch da | Erst `assertNotVisible: "Speichern"`, dann weiter |
| L019 | pc | Maestro-Teil bricht mit `WindowsPathParser` ab | Der Name des Ablaufs wird zum Ordner, Windows verbietet darin Doppelpunkte | Kein `:` in `name` |
| L020 | data | KSP: "not a valid name: import" | Room lehnt Kotlin-Schlüsselwörter als Funktionsnamen im Dao ab | Anders nennen, z. B. `importRecords` |
| L021 | ui | Blatt schließt nach dem Umweg über den Verlauf nicht mehr | Navigation 3 (1.2.2) gibt einem Overlay bei der Rückkehr eine Lebensdauer, die nie startet, `collectAsStateWithLifecycle` liefert dann nichts | `LocalLifecycleOwner` der App hineinreichen, siehe `SheetScene.kt` |
| L022 | ui | Wegwischen verliert Getipptes, `confirmValueChange` hält das Blatt nicht auf | `ModalBottomSheet` merkt sich `onDismissRequest` vom ersten Zeichnen | Aktuellen Stand per `rememberUpdatedState` abfragen, Blatt bei Bedarf mit `show()` zurückholen |
| L023 | test | Ablauf war grün, obwohl Wegwischen kaputt war | `hideKeyboard` drückt Zurück, manchmal doppelt, und löste die Nachfrage selbst aus | `hideKeyboard` in Blättern weglassen |
| L024 | ui | `ExtendedFloatingActionButton` hat keinen Namen für Vorlesehilfen | Sein Text wird nicht weitergegeben | Namen zusätzlich als `contentDescription` am Symbol |
| L025 | pc | Emulator ist nach dem Start wieder englisch, Abläufe scheitern | Er lädt einen alten Schnappschuss; das Speichern eines neuen ließ ihn abstürzen | Mit `-no-snapshot` starten, dann bleibt die Sprache erhalten |
| L026 | pc | Emulator taucht nicht in `adb devices` auf | Er wartet auf ein Fenster, das nach einem Absturzbericht fragt | `-crash-report-mode never` |
| L027 | tempo | Scrollen im Emulator mal 4, mal 8 ms je Bild, bei gleicher App | Der Emulator schwankt je nach Auslastung des PCs | Fassungen abwechselnd messen, gültig nur am Handy (D014) |
| L028 | test | Alle Robolectric-Tests (Datenbank, Sicherung, App) waren von Anfang an grün, liefen aber nie, auch nicht in der CI | `robolectric.enabledSdks=36` filtert nur. `targetSdk` 37 passte nicht, also blieb kein Test übrig, ohne Meldung | `sdk=36` in `build-logic/robolectric`, kein Filter. Im Zweifel die Zahl der Tests in `build/test-results` ansehen |
| L029 | test | DataStore-Test: "Unable to rename ... .tmp" unter Windows | Ohne Robolectric nimmt DataStore ein Umbenennen, das nichts ersetzt | Test mit `RobolectricTestRunner` |
| L030 | test | Maestro verliert den ersten Buchstaben ("Ad putzen") | Es tippt, bevor das Blatt den Cursor gesetzt hat | `waitForAnimationToEnd` vor `inputText` |
| L031 | ui | Titel und Kreuz im Dunkeln unsichtbar, alle Tests grün | `Column` mit `background` setzt keine Textfarbe, der Standard ist Schwarz | Ganze Seiten in `Surface` oder `Scaffold` legen und jede neue Seite dunkel ansehen |
| L032 | test | Maestro-Lauf galt als grün, war aber nur abgeschnitten | `timeout` beendet die Ausgabe ohne Fehler, es fehlt nur die Erfolgsmeldung | Im Hintergrund laufen lassen und auf `Passed` und den Rückgabewert achten |
| L034 | test | Maestro findet getippten Text im Namensfeld nicht, obwohl er zu sehen ist | Das Feld meldet sich anders als normaler Text | Erst nach dem Speichern in der Liste prüfen |
| L033 | test | Lokale App lässt sich im Emulator nicht installieren: "VERSION_DOWNGRADE", dann "signatures do not match" | Vorher lief dort die Fassung von GitHub: höhere Nummer, anderer Schlüssel | Im Emulator zuerst `adb uninstall`. Dort liegen nur Testdaten, auf dem Handy niemals |
| L035 | test | Bild vom PC zeigt die Seite, aber nicht das offene Blatt | `captureToImage` nimmt auch beim Blatt das Hauptfenster auf | Fenster mit `ShadowDialog` holen und mit `PixelCopy` aufnehmen, siehe `PicturesTest` |
| L036 | test | Test bleibt grün, obwohl "Rückgängig" fälschlich stehen bleibt | Beim Warten läuft die Testuhr weiter, der Hinweis verschwindet nach 10 s von selbst | Nur kurz warten (2 s), siehe `TasksTest` |
| L037 | ui | Blatt von unten schwebt in der Mitte und verdeckt die Vorschau | Eine Höchsthöhe am `ModalBottomSheet` selbst verschiebt auch seine Endlage | Den Inhalt begrenzen, nicht das Blatt, siehe `ChoiceSheet` |
| L038 | android | Beim Wegwischen der App ging die letzte Änderung verloren, `onStop` kam zu spät | Android beendet den Prozess unter einer Sekunde nach dem Wegwischen | Wichtiges schon in `onPause` beginnen und beim Start nachholen |
| L039 | test | Ordner-Erlaubnis war nach dem Neustart des Emulators weg | Android schreibt dauerhafte Erlaubnisse erst nach rund 10 s auf | Im Test 20 s warten, dann `adb reboot` |
| L040 | build | Metro: "error processing type Provider<out <error>>" in `:app` | Ein Typ aus einer Bibliothek, die nur `:core:data` kennt, war einzeln angemeldet | Eine eigene Klasse darum anmelden, siehe `StoredSettings` |
| L041 | test | Zwei Maestro-Abläufe fanden "Sicherung einspielen" nicht mehr | Neue Zeilen machten die Einstellungsseite länger, der Knopf lag unterhalb des Bildes | In Einstellungen vor dem Antippen `scrollUntilVisible` |
| L042 | test | Ablauf fand seine Sicherungsdatei in der Dateiauswahl nicht, obwohl sie da war | Im Emulator sammeln sich Testdateien, die neue lag unter dem Bildrand | Vor dem Antippen rollen (`scrollTo`), Dateien je Lauf eindeutig benennen und danach löschen |
| L043 | test | Antippen von "Sicherung einspielen" blieb im Test ohne Wirkung | Der Hinweis "2 Aufgaben gesichert" lag über dem Knopf, weil die Seite eine Zeile länger wurde | Erst `dontSee` auf den Hinweis, dann tippen |
| L044 | test | Gerätetest speicherte in der Dateiauswahl unter dem vorgeschlagenen statt dem getippten Namen | `android:id/title` tragen auch die Dateien in der Liste, nicht nur das Namensfeld | Zusätzlich auf `EditText` einschränken und den Text gegenlesen |
| L045 | test | Gerätetest traf nach dem Tippen eine Taste der Tastatur statt "Übernehmen" | Die Tastatur fährt auch ohne Animationen verzögert hoch und verschiebt das Blatt | Nach `type` eine halbe Sekunde Ruhe abwarten und nur antippen, was still steht (`Phone.act`) |
| L046 | test | Gerätetests wurden von Lauf zu Lauf langsamer, der Emulator brauchte 400 ms je Bild, obwohl PC und Grafikkarte frei waren | Mit Fenster im Hintergrund zeichnet er stark gebremst, warum genau ist offen | Emulator mit `-no-window` starten. Tempo prüfen mit `dumpsys gfxinfo <Paket>` |
| L047 | ci | Erster Lauf auf `main` nach M18 rot: `scripts/schon-gruen.sh: Permission denied` | Unter Windows angelegte Skripte sind in Git nicht als ausführbar markiert, und auf dem Arbeitszweig lief das Skript nie | `git update-index --chmod=+x <Datei>`, `check-rules.sh` prüft es jetzt |
| L048 | test | `SQLITE_CANTOPEN` in einem einzelnen Robolectric-Test, die anderen der Klasse laufen | Der Testname wird Teil des Datenbankpfads, mit langem Namen ist er für Windows zu lang | Testnamen kürzen |
