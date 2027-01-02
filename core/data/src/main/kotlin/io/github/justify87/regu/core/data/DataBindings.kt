package io.github.justify87.regu.core.data

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.TestMode
import io.github.justify87.regu.core.domain.Today
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Meldet Datenbank, Sicherung, Einstellungen und Kalendertag an. Nach außen sichtbar sind nur die Schnittstellen.
 * Bis auf die automatische Sicherung folgt alles dem Testmodus.
 */
@BindingContainer
@ContributesTo(AppScope::class)
object DataBindings {
    @Provides
    @SingleIn(AppScope::class)
    internal fun provideTestModeStore(context: Context): TestModeStore = TestModeStore(context.preferences("testmode"))

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideStocks(context: Context, testMode: TestModeStore): Stocks = Stocks(
        real = Stock(context, ReguDatabase.open(context), StoredSettings(context.preferences("settings"))),
        test = Stock(context, ReguDatabase.open(context, "regu-test.db"), StoredSettings(context.preferences("settings-test"))),
        testMode = testMode.on,
    )

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideTaskRepository(stocks: Stocks): TaskRepository = CurrentTasks(stocks)

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideSettings(stocks: Stocks): Settings = CurrentSettings(stocks)

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideBackup(stocks: Stocks): Backup = CurrentBackup(stocks)

    /**
     * Kennt nur den echten Bestand, sonst verdrängten Beispielaufgaben nach und nach die guten Dateien.
     * Eigener Scope: Die Sicherung läuft weiter, wenn die Seite schon geschlossen ist.
     */
    @Provides
    @SingleIn(AppScope::class)
    internal fun provideAutoBackup(stocks: Stocks, context: Context): AutoBackup = FolderBackup(
        dao = stocks.real.database.taskDao(),
        settings = stocks.real.settings,
        store = stocks.real.settings.store,
        today = SystemToday(context, stocks.real.settings),
        files = context.contentResolver,
        scope = CoroutineScope(SupervisorJob()),
    )

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideTestMode(testMode: TestModeStore, stocks: Stocks, autoBackup: AutoBackup, context: Context): TestMode = StoredTestMode(
        kept = testMode,
        stocks = stocks,
        autoBackup = autoBackup,
        today = SystemToday(context, stocks.real.settings),
        german = { context.resources.configuration.locales[0].language == "de" },
    )

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideToday(context: Context, settings: Settings, testMode: TestModeStore): Today =
        SystemToday(context, settings, testMode.daysAhead)
}
