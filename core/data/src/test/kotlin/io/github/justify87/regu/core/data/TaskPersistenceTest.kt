package io.github.justify87.regu.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TaskPersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `Aufgaben sind nach dem Schliessen und erneuten Oeffnen noch da`() = runTest {
        val before = ReguDatabase.open(context)
        RoomTaskRepository(before.taskDao()).apply {
            add("Pflanzen gießen")
            add("Fenster putzen")
        }
        before.close()

        val after = ReguDatabase.open(context)
        val titles = RoomTaskRepository(after.taskDao()).tasks.first().map { it.title }
        after.close()

        assertEquals(listOf("Pflanzen gießen", "Fenster putzen"), titles)
    }
}
