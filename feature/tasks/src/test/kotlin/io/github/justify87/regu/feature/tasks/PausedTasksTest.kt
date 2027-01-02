package io.github.justify87.regu.feature.tasks

import androidx.compose.ui.graphics.Color
import io.github.justify87.regu.core.domain.Mark
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.PlannedTask
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.Gradient
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Stop
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.Urgency
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.feature.tasks.colors.TaskPaint
import io.github.justify87.regu.feature.tasks.edit.EditTaskUiState
import io.github.justify87.regu.feature.tasks.edit.EditTaskViewModel
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PausedTasksTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val thursday = LocalDate.of(2027, 1, 7)
    private val resume = LocalDate.of(2027, 1, 19)
    private val task = Task(1, "Bad putzen", Recurrence.ofDays(7, thursday), lastDone = null, dueOn = thursday)

    @Before fun before() = Dispatchers.setMain(dispatcher)

    @After fun after() = Dispatchers.resetMain()

    @Test
    fun `in der Pause hat nur Erledigtes eine Farbe, auch wenn noch nicht Dran eine haette`() {
        val blue = Shade(0.8f, 0.1f, 250f)
        val colors = TaskColors(Palette.OWN, own = Gradient(upcoming = blue, stops = listOf(Stop(0f, blue), Stop(1f, blue))), done = blue)
        val paint = TaskPaint(colors, primary = Color.Blue, paper = Color.White)
        val late = PlannedTask(task, Mark.OPEN, Urgency(9, 7))
        val upcoming = PlannedTask(task, Mark.PREVIEW)

        assertNotNull(paint.of(late))
        assertNotNull(paint.of(upcoming))
        assertNull(paint.of(late.copy(paused = true)))
        assertNull(paint.of(upcoming.copy(paused = true)))
        assertNotNull(paint.of(PlannedTask(task, Mark.DONE, paused = true)))
    }

    @Test
    fun `die Aufgabenseite nennt nach der Pause denselben Termin wie die Liste`() = runTest(dispatcher) {
        val repository = CategoryRepository(listOf(task))
        val today = Today { flowOf(resume) }
        val settings = object : Settings {
            override val current = flowOf(UserSettings(pauses = listOf(Pause(LocalDate.of(2027, 1, 5), resume))))
            override suspend fun change(change: (UserSettings) -> UserSettings) = error("wird hier nicht gebraucht")
        }
        val model = EditTaskViewModel(1, repository, today, settings, TaskUndo(repository, today))

        val ready = model.uiState.first { it is EditTaskUiState.Ready } as EditTaskUiState.Ready
        assertEquals(LocalDate.of(2027, 1, 21), ready.task?.dueOn)
    }
}
