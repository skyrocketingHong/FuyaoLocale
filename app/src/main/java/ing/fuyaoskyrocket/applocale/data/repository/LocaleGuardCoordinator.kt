package ing.fuyaoskyrocket.applocale.data.repository

import ing.fuyaoskyrocket.applocale.data.local.LocaleGuardStorage
import ing.fuyaoskyrocket.applocale.data.local.LocaleGuardStore
import ing.fuyaoskyrocket.applocale.data.local.LocaleGuardPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

interface LocaleGuardEnvironment {
    fun isPackageInstalled(packageName: String): Boolean
    fun readLocaleTags(packageName: String): String
    fun writeLocaleTags(packageName: String, localeTags: String)
}

class LocaleGuardPackageUnavailableException : Exception()

data class LocaleGuardCheckResult(
    val checked: Int = 0,
    val restored: Int = 0,
    val failed: Int = 0,
)

@Singleton
class LocaleGuardCoordinator internal constructor(private val storage: LocaleGuardStorage) {
    @Inject constructor(store: LocaleGuardStore) : this(store as LocaleGuardStorage)

    // ASVS 15.4.1/15.4.2: target selection, manual Binder writes, and guard restoration share
    // one lock, so a background check cannot overwrite a newly selected language.
    private val mutex = Mutex()

    suspend fun setEnabled(enabled: Boolean): Boolean = mutex.withLock { storage.setEnabled(enabled) }

    suspend fun forget(packageName: String) = mutex.withLock { storage.forget(packageName) }

    suspend fun <T> withCurrentState(action: (LocaleGuardPreferences) -> T): T =
        mutex.withLock { action(storage.current) }

    suspend fun applyUserSelection(
        targets: Map<String, String>,
        apply: suspend () -> List<String>,
    ): List<String> = mutex.withLock {
        // Persist the journal before touching Android. If the process dies or the final save
        // fails, restarting must pause protection instead of replaying an older target.
        if (!storage.beginSelection(targets.keys)) return@withLock targets.keys.toList()
        val failed = apply()
        val successful = targets - failed.toSet()
        storage.completeSelection(successful, targets.keys)
        failed
    }

    suspend fun check(
        environment: LocaleGuardEnvironment,
        packageName: String? = null,
        onRestored: (String, String) -> Unit = { _, _ -> },
    ): LocaleGuardCheckResult {
        val packages = storage.current.targets.keys.filter { packageName == null || it == packageName }
        var checked = 0
        var restored = 0
        var failed = 0
        for (targetPackage in packages) {
            mutex.withLock {
                val state = storage.current
                if (!state.enabled || state.persistenceFailed) return@withLock
                val desired = state.targets[targetPackage] ?: return@withLock
                try {
                    // An update can temporarily make a package unavailable. Only an explicit
                    // non-replacing removal event forgets its target.
                    if (!environment.isPackageInstalled(targetPackage)) return@withLock
                    checked++
                    if (environment.readLocaleTags(targetPackage) != desired) {
                        environment.writeLocaleTags(targetPackage, desired)
                        if (environment.readLocaleTags(targetPackage) == desired) {
                            restored++
                            onRestored(targetPackage, desired)
                        } else {
                            failed++
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: LocaleGuardPackageUnavailableException) {
                    // Uninstall or the package-replacement gap: retain the target for reinstall.
                } catch (_: Exception) {
                    failed++
                }
            }
        }
        return LocaleGuardCheckResult(checked, restored, failed)
    }
}
