package io.github.justify87.regu.devicetest

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Was nur ein Gerät zeigt: die Dateiauswahl von Android, echte Neuinstallation und echter Neustart.
 * Was in der Datei steht, die Rückfrage beim Einspielen und Fehlerfälle prüfen `BackupTest` und `FolderBackupTest`
 * am PC. Darum genügen hier die einfachsten Aufgaben.
 */
@RunWith(AndroidJUnit4::class)
class BackupDeviceTest {
    private val phone = Phone()
    private val run = System.currentTimeMillis()
    private val file = "regu-geraetetest-$run.json"
    private val folder = "regu-geraetetest-$run"

    /** Nur was dieser Lauf selbst angelegt hat. */
    @After
    fun clean() {
        phone.shell("find /sdcard/Documents /sdcard/Download -maxdepth 1 -name $file -delete")
        phone.shell("rm -rf /sdcard/Documents/$folder")
    }

    @Test
    fun backupFileSurvivesReinstall() = with(phone) {
        openEmpty()
        addTask("Bad putzen")
        tap("Bad putzen erledigen")
        see("Bad putzen ist heute erledigt")
        openSettings()
        scrollTo("Jetzt sichern")
        tap("Jetzt sichern")
        saveFileAs(file)
        see("1 Aufgabe gesichert")

        reinstall()
        open()
        see(Regex("Noch keine Aufgaben.*"))
        restore(file)
        see("1 Aufgabe eingespielt")
        tap("Zurück")
        see("Bad putzen ist heute erledigt")
    }

    @Test
    fun folderStaysAllowedAfterRestart() = with(phone) {
        shell("mkdir /sdcard/Documents/$folder")
        openEmpty()
        addTask("Erste Aufgabe")
        openSettings()
        tap("Automatisch sichern")
        tap("Ordner wählen")
        scrollTo(folder)
        tap(folder)
        tap(Regex("(?i)Diesen Ordner verwenden"))
        tap(Regex("(?i)Zulassen"))
        scrollTo("Zuletzt heute")

        // Erst nach dem Beenden zeigt sich, ob Android die Erlaubnis für den Ordner behalten hat.
        quit()
        open()
        addTask("Zweite Aufgabe")
        home()
        val saved = until("Die zweite Aufgabe ist nicht gesichert") {
            shell("grep -rl Zweite /sdcard/Documents/$folder").takeIf(String::isNotEmpty)
        }

        openEmpty()
        restore(saved.substringAfterLast('/'))
        see("2 Aufgaben eingespielt")
    }

    private fun Phone.addTask(name: String) {
        tap("Neue Aufgabe")
        type(name)
        pressEnter() // schließt die Tastatur
        tap("Hinzufügen") // Tag und Abstand sind vorgeschlagen
        gone("Hinzufügen")
    }

    private fun Phone.openSettings() {
        tap("Mehr")
        tap("Einstellungen")
    }

    private fun Phone.restore(name: String) {
        openSettings()
        scrollTo("Sicherung einspielen")
        tap("Sicherung einspielen")
        scrollTo(name)
        tap(name)
    }
}
