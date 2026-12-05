package ing.fuyaoskyrocket.applocale.data.repository

import ing.fuyaoskyrocket.applocale.data.local.LocaleGuardPreferences
import ing.fuyaoskyrocket.applocale.data.local.LocaleGuardStorage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class LocaleGuardCoordinatorTest {
    @Test fun onlySuccessfulManualWritesBecomeTargets() = runTest {
        val storage = MemoryGuardStorage()
        val coordinator = LocaleGuardCoordinator(storage)
        coordinator.applyUserSelection(mapOf("app.a" to "ja", "app.b" to "en")) { listOf("app.b") }
        assertEquals(mapOf("app.a" to "ja"), storage.current.targets)
        assertFalse(storage.current.enabled)
    }

    @Test fun thrownManualWriteDoesNotReplacePreviousTarget() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to "ja"))
        val coordinator = LocaleGuardCoordinator(storage)
        try {
            coordinator.applyUserSelection(mapOf("app.a" to "en")) { error("permission revoked") }
        } catch (_: IllegalStateException) { }
        assertEquals("ja", storage.current.targets["app.a"])
    }

    @Test fun failedJournalNeverCallsTheSystemWriter() = runTest {
        val storage = MemoryGuardStorage(allowJournal = false)
        var wrote = false
        val failed = LocaleGuardCoordinator(storage).applyUserSelection(mapOf("app.a" to "ja")) {
            wrote = true
            emptyList()
        }
        assertEquals(listOf("app.a"), failed)
        assertFalse(wrote)
        assertTrue(storage.current.targets.isEmpty())
    }

    @Test fun restoredLanguageIsVerifiedAndEqualValuesDoNotLoop() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to "zh-CN,en-US"), enabled = true)
        val environment = FakeLocales(mutableMapOf("app.a" to ""))
        val coordinator = LocaleGuardCoordinator(storage)
        assertEquals(LocaleGuardCheckResult(1, 1, 0), coordinator.check(environment))
        assertEquals(LocaleGuardCheckResult(1, 0, 0), coordinator.check(environment))
        assertEquals(listOf("app.a" to "zh-CN,en-US"), environment.writes)
    }

    @Test fun systemDefaultRemainsAnExplicitGuardedTarget() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to ""), enabled = true)
        val environment = FakeLocales(mutableMapOf("app.a" to "ja"))
        LocaleGuardCoordinator(storage).check(environment)
        assertEquals("", environment.locales["app.a"])
        assertTrue(storage.current.targets.containsKey("app.a"))
    }

    @Test fun failedReadsAreNeverInterpretedAsSystemDefault() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to "ja"), enabled = true)
        val environment = FakeLocales(mutableMapOf("app.a" to "en"), unreadable = setOf("app.a"))
        assertEquals(LocaleGuardCheckResult(1, 0, 1), LocaleGuardCoordinator(storage).check(environment))
        assertTrue(environment.writes.isEmpty())
    }

    @Test fun failedVerificationIsNotReportedAsRestored() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to "ja"), enabled = true)
        val environment = FakeLocales(mutableMapOf("app.a" to "en"), ignoreWrites = true)
        assertEquals(LocaleGuardCheckResult(1, 0, 1), LocaleGuardCoordinator(storage).check(environment))
    }

    @Test fun temporarilyMissingPackagesKeepTargetsUntilExplicitRemoval() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to "ja"), enabled = true)
        val coordinator = LocaleGuardCoordinator(storage)
        assertEquals(LocaleGuardCheckResult(), coordinator.check(FakeLocales(mutableMapOf())))
        assertEquals("ja", storage.current.targets["app.a"])
        coordinator.forget("app.a")
        assertTrue(storage.current.targets.isEmpty())
    }

    @Test fun packageUnavailableFromTheLocaleServiceSkipsRestorationAndKeepsTheTarget() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to "ja"), enabled = true)
        val environment = FakeLocales(mutableMapOf("app.a" to ""), unavailable = setOf("app.a"))
        assertEquals(LocaleGuardCheckResult(1, 0, 0), LocaleGuardCoordinator(storage).check(environment))
        assertTrue(environment.writes.isEmpty())
        assertEquals("ja", storage.current.targets["app.a"])
    }

    @Test fun disabledOrUnsavedGuardNeverWrites() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to "ja"))
        val coordinator = LocaleGuardCoordinator(storage)
        val environment = FakeLocales(mutableMapOf("app.a" to "en"))
        coordinator.check(environment)
        storage.current = storage.current.copy(enabled = true, persistenceFailed = true)
        coordinator.check(environment)
        assertTrue(environment.writes.isEmpty())
    }

    @Test fun queuedCheckUsesTheLatestSuccessfulSelection() = runTest {
        val storage = MemoryGuardStorage(mapOf("app.a" to "ja"), enabled = true)
        val coordinator = LocaleGuardCoordinator(storage)
        val environment = FakeLocales(mutableMapOf("app.a" to "ja"))
        val writeStarted = CompletableDeferred<Unit>()
        val finishWrite = CompletableDeferred<Unit>()
        val selection = async {
            coordinator.applyUserSelection(mapOf("app.a" to "en")) {
                writeStarted.complete(Unit)
                finishWrite.await()
                environment.locales["app.a"] = "en"
                emptyList()
            }
        }
        writeStarted.await()
        val check = async { coordinator.check(environment) }
        runCurrent()
        assertFalse(check.isCompleted)
        finishWrite.complete(Unit)
        selection.await()
        assertEquals(LocaleGuardCheckResult(1, 0, 0), check.await())
        assertTrue(environment.writes.isEmpty())
        assertEquals("en", storage.current.targets["app.a"])
    }

    private class MemoryGuardStorage(
        targets: Map<String, String> = emptyMap(),
        enabled: Boolean = false,
        private val allowJournal: Boolean = true,
    ) : LocaleGuardStorage {
        override var current = LocaleGuardPreferences(enabled, targets)
        override fun beginSelection(packages: Set<String>): Boolean = allowJournal
        override fun setEnabled(enabled: Boolean): Boolean {
            current = current.copy(enabled = enabled)
            return true
        }
        override fun remember(targets: Map<String, String>): Boolean {
            current = current.copy(targets = current.targets + targets)
            return true
        }
        override fun forget(packageName: String): Boolean {
            current = current.copy(targets = current.targets - packageName)
            return true
        }
    }

    private class FakeLocales(
        val locales: MutableMap<String, String>,
        private val unreadable: Set<String> = emptySet(),
        private val ignoreWrites: Boolean = false,
        private val unavailable: Set<String> = emptySet(),
    ) : LocaleGuardEnvironment {
        val writes = mutableListOf<Pair<String, String>>()
        override fun isPackageInstalled(packageName: String) = packageName in locales
        override fun readLocaleTags(packageName: String): String {
            if (packageName in unavailable) throw LocaleGuardPackageUnavailableException()
            check(packageName !in unreadable) { "Permission revoked" }
            return locales.getValue(packageName)
        }
        override fun writeLocaleTags(packageName: String, localeTags: String) {
            writes += packageName to localeTags
            if (!ignoreWrites) locales[packageName] = localeTags
        }
    }
}
