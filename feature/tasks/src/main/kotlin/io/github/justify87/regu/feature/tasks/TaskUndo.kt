package io.github.justify87.regu.feature.tasks

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import java.time.LocalDate
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/** Der letzte Schritt, solange er sich zurücknehmen lässt. */
sealed interface Undoable {
    val title: String

    data class Completion(val completionId: Long, val taskId: Long, override val title: String) : Undoable

    /** Ein im Verlauf nachgetragener Tag. */
    data class Backfill(val completionId: Long, val day: LocalDate, override val title: String) : Undoable

    data class Deletion(val task: DeletedTask) : Undoable {
        override val title: String get() = task.record.title
    }
}

/** Von allen Bildschirmen geteilt: Was im Blatt oder im Verlauf passiert, lässt sich danach in der Liste zurücknehmen. */
@SingleIn(AppScope::class)
@Inject
class TaskUndo(private val repository: TaskRepository, private val today: Today) {
    private val _undoable = MutableStateFlow<Undoable?>(null)
    val undoable: StateFlow<Undoable?> = _undoable.asStateFlow()

    suspend fun complete(task: Task) {
        val id = repository.complete(task.id, today.observe().first()) ?: return
        _undoable.value = Undoable.Completion(id, task.id, task.title)
    }

    /** Ergänzt einen vergangenen Tag. Vorhandene Einträge bleiben, wie sie sind. */
    suspend fun backfill(taskId: Long, title: String, day: LocalDate) {
        val id = repository.complete(taskId, day) ?: return
        _undoable.value = Undoable.Backfill(id, day, title)
    }

    /** Nimmt den heutigen Haken zurück. `false`, wenn er der einzige Eintrag der Aufgabe ist. */
    suspend fun uncomplete(task: Task): Boolean {
        val done = repository.uncomplete(task.id, today.observe().first())
        // Sonst böte der Hinweis noch an, was schon geschehen ist.
        if (done) _undoable.update { if (it is Undoable.Completion && it.taskId == task.id) null else it }
        return done
    }

    /** Das Blatt schließt sich beim Löschen. Das darf das Merken für Rückgängig nicht abbrechen. */
    suspend fun delete(task: Task) = withContext(NonCancellable) {
        val deleted = repository.delete(task.id) ?: return@withContext
        _undoable.value = Undoable.Deletion(deleted)
    }

    suspend fun undo(step: Undoable) = withContext(NonCancellable) {
        expire(step)
        when (step) {
            is Undoable.Completion -> repository.undo(step.completionId)
            is Undoable.Backfill -> repository.undo(step.completionId)
            is Undoable.Deletion -> repository.restore(step.task)
        }
    }

    /** Nur den genannten Schritt vergessen, nicht einen inzwischen neueren. */
    fun expire(step: Undoable) = _undoable.update { if (it == step) null else it }

    /** Nach einem Import passt der gemerkte Schritt nicht mehr zum Bestand. */
    fun clear() {
        _undoable.value = null
    }
}
