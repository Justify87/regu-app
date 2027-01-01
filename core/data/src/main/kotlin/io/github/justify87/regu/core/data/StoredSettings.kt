package io.github.justify87.regu.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Settings.Companion.DAYS_AHEAD
import io.github.justify87.regu.core.domain.Settings.Companion.DEFAULT_DAYS_AHEAD
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val DaysAhead = intPreferencesKey("daysAhead")

internal class StoredSettings(private val store: DataStore<Preferences>) : Settings {
    override val daysAhead: Flow<Int> =
        store.data.map { (it[DaysAhead] ?: DEFAULT_DAYS_AHEAD).coerceIn(DAYS_AHEAD) }.distinctUntilChanged()

    override suspend fun setDaysAhead(days: Int) {
        store.edit { it[DaysAhead] = days.coerceIn(DAYS_AHEAD) }
    }
}
