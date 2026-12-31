package io.github.justify87.regu.feature.tasks

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

/** Das letzte Abhaken, solange es sich zurücknehmen lässt. */
data class UndoableCompletion(val completionId: Long, val title: String)

/** Von Liste und Detail geteilt: Wer im Detail abhakt und zurückgeht, kann es in der Liste zurücknehmen. */
@SingleIn(AppScope::class)
@Inject
class TaskCompletions(private val repository: TaskRepository, private val today: Today) {
    private val _undoable = MutableStateFlow<UndoableCompletion?>(null)
    val undoable: StateFlow<UndoableCompletion?> = _undoable.asStateFlow()

    suspend fun complete(task: Task) {
        val id = repository.complete(task.id, today.observe().first()) ?: return
        _undoable.value = UndoableCompletion(id, task.title)
    }

    suspend fun undo(completion: UndoableCompletion) {
        expire(completion)
        repository.undo(completion.completionId)
    }

    /** Nur das genannte Abhaken vergessen, nicht ein inzwischen neueres. */
    fun expire(completion: UndoableCompletion) = _undoable.update { if (it == completion) null else it }
}
