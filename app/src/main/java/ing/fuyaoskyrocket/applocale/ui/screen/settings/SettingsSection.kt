package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.*
import androidx.compose.ui.graphics.vector.ImageVector
import ing.fuyaoskyrocket.ui.app.AppRow
import ing.fuyaoskyrocket.ui.app.AppSection
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.data.preferences.AppUserPreferences
import ing.fuyaoskyrocket.applocale.data.preferences.BooleanPreference
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalUserPreferences
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppBooleanPreference

internal fun LazyListScope.settingsSection(category: SettingsCategory) {
    when (category) {
        SettingsCategory.LanguageGuard -> preferenceItem {
            PreferenceGroup { LocaleGuardPreference(showHeading = false) }
        }
        SettingsCategory.AppList -> preferenceItem {
            PreferenceGroup {
                UserPreference(BooleanPreference.ShowRegionFlags, R.string.settings_region_flags, R.string.settings_region_flags_summary)
                UserPreference(BooleanPreference.ShowPackageNames, R.string.settings_package_names, R.string.settings_package_names_summary)
                UserPreference(BooleanPreference.ShowAppTypes, R.string.settings_app_types, R.string.settings_app_types_summary)
            }
        }
    }
}

@Composable
internal fun localeMotionOptions(): List<AppSection> {
    val user = LocalUserPreferences.current
    @Composable
    fun option(setting: BooleanPreference, title: Int, hint: Int, icon: ImageVector, enabled: Boolean = true) =
        AppRow.Toggle(setting.name, stringResource(title), user.value(setting), stringResource(hint), enabled, icon) {
            AppUserPreferences.set(setting, it)
        }
    return listOf(
        AppSection(stringResource(R.string.fuyao_locale_effects_label), listOf(
            option(BooleanPreference.ThemeRevealAnimation, R.string.settings_theme_reveal, R.string.settings_theme_reveal_summary,
                Icons.TwoTone.AutoAwesome, user.animationsEnabled),
            option(BooleanPreference.ParticleEffects, R.string.settings_particles, R.string.settings_particles_summary,
                Icons.TwoTone.Grain, user.animationsEnabled),
        )),
        AppSection(stringResource(R.string.fuyao_locale_gestures_label), listOf(
            option(BooleanPreference.SwipeBetweenPages, R.string.settings_swipe_pages, R.string.settings_swipe_pages_summary, Icons.TwoTone.Swipe),
            option(BooleanPreference.DoubleTapToTop, R.string.settings_double_tap, R.string.settings_double_tap_summary, Icons.TwoTone.VerticalAlignTop),
            option(BooleanPreference.RememberLastPage, R.string.settings_remember_page, R.string.settings_remember_page_summary, Icons.TwoTone.History),
        )),
    )
}

private fun LazyListScope.preferenceItem(content: @Composable () -> Unit) {
    item("options", contentType = "preferences") {
        Column(verticalArrangement = Arrangement.spacedBy(AppUiTheme.spacing.sectionGap)) {
            content()
        }
    }
}

@Composable
private fun PreferenceGroup(content: @Composable ColumnScope.() -> Unit) {
    ing.fuyaoskyrocket.ui.component.FuyaoSettingsGroup("", content = content)
}

@Composable
private fun UserPreference(setting: BooleanPreference, title: Int, summary: Int, enabled: Boolean = true) {
    AppBooleanPreference(stringResource(title), stringResource(summary), LocalUserPreferences.current.value(setting), enabled) {
        AppUserPreferences.set(setting, it)
    }
}
