package io.github.justify87.regu.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconSearchTest {
    private fun first(text: String, count: Int = 3) = searchMotifs(text).take(count).map { it.id }

    @Test
    fun `mindestens 95 Prozent der Testanfragen haben ein passendes Motiv unter den ersten drei`() {
        val cases = javaClass.getResource("/testanfragen.txt")!!.readText().lines()
            .filter { it.isNotBlank() && !it.startsWith("//") }
            .map { line -> line.substringBefore("=") to line.substringAfter("=").split(",") }
        val missed = cases.filter { (text, good) -> first(text).none { it in good } }
        println("Treffer: ${cases.size - missed.size} von ${cases.size}. Daneben: ${missed.map { it.first to first(it.first) }}")
        cases.flatMap { it.second }.forEach { assertTrue("kein Motiv: $it", it in Motifs.byId) }
        assertTrue("$missed", cases.size > 100 && missed.size <= cases.size * 0.05)
    }

    @Test
    fun `Umlaute, ihre Umschreibung und ohne Punkte finden dasselbe`() {
        assertEquals(1, listOf("Müll", "muell", "MULL").map(::searchMotifs).distinct().size)
    }

    @Test
    fun `Woerter, in denen das Gesuchte nur zufaellig steckt, stoeren einen genauen Treffer nicht`() {
        assertEquals("Pfote", first("Tiere").first())
        assertTrue(searchMotifs("Tiere").none { it.id in listOf("Ordner", "Yoga", "Kamera") })
    }

    @Test
    fun `nichts Getipptes und Unsinn finden nichts`() {
        listOf("", "  ", "!?", "xqzwvk", "🛁").forEach { assertEquals(it, emptyList<Motif>(), searchMotifs(it)) }
    }

    @Test
    fun `der Katalog ist vollstaendig und jeder Stil hat einen Ersatz`() {
        assertEquals(169, Motifs.all.size)
        assertEquals(169, Motifs.byId.size)
        assertEquals(IconTheme.entries, Motifs.all.map { it.theme }.distinct())
        for (motif in Motifs.all) for (style in IconStyle.entries) {
            val shown = motif.styleFor(style)
            assertTrue(motif.id, shown in motif.styles && (shown == style || style !in motif.styles))
        }
        assertEquals(IconStyle.STRONG, Motifs.byId.getValue("Saugroboter").styleFor(IconStyle.CLEAR))
        assertEquals(IconStyle.CLEAR, Motifs.byId.getValue("Topfpflanze").styleFor(IconStyle.STRONG))
    }
}
