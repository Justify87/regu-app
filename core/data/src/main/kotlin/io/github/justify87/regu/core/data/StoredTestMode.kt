package io.github.justify87.regu.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.TestMode
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.sampleTasks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val On = booleanPreferencesKey("on")

/** Der Schalter steht für sich, damit er weder zu einem der Bestände noch in eine Sicherung gehört. */
internal class TestModeStore(val store: DataStore<Preferences>)

internal fun DataStore<Preferences>.testModeOn(): Flow<Boolean> = data.map { it[On] ?: false }

/** [autoBackup] und [today] gehören immer zum echten Bestand. */
internal class StoredTestMode(
    private val store: DataStore<Preferences>,
    private val stocks: Stocks,
    private val autoBackup: AutoBackup,
    private val today: Today,
    private val german: () -> Boolean,
) : TestMode {
    private val oneAtATime = Mutex()

    override val on: Flow<Boolean> = store.testModeOn()

    /** Umgeschaltet wird zuletzt: Endet die App vorher, ist nichts geschehen. */
    override suspend fun turnOn() = oneAtATime.withLock {
        if (on.first()) return@withLock
        autoBackup.saveIfChanged()
        stocks.test.backup.import(sampleTasks(today.observe().first(), german()), replace = true)
        val own = stocks.real.settings.current.first()
        stocks.test.settings.change { own.copy(pauses = emptyList()) }
        store.edit { it[On] = true }
        Unit
    }

    override suspend fun turnOff() = oneAtATime.withLock {
        store.edit { it[On] = false }
        Unit
    }
}
