package io.github.justify87.regu.core.domain

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Sucht Motive zu einem Wort oder einem ganzen Aufgabennamen, das beste zuerst. Findet Deutsch und Englisch, auch gebeugt,
 * zusammengesetzt oder vertippt. Die Zahlen sind an `testanfragen.txt` eingestellt: nur ändern, wenn der Test es belegt.
 */
fun searchMotifs(text: String): List<Motif> {
    val typed = text.words()
    val asked = typed.filter { it !in FillWords && (it.length > 1 || typed.size == 1) }.ifEmpty { typed }
    val strong = asked.filter { it !in WeakWords }
    val hits = MotifIndex.mapNotNull { entry ->
        var score = 0.0
        var found = 0
        for (word in asked) {
            val weak = strong.isNotEmpty() && word in WeakWords
            val value = entry.fit(word)
            if (value > 0 && !weak) found++
            score += if (weak) value * 0.3 else value
        }
        if (strong.isNotEmpty()) score *= found.toDouble() / strong.size
        if (score > 0) entry.motif to score else null
    }.sortedByDescending { it.second }
    val best = hits.firstOrNull()?.second ?: return emptyList()
    return hits.filter { it.second >= best * 0.6 }.map { it.first }
}

private class Entry(val motif: Motif) {
    private val name = motif.id.words()
    private val keys = motif.keywords.words()

    fun fit(word: String): Double {
        val byName = name.maxOf { closeness(word, it) } * 1.25
        val byKey = keys.withIndex().maxOfOrNull { (place, key) -> closeness(word, key) * (1 - min(place, 8) * 0.012) } ?: 0.0
        return max(byName, byKey)
    }
}

private val MotifIndex by lazy { Motifs.all.map(::Entry) }

/** Umlaute und ihre Umschreibung fallen zusammen: müll, muell und mull sind gleich. */
private fun String.folded() = lowercase().replace("ß", "ss")
    .replace(Regex("[äàâ]"), "a").replace(Regex("[öô]"), "o").replace("ü", "u").replace(Regex("[éèê]"), "e")
    .replace("ae", "a").replace("oe", "o").replace("ue", "u")

private val Separators = Regex("[^a-z0-9]+")

private fun String.words() = folded().split(Separators).filter { it.isNotEmpty() }

private val FillWords = (
    "und oder der die das den dem des ein eine einen mit für von vom zum zur im in am an auf bei mal neu neue neues neuen " +
        "alle alles jeden jede mein meine meinen the a my to for of and"
    ).words().toSet()

/** Sagen wenig über das Motiv und zählen darum nur schwach. */
private val WeakWords = (
    "putzen reinigen sauber säubern machen wechseln tauschen prüfen kontrollieren leeren kaufen holen abholen bringen " +
        "wegbringen nehmen erneuern nachfüllen schneiden waschen aufräumen sortieren bezahlen schreiben messen üben " +
        "clean change check buy replace empty"
    ).words().toSet()

/** Wie gut passt das getippte Wort zu einem Stichwort? 0 bis 100. */
private fun closeness(typed: String, key: String): Int {
    if (typed == key) return 100
    if (key.startsWith(typed)) return if (typed.length > 1) 85 - min(10, key.length - typed.length) else 50
    val shared = typed.commonPrefixWith(key).length
    // Gebeugt: pflanze, pflanzen.
    if (shared >= 4 && shared >= min(typed.length, key.length) - 2 && abs(typed.length - key.length) <= 3) return 75
    // Zusammengesetzt: fensterputzen, hundefutter.
    if (key.length >= 4 && typed.startsWith(key)) return 60
    if (key.length >= 4 && typed.endsWith(key)) return 62
    if (typed.length < 4) return 0
    // Mitten im Wort, nur wenn nichts genau passt: "Tiere" steckt auch in "sortieren".
    if (typed in key) return 44
    val allowed = if (typed.length >= 8) 2 else 1
    if (typos(typed, key, allowed) <= allowed) return 45
    if (typed.length >= 5 && key.length > typed.length && typos(typed, key.take(typed.length), 1) <= 1) return 40
    return 0
}

/** Abstand in Tippfehlern: fehlend, zu viel, falsch oder vertauscht. Mehr als [limit] wird nicht genau gezählt. */
private fun typos(a: String, b: String, limit: Int): Int {
    if (abs(a.length - b.length) > limit) return limit + 1
    var older = IntArray(0)
    var last = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
        val row = IntArray(b.length + 1)
        row[0] = i
        for (j in 1..b.length) {
            row[j] = minOf(last[j] + 1, row[j - 1] + 1, last[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
            if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) row[j] = min(row[j], older[j - 2] + 1)
        }
        older = last
        last = row
    }
    return last[b.length]
}
