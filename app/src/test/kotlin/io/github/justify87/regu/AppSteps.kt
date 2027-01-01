package io.github.justify87.regu

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.rules.ActivityScenarioRule

internal typealias App = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

private const val WAIT = 10_000L

/** Wartet auf genau einen Text oder ein Symbol mit diesem Namen. */
@OptIn(ExperimentalTestApi::class)
internal fun App.see(name: String) = waitUntilExactlyOneExists(hasText(name) or hasContentDescription(name), WAIT)

@OptIn(ExperimentalTestApi::class)
internal fun App.dontSee(name: String) = waitUntilDoesNotExist(hasText(name) or hasContentDescription(name), WAIT)

internal fun App.tap(name: String) {
    see(name)
    onNode(hasText(name) or hasContentDescription(name)).performClick()
}

internal fun App.addTask(name: String, category: String? = null) {
    tap("Neue Aufgabe")
    see("Hinzufügen")
    onNode(hasSetTextAction() and hasText("Was ist zu tun?")).performTextInput(name)
    if (category != null) {
        tap("Kategorie")
        tap("Neue Kategorie")
        see("Name")
        onNode(hasSetTextAction() and hasText("Name")).performTextInput(category)
        tap("Übernehmen")
        dontSee("Übernehmen")
    }
    tap("Hinzufügen")
    dontSee("Hinzufügen")
}

internal fun App.openSettings() {
    tap("Mehr")
    tap("Einstellungen")
    see("Aussehen")
}
