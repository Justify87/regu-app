package io.github.justify87.regu.core.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Der heutige Tag. Er beginnt zur eingestellten Stunde, sonst um Mitternacht. Meldet sich neu, sobald ein anderer Tag gilt. */
fun interface Today {
    fun observe(): Flow<LocalDate>
}
