package ing.fuyaoskyrocket.applocale.service

import ing.fuyaoskyrocket.applocale.data.local.LocaleGuardPreferences
import ing.fuyaoskyrocket.applocale.data.local.LocaleGuardStorage
import ing.fuyaoskyrocket.applocale.data.repository.LocaleGuardCoordinator
import ing.fuyaoskyrocket.applocale.data.repository.LocaleGuardEnvironment
import kotlinx.coroutines.runBlocking
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

/** Lives in the existing Shizuku/libsu daemon, without an Android foreground service. */
internal class PrivilegedLocaleGuard(private val environment: LocaleGuardEnvironment) {
    private val storage = object : LocaleGuardStorage {
        @Volatile override var current = LocaleGuardPreferences()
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
    private val coordinator = LocaleGuardCoordinator(storage)
    private val scheduler = Executors.newSingleThreadScheduledExecutor { task ->
        Thread(task, "LocaleGuard").apply { isDaemon = true }
    }
    private var scheduled: ScheduledFuture<*>? = null
    @Volatile var status: Int = STATUS_STOPPED
        private set

    @Synchronized
    fun configure(enabled: Boolean, targets: Map<String, String>, beforeReplace: () -> Unit = {}) {
        val changed = runBlocking {
            coordinator.withCurrentState { old ->
                beforeReplace()
                val next = LocaleGuardPreferences(enabled, targets)
                storage.current = next
                old != next
            }
        }
        if (!changed) return
        scheduled?.cancel(false)
        scheduled = if (enabled) {
            status = STATUS_STARTING
            scheduler.scheduleWithFixedDelay(::check, 0, CHECK_INTERVAL_SECONDS, TimeUnit.SECONDS)
        } else {
            status = STATUS_STOPPED
            null
        }
    }

    fun applyUserSelection(targets: Map<String, String>, apply: () -> List<String>): List<String> =
        runBlocking { coordinator.applyUserSelection(targets) { apply() } }

    fun requestCheck() { scheduler.execute(::check) }

    private fun check() {
        if (!storage.current.enabled) return
        try {
            val result = runBlocking { coordinator.check(environment) }
            if (storage.current.enabled) status = if (result.failed == 0) STATUS_MONITORING else STATUS_ERROR
        } catch (_: Exception) {
            status = STATUS_ERROR
        }
    }

    fun close() { scheduler.shutdownNow() }

    companion object {
        const val STATUS_STOPPED = 0
        const val STATUS_STARTING = 1
        const val STATUS_MONITORING = 2
        const val STATUS_ERROR = 3
        private const val CHECK_INTERVAL_SECONDS = 30L
    }
}
