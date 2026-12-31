package io.github.justify87.regu.core.domain

/** Eine wiederkehrende Aufgabe. Rhythmus und Dringlichkeit kommen mit M02 dazu. */
data class Task(
    val id: Long,
    val title: String,
)
