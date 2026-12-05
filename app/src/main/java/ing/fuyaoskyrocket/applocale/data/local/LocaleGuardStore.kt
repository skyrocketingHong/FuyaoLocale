package ing.fuyaoskyrocket.applocale.data.local

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class LocaleGuardPreferences(
    val enabled: Boolean = false,
    val targets: Map<String, String> = emptyMap(),
    val persistenceFailed: Boolean = false,
    val pendingDisable: Boolean = false,
    val pendingSelections: Set<String> = emptySet(),
)

interface LocaleGuardStorage {
    val current: LocaleGuardPreferences
    fun setEnabled(enabled: Boolean): Boolean
    fun remember(targets: Map<String, String>): Boolean
    fun forget(packageName: String): Boolean
    fun beginSelection(packages: Set<String>): Boolean = true
    fun completeSelection(successful: Map<String, String>, completedPackages: Set<String>): Boolean =
        if (successful.isEmpty()) true else remember(successful)
}

@Singleton
class LocaleGuardStore @Inject constructor(
    private val preferences: SharedPreferences,
) : LocaleGuardStorage {
    private val mutableState = MutableStateFlow(
        LocaleGuardPreferences(
            enabled = preferences.getBoolean(ENABLED_KEY, false),
            pendingDisable = preferences.getBoolean(PENDING_DISABLE_KEY, false),
            pendingSelections = preferences.getStringSet(PENDING_SELECTIONS_KEY, emptySet()).orEmpty().toSet(),
            persistenceFailed = !preferences.getStringSet(PENDING_SELECTIONS_KEY, emptySet()).isNullOrEmpty(),
            targets = preferences.all.mapNotNull { (key, value) ->
                if (key.startsWith(TARGET_PREFIX) && value is String) {
                    key.removePrefix(TARGET_PREFIX).takeIf(String::isNotBlank)?.let { it to value }
                } else null
            }.toMap(),
        ),
    )
    val state = mutableState.asStateFlow()
    override val current: LocaleGuardPreferences get() = state.value

    @Synchronized
    override fun setEnabled(enabled: Boolean): Boolean = save(
        current.copy(enabled = enabled, pendingDisable = !enabled && (current.enabled || current.pendingDisable)),
    )

    @Synchronized
    fun acknowledgeDisabled(): Boolean = if (current.pendingDisable) save(current.copy(pendingDisable = false)) else true

    @Synchronized
    override fun remember(targets: Map<String, String>): Boolean =
        save(current.copy(targets = current.targets + targets))

    @Synchronized
    override fun beginSelection(packages: Set<String>): Boolean =
        save(current.copy(pendingSelections = current.pendingSelections + packages))

    @Synchronized
    override fun completeSelection(successful: Map<String, String>, completedPackages: Set<String>): Boolean =
        save(current.copy(targets = current.targets + successful, pendingSelections = current.pendingSelections - completedPackages))

    @Synchronized
    override fun forget(packageName: String): Boolean =
        save(current.copy(targets = current.targets - packageName, pendingSelections = current.pendingSelections - packageName))

    private fun save(next: LocaleGuardPreferences): Boolean {
        val editor = preferences.edit()
            .putBoolean(ENABLED_KEY, next.enabled)
            .putBoolean(PENDING_DISABLE_KEY, next.pendingDisable)
            .putStringSet(PENDING_SELECTIONS_KEY, next.pendingSelections)
        preferences.all.keys.filter { it.startsWith(TARGET_PREFIX) }.forEach(editor::remove)
        next.targets.forEach { (packageName, tags) -> editor.putString(TARGET_PREFIX + packageName, tags) }
        val saved = try { editor.commit() } catch (_: RuntimeException) { false }
        // Keep the newly selected language in memory if disk fails; never restore an older
        // target over a successful user operation. Monitoring pauses until persistence recovers.
        val pending = if (saved) next.pendingSelections else next.pendingSelections + current.pendingSelections
        mutableState.value = next.copy(pendingSelections = pending, persistenceFailed = !saved || pending.isNotEmpty())
        return saved
    }

    companion object {
        private const val ENABLED_KEY = "locale_guard.enabled"
        private const val PENDING_DISABLE_KEY = "locale_guard.pending_disable"
        private const val PENDING_SELECTIONS_KEY = "locale_guard.pending_selections"
        private const val TARGET_PREFIX = "locale_guard.target."
    }
}
