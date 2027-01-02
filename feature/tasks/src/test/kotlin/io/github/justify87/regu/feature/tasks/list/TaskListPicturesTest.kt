package io.github.justify87.regu.feature.tasks.list

import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.TestModeState
import io.github.justify87.regu.core.domain.categories
import io.github.justify87.regu.core.domain.planFrom
import io.github.justify87.regu.core.domain.sampleTasks
import io.github.justify87.regu.feature.tasks.PicturesTest
import io.github.justify87.regu.feature.tasks.icons.AppIcons
import java.time.LocalDate
import org.junit.Test

class TaskListPicturesTest(look: String) : PicturesTest(look) {
    private val today = LocalDate.of(2027, 1, 1)

    private val tasks = listOf(
        task(1, "Bad putzen", 7, late = 9),
        task(2, "Pflanzen gießen", 7, late = 3),
        task(3, "Staubsaugen", 7, late = 2),
        task(4, "Wäsche waschen", 7, late = 1),
        task(5, "Müll rausbringen", 7, late = 0),
        task(6, "Fenster putzen", 90, late = 12),
        task(7, "Küche wischen", 7, late = -7).copy(lastDone = today),
        task(8, "Blumen düngen", 14, late = -1),
    )

    private fun task(id: Long, title: String, every: Int, late: Long) =
        today.minusDays(late).let { due -> Task(id, title, Recurrence.ofDays(every, due), lastDone = null, dueOn = due) }

    private fun show(name: String, colors: TaskColors, open: LocalDate = today) = show(name) {
        // Ein anderer Tag als heute steht so auf der ersten Karte, ohne zu blättern.
        val days = tasks.planFrom(today, daysAhead = 5).dropWhile { it.day != open }
        TaskListScreen(TaskListUiState.Ready(today, days, hasTasks = true, colors = colors), {}, TaskListLinks({}, {}, {}, {}, {}))
    }

    @Test
    fun liste() = show("liste", TaskColors())

    @Test
    fun listeAmpel() = show("liste-ampel", TaskColors(Palette.TRAFFIC, done = Shade(0.8f, 0.1f, 200f)))

    @Test
    fun listeNurKreis() = show("liste-kreis", TaskColors(Palette.TRAFFIC, place = ColorPlace.RING, done = Shade(0.8f, 0.1f, 200f)))

    @Test
    fun listeMorgen() = show("liste-morgen", TaskColors(Palette.TRAFFIC), open = today.plusDays(1))

    @Test
    fun listePause() {
        val pause = Pause(today.minusDays(3), today.plusDays(11))
        // Auch eine Farbe für "Noch nicht dran" darf in der Pause nicht erscheinen.
        val days = tasks.planFrom(today, daysAhead = 5, pauses = listOf(pause))
        show("liste-pause") {
            val state = TaskListUiState.Ready(today, days, hasTasks = true, colors = TaskColors(Palette.TRAFFIC), pausedUntil = pause.until)
            TaskListScreen(state, {}, TaskListLinks({}, {}, {}, {}, {}))
        }
    }

    private fun withIcons(name: String, style: IconStyle) = show(name) {
        val motifs = mapOf(2L to "Gießkanne", 3L to "Staubsauger", 4L to "Waschmaschine", 5L to "Müll", 6L to "Fenster", 7L to "Eimer")
        val days = tasks.map { it.copy(icon = motifs[it.id]?.let(::IconChoice)) }.planFrom(today, daysAhead = 5)
        val looks = mapOf(
            "Garten" to CategoryLook(IconChoice("Blume"), CategoryColor.GREEN),
            "Haushalt" to CategoryLook(IconChoice("Besen"), CategoryColor.BLUE),
        )
        val state = TaskListUiState.Ready(today, days, true, listOf("Auto", "Garten", "Haushalt"), "Haushalt", icons = AppIcons(style, looks))
        TaskListScreen(state, {}, TaskListLinks({}, {}, {}, {}, {}))
    }

    @Test
    fun listeIcons() = withIcons("liste-icons", IconStyle.STRONG)

    @Test
    fun listeIconsBunt() = withIcons("liste-icons-bunt", IconStyle.COLORFUL)

    @Test
    fun listeIconsZweitonig() = withIcons("liste-icons-zweitonig", IconStyle.DUOTONE)

    @Test
    fun listeOhneFarbe() = show("liste-aus", TaskColors(place = ColorPlace.OFF))

    @Test
    fun listeTestmodus() = testMode("liste-testmodus", daysAhead = 0)

    /** Die Aufgaben vom 1. Januar, angesehen eine Woche später. */
    @Test
    fun listeVorgestellt() = testMode("liste-vorgestellt", daysAhead = 7)

    private fun testMode(name: String, daysAhead: Long) = show(name) {
        val day = today.plusDays(daysAhead)
        val samples = sampleTasks(today, german = true)
        val tasks = samples.tasks.mapIndexed { id, it -> Task(id.toLong(), it.title, it.rule, it.history.maxOrNull(), it.dueOn, it.category, it.note, it.icon) }
        val state = TaskListUiState.Ready(
            day, tasks.planFrom(day, daysAhead = 5), true, tasks.categories(), icons = AppIcons(looks = samples.looks), testMode = TestModeState(true, daysAhead),
        )
        TaskListScreen(state, {}, TaskListLinks({}, {}, {}, {}, {}))
    }
}
