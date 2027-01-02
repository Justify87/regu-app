package io.github.justify87.regu.devicetest

import android.graphics.Rect
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import java.util.concurrent.TimeoutException
import java.util.regex.Pattern

internal const val APP = "io.github.justify87.regu.dev"

/** Hierhin legt `scripts/geraetetest.sh` die App, damit ein Test sie neu installieren kann. */
private const val APK = "/data/local/tmp/regu-dev.apk"
private const val FIELD = "android.widget.EditText"
private const val TIMEOUT = 10_000L
private const val LOADING = 500L

/**
 * Das Handy, wie der Nutzer es bedient: Alles wird über den sichtbaren Text oder die Beschreibung angesprochen.
 * Jede Funktion wartet selbst, feste Wartezeiten sind nicht nötig.
 */
internal class Phone {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)

    init {
        // Sonst wartet UI Automator vor jeder einzelnen Suche eine halbe Sekunde. Gewartet wird stattdessen in [settle].
        Configurator.getInstance().waitForIdleTimeout = 0
    }

    fun shell(command: String): String = device.executeShellCommand(command).trim()

    /** Öffnet die App ganz ohne Daten. */
    fun openEmpty() {
        home() // ein gescheiterter Test kann die Dateiauswahl offen gelassen haben
        quit()
        check(shell("pm clear $APP") == "Success") { "$APP ist nicht installiert" }
        open()
        see(Regex("Noch keine Aufgaben.*"))
    }

    /** Wie ein Tipp auf das App-Symbol. */
    fun open() {
        val result = shell("am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $APP/io.github.justify87.regu.MainActivity")
        check("Status: ok" in result) { "Die App startet nicht: $result" }
    }

    /** Beendet die App ganz, wie ein Neustart des Handys. */
    fun quit() {
        shell("am force-stop $APP")
        until("Die App läuft noch") { if (shell("pidof $APP").isEmpty()) Unit else null }
    }

    fun reinstall() {
        shell("pm uninstall $APP")
        check("package:$APP" !in shell("pm list packages $APP").lines()) { "Die App ist noch installiert" }
        check(shell("pm install $APK") == "Success") { "Die App lässt sich nicht installieren" }
    }

    fun home() {
        device.pressHome()
    }

    fun tap(text: String) = tap(text.exactly())
    fun tap(text: Regex) = tap(text.toPattern())
    fun see(text: String) = see(text.exactly())
    fun see(text: Regex) = see(text.toPattern())

    private fun tap(text: Pattern) {
        act("Nicht gefunden: $text", { now(text) }) { it.click() }
    }

    private fun see(text: Pattern) {
        find(text)
    }

    /** Wartet, bis der Text weg ist, etwa weil ein Blatt zugegangen ist. */
    fun gone(text: String) = until("Noch da: $text") { if (now(text.exactly()) == null) Unit else null }

    /** Blättert seitenweise, bis der Text zu sehen ist, am Ende angekommen wieder zurück. */
    fun scrollTo(text: String) {
        val wanted = text.exactly()
        var direction = AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        settle(LOADING) // Listen laden oft nach
        until("Auch nach dem Blättern nicht gefunden: $text", 3 * TIMEOUT) {
            now(wanted) ?: run {
                if (!turnPage(direction)) {
                    direction = AccessibilityNodeInfo.ACTION_SCROLL_FORWARD + AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD - direction
                }
                settle()
                null
            }
        }
    }

    /** Ohne Wischgeste, die dauert je Seite zwei Sekunden. Gibt am Ende der Liste `false` zurück. */
    private fun turnPage(direction: Int): Boolean {
        fun all(node: AccessibilityNodeInfo): Sequence<AccessibilityNodeInfo> =
            sequenceOf(node) + (0 until node.childCount).asSequence().mapNotNull(node::getChild).flatMap(::all)
        val root = instrumentation.uiAutomation.rootInActiveWindow ?: return true
        // Die höchste, denn auch die Filterleiste der Dateiauswahl lässt sich rollen, aber nur seitwärts.
        val list = all(root).filter { it.isScrollable }.maxByOrNull { node -> Rect().also(node::getBoundsInScreen).height() }
        return list?.performAction(direction) ?: true
    }

    /** Schreibt in das Feld, in dem der Cursor steht. Was darin stand, wird ersetzt. */
    fun type(text: String) {
        write(By.focused(true).clazz(FIELD), text)
        settle(LOADING) // die Tastatur fährt noch hoch und verschiebt alles
    }

    fun pressEnter() {
        device.pressEnter()
    }

    /** In der Dateiauswahl von Android: gibt der Datei einen Namen und legt sie an. */
    fun saveFileAs(name: String) {
        write(By.res("android:id/title").clazz(FIELD), name) // dieselbe Kennung haben auch die Dateien in der Liste
        tapOn(By.res("android:id/button1"))
    }

    fun <T : Any> until(message: String, timeout: Long = TIMEOUT, ready: () -> T?): T {
        val end = SystemClock.uptimeMillis() + timeout
        while (true) {
            ready()?.let { return it }
            if (SystemClock.uptimeMillis() > end) throw AssertionError("$message\nZu sehen war: ${visible()}")
            SystemClock.sleep(30)
        }
    }

    private fun write(field: BySelector, text: String) {
        // Gegenlesen, damit nie still unter einem anderen Namen gespeichert wird.
        until("Im Feld steht nicht: $text") {
            try {
                val found = device.findObject(field)
                if (found != null && found.text != text) found.text = text
                settle()
                if (device.findObject(field)?.text == text) Unit else null
            } catch (_: StaleObjectException) {
                null
            }
        }
    }

    private fun tapOn(what: BySelector) {
        act("Nicht gefunden: $what", { device.findObject(what) }) { it.click() }
    }

    /** Zeichnet sich die Seite zwischen Finden und Antippen neu, ist das Gefundene veraltet. Dann ist noch nichts passiert, also noch einmal. */
    private fun act(message: String, find: () -> UiObject2?, action: (UiObject2) -> Unit) {
        until(message) {
            try {
                val before = find()?.visibleBounds ?: return@until null
                settle()
                // Nur antippen, was still steht, sonst trifft es den Nachbarn.
                find()?.takeIf { it.visibleBounds == before }?.let(action)
            } catch (_: StaleObjectException) {
                null
            }
        }
    }

    /** Bis sich auf dem Bildschirm kurz nichts mehr tut. Animationen sind aus, darum genügt wenig. */
    private fun settle(quiet: Long = 150) = try {
        instrumentation.uiAutomation.waitForIdle(quiet, 5_000)
    } catch (_: TimeoutException) {
        // Etwas bewegt sich dauernd. Ob das Gesuchte da ist, zeigt die Suche.
    }

    private fun find(text: Pattern): UiObject2 = until("Nicht gefunden: $text") { now(text) }

    private fun now(text: Pattern): UiObject2? = device.findObject(By.text(text)) ?: device.findObject(By.desc(text))

    private fun visible(): List<String> =
        device.findObjects(By.pkg(Pattern.compile("(?!com\\.android\\.systemui).*"))).mapNotNull {
            runCatching { it.text ?: it.contentDescription }.getOrNull()?.takeIf(String::isNotBlank)
        }.take(40)

    private fun String.exactly(): Pattern = Pattern.compile(Pattern.quote(this))
}
