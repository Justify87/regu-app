package io.github.justify87.regu.feature.tasks

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.categories
import java.time.LocalDate
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/** Was zuletzt geschah und unten kurz gemeldet wird. Bis auf [Saved] lässt es sich dort zurücknehmen. */
sealed interface LastStep {
    val title: String

    data class Completion(val completionId: Long, val taskId: Long, override val title: String) : LastStep

    /** Ein im Verlauf nachgetragener Tag. */
    data class Backfill(val completionId: Long, val day: LocalDate, override val title: String) : LastStep

    data class Deletion(val task: DeletedTask) : LastStep {
        override val title: String get() = task.record.title
    }

    /** Eine umbenannte, zusammengelegte oder mit [to] `null` entfernte Kategorie. */
    data class Category(val taskIds: List<Long>, override val title: String, val to: String?) : LastStep

    /** [day] ist der nächste Termin, falls er sich geändert hat. */
    data class Saved(override val title: String, val day: LocalDate?, val category: String?, val isNew: Boolean) : LastStep
}

/** Von allen Bildschirmen geteilt: Was beim Bearbeiten oder im Verlauf passiert, lässt sich danach in der Liste zurücknehmen. */
@SingleIn(AppScope::class)
@Inject
class TaskUndo(private val repository: TaskRepository, private val today: Today) {
    private val _lastStep = MutableStateFlow<LastStep?>(null)
    val lastStep: StateFlow<LastStep?> = _lastStep.asStateFlow()

    suspend fun complete(task: Task) {
        val id = repository.complete(task.id, today.observe().first()) ?: return
        _lastStep.value = LastStep.Completion(id, task.id, task.title)
    }

    /** Ergänzt einen vergangenen Tag. Vorhandene Einträge bleiben, wie sie sind. */
    suspend fun backfill(taskId: Long, title: String, day: LocalDate) {
        val id = repository.backfill(taskId, day) ?: return
        _lastStep.value = LastStep.Backfill(id, day, title)
    }

    suspend fun uncomplete(task: Task) {
        repository.uncomplete(task.id, today.observe().first())
        // Sonst böte der Hinweis noch an, was schon geschehen ist.
        _lastStep.update { if (it is LastStep.Completion && it.taskId == task.id) null else it }
    }

    /** Die Seite schließt sich beim Löschen. Das darf das Merken für Rückgängig nicht abbrechen. */
    suspend fun delete(task: Task) = withContext(NonCancellable) {
        val deleted = repository.delete(task.id) ?: return@withContext
        _lastStep.value = LastStep.Deletion(deleted)
    }

    /** Gibt es [to] schon, auch anders groß geschrieben, kommen die Aufgaben dort dazu. Mit `null` haben sie keine mehr. */
    suspend fun changeCategory(from: String, to: String?) = withContext(NonCancellable) {
        val tasks = repository.tasks.first()
        val target = tasks.categories().find { it != from && it.equals(to, ignoreCase = true) } ?: to
        val ids = tasks.filter { it.category == from }.map { it.id }
        if (target == from || ids.isEmpty()) return@withContext
        repository.setCategory(ids, target)
        _lastStep.value = LastStep.Category(ids, from, target)
    }

    fun announce(step: LastStep.Saved) {
        _lastStep.value = step
    }

    suspend fun undo(step: LastStep) = withContext(NonCancellable) {
        expire(step)
        when (step) {
            is LastStep.Completion -> repository.undo(step.completionId)
            is LastStep.Backfill -> repository.undo(step.completionId)
            is LastStep.Deletion -> repository.restore(step.task)
            is LastStep.Category -> repository.setCategory(step.taskIds, step.title)
            is LastStep.Saved -> Unit
        }
    }

    /** Nur den genannten Schritt vergessen, nicht einen inzwischen neueren. */
    fun expire(step: LastStep) = _lastStep.update { if (it == step) null else it }

    /** Nach einem Import passt der gemerkte Schritt nicht mehr zum Bestand. */
    fun clear() {
        _lastStep.value = null
    }
}
