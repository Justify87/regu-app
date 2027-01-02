package io.github.justify87.regu.core.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Today
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Lässt sich von Android wecken statt selbst bis zum neuen Tag zu warten. Das übersteht auch Standby.
 * Den Tag meldet Android nur um Mitternacht. Beginnt er später, hilft das Signal zu jeder Minute, das nur bei hellem Bildschirm kommt.
 */
internal class SystemToday(
    private val context: Context,
    private val settings: Settings,
    /** So viele Tage ist der Testmodus voraus. */
    private val daysAhead: Flow<Long> = flowOf(0),
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : Today {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observe(): Flow<LocalDate> =
        settings.current.map { it.dayStartsAt }.distinctUntilChanged().flatMapLatest(::daysFrom)
            .combine(daysAhead) { day, ahead -> day.plusDays(ahead) }.distinctUntilChanged()

    private fun daysFrom(hour: Int): Flow<LocalDate> = callbackFlow {
        val today = { now().minusHours(hour.toLong()).toLocalDate() }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(today())
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            if (hour > 0) addAction(Intent.ACTION_TIME_TICK)
        }
        context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        trySend(today())
        awaitClose { context.unregisterReceiver(receiver) }
    }.conflate()
}
