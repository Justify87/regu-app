package io.github.justify87.regu.feature.tasks.pause

import io.github.justify87.regu.core.domain.Pause
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Welchen Tag der nächste Tipp in den Kalender setzt. */
internal enum class Edge { FIRST, LAST }

internal val Pause.last: LocalDate get() = until.minusDays(1)

internal val Pause.days: Long get() = ChronoUnit.DAYS.between(from, until)

/** Mit der Dauer, an die man zuerst denkt. */
internal fun newPause(today: LocalDate) = Pause(today, today.plusWeeks(2))

internal fun Pause.lasting(weeks: Long) = Pause(from, from.plusWeeks(weeks))

/** Ein anderer Beginn verschiebt die Pause als Ganzes. Ein Ende vor dem Beginn kann nur ein neuer Beginn sein. */
internal fun Pause.with(edge: Edge, day: LocalDate): Pause =
    if (edge == Edge.LAST && day >= from) Pause(from, day.plusDays(1)) else Pause(day, day.plusDays(days))
