package io.github.justify87.regu.feature.tasks.list

import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.AutoBackupState
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.SampleSet
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.TestMode
import io.github.justify87.regu.core.domain.TestModeState
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.feature.tasks.CategoryRepository
import io.github.justify87.regu.feature.tasks.TaskUndo
import java.time.LocalDate
import java.time.Period
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListColorsTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val day = LocalDate.of(2027, 1, 20)

    @Before fun before() = Dispatchers.setMain(dispatcher)

    @After fun after() = Dispatchers.resetMain()

    @Test
    fun `die Liste folgt den eingestellten Farben sofort, bei festen Tagen auch in der Reihenfolge`() = runTest(dispatcher) {
        val repository = CategoryRepository(
            listOf(
                Task(1, "Heizung warten", Recurrence.ofDays(365, day), lastDone = null, dueOn = day.minusDays(10)),
                Task(2, "Bad putzen", Recurrence.ofDays(7, day), lastDone = null, dueOn = day.minusDays(3)),
            ),
        )
        val today = object : Today { override fun observe() = flowOf(day) }
        val settings = object : Settings {
            override val current = MutableStateFlow(UserSettings())
            override suspend fun change(change: (UserSettings) -> UserSettings) = current.update(change)
        }
        val noBackup = object : AutoBackup {
            override val state = flowOf(AutoBackupState())
            override suspend fun use(folder: String) = false
            override suspend fun stop() = Unit
            override fun saveIfChanged() = Unit
            override suspend fun failureSeen() = Unit
        }
        val noTestMode = object : TestMode {
            override val state = flowOf(TestModeState())
            override suspend fun turnOn() = Unit
            override suspend fun turnOff() = Unit
            override suspend fun refill(set: SampleSet) = Unit
            override suspend fun skip(step: Period) = Unit
            override suspend fun backToRealDay() = Unit
        }
        val model = TaskListViewModel(repository, today, settings, TaskUndo(repository, today), noBackup, noTestMode)
        backgroundScope.launch(dispatcher) { model.uiState.collect {} }
        fun ready() = model.uiState.value as TaskListUiState.Ready
        fun names() = ready().days.first().tasks.map { it.task.title }
        assertEquals(listOf("Bad putzen", "Heizung warten"), names())

        val colors = TaskColors(Palette.TRAFFIC, lastAfter = 8, fixedDays = true)
        settings.change { it.copy(taskColors = colors) }

        assertEquals(colors, ready().colors)
        assertEquals(listOf("Heizung warten", "Bad putzen"), names())
    }
}
