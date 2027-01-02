package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.Pause
import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Jede Pause als `2027-01-05/2027-01-19`, der zweite Tag ist der erste danach. Mehrere trennt ein `|`. */
internal fun List<Pause>.asText(): String = joinToString("|") { "${it.from}/${it.until}" }

/** Eine unlesbare Pause fällt weg, die anderen bleiben. */
internal fun String.toPauses(): List<Pause> = split("|").mapNotNull { text ->
    try {
        val (from, until) = text.split("/").map(LocalDate::parse).takeIf { it.size == 2 } ?: return@mapNotNull null
        if (until > from) Pause(from, until) else null
    } catch (_: DateTimeParseException) {
        null
    }
}
