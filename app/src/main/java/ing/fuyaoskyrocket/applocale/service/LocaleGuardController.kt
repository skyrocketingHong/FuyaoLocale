package ing.fuyaoskyrocket.applocale.service

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import dagger.hilt.android.qualifiers.ApplicationContext
import ing.fuyaoskyrocket.applocale.ShizukuArgs
import ing.fuyaoskyrocket.applocale.data.local.LocaleGuardStore
import ing.fuyaoskyrocket.applocale.data.repository.LocaleGuardCoordinator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import javax.inject.Inject
import javax.inject.Singleton

enum class LocaleGuardStatus { Stopped, Starting, Monitoring, WaitingForAuthorization, NeedsAttention }

@Singleton
class LocaleGuardController @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val store: LocaleGuardStore,
    private val coordinator: LocaleGuardCoordinator,
    private val client: PrivilegedServiceClient,
) {
    private val mutableStatus = MutableStateFlow(LocaleGuardStatus.Stopped)
    val status = mutableStatus.asStateFlow()
    val preferences = store.state
    val isEnabled: Boolean get() = store.current.enabled
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var initialized = false
    private val packageObserver = LocaleGuardPackageObserver()
    private val binderListener = Shizuku.OnBinderReceivedListener { resumeIfEnabled() }

    fun initialize() {
        if (initialized) return
        initialized = true
        Shizuku.addBinderReceivedListenerSticky(binderListener)
        packageObserver.start(context, scope) { packageName, removed ->
            scope.launch(Dispatchers.IO) {
                if (removed) coordinator.forget(packageName)
                else if (isEnabled) runCatching { client.service?.checkGuardedLocales() }
            }
        }
        scope.launch {
            combine(store.state, client.serviceFlow) { _, _ -> Unit }.collect {
                synchronizeDaemon()
            }
        }
        scope.launch {
            while (isActive) {
                delay(5_000)
                if (isEnabled || store.current.pendingDisable) refreshStatus()
            }
        }
    }

    suspend fun setEnabled(enabled: Boolean): Boolean {
        initialize()
        val saved = withContext(Dispatchers.IO) { coordinator.setEnabled(enabled) }
        if (!saved) {
            mutableStatus.value = LocaleGuardStatus.NeedsAttention
            synchronizeDaemon()
            return false
        }
        resumeIfEnabled()
        if (client.service == null && (enabled || store.current.pendingDisable)) client.awaitService(5_000)
        return synchronizeDaemon()
    }

    fun resumeIfEnabled(): Boolean {
        if (!isEnabled && !store.current.pendingDisable) return false
        initialize()
        return try {
            if (!client.isConnected && Shizuku.pingBinder() &&
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            ) {
                Shizuku.bindUserService(ShizukuArgs.userServiceArgs, client.connection)
            } else if (!client.isConnected && Shell.getCachedShell()?.isRoot == true) {
                RootService.bind(
                    Intent(context, RootUserService::class.java).addCategory(RootService.CATEGORY_DAEMON_MODE),
                    client.connection,
                )
            }
            scope.launch { synchronizeDaemon() }
            client.isConnected
        } catch (_: RuntimeException) {
            mutableStatus.value = if (store.current.pendingDisable) LocaleGuardStatus.NeedsAttention
            else LocaleGuardStatus.WaitingForAuthorization
            false
        }
    }

    /** Explicit settings action; libsu may show the superuser authorization prompt. */
    fun requestRootConnection() {
        initialize()
        if (client.isConnected) {
            scope.launch { synchronizeDaemon() }
            return
        }
        mutableStatus.value = LocaleGuardStatus.Starting
        try {
            RootService.bind(
                Intent(context, RootUserService::class.java).addCategory(RootService.CATEGORY_DAEMON_MODE),
                client.connection,
            )
            scope.launch {
                if (client.awaitService(10_000) == null) {
                    mutableStatus.value = if (store.current.pendingDisable) LocaleGuardStatus.NeedsAttention
                    else LocaleGuardStatus.WaitingForAuthorization
                }
            }
        } catch (_: RuntimeException) {
            mutableStatus.value = LocaleGuardStatus.NeedsAttention
        }
    }

    private suspend fun synchronizeDaemon(): Boolean = withContext(Dispatchers.IO) {
        coordinator.withCurrentState { current ->
            val service = client.service
            if (service == null) {
                mutableStatus.value = when {
                    current.persistenceFailed -> LocaleGuardStatus.NeedsAttention
                    current.pendingDisable -> LocaleGuardStatus.NeedsAttention
                    current.enabled -> LocaleGuardStatus.WaitingForAuthorization
                    else -> LocaleGuardStatus.Stopped
                }
                return@withCurrentState !current.enabled && !current.pendingDisable
            }
            try {
                val targets = current.targets.toList()
                service.configureLocaleGuard(
                    current.enabled && !current.persistenceFailed,
                    targets.map { it.first }.toTypedArray(),
                    targets.map { it.second }.toTypedArray(),
                )
                val acknowledged = current.enabled || store.acknowledgeDisabled()
                mutableStatus.value = if (current.persistenceFailed || !acknowledged) LocaleGuardStatus.NeedsAttention
                else decodeStatus(service.localeGuardStatus)
                acknowledged && !current.persistenceFailed
            } catch (_: Exception) {
                mutableStatus.value = LocaleGuardStatus.NeedsAttention
                false
            }
        }
    }

    private suspend fun refreshStatus() = withContext(Dispatchers.IO) {
        mutableStatus.value = if (store.current.persistenceFailed || store.current.pendingDisable) LocaleGuardStatus.NeedsAttention
        else try {
            client.service?.localeGuardStatus?.let(::decodeStatus) ?: LocaleGuardStatus.WaitingForAuthorization
        } catch (_: Exception) {
            LocaleGuardStatus.WaitingForAuthorization
        }
    }

    private fun decodeStatus(value: Int) = when (value) {
        PrivilegedLocaleGuard.STATUS_STOPPED -> LocaleGuardStatus.Stopped
        PrivilegedLocaleGuard.STATUS_STARTING -> LocaleGuardStatus.Starting
        PrivilegedLocaleGuard.STATUS_MONITORING -> LocaleGuardStatus.Monitoring
        else -> LocaleGuardStatus.NeedsAttention
    }
}
