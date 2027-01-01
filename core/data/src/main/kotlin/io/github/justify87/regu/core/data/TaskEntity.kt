package io.github.justify87.regu.core.data

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.Task
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

@Entity(tableName = "tasks")
internal data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String?,
    val note: String?,
    /** Nächster offener Termin, Tage seit 1970. `null`, wenn die Wiederholung zu Ende ist. */
    val dueOn: Long?,
    @Embedded val rule: RuleColumns,
)

/** Eine [Recurrence] in Spalten. In den Mengen steht je ein Bit für einen Tag oder Monat, das kleinste für den ersten. */
internal data class RuleColumns(
    val start: Long,
    val unit: RepeatUnit,
    val every: Int,
    val weekdays: Int,
    val monthDays: Int,
    val ordinal: Int?,
    val months: Int,
    val until: Long?,
    val counted: Boolean,
)

/** Eine Erledigung. [day] ist ein Kalendertag (Tage seit 1970), bewusst kein Zeitstempel. */
@Entity(
    tableName = "completions",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["taskId", "day"], unique = true)],
)
internal data class CompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val day: Long,
    /** Der offene Termin vor dieser Erledigung, damit sie sich genau zurücknehmen lässt. */
    val dueBefore: Long? = null,
)

internal data class TaskWithLastDay(@Embedded val task: TaskEntity, val lastDay: Long?)

internal fun TaskWithLastDay.toDomain() = Task(
    id = task.id,
    title = task.title,
    rule = task.rule.toDomain(),
    lastDone = lastDay?.let(LocalDate::ofEpochDay),
    dueOn = task.dueOn?.let(LocalDate::ofEpochDay),
    category = task.category,
    note = task.note,
)

internal fun RuleColumns.toDomain() = Recurrence(
    start = LocalDate.ofEpochDay(start),
    unit = unit,
    every = every,
    weekdays = weekdays.numbers().map(DayOfWeek::of).toSet(),
    monthDays = monthDays.numbers(),
    ordinal = ordinal,
    months = months.numbers().map(Month::of).toSet(),
    until = until?.let(LocalDate::ofEpochDay),
    counted = counted,
)

internal fun Recurrence.toColumns() = RuleColumns(
    start = start.toEpochDay(),
    unit = unit,
    every = every,
    weekdays = weekdays.map { it.value }.bits(),
    monthDays = monthDays.bits(),
    ordinal = ordinal,
    months = months.map { it.value }.bits(),
    until = until?.toEpochDay(),
    counted = counted,
)

private fun Iterable<Int>.bits(): Int = fold(0) { bits, number -> bits or (1 shl (number - 1)) }

private fun Int.numbers(): Set<Int> = (1..Int.SIZE_BITS).filter { this ushr (it - 1) and 1 == 1 }.toSet()
