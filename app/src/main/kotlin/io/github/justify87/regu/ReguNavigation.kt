package io.github.justify87.regu

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.justify87.regu.feature.tasks.TaskListKey
import io.github.justify87.regu.feature.tasks.tasksEntries

/** Ein neues Feature bekommt hier genau einen Eintrag im `entryProvider`. */
@Composable
fun ReguNavigation() {
    val backStack = rememberNavBackStack(TaskListKey)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            tasksEntries()
        },
    )
}
