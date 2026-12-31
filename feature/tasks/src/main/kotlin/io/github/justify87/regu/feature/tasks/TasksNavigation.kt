package io.github.justify87.regu.feature.tasks

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.justify87.regu.feature.tasks.detail.TaskDetailRoute
import io.github.justify87.regu.feature.tasks.edit.EditTaskRoute
import io.github.justify87.regu.feature.tasks.list.TaskListRoute
import kotlinx.serialization.Serializable

@Serializable
data object TaskListKey : NavKey

/** Ohne [taskId] wird eine neue Aufgabe angelegt. */
@Serializable
data class EditTaskKey(val taskId: Long? = null) : NavKey

@Serializable
data class TaskDetailKey(val taskId: Long) : NavKey

/** Alle Bildschirme dieses Features. `:app` ruft das einmal auf. */
fun EntryProviderScope<NavKey>.tasksEntries(onOpen: (NavKey) -> Unit, onBack: () -> Unit) {
    entry<TaskListKey> {
        TaskListRoute(
            onAddTask = { onOpen(EditTaskKey()) },
            onOpenTask = { onOpen(TaskDetailKey(it)) },
            onEditTask = { onOpen(EditTaskKey(it)) },
        )
    }
    entry<EditTaskKey> { key -> EditTaskRoute(taskId = key.taskId, onBack = onBack) }
    entry<TaskDetailKey> { key ->
        TaskDetailRoute(taskId = key.taskId, onEdit = { onOpen(EditTaskKey(key.taskId)) }, onBack = onBack)
    }
}
