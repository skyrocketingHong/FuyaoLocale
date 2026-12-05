package ing.fuyaoskyrocket.applocale

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppThemePreferences
import ing.fuyaoskyrocket.applocale.service.LocaleGuardController
import javax.inject.Inject

@HiltAndroidApp
class FuyaoLocaleApplication : Application() {
    @Inject
    lateinit var localeGuardController: LocaleGuardController

    override fun onCreate() {
        super.onCreate()
        AppThemePreferences.initialize(this)
        ing.fuyaoskyrocket.applocale.data.preferences.AppUserPreferences.initialize(this)
        localeGuardController.initialize()
    }
}
