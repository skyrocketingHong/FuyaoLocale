package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.annotation.StringRes
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbol

enum class SettingsCategory(
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    val symbol: AppSymbol,
) {
    Languages(R.string.settings_language_display, R.string.settings_languages_description, AppSymbol.Info),
    LanguageGuard(R.string.locale_guard_title, R.string.settings_guard_description, AppSymbol.Pin),
    AppList(R.string.settings_app_list, R.string.settings_list_description, AppSymbol.Menu),
    Appearance(R.string.settings_appearance, R.string.settings_appearance_description, AppSymbol.Settings),
    Motion(R.string.settings_motion, R.string.settings_motion_description, AppSymbol.Refresh),
    Navigation(R.string.settings_navigation, R.string.settings_navigation_description, AppSymbol.Forward),
    About(R.string.about, R.string.about_summary, AppSymbol.Info),
}
