package io.github.justify87.regu

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.rules.ActivityScenarioRule
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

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

/** Öffnet die Seite und tippt den Namen. Angelegt ist noch nichts. */
internal fun App.newTask(name: String) {
    tap("Neue Aufgabe")
    see("Hinzufügen")
    type("Was ist zu tun?", name)
}

internal fun App.add() {
    tap("Hinzufügen")
    dontSee("Hinzufügen")
}

internal fun App.addTask(name: String, category: String? = null) {
    newTask(name)
    if (category != null) chooseNewCategory(category)
    add()
}

internal fun App.chooseNewCategory(name: String) {
    tap("Kategorie")
    tap("Neue Kategorie")
    see("Name")
    onNode(hasSetTextAction() and hasText("Name")).performTextInput(name)
    tap("Übernehmen")
    dontSee("Übernehmen")
}

internal fun App.openSettings() {
    tap("Mehr")
    tap("Einstellungen")
    see("Aussehen")
}

/** Wie [see], aber es genügt ein Teil des Textes. */
@OptIn(ExperimentalTestApi::class)
internal fun App.seePart(part: String) = waitUntilAtLeastOneExists(hasText(part, substring = true), WAIT)

/** Eine Registerkarte, auch wenn sie außerhalb des Bildes liegt. */
internal fun App.openDay(name: String) {
    see(name)
    onNode(hasText(name) and hasClickAction()).performScrollTo().performClick()
    waitForIdle()
}

/** Tippt in das Feld, in dem gerade [now] steht. */
internal fun App.type(now: String, text: String) {
    see(now)
    onNode(hasSetTextAction() and hasText(now)).performTextReplacement(text)
}

/** Wählt im offenen Kalender den Tag vor [daysAgo] Tagen. */
@OptIn(ExperimentalTestApi::class)
internal fun App.pickDay(daysAgo: Long) {
    val today = LocalDate.now()
    val day = today.minusDays(daysAgo)
    if (day.month != today.month) tap("Zum vorherigen Monat wechseln")
    val name = hasText(day.format(DateTimeFormatter.ofPattern(", d. MMMM yyyy", Locale.GERMAN)), substring = true) and hasClickAction()
    waitUntilExactlyOneExists(name, WAIT)
    onNode(name).performClick()
    tap("Übernehmen")
    dontSee("Übernehmen")
}

internal fun App.startDaysAgo(days: Long) {
    onNode(hasText("Ab ", substring = true)).performClick()
    tap("Anderer Tag")
    pickDay(days)
}

internal fun App.back() = runOnUiThread { activity.onBackPressedDispatcher.onBackPressed() }

internal fun App.top(name: String) = onNode(hasText(name)).fetchSemanticsNode().boundsInRoot.top
