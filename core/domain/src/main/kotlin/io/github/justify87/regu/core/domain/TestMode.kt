package io.github.justify87.regu.core.domain

import java.time.Period
import kotlinx.coroutines.flow.Flow

/** Beispielaufgaben zum Ausprobieren. Aufgaben und Einstellungen des Nutzers bleiben so lange unberührt und ausgeblendet. */
interface TestMode {
    val state: Flow<TestModeState>

    /** Beginnt jedes Mal frisch, mit einer Kopie der Einstellungen ohne Pausen. Übersteht den Neustart. */
    suspend fun turnOn()

    /** Danach ist alles wie vor [turnOn]. */
    suspend fun turnOff()

    /** Verwirft alle Änderungen im Testmodus und beginnt frisch mit [set], am echten Datum. */
    suspend fun refill(set: SampleSet)

    /** Stellt den heutigen Tag um [step] weiter vor. Nur im Testmodus. */
    suspend fun skip(step: Period)

    /** Zurück zum echten Datum. Was an vorgestellten Tagen erledigt wurde, ist wieder offen. */
    suspend fun backToRealDay()
}

/** Womit der Testmodus gefüllt wird: 24 Aufgaben aus einem Alltag oder 500. */
enum class SampleSet { EVERYDAY, MANY }

/** Um [daysAhead] Tage ist der heutige Tag vorgestellt, 0 ist das echte Datum. */
data class TestModeState(val on: Boolean = false, val daysAhead: Long = 0)
