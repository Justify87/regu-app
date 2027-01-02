package io.github.justify87.regu.feature.tasks.pause

import io.github.justify87.regu.core.domain.Pause
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class PausePlanTest {
    private val today = LocalDate.of(2027, 1, 2)
    private val pause = Pause(today, today.plusDays(10))

    @Test
    fun `der letzte Tag gehoert noch zur Pause`() {
        val new = pause.with(Edge.LAST, today.plusDays(4))
        assertEquals(Pause(today, today.plusDays(5)), new)
        assertEquals(5, new.days)
        assertEquals(today.plusDays(4), new.last)
    }

    @Test
    fun `ein einzelner Tag ist moeglich`() = assertEquals(1, pause.with(Edge.LAST, today).days)

    @Test
    fun `ein anderer Beginn behaelt die Dauer`() =
        assertEquals(Pause(today.plusDays(20), today.plusDays(30)), pause.with(Edge.FIRST, today.plusDays(20)))

    @Test
    fun `ein Ende vor dem Beginn verschiebt die Pause`() {
        val later = Pause(today.plusDays(7), today.plusDays(14))
        assertEquals(Pause(today.plusDays(1), today.plusDays(8)), later.with(Edge.LAST, today.plusDays(1)))
    }
}
