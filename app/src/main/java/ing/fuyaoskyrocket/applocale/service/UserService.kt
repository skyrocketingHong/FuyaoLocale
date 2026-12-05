package ing.fuyaoskyrocket.applocale.service

import android.app.IActivityManager
import android.app.IActivityTaskManager
import android.app.ILocaleManager
import android.os.Build
import android.os.LocaleList
import android.os.Process
import android.util.Log
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rikka.shizuku.SystemServiceHelper
import ing.fuyaoskyrocket.applocale.BuildConfig
import ing.fuyaoskyrocket.applocale.IUserService
import ing.fuyaoskyrocket.applocale.data.repository.LocaleGuardEnvironment
import ing.fuyaoskyrocket.applocale.data.repository.LocaleGuardPackageUnavailableException
import kotlin.system.exitProcess


class UserService : IUserService.Stub() {

    @Volatile private var guardUserId = -1
    private val localeGuard = PrivilegedLocaleGuard(object : LocaleGuardEnvironment {
        override fun isPackageInstalled(packageName: String): Boolean = true
        override fun readLocaleTags(packageName: String): String {
            val userId = requireGuardUserId()
            requiresLocaleManager()
            return allowMissingGuardPackage {
                LOCALE_MANAGER!!.getApplicationLocales(packageName, userId).toLanguageTags()
            }
        }
        override fun writeLocaleTags(packageName: String, localeTags: String) {
            val userId = requireGuardUserId()
            allowMissingGuardPackage {
                setAppLocalesInternal(packageName, LocaleList.forLanguageTags(localeTags), userId)
            }
        }
    })

    private fun requireGuardUserId(): Int {
        val userId = guardUserId
        check(getCurrentUserId() == userId) { "Guard belongs to another Android user" }
        return userId
    }

    private fun <T> allowMissingGuardPackage(operation: () -> T): T = try {
        operation()
    } catch (error: IllegalArgumentException) {
        // AOSP LocaleManagerService.isPackageOwnedByCaller reports an uninstalled package
        // with this exception. Other failures, including permission denial, remain failures.
        if (error.message?.startsWith("Unknown package:") == true) throw LocaleGuardPackageUnavailableException()
        throw error
    }

    override fun exit() {
        destroy()
    }

    override fun destroy() {
        release()
        exitProcess(0)
    }

    internal fun release() { localeGuard.close() }

    override fun getUid(): Int {
        return Process.myUid()
    }

    private fun getCurrentUserId(): Int =
        HiddenApiBypass.invoke(
            Class.forName("android.app.ActivityManager"),
            null,
            "getCurrentUser",
        ) as Int

    // ------------------------------------------------------------------ Locale

    var LOCALE_MANAGER: ILocaleManager? = null
    fun requiresLocaleManager() {
        if (LOCALE_MANAGER != null) return
        val localeBinder = SystemServiceHelper.getSystemService("locale")
        LOCALE_MANAGER = ILocaleManager.Stub.asInterface(localeBinder)
    }

    private fun setAppLocalesInternal(packageName: String, locales: LocaleList?, currentUser: Int = getCurrentUserId()) {
        requiresLocaleManager()
        if (Build.VERSION.SDK_INT == 33 && Build.VERSION.RELEASE_OR_CODENAME != "UpsideDownCake") {
            LOCALE_MANAGER!!.setApplicationLocales(packageName, currentUser, locales)
            return
        }
        LOCALE_MANAGER!!.setApplicationLocales(packageName, currentUser, locales, true)
    }

    override fun setApplicationLocales(packageName: String?, locales: LocaleList?) {
        val target = requireNotNull(packageName)
        localeGuard.applyUserSelection(mapOf(target to (locales?.toLanguageTags() ?: ""))) {
            setAppLocalesInternal(target, locales)
            emptyList()
        }
    }

    override fun getApplicationLocales(packageName: String?): LocaleList {
        requiresLocaleManager()
        val currentUser = getCurrentUserId()
        return LOCALE_MANAGER!!.getApplicationLocales(packageName, currentUser)
    }

    override fun getSystemLocales(): LocaleList {
        requiresActivityManager()
        return ACTIVITY_MANAGER!!.configuration.locales
    }

    /**
     * Persists the user-ordered device locale list through ActivityManager, which is the same
     * system configuration path used by Android's locale settings. The service runs with the
     * already-authorized Shizuku or root identity, so no app-process permission grant is needed.
     */
    override fun setSystemLocales(locales: LocaleList?) {
        require(locales != null && !locales.isEmpty) { "System locale list must not be empty" }
        requiresActivityManager()
        val configuration = ACTIVITY_MANAGER!!.configuration
        configuration.setLocales(locales)
        runCatching {
            configuration.javaClass.getField("userSetLocale").setBoolean(configuration, true)
        }.onFailure { error ->
            Log.w(BuildConfig.APPLICATION_ID, "Unable to mark the locale as user-selected", error)
        }

        try {
            ACTIVITY_MANAGER!!.updatePersistentConfigurationWithAttribution(
                configuration,
                BuildConfig.APPLICATION_ID,
                null,
            )
        } catch (_: NoSuchMethodError) {
            ACTIVITY_MANAGER!!.updatePersistentConfiguration(configuration)
        }
    }

    /**
     * Batch: return the language tag for each package (empty string = system default).
     * Single Binder round-trip instead of N calls.
     */
    override fun getApplicationLocaleTags(packageNames: Array<out String>?): Array<String> {
        requiresLocaleManager()
        val currentUser = getCurrentUserId()
        return (packageNames ?: emptyArray()).map { pkg ->
            val locales = try {
                LOCALE_MANAGER!!.getApplicationLocales(pkg, currentUser)
            } catch (e: Exception) {
                return@map ""
            }
            if (locales.isEmpty) "" else locales[0].toLanguageTag()
        }.toTypedArray()
    }

    /**
     * Batch: set the same [locales] to every package.
     * Returns the packages that failed.
     */
    override fun setApplicationLocalesForPackages(
        packageNames: Array<out String>?,
        locales: LocaleList?,
    ): Array<String> {
        val packages = packageNames ?: emptyArray()
        return localeGuard.applyUserSelection(packages.associateWith { locales?.toLanguageTags() ?: "" }) {
            val failed = mutableListOf<String>()
            for (pkg in packages) {
                try {
                    setAppLocalesInternal(pkg, locales)
                } catch (e: Exception) {
                    Log.e(BuildConfig.APPLICATION_ID, "setApplicationLocales failed for $pkg", e)
                    failed.add(pkg)
                }
            }
            failed
        }.toTypedArray()
    }

    override fun configureLocaleGuard(enabled: Boolean, packageNames: Array<out String>?, localeTags: Array<out String>?) {
        val packages = requireNotNull(packageNames)
        val tags = requireNotNull(localeTags)
        require(packages.size == tags.size && packages.none(String::isBlank))
        val userId = getCurrentUserId()
        localeGuard.configure(enabled, packages.zip(tags).toMap()) { guardUserId = userId }
    }

    override fun getLocaleGuardStatus(): Int = localeGuard.status

    override fun checkGuardedLocales() { localeGuard.requestCheck() }

    // -------------------------------------------------------------- Activity

    var ACTIVITY_MANAGER: IActivityManager? = null
    fun requiresActivityManager() {
        if (ACTIVITY_MANAGER != null) return
        val am = SystemServiceHelper.getSystemService("activity")
        ACTIVITY_MANAGER = IActivityManager.Stub.asInterface(am)
    }

    override fun forceStopPackage(packageName: String?) {
        requiresActivityManager()
        val currentUser = getCurrentUserId()
        ACTIVITY_MANAGER!!.forceStopPackage(packageName, currentUser)
    }

    var ACTIVITY_TASK_MANAGER: IActivityTaskManager? = null
    fun requiresActivityTaskManager() {
        if (ACTIVITY_TASK_MANAGER != null) return
        val am = SystemServiceHelper.getSystemService("activity_task")
        ACTIVITY_TASK_MANAGER = IActivityTaskManager.Stub.asInterface(am)
    }

    override fun getFirstRunningTaskPackage(): String {
        requiresActivityTaskManager()
        val runningTask =
            try {
                ACTIVITY_TASK_MANAGER!!.getTasks(1, false, false, -1).first()
            } catch (e: NoSuchMethodError) {
                Log.w(
                    BuildConfig.APPLICATION_ID,
                    "getTasks failed, trying again without displayId, error: ${e.stackTraceToString()}"
                )
                ACTIVITY_TASK_MANAGER!!.getTasks(1, false, false).first()
            }
        return runningTask.topActivity?.packageName ?: ""
    }
}
