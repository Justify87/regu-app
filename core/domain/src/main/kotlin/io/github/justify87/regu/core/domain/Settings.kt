package io.github.justify87.regu.core.domain

import kotlinx.coroutines.flow.Flow

/** Einstellungen der App. Sie gehören zum Handy und nicht in die Sicherung. */
interface Settings {
    val current: Flow<UserSettings>

    /** Gilt sofort und übersteht den Neustart. */
    suspend fun change(change: (UserSettings) -> UserSettings)
}

data class UserSettings(
    /** Wie viele Tage nach heute eine eigene Registerkarte bekommen. Immer in [DAYS_AHEAD]. */
    val daysAhead: Int = 5,
    /** Bleibt heute Erledigtes unter "Heute" stehen? */
    val showDone: Boolean = true,
    val brightness: Brightness = Brightness.PHONE,
    val color: AppColor = AppColor.PHONE,
    /** Darf der Name einer neuen Aufgabe ihren Rhythmus vorschlagen? */
    val readNames: Boolean = true,
    val taskColors: TaskColors = TaskColors(),
) {
    companion object {
        val DAYS_AHEAD = 1..14
    }
}

enum class Brightness { PHONE, LIGHT, DARK }

/** Farbe von Kopf und Knöpfen. Gelb, Orange und Rot fehlen: Die gehören den Aufgaben. */
enum class AppColor { PHONE, TURQUOISE, GREEN, VIOLET, GREY }
