package io.github.justify87.regu.core.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Der heutige Kalendertag am Handy. Meldet sich neu, sobald ein anderer Tag gilt. */
fun interface Today {
    fun observe(): Flow<LocalDate>
}
