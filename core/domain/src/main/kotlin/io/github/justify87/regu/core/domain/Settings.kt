package io.github.justify87.regu.core.domain

import kotlinx.coroutines.flow.Flow

/** Einstellungen der App. Sie gehören zum Handy und nicht in die Sicherung. */
interface Settings {
    /** Wie viele Tage nach heute eine eigene Registerkarte bekommen. Immer in [DAYS_AHEAD]. */
    val daysAhead: Flow<Int>

    suspend fun setDaysAhead(days: Int)

    companion object {
        val DAYS_AHEAD = 1..14
        const val DEFAULT_DAYS_AHEAD = 5
    }
}
