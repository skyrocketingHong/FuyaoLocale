package ing.fuyaoskyrocket.applocale.data.local

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocaleGuardStoreTest {
    @Test fun targetsAndDefaultModeSurviveRestartWhileGuardStartsDisabled() {
        val preferences = GuardPreferences()
        val store = LocaleGuardStore(preferences)
        assertFalse(store.current.enabled)
        store.remember(mapOf("app.custom" to "zh-CN,en-US", "app.default" to ""))
        assertEquals(store.current, LocaleGuardStore(preferences).current)
    }

    @Test fun disableRemainsPendingAcrossRestartUntilDaemonAcknowledgesIt() {
        val preferences = GuardPreferences()
        val store = LocaleGuardStore(preferences)
        store.setEnabled(true)
        store.setEnabled(false)
        val restarted = LocaleGuardStore(preferences)
        assertFalse(restarted.current.enabled)
        assertTrue(restarted.current.pendingDisable)
        restarted.acknowledgeDisabled()
        assertFalse(LocaleGuardStore(preferences).current.pendingDisable)
        restarted.setEnabled(true)
        assertFalse(restarted.current.pendingDisable)
    }

    @Test fun failedSaveKeepsNewTargetInMemoryAndPausesMonitoring() {
        val preferences = GuardPreferences()
        val store = LocaleGuardStore(preferences)
        store.remember(mapOf("app.a" to "ja"))
        preferences.failCommit = true
        assertFalse(store.remember(mapOf("app.a" to "en")))
        assertEquals("en", store.current.targets["app.a"])
        assertTrue(store.current.persistenceFailed)
        preferences.failCommit = false
        assertTrue(store.setEnabled(true))
        assertFalse(store.current.persistenceFailed)
        assertEquals("en", LocaleGuardStore(preferences).current.targets["app.a"])
    }

    @Test fun unfinishedWriteJournalPausesAfterRestartUntilThatPackageIsExplicitlySetAgain() {
        val preferences = GuardPreferences()
        val store = LocaleGuardStore(preferences)
        store.remember(mapOf("app.a" to "ja"))
        store.setEnabled(true)
        assertTrue(store.beginSelection(setOf("app.a")))
        preferences.failCommit = true
        assertFalse(store.completeSelection(mapOf("app.a" to "en"), setOf("app.a")))
        val restarted = LocaleGuardStore(preferences)
        assertTrue(restarted.current.enabled)
        assertTrue(restarted.current.persistenceFailed)
        assertEquals(setOf("app.a"), restarted.current.pendingSelections)
        preferences.failCommit = false
        restarted.beginSelection(setOf("app.b"))
        restarted.completeSelection(mapOf("app.b" to "de"), setOf("app.b"))
        assertTrue(restarted.current.persistenceFailed)
        restarted.beginSelection(setOf("app.a"))
        restarted.completeSelection(mapOf("app.a" to "en"), setOf("app.a"))
        assertFalse(restarted.current.persistenceFailed)
        assertEquals("en", LocaleGuardStore(preferences).current.targets["app.a"])
    }

    private class GuardPreferences : SharedPreferences {
        private val data = mutableMapOf<String, Any?>()
        var failCommit = false
        override fun getAll(): Map<String, *> = data.toMap()
        override fun contains(key: String) = data.containsKey(key)
        override fun getBoolean(key: String, defValue: Boolean) = data[key] as? Boolean ?: defValue
        override fun getString(key: String, defValue: String?) = data[key] as? String ?: defValue
        override fun getInt(key: String, defValue: Int) = data[key] as? Int ?: defValue
        override fun getLong(key: String, defValue: Long) = data[key] as? Long ?: defValue
        override fun getFloat(key: String, defValue: Float) = data[key] as? Float ?: defValue
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String, defValues: MutableSet<String>?) =
            (data[key] as? Set<String>)?.toMutableSet() ?: defValues
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) = Unit
        override fun edit() = object : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, Any?>()
            private var clear = false
            override fun putBoolean(key: String, value: Boolean) = apply { pending[key] = value }
            override fun putString(key: String, value: String?) = apply { pending[key] = value }
            override fun putInt(key: String, value: Int) = apply { pending[key] = value }
            override fun putLong(key: String, value: Long) = apply { pending[key] = value }
            override fun putFloat(key: String, value: Float) = apply { pending[key] = value }
            override fun putStringSet(key: String, values: MutableSet<String>?) = apply { pending[key] = values?.toSet() }
            override fun remove(key: String) = apply { pending[key] = null }
            override fun clear() = apply { clear = true }
            override fun commit(): Boolean {
                if (failCommit) return false
                if (clear) data.clear()
                pending.forEach { (key, value) -> if (value == null) data.remove(key) else data[key] = value }
                return true
            }
            override fun apply() { commit() }
        }
    }
}
