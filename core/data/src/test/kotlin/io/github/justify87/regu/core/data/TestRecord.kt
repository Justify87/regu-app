package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.TaskRecord
import java.time.LocalDate

/** Eine Aufgabe, die an [lastDone] erledigt wurde und danach im Takt weiterläuft. */
internal fun record(title: String, intervalDays: Int, lastDone: LocalDate, category: String? = null) =
    TaskRecord(title, intervalDays, category, lastDone.plusDays(intervalDays.toLong()), listOf(lastDone))
