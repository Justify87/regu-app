package io.github.justify87.regu.core.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Der nächste Termin nach einer Erledigung an [day]. Der Takt bleibt fest: Freitags fällig und erst am
 * Sonntag erledigt heißt wieder Freitag. Wer vor dem Termin [due] erledigt, hat ihn damit abgehakt.
 */
fun nextDue(due: LocalDate, intervalDays: Int, day: LocalDate): LocalDate {
    val late = ChronoUnit.DAYS.between(due, day)
    val steps = if (late < 0) 1 else late / intervalDays + 1
    return due.plusDays(steps * intervalDays)
}

/** Gehört ein nachgetragener Tag zum Termin [due]? Liegt er näher am vorigen, ändert er nur den Verlauf. */
fun countsFor(due: LocalDate, intervalDays: Int, day: LocalDate): Boolean =
    ChronoUnit.DAYS.between(day, due) * 2 < intervalDays

/** Der Termin, wenn sich nur der Rhythmus ändert: gerechnet ab dem vorigen. Was schon fällig ist, bleibt es. */
fun Task.dueWithInterval(newInterval: Int, today: LocalDate): LocalDate =
    if (lastDone == null || dueOn <= today) dueOn
    else maxOf(today, dueOn.plusDays((newInterval - intervalDays).toLong()))
