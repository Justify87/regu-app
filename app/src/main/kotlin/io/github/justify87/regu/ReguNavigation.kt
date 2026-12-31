package io.github.justify87.regu

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.justify87.regu.core.designsystem.SheetSceneStrategy
import io.github.justify87.regu.feature.tasks.TaskListKey
import io.github.justify87.regu.feature.tasks.tasksEntries

/** Ein neues Feature bekommt hier genau einen Eintrag im `entryProvider`. */
@Composable
fun ReguNavigation() {
    val backStack = rememberNavBackStack(TaskListKey)
    // Doppeltes Antippen öffnet nichts doppelt, und die Liste bleibt immer liegen.
    val open: (NavKey) -> Unit = { if (backStack.lastOrNull() != it) backStack.add(it) }
    val back: () -> Unit = { if (backStack.size > 1) backStack.removeLastOrNull() }
    val owner = LocalLifecycleOwner.current
    val motion = MaterialTheme.motionScheme
    val fade = fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.defaultEffectsSpec())
    NavDisplay(
        backStack = backStack,
        onBack = back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        sceneStrategies = remember(owner) { listOf(SheetSceneStrategy(owner)) },
        entryProvider = entryProvider {
            tasksEntries(onOpen = open, onBack = back)
        },
        transitionSpec = { fade },
        popTransitionSpec = { fade },
        predictivePopTransitionSpec = { fade },
    )
}
