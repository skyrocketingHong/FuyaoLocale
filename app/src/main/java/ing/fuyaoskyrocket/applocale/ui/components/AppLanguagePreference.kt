package ing.fuyaoskyrocket.applocale.ui.components

import androidx.compose.runtime.Composable
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppearanceRequester
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalUserPreferences
import ing.fuyaoskyrocket.ui.component.FuyaoAppLanguagePreference

/** FuyaoUI owns the window. Only start Locale's appearance transaction after it closes. */
@Composable
internal fun AppLanguagePreference() {
    val requester = LocalAppearanceRequester.current
    FuyaoAppLanguagePreference(showRegionFlags = LocalUserPreferences.current.showRegionFlags,
        onSelected = requester?.let { owner ->
            { tag ->
                owner.requestAppLocale(tag)
                owner.confirmAppLocaleSheetClosed()
            }
        })
}
