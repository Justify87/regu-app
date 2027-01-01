package io.github.justify87.regu.feature.tasks.edit

import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.feature.tasks.PicturesTest
import java.time.LocalDate
import org.junit.Test

class EditTaskPicturesTest(look: String) : PicturesTest(look) {
    private val today = LocalDate.of(2027, 1, 1)
    private val task = Task(1, "Bad putzen", Recurrence.ofDays(7, today), lastDone = null, dueOn = today, category = "Haushalt", note = "Auch die Fugen")

    private fun show(name: String, task: Task?) = show(name) {
        EditTaskScreen(EditTaskUiState.Ready(today, task, listOf("Garten", "Haushalt")), today, {}, {}, {})
    }

    @Test
    fun neueAufgabe() = show("aufgabe-neu", null)

    @Test
    fun aufgabeBearbeiten() = show("aufgabe-bearbeiten", task)
}
