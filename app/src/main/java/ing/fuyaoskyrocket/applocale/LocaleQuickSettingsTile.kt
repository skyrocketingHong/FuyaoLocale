package ing.fuyaoskyrocket.applocale

import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dagger.hilt.android.EntryPointAccessors
import ing.fuyaoskyrocket.applocale.di.AppEntryPoint
import ing.fuyaoskyrocket.applocale.service.PrivilegedServiceClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

class LocaleQuickSettingsTile : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private fun entryPoint(): AppEntryPoint =
        EntryPointAccessors.fromApplication(applicationContext, AppEntryPoint::class.java)

    private val serviceClient: PrivilegedServiceClient
        get() = entryPoint().privilegedServiceClient()

    private fun showUnavailable() {
        qsTile?.apply {
            label = getString(R.string.app_name)
            subtitle = getString(R.string.unavailable)
            state = Tile.STATE_UNAVAILABLE
            updateTile()
        }
    }

    private fun bindExistingAuthorization() {
        try {
            if (!serviceClient.isConnected && Shizuku.pingBinder() &&
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            ) {
                Shizuku.bindUserService(ShizukuArgs.userServiceArgs, serviceClient.connection)
            }
        } catch (_: RuntimeException) {
            showUnavailable()
        }
    }

    private suspend fun foregroundPackage(): String? = withContext(Dispatchers.IO) {
        val service = serviceClient.awaitService(timeoutMs = 5_000) ?: return@withContext null
        service.firstRunningTaskPackage.takeIf {
            it.isNotBlank() && it != BuildConfig.APPLICATION_ID && it != "com.android.systemui"
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        showUnavailable()
        bindExistingAuthorization()
        scope.launch {
            try {
                val packageName = foregroundPackage() ?: return@launch
                val title = withContext(Dispatchers.IO) {
                    packageManager.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
                        .loadLabel(packageManager).toString()
                }
                qsTile?.apply {
                    label = getString(R.string.app_name)
                    subtitle = title
                    state = Tile.STATE_ACTIVE
                    updateTile()
                }
            } catch (_: Exception) {
                showUnavailable()
            }
        }
    }

    override fun onClick() {
        super.onClick()
        if (isLocked) unlockAndRun(::openForegroundApp) else openForegroundApp()
    }

    private fun openForegroundApp() {
        bindExistingAuthorization()
        scope.launch {
            try {
                val packageName = foregroundPackage() ?: run {
                    showUnavailable()
                    return@launch
                }
                val intent = Intent(this@LocaleQuickSettingsTile, MainActivity::class.java)
                    .setAction(MainActivity.ACTION_OPEN_APP_LANGUAGE)
                    .putExtra(MainActivity.EXTRA_TARGET_PACKAGE, packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                if (Build.VERSION.SDK_INT >= 34) {
                    startActivityAndCollapse(
                        PendingIntent.getActivity(
                            this@LocaleQuickSettingsTile, 1, intent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                        ),
                    )
                } else {
                    // The PendingIntent overload was introduced in API 34.
                    @Suppress("DEPRECATION", "StartActivityAndCollapseDeprecated")
                    startActivityAndCollapse(intent)
                }
            } catch (_: Exception) {
                showUnavailable()
            }
        }
    }

    override fun onDestroy() {
        // The shared connection is owned by the application and may serve the locale daemon.
        scope.cancel()
        super.onDestroy()
    }
}
