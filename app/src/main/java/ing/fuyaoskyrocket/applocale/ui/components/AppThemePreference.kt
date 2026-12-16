package ing.fuyaoskyrocket.applocale.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppThemeCatalog
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppThemePreferences
import ing.fuyaoskyrocket.ui.ThemeCatalog
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppThemeStyle
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppearanceRequester
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppChoicePreference
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPreferenceOption

@Composable
fun AppThemePreference(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val requester = LocalAppearanceRequester.current
    AppChoicePreference(
        title = stringResource(R.string.theme_family_preference),
        selected = AppThemePreferences.style,
        options = ThemeCatalog().styles.map { style ->
            val entry = AppThemeCatalog.option(AppThemeStyle.valueOf(style.name))
            AppPreferenceOption(entry.style, stringResource(entry.titleRes), stringResource(entry.summaryRes))
        },
        onSelected = { style, focus ->
            requester?.requestTheme(style, focus) ?: AppThemePreferences.setStyle(context, style)
        },
        modifier = modifier,
    )
}
