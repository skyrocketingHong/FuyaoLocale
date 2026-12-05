/*
 * Adapted from LibChecker LocalPackageChangeObserver (Apache-2.0).
 * https://github.com/LibChecker/LibChecker/blob/d0d2f7bc855f7d853d3d6773257a8eae8fa7d76c/app/src/main/kotlin/com/absinthe/libchecker/data/app/LocalPackageChangeObserver.kt
 * Retains the one-second queue and per-package coalescing; application scope replaces
 * Activity lifecycle scope, and replacement removals are distinguished from uninstall.
 */
package ing.fuyaoskyrocket.applocale.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class LocaleGuardPackageObserver {
    private val pendingIntents = ArrayDeque<PendingPackageIntent>()
    private var started = false

    fun start(context: Context, scope: CoroutineScope, onPackageChanged: (String, Boolean) -> Unit) {
        if (started) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent?) {
                val packageName = intent?.data?.encodedSchemeSpecificPart.orEmpty()
                val action = intent?.action ?: return
                if (packageName.isBlank()) return
                pendingIntents.add(PendingPackageIntent(action, packageName, intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)))
                scope.launch {
                    delay(1_000)
                    while (pendingIntents.isNotEmpty() && isActive) {
                        val current = pendingIntents.removeFirst()
                        if (pendingIntents.none { it.packageName == current.packageName }) {
                            if (current.action == Intent.ACTION_PACKAGE_REMOVED && current.replacing) continue
                            onPackageChanged(current.packageName, current.action == Intent.ACTION_PACKAGE_REMOVED)
                        }
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        started = true
    }

    private data class PendingPackageIntent(val action: String, val packageName: String, val replacing: Boolean)
}
