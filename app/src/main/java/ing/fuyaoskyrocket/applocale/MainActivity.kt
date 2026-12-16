package ing.fuyaoskyrocket.applocale

import ing.fuyaoskyrocket.ui.FuyaoSplashScreen
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import dagger.hilt.android.AndroidEntryPoint
import rikka.shizuku.Shizuku
import ing.fuyaoskyrocket.applocale.model.OperationMode
import ing.fuyaoskyrocket.applocale.service.PrivilegedServiceClient
import ing.fuyaoskyrocket.applocale.service.LocaleGuardController
import ing.fuyaoskyrocket.applocale.service.UserService
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppAppearanceHost
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppAppearanceTransitionViewModel
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.ui.component.FuyaoSurface
import ing.fuyaoskyrocket.applocale.ui.screen.Navigation
import javax.inject.Inject

object ShizukuArgs {
    val userServiceArgs =
        Shizuku.UserServiceArgs(
            ComponentName(BuildConfig.APPLICATION_ID, UserService::class.java.name),
        )
            .daemon(true)
            .processNameSuffix("service")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity(), Shizuku.OnRequestPermissionResultListener {

    @Inject
    lateinit var serviceClient: PrivilegedServiceClient

    @Inject
    lateinit var localeGuardController: LocaleGuardController

    private val appearanceViewModel: AppAppearanceTransitionViewModel by viewModels()

    init {
        Shell.enableVerboseLogging = BuildConfig.DEBUG
        Shell.setDefaultBuilder(Shell.Builder.create().setTimeout(10))
    }

    companion object {
        const val EXTRA_TARGET_PACKAGE = "ing.fuyaoskyrocket.applocale.extra.TARGET_PACKAGE"
        const val ACTION_OPEN_APP_LANGUAGE = "ing.fuyaoskyrocket.applocale.action.OPEN_APP_LANGUAGE"
        private const val PENDING_TARGET_PACKAGE = "pending_target_package"
        private const val SHIZUKU_PERMISSION_REQUEST_CODE = 1
        private const val SHIZUKU_PACKAGE_NAME = "moe.shizuku.privileged.api"
        private const val SHIZUKU_DOWNLOAD_URL = "https://shizuku.rikka.app/download/"
        private const val TAG = "FuyaoLocaleShizuku"
    }

    private var hasGrantedShizukuPermission by mutableStateOf(false)
    private var pendingTargetPackage by mutableStateOf<String?>(null)

    private fun bindShizuku() {
        Shizuku.bindUserService(ShizukuArgs.userServiceArgs, serviceClient.connection)
    }

    private fun refreshShizukuPermissionState() {
        hasGrantedShizukuPermission = try {
            Shizuku.pingBinder() &&
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
    }

    private val requestPermissionResultListener = this::onRequestPermissionResult
    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        runOnUiThread {
            refreshShizukuPermissionState()
            if (
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED &&
                !serviceClient.isConnected
            ) {
                bindShizuku()
            }
        }
    }

    override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
        if (
            requestCode == SHIZUKU_PERMISSION_REQUEST_CODE &&
            grantResult == PackageManager.PERMISSION_GRANTED
        ) {
            hasGrantedShizukuPermission = true
            bindShizuku()
        } else if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
            hasGrantedShizukuPermission = false
        }
    }

    /**
     * Activity-owned Shizuku permission entry point.
     *
     * Requesting Shizuku permission launches platform UI, so Compose screens delegate this
     * action here instead of asking a ViewModel to wait for a service that is not authorized yet.
     */
    private fun requestShizukuPermission() {
        try {
            if (!Shizuku.pingBinder()) {
                hasGrantedShizukuPermission = false
                openShizuku()
                return
            }

            when {
                Shizuku.isPreV11() -> {
                    openShizuku()
                }

                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> {
                    hasGrantedShizukuPermission = true
                    if (!serviceClient.isConnected) bindShizuku()
                }

                Shizuku.shouldShowRequestPermissionRationale() -> {
                    hasGrantedShizukuPermission = false
                    // Shizuku will not show another prompt after a persistent denial.
                    openShizuku()
                }

                else -> {
                    hasGrantedShizukuPermission = false
                    Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
                }
            }
        } catch (error: Throwable) {
            hasGrantedShizukuPermission = false
            Log.e(TAG, "Unable to request Shizuku permission", error)
            openShizuku()
        }
    }

    private fun openShizuku() {
        val launchIntent = packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE_NAME)
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(SHIZUKU_DOWNLOAD_URL)))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val appearance = getSharedPreferences("app_theme", MODE_PRIVATE)
        FuyaoSplashScreen(if (savedInstanceState == null) ing.fuyaoskyrocket.ui.LaunchDuration.read(appearance) else 0)
        super.onCreate(savedInstanceState)
        pendingTargetPackage = if (savedInstanceState != null) {
            savedInstanceState.getString(PENDING_TARGET_PACKAGE)
        } else {
            requestedPackage(intent)
        }
        enableEdgeToEdge()
        Shizuku.addRequestPermissionResultListener(requestPermissionResultListener)
        refreshShizukuPermissionState()
        setContent {
            // The surface is theme-specific. Keep only the runtime graph in the
            // movable subtree so swapping surface families cannot recreate its stack.
            val runtimeContent = remember {
                movableContentOf {
                    Navigation(
                        hasGrantedShizukuPermission = hasGrantedShizukuPermission,
                        onRequestShizukuPermission = { requestShizukuPermission() },
                        onOpenShizuku = ::openShizuku,
                        pendingAppPackage = pendingTargetPackage,
                        onAppPackageConsumed = { pendingTargetPackage = null },
                    )
                }
            }
            AppAppearanceHost(viewModel = appearanceViewModel) {
                FuyaoSurface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape,
                    color = AppUiTheme.palette.background,
                    contentColor = AppUiTheme.palette.foreground,
                    content = runtimeContent,
                )
            }
        }

        // Binder arrival may reconnect an already-authorized service, but permission UI is
        // opened only from the explicit user action passed to Navigation above.
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)

        RootReceivedListener.setListener(object : IRootListener {
            override fun onRootReceived() {
                val intent = Intent(
                    application,
                    ing.fuyaoskyrocket.applocale.service.RootUserService::class.java,
                ).addCategory(RootService.CATEGORY_DAEMON_MODE)
                RootService.bind(intent, serviceClient.connection)
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedPackage(intent)?.let { pendingTargetPackage = it }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(PENDING_TARGET_PACKAGE, pendingTargetPackage)
        super.onSaveInstanceState(outState)
    }

    private fun requestedPackage(intent: Intent?): String? =
        intent?.takeIf { it.action == ACTION_OPEN_APP_LANGUAGE }
            ?.getStringExtra(EXTRA_TARGET_PACKAGE)
            ?.takeIf { it.isNotBlank() && it != packageName }

    override fun onResume() {
        super.onResume()
        localeGuardController.resumeIfEnabled()
        refreshShizukuPermissionState()
        if (
            Shizuku.pingBinder() &&
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED &&
            !serviceClient.isConnected
        ) {
            bindShizuku()
        }
    }

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeRequestPermissionResultListener(requestPermissionResultListener)
        RootReceivedListener.destroy()
        // The client is application-scoped. Keep its Binder connection across rotations and
        // app-language recreation so the new Activity does not flash a permission/loading state.
        if (!isChangingConfigurations && isFinishing && serviceClient.isConnected && !localeGuardController.isEnabled) {
            when (serviceClient.operationMode) {
                OperationMode.ROOT -> RootService.unbind(serviceClient.connection)
                OperationMode.SHIZUKU -> Shizuku.unbindUserService(
                    ShizukuArgs.userServiceArgs,
                    serviceClient.connection,
                    true
                )
                else -> Log.d(BuildConfig.APPLICATION_ID, "UserService not bound.")
            }
        }
        super.onDestroy()
    }
}
