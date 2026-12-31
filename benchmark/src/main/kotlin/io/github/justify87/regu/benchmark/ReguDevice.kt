package io.github.justify87.regu.benchmark

import android.os.SystemClock
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

/** Eigene App "Regu Messung". Die Aufgaben in "Regu" und "Regu Dev" bleiben unberührt. */
internal const val APP = "io.github.justify87.regu.benchmark"

/** Legt 500 Testaufgaben an, siehe `SeedReceiver` in `app/src/benchmark`. */
internal fun MacrobenchmarkScope.seed() {
    val result = device.executeShellCommand("am broadcast -f 32 -n $APP/io.github.justify87.regu.SeedReceiver")
    check("result=500" in result) { "Testaufgaben fehlen: $result" }
}

internal fun MacrobenchmarkScope.openList() {
    pressHome()
    startAndWaitForList()
}

/** Die Messung endet erst, wenn die Aufgaben zu sehen sind, nicht beim leeren Fenster. */
internal fun MacrobenchmarkScope.startAndWaitForList() {
    startActivityAndWait()
    check(device.wait(Until.hasObject(By.textStartsWith("Aufgabe ")), 10_000)) { "Liste erscheint nicht" }
}

/** Kräftige Wischer wie mit dem Daumen. [down]: weiter nach unten in der Liste. */
internal fun MacrobenchmarkScope.fling(down: Boolean) {
    val x = device.displayWidth / 2
    val low = device.displayHeight * 3 / 4
    val high = device.displayHeight / 4
    if (down) device.swipe(x, low, x, high, 8) else device.swipe(x, high, x, low, 8)
    SystemClock.sleep(1_000) // ausrollen lassen, gerade das wird gemessen
}
