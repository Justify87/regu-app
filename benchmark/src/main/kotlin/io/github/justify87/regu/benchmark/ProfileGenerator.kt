package io.github.justify87.regu.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Zeichnet auf, welcher Code bei Start, Scrollen, Blatt und Verlauf läuft. Aufruf: scripts/startprofil.sh */
@RunWith(AndroidJUnit4::class)
class ProfileGenerator {
    @get:Rule val rule = BaselineProfileRule()

    @Test
    fun start() = rule.collect(packageName = APP, maxIterations = 6, includeInStartupProfile = true) {
        seed()
        openList()
    }

    @Test
    fun alltag() = rule.collect(packageName = APP, maxIterations = 6, includeInStartupProfile = false) {
        seed()
        openList()
        repeat(3) { fling(down = true) }
        repeat(3) { fling(down = false) }
        tap(By.descEndsWith(" erledigen")) // abhaken
        tap(By.textStartsWith("Aufgabe "))
        tap(By.text("Verlauf"))
        tap(By.desc("Zurück"))
        tap(By.desc("Schließen"))
        tap(By.desc("Neue Aufgabe"))
        tap(By.desc("Schließen"))
    }

    private fun MacrobenchmarkScope.tap(what: BySelector) {
        checkNotNull(device.wait(Until.findObject(what), 5_000)) { "Nicht gefunden: $what" }.click()
        device.waitForIdle()
    }
}
