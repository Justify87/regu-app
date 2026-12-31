package io.github.justify87.regu.core.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Die einzige Stelle mit den Schwellen. [from] ist der Anteil des Rhythmus, ab dem die Stufe gilt. */
enum class UrgencyLevel(val from: Double) {
    NEUTRAL(0.0),
    YELLOW(1.0),
    ORANGE(1.25),
    RED(1.5),
}

data class Urgency(val elapsedDays: Long, val intervalDays: Int) {
    val ratio: Double get() = elapsedDays.toDouble() / intervalDays

    val level: UrgencyLevel get() = UrgencyLevel.entries.last { ratio >= it.from }

    /** Negativ: noch so viele Tage Zeit. 0: heute fällig. */
    val overdueDays: Long get() = elapsedDays - intervalDays

    /**
     * Lage zwischen den Stufen für weiche Farbübergänge: 0 neutral, 1 Gelb, 2 Orange, 3 Rot.
     * Unter 100 % bleibt sie 0, die Farbe beginnt also genau am Fälligkeitstag.
     */
    val heat: Float
        get() {
            val current = level
            val next = UrgencyLevel.entries.getOrNull(current.ordinal + 1)
            if (current == UrgencyLevel.NEUTRAL || next == null) return current.ordinal.toFloat()
            return (current.ordinal + (ratio - current.from) / (next.from - current.from)).toFloat()
        }
}

data class RankedTask(val task: Task, val urgency: Urgency)

/** Liegt die Erledigung nach einem Zeitzonenwechsel "morgen", zählt sie als heute. */
fun Task.urgencyOn(today: LocalDate) =
    Urgency(ChronoUnit.DAYS.between(lastDone, today).coerceAtLeast(0), intervalDays)

/** Höchste Dringlichkeit zuerst, bei Gleichstand die ältere Aufgabe. */
fun List<Task>.rankedOn(today: LocalDate): List<RankedTask> =
    map { RankedTask(it, it.urgencyOn(today)) }
        .sortedWith(compareByDescending<RankedTask> { it.urgency.ratio }.thenBy { it.task.id })
