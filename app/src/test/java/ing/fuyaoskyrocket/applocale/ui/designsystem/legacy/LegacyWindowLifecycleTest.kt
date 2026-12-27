package ing.fuyaoskyrocket.applocale.ui.designsystem.legacy

import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class LegacyWindowLifecycleTest {
    @Test
    fun releasingTheMessageHostUnblocksEveryPendingCallerAndQueueCanBeReused() = runTest {
        val queue = LegacyMessageQueue()
        val first = async { queue.show("first") }
        val second = async { queue.show("second") }
        runCurrent()
        assertFalse(first.isCompleted)
        queue.flush()
        runCurrent()
        assertTrue(first.isCompleted)
        assertTrue(second.isCompleted)
        val next = async { queue.show("next") }
        runCurrent()
        val entry = queue.channel.receive()
        assertEquals("next", entry.message)
        entry.done.complete(Unit)
        next.await()
    }
}
