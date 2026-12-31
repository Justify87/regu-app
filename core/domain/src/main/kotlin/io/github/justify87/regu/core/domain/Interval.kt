package io.github.justify87.regu.core.domain

/** Einheiten für die Eingabe. Gespeichert und gerechnet wird immer in Tagen. */
enum class IntervalUnit(val days: Int) {
    DAYS(1),
    WEEKS(7),
    MONTHS(30),
}

data class Interval(val count: Int, val unit: IntervalUnit) {
    val days: Int get() = count * unit.days

    companion object {
        /** Größte Einheit, die glatt aufgeht: 14 Tage werden zu 2 Wochen. */
        fun ofDays(days: Int): Interval {
            val unit = IntervalUnit.entries.last { days % it.days == 0 }
            return Interval(days / unit.days, unit)
        }
    }
}
