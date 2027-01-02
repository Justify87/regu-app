package io.github.justify87.regu

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.manyTasks
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@ContributesTo(AppScope::class)
interface SeedAccess {
    val backup: Backup
}

/** Ersetzt alle Aufgaben durch die 500 aus [manyTasks]. */
class SeedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as ReguApplication
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val content = manyTasks(LocalDate.now(), german = true)
            (app.appComponentProviders as SeedAccess).backup.import(content, replace = true)
            pending.resultCode = content.tasks.size
            pending.finish()
        }
    }
}
