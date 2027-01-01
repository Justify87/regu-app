package io.github.justify87.regu.feature.tasks.edit

import io.github.justify87.regu.core.domain.RepeatUnit
import java.time.DayOfWeek

/** Ein Rhythmus. Ohne [weekdays] ist kein Tag genannt. */
internal data class NameRhythm(val unit: RepeatUnit, val every: Int = 1, val weekdays: Set<DayOfWeek> = emptySet())

/** Was im Namen über die Wiederholung steht. [rest] ist der Name ohne diese Wörter. */
internal data class HeardRhythm(val rhythm: NameRhythm, val rest: String)

/**
 * Erkennt "sonntags", "dienstags und donnerstags", "alle 2 Wochen" oder "every Sunday", egal in welcher Sprache das
 * Handy steht. Was auch etwas anderes heißen kann ("Bericht für Montag"), bleibt im Namen stehen, ebenso Tageszeiten.
 */
internal fun hearRhythm(title: String): HeardRhythm? {
    var rest = title
    var unit: RepeatUnit? = null
    var every = 1
    val days = mutableSetOf<DayOfWeek>()

    /** Nimmt den Treffer aus dem Namen. [use] bekommt, was in Klammern steht. */
    fun take(pattern: Regex, use: (List<String>) -> Unit) {
        val match = pattern.find(rest) ?: return
        use(match.groupValues.drop(1).filter { it.isNotEmpty() }.map { it.lowercase() })
        rest = rest.removeRange(match.range)
    }
    take(WORKDAYS) { days += DayOfWeek.entries.filter { it <= DayOfWeek.FRIDAY } }
    take(TIMES_A_WEEK) { (count) ->
        unit = RepeatUnit.WEEK
        days += SPREAD[count.toNumber()].orEmpty()
    }
    take(DISTANCE) { (count, name) ->
        every = count.toNumber()
        unit = UNITS.firstNotNullOf { (start, unit) -> unit.takeIf { name.startsWith(start) } }
    }
    SINGLE.forEach { (pattern, single) -> take(pattern) { unit = single } }

    WEEKDAYS.find(rest)?.let { named ->
        val words = WEEKDAY.findAll(named.value).toList()
        days += words.map { it.day() }
        val repeats = named.groupValues[1].isNotEmpty() || words.any { it.groupValues[2].isNotEmpty() }
        if (repeats && !TIME_OF_DAY.matchesAt(rest, named.range.last + 1)) rest = rest.removeRange(named.range)
    }
    // "Sonntagvormittag": der Tag zählt, das Wort bleibt ganz.
    PART_OF_DAY.findAll(rest).forEach { days += it.day() }
    if (days.isEmpty() && unit == null) return null
    val rhythm = when {
        days.isEmpty() -> NameRhythm(unit!!, every)
        else -> NameRhythm(RepeatUnit.WEEK, if (unit == RepeatUnit.WEEK) every else 1, days)
    }
    val clean = rest.replace(Regex("\\s+"), " ").trim(' ', ',')
    return HeardRhythm(rhythm, clean.replaceFirstChar { it.titlecase() })
}

/** Übliche Abstände für häufige Aufgaben. Sonst jede Woche. */
internal fun usualRhythm(title: String): NameRhythm =
    USUAL.firstNotNullOfOrNull { (pattern, rhythm) -> rhythm.takeIf { pattern.containsMatchIn(title) } }
        ?: NameRhythm(RepeatUnit.WEEK)

private fun String.toNumber(): Int = toIntOrNull()?.coerceAtLeast(1) ?: NUMBERS.getValue(this)

private val NUMBERS = mapOf(
    "zwei" to 2, "drei" to 3, "vier" to 4, "fünf" to 5, "sechs" to 6, "zweite" to 2, "dritte" to 3, "vierte" to 4,
    "two" to 2, "twice" to 2, "three" to 3, "four" to 4, "five" to 5, "six" to 6, "other" to 2, "second" to 2, "third" to 3,
)

private val DAY_NAMES = listOf(
    listOf("montag", "dienstag", "mittwoch", "donnerstag", "freitag", "samstag", "sonntag"),
    listOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"),
).flatMap { it.zip(DayOfWeek.entries) }.toMap() + ("sonnabend" to DayOfWeek.SATURDAY)

/** Anfang des Wortes, deutsch und englisch. */
private val UNITS = listOf(
    "tag" to RepeatUnit.DAY, "day" to RepeatUnit.DAY, "woche" to RepeatUnit.WEEK, "week" to RepeatUnit.WEEK,
    "monat" to RepeatUnit.MONTH, "month" to RepeatUnit.MONTH, "jahr" to RepeatUnit.YEAR, "year" to RepeatUnit.YEAR,
)

/** "2-mal die Woche" heißt Montag und Donnerstag. Die Tage sind danach zu sehen und änderbar. */
private val SPREAD = mapOf(
    2 to listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
    3 to listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
)

/** Nur ganze Wörter, auch nicht vor oder nach einem Bindestrich. */
private fun words(pattern: String) = Regex("(?<![\\p{L}\\d-])(?:$pattern)(?![\\p{L}-])", RegexOption.IGNORE_CASE)

private val WORKDAYS = words("(?:immer )?(?:werktags|wochentags|montag bis freitag)|(?:on |every )weekdays?")
private val TIMES_A_WEEK =
    words("(\\d|zwei|drei|two|three)[ -]?(?:mal|times) (?:die|pro|in der|jede|a|per) (?:woche|week)|(twice) a week")
private val DISTANCE = words(
    "(?:alle|every) (\\d{1,3}|zwei|drei|vier|fünf|sechs|two|three|four|five|six|other|second|third) " +
        "(tage|wochen|monate|jahre|days?|weeks?|months?|years?)|" +
        "jede[ns]? (zweite|dritte|vierte)[ns]? (tag|woche|monat|jahr)",
)
private val SINGLE = listOf(
    words("täglich|jeden tag|daily|every day") to RepeatUnit.DAY,
    words("wöchentlich|jede woche|weekly|every week") to RepeatUnit.WEEK,
    words("monatlich|jeden monat|monthly|every month") to RepeatUnit.MONTH,
    words("jährlich|jedes jahr|yearly|annually|every year") to RepeatUnit.YEAR,
)
private val ANY_DAY = DAY_NAMES.keys.joinToString("|")
private val WEEKDAY = Regex("($ANY_DAY)(s?)", RegexOption.IGNORE_CASE)
private val WEEKDAYS =
    words("((?:(?:immer|jeden|am|every|on) )*)(?:$ANY_DAY)s?(?:(?:, | und | and | & )(?:$ANY_DAY)s?)*")
private val PART_OF_DAY =
    Regex("(?<![\\p{L}\\d-])($ANY_DAY)(?=vormittag|nachmittag|mittag|abend|morgen)", RegexOption.IGNORE_CASE)
private val TIME_OF_DAY = Regex(
    "\\s*(?:vormittag|nachmittag|mittag|abend|morgen|früh|um \\d|morning|afternoon|evening|night|at \\d)", RegexOption.IGNORE_CASE,
)

private fun MatchResult.day() = DAY_NAMES.getValue(groupValues[1].lowercase())

private fun usual(pattern: String, unit: RepeatUnit, every: Int) = Regex(pattern, RegexOption.IGNORE_CASE) to NameRhythm(unit, every)

private val USUAL = listOf(
    usual("katzenklo|fütter|tablette|medika|spülmasch|geschirr|gassi|litter box|feed|pills|dishes|walk the dog", RepeatUnit.DAY, 1),
    usual("bettw|rasen|düng|altpapier|bedding|bed sheets|mow|fertili", RepeatUnit.WEEK, 2),
    usual("kühlschrank|reifendruck|teppich|fridge|tyre pressure|tire pressure", RepeatUnit.MONTH, 1),
    usual("fenster|backofen|entkalk|zahnbürste|windows|oven|descale|toothbrush", RepeatUnit.MONTH, 3),
    usual("zahnarzt|reifen ?wechs|winterreifen|sommerreifen|dentist|change tyres|change tires", RepeatUnit.MONTH, 6),
    usual("steuer|rauchmelder|gardine|heizung|impf|taxes|smoke detector|curtains|heating|vaccin", RepeatUnit.YEAR, 1),
)
