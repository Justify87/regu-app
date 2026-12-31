package io.github.justify87.regu.core.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import io.github.justify87.regu.core.domain.Today
import java.time.LocalDate
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/** Lässt sich von Android wecken statt selbst bis Mitternacht zu warten. Das übersteht auch Standby. */
internal class SystemToday(
    private val context: Context,
    private val now: () -> LocalDate = LocalDate::now,
) : Today {
    override fun observe(): Flow<LocalDate> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(now())
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        trySend(now())
        awaitClose { context.unregisterReceiver(receiver) }
    }.conflate().distinctUntilChanged()
}
