package io.github.justify87.regu.core.data

import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class SystemTodayTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private var instant = Instant.parse("2026-12-31T22:30:00Z")
    private var zone = ZoneId.of("Europe/Berlin")

    private fun announce(action: String) {
        context.sendBroadcast(Intent(action))
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `um Mitternacht und beim Wechsel der Zeitzone gilt der neue Kalendertag`() = runTest {
        val days = mutableListOf<LocalDate>()
        val today = SystemToday(context) { LocalDate.now(Clock.fixed(instant, zone)) }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { today.observe().toList(days) }

        instant = Instant.parse("2026-12-31T23:00:00Z")
        announce(Intent.ACTION_DATE_CHANGED)
        zone = ZoneId.of("America/New_York")
        announce(Intent.ACTION_TIMEZONE_CHANGED)
        announce(Intent.ACTION_TIME_CHANGED) // gleicher Tag, keine neue Meldung

        val newYear = LocalDate.of(2027, 1, 1)
        val newYearsEve = LocalDate.of(2026, 12, 31)
        assertEquals(listOf(newYearsEve, newYear, newYearsEve), days)
    }
}
