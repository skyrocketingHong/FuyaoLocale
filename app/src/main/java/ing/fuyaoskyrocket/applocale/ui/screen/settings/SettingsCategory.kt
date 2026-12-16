package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.annotation.StringRes
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbol

enum class SettingsCategory(
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    val symbol: AppSymbol,
) {
    AppList(R.string.settings_app_list, R.string.settings_list_description, AppSymbol.Menu),
    LanguageGuard(R.string.locale_guard_title, R.string.settings_guard_description, AppSymbol.Pin),
}
