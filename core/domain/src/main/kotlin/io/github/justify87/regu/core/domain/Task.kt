package io.github.justify87.regu.core.domain

import java.time.LocalDate

/** Eine wiederkehrende Aufgabe. [lastDone] ist der Tag der jüngsten Erledigung. */
data class Task(
    val id: Long,
    val title: String,
    val intervalDays: Int,
    val lastDone: LocalDate,
)
