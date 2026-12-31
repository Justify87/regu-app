package io.github.justify87.regu.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Verlässliche Werte liefert nur das echte Handy (D014). Aufruf: scripts/tempo.sh */
@RunWith(AndroidJUnit4::class)
class TempoTest {
    @get:Rule val rule = MacrobenchmarkRule()

    /** So übersetzt Android eine frisch installierte App: nur, was das mitgelieferte Profil nennt. */
    private val likeFreshInstall = CompilationMode.Partial()

    @Test
    fun start() = rule.measureRepeated(
        packageName = APP,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = likeFreshInstall,
        startupMode = StartupMode.COLD,
        iterations = 15,
        setupBlock = {
            if (iteration == 0) seed()
            pressHome()
        },
    ) {
        startAndWaitForList()
    }

    @Test
    fun scrollen() = rule.measureRepeated(
        packageName = APP,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = likeFreshInstall,
        iterations = 6,
        setupBlock = {
            if (iteration == 0) seed()
            killProcess() // Jedes Mal frisch: Beim ersten Wischen ruckelt es am ehesten.
            openList()
        },
    ) {
        repeat(4) { fling(down = true) }
        repeat(2) { fling(down = false) }
    }
}
