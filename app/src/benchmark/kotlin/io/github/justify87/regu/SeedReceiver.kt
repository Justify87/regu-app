package io.github.justify87.regu

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.TaskRecord
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@ContributesTo(AppScope::class)
interface SeedAccess {
    val backup: Backup
}

/** Ersetzt alle Aufgaben durch 500 verschiedene, mit allen Farben und zehn Erledigungen je Aufgabe. */
class SeedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as ReguApplication
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val tasks = tasks(LocalDate.now())
            (app.appComponentProviders as SeedAccess).backup.import(BackupContent.Tasks(tasks), replace = true)
            pending.resultCode = tasks.size
            pending.finish()
        }
    }

    private fun tasks(today: LocalDate) = List(500) { n ->
        val interval = 3 + n % 40
        val last = today.minusDays((interval * (n % 9) / 5).toLong())
        TaskRecord(
            title = "Aufgabe ${n + 1}" + if (n % 4 == 0) " mit einem etwas längeren Namen" else "",
            rule = Recurrence.ofDays(interval, last.plusDays(interval.toLong())),
            category = listOf(null, "Haushalt", "Garten", "Auto")[n % 4],
            dueOn = last.plusDays(interval.toLong()),
            history = List(10) { last.minusDays((it * interval).toLong()) },
        )
    }
}
