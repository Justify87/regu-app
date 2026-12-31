package io.github.justify87.regu.feature.tasks

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.justify87.regu.feature.tasks.list.TaskListRoute
import kotlinx.serialization.Serializable

@Serializable
data object TaskListKey : NavKey

/** Alle Bildschirme dieses Features. `:app` ruft das einmal auf. */
fun EntryProviderScope<NavKey>.tasksEntries() {
    entry<TaskListKey> { TaskListRoute() }
}
