package io.github.justify87.regu.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.SampleSet
import io.github.justify87.regu.core.domain.TestMode
import io.github.justify87.regu.core.domain.TestModeState
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.manyTasks
import io.github.justify87.regu.core.domain.sampleTasks
import java.time.Period
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val On = booleanPreferencesKey("on")
private val DaysAhead = longPreferencesKey("daysAhead")

/** Der Schalter steht für sich, damit er weder zu einem der Bestände noch in eine Sicherung gehört. */
internal class TestModeStore(val store: DataStore<Preferences>) {
    val state: Flow<TestModeState> = store.data.map { if (it[On] == true) TestModeState(on = true, it[DaysAhead] ?: 0) else TestModeState() }.distinctUntilChanged()
    val on: Flow<Boolean> = state.map { it.on }
    val daysAhead: Flow<Long> = state.map { it.daysAhead }
}


/** [autoBackup] und [today] gehören immer zum echten Bestand. */
internal class StoredTestMode(
    private val kept: TestModeStore,
    private val stocks: Stocks,
    private val autoBackup: AutoBackup,
    private val today: Today,
    private val german: () -> Boolean,
) : TestMode {
    private val oneAtATime = Mutex()

    override val state: Flow<TestModeState> = kept.state

    /** Umgeschaltet wird zuletzt: Endet die App vorher, ist nichts geschehen. */
    override suspend fun turnOn() = oneAtATime.withLock {
        if (state.first().on) return@withLock
        autoBackup.saveIfChanged()
        fill(SampleSet.EVERYDAY)
    }

    override suspend fun refill(set: SampleSet) = oneAtATime.withLock {
        if (state.first().on) fill(set)
    }

    private suspend fun fill(set: SampleSet) {
        val day = today.observe().first()
        val samples = when (set) {
            SampleSet.EVERYDAY -> sampleTasks(day, german())
            SampleSet.MANY -> manyTasks(day, german())
        }
        stocks.test.backup.import(samples, replace = true)
        val own = stocks.real.settings.current.first()
        stocks.test.settings.change { own.copy(pauses = emptyList()) }
        kept.store.edit {
            it[On] = true
            it.remove(DaysAhead)
        }
    }

    override suspend fun turnOff() = oneAtATime.withLock {
        kept.store.edit {
            it[On] = false
            it.remove(DaysAhead)
        }
        Unit
    }

    /** Gespeichert wird der Abstand: So geht auch im Testmodus um Mitternacht der nächste Tag los. */
    override suspend fun skip(step: Period) = oneAtATime.withLock {
        if (!state.first().on) return@withLock
        val real = today.observe().first()
        kept.store.edit { it[DaysAhead] = ChronoUnit.DAYS.between(real, real.plusDays(it[DaysAhead] ?: 0).plus(step)) }
        Unit
    }

    override suspend fun backToRealDay() = oneAtATime.withLock {
        if (!state.first().on) return@withLock
        stocks.test.database.taskDao().takeBackAfter(today.observe().first().toEpochDay())
        kept.store.edit { it.remove(DaysAhead) }
        Unit
    }
}
