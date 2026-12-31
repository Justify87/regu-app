package io.github.justify87.regu.feature.tasks

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.justify87.regu.core.designsystem.sheetMetadata
import io.github.justify87.regu.feature.tasks.edit.EditTaskRoute
import io.github.justify87.regu.feature.tasks.history.TaskHistoryRoute
import io.github.justify87.regu.feature.tasks.list.TaskListRoute
import kotlinx.serialization.Serializable

@Serializable
data object TaskListKey : NavKey

/** Ohne [taskId] wird eine neue Aufgabe angelegt. */
@Serializable
data class EditTaskKey(val taskId: Long? = null) : NavKey

@Serializable
data class TaskHistoryKey(val taskId: Long) : NavKey

/** Alle Bildschirme dieses Features. `:app` ruft das einmal auf. */
fun EntryProviderScope<NavKey>.tasksEntries(onOpen: (NavKey) -> Unit, onBack: () -> Unit) {
    entry<TaskListKey> { TaskListRoute(onEditTask = { onOpen(EditTaskKey(it)) }) }
    entry<EditTaskKey>(metadata = sheetMetadata()) { key ->
        EditTaskRoute(
            taskId = key.taskId,
            onOpenHistory = { key.taskId?.let { onOpen(TaskHistoryKey(it)) } },
            onClosed = onBack,
        )
    }
    entry<TaskHistoryKey> { key -> TaskHistoryRoute(taskId = key.taskId, onBack = onBack) }
}
