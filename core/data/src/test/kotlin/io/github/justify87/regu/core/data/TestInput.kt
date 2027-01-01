package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.TaskInput
import java.time.LocalDate

/** Eine Aufgabe, die an [lastDone] erledigt wurde. */
internal fun input(title: String, intervalDays: Int, lastDone: LocalDate, category: String? = null) =
    TaskInput(title, intervalDays, lastDone, firstDue = lastDone, category)
