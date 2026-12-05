package ing.fuyaoskyrocket.applocale.data.system

import android.os.LocaleList
import ing.fuyaoskyrocket.applocale.data.repository.LocaleGuardCoordinator
import ing.fuyaoskyrocket.applocale.service.PrivilegedServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps all privileged Binder locale operations.
 * ViewModels and Repositories use this instead of touching [ing.fuyaoskyrocket.applocale.IUserService] directly.
 */
@Singleton
class PrivilegedLocaleDataSource @Inject constructor(
    private val client: PrivilegedServiceClient,
    private val localeGuard: LocaleGuardCoordinator,
) {
    private suspend fun service() =
        client.awaitService() ?: throw IllegalStateException("Privileged service unavailable")

    suspend fun getApplicationLocales(packageName: String): LocaleList =
        service().getApplicationLocales(packageName)

    suspend fun setApplicationLocales(packageName: String, locales: LocaleList): Unit = withContext(Dispatchers.IO) {
        val service = service()
        val failed = localeGuard.applyUserSelection(mapOf(packageName to locales.toLanguageTags())) {
            service.setApplicationLocales(packageName, locales)
            emptyList()
        }
        check(failed.isEmpty()) { "Unable to persist the pending language selection" }
        Unit
    }

    suspend fun getSystemLocales(): LocaleList =
        service().systemLocales

    suspend fun setSystemLocales(locales: LocaleList) {
        service().setSystemLocales(locales)
    }

    /**
     * Batch: returns the language tag for each package (empty = system default).
     * Single Binder round-trip.
     */
    suspend fun getApplicationLocaleTags(packageNames: List<String>): List<String> {
        if (packageNames.isEmpty()) return emptyList()
        val service = client.awaitService() ?: return List(packageNames.size) { "" }
        return service.getApplicationLocaleTags(packageNames.toTypedArray()).toList()
    }

    /**
     * Batch: apply [localeTag] to every package. Empty/null tag = reset to system default.
     * Returns the list of packages that failed.
     */
    suspend fun setApplicationLocalesForPackages(
        packageNames: List<String>,
        localeTag: String?,
    ): List<String> = withContext(Dispatchers.IO) {
        if (packageNames.isEmpty()) return@withContext emptyList()
        val service = client.awaitService() ?: return@withContext packageNames
        val locales = if (localeTag.isNullOrBlank()) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList(Locale.forLanguageTag(localeTag))
        }
        localeGuard.applyUserSelection(packageNames.associateWith { locales.toLanguageTags() }) {
            service.setApplicationLocalesForPackages(packageNames.toTypedArray(), locales).toList()
        }
    }

    suspend fun forceStopPackage(packageName: String) {
        service().forceStopPackage(packageName)
    }

    suspend fun getFirstRunningTaskPackage(): String =
        service().firstRunningTaskPackage
}
