package io.github.justify87.regu.feature.tasks

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.justify87.regu.core.designsystem.growsFromPlusButton
import io.github.justify87.regu.feature.tasks.colors.TaskColorsRoute
import io.github.justify87.regu.feature.tasks.edit.EditTaskRoute
import io.github.justify87.regu.feature.tasks.history.TaskHistoryRoute
import io.github.justify87.regu.feature.tasks.icons.IconStyleRoute
import io.github.justify87.regu.feature.tasks.list.TaskListLinks
import io.github.justify87.regu.feature.tasks.list.TaskListRoute
import io.github.justify87.regu.feature.tasks.pause.PauseRoute
import io.github.justify87.regu.feature.tasks.settings.AboutRoute
import io.github.justify87.regu.feature.tasks.settings.CategoriesRoute
import io.github.justify87.regu.feature.tasks.settings.CategoryRoute
import io.github.justify87.regu.feature.tasks.settings.License
import io.github.justify87.regu.feature.tasks.settings.LicenseScreen
import io.github.justify87.regu.feature.tasks.settings.SettingsLinks
import io.github.justify87.regu.feature.tasks.settings.SettingsRoute
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data object TaskListKey : NavKey

/** Ohne [taskId] wird eine neue Aufgabe angelegt, fällig am Tag [epochDay] (Tage seit 1970). */
@Serializable
data class EditTaskKey(val taskId: Long? = null, val epochDay: Long? = null) : NavKey

@Serializable
data class TaskHistoryKey(val taskId: Long) : NavKey

/** Mit [atTestMode] steht die Seite gleich beim Testmodus. */
@Serializable
data class SettingsKey(val atTestMode: Boolean = false) : NavKey

@Serializable
data object PauseKey : NavKey

@Serializable
data object TaskColorsKey : NavKey

@Serializable
data object CategoriesKey : NavKey

@Serializable
data class CategoryKey(val name: String) : NavKey

@Serializable
data object IconStyleKey : NavKey

@Serializable
data object AboutKey : NavKey

@Serializable
data class LicenseKey(val license: License) : NavKey

/** Alle Bildschirme dieses Features. `:app` ruft das einmal auf. */
fun EntryProviderScope<NavKey>.tasksEntries(onOpen: (NavKey) -> Unit, onBack: () -> Unit) {
    entry<TaskListKey> {
        TaskListRoute(
            TaskListLinks(
                onNewTask = { onOpen(EditTaskKey(epochDay = it.toEpochDay())) },
                onEditTask = { onOpen(EditTaskKey(it)) },
                onSettings = { onOpen(SettingsKey()) },
                onPause = { onOpen(PauseKey) },
                onTestMode = { onOpen(SettingsKey(atTestMode = true)) },
            ),
        )
    }
    entry<EditTaskKey>(metadata = { if (it.taskId == null) growsFromPlusButton() else emptyMap() }) { key ->
        EditTaskRoute(
            taskId = key.taskId,
            firstDue = key.epochDay?.let(LocalDate::ofEpochDay),
            onOpenHistory = { key.taskId?.let { onOpen(TaskHistoryKey(it)) } },
            onClosed = onBack,
        )
    }
    entry<TaskHistoryKey> { key -> TaskHistoryRoute(taskId = key.taskId, onBack = onBack) }
    entry<SettingsKey> { key ->
        SettingsRoute(
            SettingsLinks(
                onPause = { onOpen(PauseKey) },
                onColors = { onOpen(TaskColorsKey) },
                onIcons = { onOpen(IconStyleKey) },
                onCategories = { onOpen(CategoriesKey) },
                onAbout = { onOpen(AboutKey) },
                onBack = onBack,
            ),
            atTestMode = key.atTestMode,
        )
    }
    entry<PauseKey> { PauseRoute(onBack) }
    entry<TaskColorsKey> { TaskColorsRoute(onBack) }
    entry<IconStyleKey> { IconStyleRoute(onBack) }
    entry<CategoriesKey> { CategoriesRoute(onOpen = { onOpen(CategoryKey(it)) }, onBack = onBack) }
    entry<CategoryKey> { key -> CategoryRoute(key.name, onBack) }
    entry<AboutKey> { AboutRoute(onLicense = { onOpen(LicenseKey(it)) }, onBack = onBack) }
    entry<LicenseKey> { key -> LicenseScreen(key.license, onBack) }
}
