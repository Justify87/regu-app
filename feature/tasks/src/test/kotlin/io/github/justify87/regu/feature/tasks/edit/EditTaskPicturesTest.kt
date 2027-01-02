package io.github.justify87.regu.feature.tasks.edit

import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.feature.tasks.PicturesTest
import io.github.justify87.regu.feature.tasks.icons.AppIcons
import java.time.LocalDate
import org.junit.Test

class EditTaskPicturesTest(look: String) : PicturesTest(look) {
    private val today = LocalDate.of(2027, 1, 1)
    private val task = Task(1, "Bad putzen", Recurrence.ofDays(7, today), lastDone = null, dueOn = today, category = "Haushalt", note = "Auch die Fugen", icon = IconChoice("Dusche"))

    private val icons = AppIcons(looks = mapOf("Haushalt" to CategoryLook(IconChoice("Besen"), CategoryColor.VIOLET)))

    private fun show(name: String, task: Task?, open: String? = null) = show(name, open) {
        EditTaskScreen(EditTaskUiState.Ready(today, task, listOf("Garten", "Haushalt"), icons = icons), today, {}, {}, {})
    }

    @Test
    fun neueAufgabe() = show("aufgabe-neu", null)

    @Test
    fun aufgabeBearbeiten() = show("aufgabe-bearbeiten", task)

    @Test
    fun kategorieWaehlen() = show("aufgabe-kategorie", task, open = "Haushalt")
}
