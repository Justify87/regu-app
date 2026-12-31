package io.github.justify87.regu.feature.tasks

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.justify87.regu.feature.tasks.add.AddTaskRoute
import io.github.justify87.regu.feature.tasks.detail.TaskDetailRoute
import io.github.justify87.regu.feature.tasks.list.TaskListRoute
import kotlinx.serialization.Serializable

@Serializable
data object TaskListKey : NavKey

@Serializable
data object AddTaskKey : NavKey

@Serializable
data class TaskDetailKey(val taskId: Long) : NavKey

/** Alle Bildschirme dieses Features. `:app` ruft das einmal auf. */
fun EntryProviderScope<NavKey>.tasksEntries(onOpen: (NavKey) -> Unit, onBack: () -> Unit) {
    entry<TaskListKey> {
        TaskListRoute(onAddTask = { onOpen(AddTaskKey) }, onOpenTask = { onOpen(TaskDetailKey(it)) })
    }
    entry<AddTaskKey> { AddTaskRoute(onBack = onBack) }
    entry<TaskDetailKey> { key -> TaskDetailRoute(taskId = key.taskId, onBack = onBack) }
}
