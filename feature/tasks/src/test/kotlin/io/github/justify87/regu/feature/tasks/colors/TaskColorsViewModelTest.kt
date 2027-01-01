package io.github.justify87.regu.feature.tasks.colors

import androidx.lifecycle.ViewModelStore
import io.github.justify87.regu.core.domain.Gradient
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.Stop
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskColorsViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val blue = Shade(0.7f, 0.1f, 260f)
    private val template = Gradient(null, listOf(Stop(0f, null), Stop(1f, Shade(0.7f, 0.17f, 27f))))
    private val own = template.copy(upcoming = Shade(0.9f, 0.05f, 150f))

    /** Speichert langsam, wie ein beschäftigtes Handy. */
    private class SlowSettings(colors: TaskColors) : Settings {
        override val current = MutableStateFlow(UserSettings(taskColors = colors))
        var writes = 0

        override suspend fun change(change: (UserSettings) -> UserSettings) {
            delay(50)
            writes++
            current.update(change)
        }
    }

    @Before fun before() = Dispatchers.setMain(dispatcher)

    @After fun after() = Dispatchers.resetMain()

    private fun TestScope.watched(settings: Settings) =
        TaskColorsViewModel(settings).also { model -> backgroundScope.launch(dispatcher) { model.uiState.collect {} } }

    private val TaskColorsViewModel.ready get() = uiState.value as TaskColorsUiState.Ready

    private fun TaskColorsViewModel.change(change: (TaskColors) -> TaskColors) = onAction(TaskColorsAction.Change(change))

    @Test
    fun `beim Schieben eines Reglers ist jeder Stand sofort zu sehen und der letzte gespeichert`() = runTest(dispatcher) {
        val settings = SlowSettings(TaskColors())
        val model = watched(settings)

        for (hue in 1..200) {
            model.change { it.edit(template) { own -> own.copy(upcoming = blue.copy(hue = hue.toFloat())) } }
            assertEquals(hue.toFloat(), model.ready.colors.own?.upcoming?.hue)
        }
        advanceUntilIdle()

        assertEquals(200f, settings.current.value.taskColors.own?.upcoming?.hue)
        assertEquals(2, settings.writes)
    }

    @Test
    fun `wer sofort zurueckgeht, verliert nichts`() = runTest(dispatcher) {
        val settings = SlowSettings(TaskColors())
        val model = watched(settings)
        val store = ViewModelStore().apply { put("farben", model) }

        model.change { it.copy(lastAfter = 8) }
        model.change { it.copy(inSteps = true) }
        store.clear()
        advanceUntilIdle()

        assertEquals(TaskColors(lastAfter = 8, inSteps = true), settings.current.value.taskColors)
    }

    @Test
    fun `ersetzte eigene Farben lassen sich zurueckholen`() = runTest(dispatcher) {
        val before = TaskColors(Palette.SUNSET, own = own)
        val model = watched(SlowSettings(before))

        model.change { it.edit(template) { now -> now.copy(upcoming = blue) } }
        model.change { it.copy(lastAfter = 9) }
        assertEquals(before, model.ready.replaced)

        model.onAction(TaskColorsAction.Undo)
        assertEquals(TaskColorsUiState.Ready(before), model.ready)
    }

    @Test
    fun `eigene Farben weiter aendern oder eine Vorlage waehlen ersetzt nichts`() = runTest(dispatcher) {
        val model = watched(SlowSettings(TaskColors(Palette.OWN, own = own)))

        model.change { it.edit(template) { now -> now.copy(upcoming = blue) } }
        model.change { it.copy(palette = Palette.TRAFFIC) }

        assertNull(model.ready.replaced)
        assertEquals(blue, model.ready.colors.own?.upcoming)
    }
}
