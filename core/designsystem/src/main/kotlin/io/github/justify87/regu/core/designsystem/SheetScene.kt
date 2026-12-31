package io.github.justify87.regu.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

private const val SHEET = "Blatt"

/** Kennzeichnet einen Bildschirm, der als Blatt über dem vorigen liegt, statt ihn zu ersetzen. */
fun sheetMetadata(): Map<String, Any> = mapOf(SHEET to true)

/**
 * Lässt den vorigen Bildschirm unter dem Blatt stehen. Öffnen und Schließen regelt das Blatt selbst.
 *
 * [owner] ist die App selbst. Navigation 3 (1.2.2) gibt einem Blatt, zu dem man zurückkehrt, sonst eine
 * Lebensdauer, die nie startet: Es bliebe nach dem Speichern offen stehen.
 */
class SheetSceneStrategy<T : Any>(private val owner: LifecycleOwner) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val sheet = entries.lastOrNull()?.takeIf { SHEET in it.metadata } ?: return null
        val below = entries.dropLast(1)
        return if (below.isEmpty()) null else SheetScene(sheet, below, owner)
    }
}

private data class SheetScene<T : Any>(
    private val sheet: NavEntry<T>,
    override val overlaidEntries: List<NavEntry<T>>,
    private val owner: LifecycleOwner,
) : OverlayScene<T> {
    override val key: Any = sheet.contentKey
    override val entries: List<NavEntry<T>> = listOf(sheet)
    override val previousEntries: List<NavEntry<T>> = overlaidEntries
    override val content: @Composable () -> Unit = {
        CompositionLocalProvider(LocalLifecycleOwner provides owner) { sheet.Content() }
    }
}
