package io.github.justify87.regu.core.domain

import java.time.LocalDate

/** 500 verschiedene Aufgaben mit allen Farben und je zehn Erledigungen. Auch die Mess-App benutzt sie, Änderungen verschieben deren Ergebnisse. */
fun manyTasks(today: LocalDate, german: Boolean): BackupContent.Tasks {
    val categories = if (german) listOf(null, "Haushalt", "Garten", "Auto") else listOf(null, "Household", "Garden", "Car")
    val name = if (german) "Aufgabe" else "Task"
    val long = if (german) " mit einem etwas längeren Namen" else " with a somewhat longer name"
    return BackupContent.Tasks(
        List(500) { n ->
            val interval = 3 + n % 40
            val last = today.minusDays((interval * (n % 9) / 5).toLong())
            val due = last.plusDays(interval.toLong())
            TaskRecord(
                title = "$name ${n + 1}" + if (n % 4 == 0) long else "",
                rule = Recurrence.ofDays(interval, due),
                category = categories[n % 4],
                dueOn = due,
                history = List(10) { last.minusDays((it * interval).toLong()) },
            )
        },
    )
}
