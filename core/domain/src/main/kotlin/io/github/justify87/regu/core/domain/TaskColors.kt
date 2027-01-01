package io.github.justify87.regu.core.domain

import kotlin.math.roundToInt

/** Ein Farbton in Oklch: [light] von 0 bis 1, [chroma] ist die Buntheit, [hue] der Winkel in Grad. */
data class Shade(val light: Float, val chroma: Float, val hue: Float)

/** Eine Farbe im Verlauf. [at] ist ihre Lage zwischen dem Termin (0) und der letzten Farbe (1). Ohne [shade] bleibt die Aufgabe farblos. */
data class Stop(val at: Float, val shade: Shade?)

/** Der Weg von der ersten Farbe am Termin bis zur letzten. [upcoming] gilt für alles, was noch nicht dran ist. */
data class Gradient(val upcoming: Shade?, val stops: List<Stop>) {
    /** Ab wie vielen Tagen Verspätung jede Farbe gilt. Immer ganze Tage und nie zwei Farben am selben Tag. */
    fun days(lastAfter: Int): List<Int> {
        val end = maxOf(lastAfter, stops.lastIndex)
        return stops.indices.fold(emptyList()) { days, index ->
            days + when (index) {
                0 -> 0
                stops.lastIndex -> end
                else -> (stops[index].at * end).roundToInt().coerceAtLeast(days.last() + 1).coerceAtMost(end - (stops.lastIndex - index))
            }
        }
    }

    companion object {
        val STOPS = 2..6
    }
}

/** Zwischen zwei Farben: [part] 0 ist ganz [from], 1 ganz [to]. */
data class Blend(val from: Shade?, val to: Shade?, val part: Float)

enum class Palette { WARM, TRAFFIC, SUNSET, BLUE_ORANGE, ONE_TONE, OWN }

/** Wo die Farbe steht. Der Zähler bleibt in jedem Fall. */
enum class ColorPlace { CARD, RING, OFF }

enum class Strength { SOFT, MEDIUM, STRONG }

/** Die Farben der Aufgaben, wie sie eingestellt sind. */
data class TaskColors(
    val palette: Palette = Palette.WARM,
    /** Bleibt erhalten, auch wenn gerade eine Vorlage gewählt ist. */
    val own: Gradient? = null,
    /** So viele Tage nach dem Termin ist die letzte Farbe erreicht, immer in [LAST_AFTER]. */
    val lastAfter: Int = 4,
    /** Zählt jeden Tag gleich. Sonst gilt [lastAfter] für eine wöchentliche Aufgabe, seltenere haben entsprechend mehr Zeit. */
    val fixedDays: Boolean = false,
    val place: ColorPlace = ColorPlace.CARD,
    val strength: Strength = Strength.MEDIUM,
    /** Ohne fließende Übergänge zwischen den Farben. */
    val inSteps: Boolean = false,
    /** Für heute Erledigtes. */
    val done: Shade? = null,
) {
    /** Verspätung, umgerechnet auf eine wöchentliche Aufgabe, außer es gelten feste Tage. */
    fun lateness(urgency: Urgency): Float =
        if (fixedDays) urgency.overdueDays.toFloat() else urgency.overdueDays * WEEK / urgency.intervalDays

    fun colorAt(late: Float, gradient: Gradient): Blend {
        val days = gradient.days(lastAfter)
        val now = days.indexOfLast { it <= late }.coerceAtLeast(0)
        val from = gradient.stops[now].shade
        if (inSteps || now == days.lastIndex) return Blend(from, from, 0f)
        return Blend(from, gradient.stops[now + 1].shade, ((late - days[now]) / (days[now + 1] - days[now])).coerceAtLeast(0f))
    }

    /** Die Verspätung in Tagen, ab der eine Aufgabe alle [interval] Tage die letzte Farbe trägt. */
    fun lastAfterFor(interval: Int, gradient: Gradient): Int =
        gradient.days(lastAfter).last().let { if (fixedDays) it else (it * interval / WEEK).roundToInt() }

    /** Ändert die eigenen Farben. Ist noch eine Vorlage gewählt, entstehen sie aus deren Verlauf [shown]. */
    fun edit(shown: Gradient, change: (Gradient) -> Gradient): TaskColors = copy(palette = Palette.OWN, own = change(ownOr(shown)))

    /** Die erste Farbe bleibt am Termin, alle anderen behalten ihre Reihenfolge. */
    fun moveStop(shown: Gradient, index: Int, day: Int): TaskColors = rearrange(shown) { stops, days ->
        val latest = if (index == days.lastIndex) LAST_AFTER.last else days[index + 1] - 1
        days[index] = day.coerceIn(days[index - 1] + 1, latest)
        stops
    }

    /** Fügt in der größten Lücke eine Farbe ein. Ist nirgends Platz, rückt der Rest einen Tag nach hinten. */
    fun addStop(shown: Gradient): TaskColors = rearrange(shown) { stops, days ->
        val at = newStopIn(shown)
        if (days[at] - days[at - 1] < 2) for (index in at..days.lastIndex) days[index]++
        days.add(at, (days[at] + days[at - 1] + 1) / 2)
        stops.apply { add(at, Stop(0f, between(stops[at - 1].shade, stops[at].shade))) }
    }

    /** An dieser Stelle landet die nächste Farbe von [addStop]. */
    fun newStopIn(shown: Gradient): Int = ownOr(shown).days(lastAfter).zipWithNext { a, b -> b - a }.let { gaps -> gaps.indexOf(gaps.max()) + 1 }

    fun removeStop(shown: Gradient, index: Int): TaskColors = rearrange(shown) { stops, days ->
        days.removeAt(index)
        days[0] = 0
        stops.apply { removeAt(index) }
    }

    private fun ownOr(shown: Gradient) = own.takeIf { palette == Palette.OWN } ?: shown

    private fun rearrange(shown: Gradient, change: (MutableList<Stop>, MutableList<Int>) -> List<Stop>): TaskColors {
        val now = ownOr(shown)
        val days = now.days(lastAfter).toMutableList()
        val stops = change(now.stops.toMutableList(), days)
        return edit(shown) { it.copy(stops = stops.mapIndexed { index, stop -> stop.copy(at = days[index].toFloat() / days.last()) }) }
            .copy(lastAfter = days.last().coerceIn(LAST_AFTER))
    }

    companion object {
        val LAST_AFTER = 2..56
        private const val WEEK = 7f

        /** Bis zwei Wochen tageweise, danach wochenweise. */
        fun laterThan(days: Int): Int = (if (days < 14) days + 1 else (days / 7 + 1) * 7).coerceAtMost(LAST_AFTER.last)

        fun earlierThan(days: Int): Int = (if (days <= 14) days - 1 else (days - 1) / 7 * 7).coerceAtLeast(LAST_AFTER.first)
    }
}

/** Die Mitte zweier Farben, über den kürzeren Weg im Farbkreis. */
private fun between(a: Shade?, b: Shade?): Shade? {
    if (a == null || b == null) return a ?: b
    val turn = ((b.hue - a.hue) % 360 + 540) % 360 - 180
    return Shade((a.light + b.light) / 2, (a.chroma + b.chroma) / 2, (a.hue + turn / 2 + 360) % 360)
}
