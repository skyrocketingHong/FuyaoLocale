package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.data.preferences.AppUserPreferences
import ing.fuyaoskyrocket.applocale.data.preferences.BooleanPreference
import ing.fuyaoskyrocket.applocale.ui.components.AppColorModePreference
import ing.fuyaoskyrocket.applocale.ui.components.AppLanguagePreference
import ing.fuyaoskyrocket.applocale.ui.components.AppThemePreference
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppThemePreferences
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppearanceRequester
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalUserPreferences
import ing.fuyaoskyrocket.applocale.ui.designsystem.isEffectRenderingSupported
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppBooleanPreference
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppFormSection
import ing.fuyaoskyrocket.applocale.ui.screen.about.aboutItems

internal fun LazyListScope.settingsSection(category: SettingsCategory) {
    when (category) {
        SettingsCategory.Languages -> preferenceItem {
            PreferenceGroup {
                AppLanguagePreference(Modifier.fillMaxWidth())
                UserPreference(BooleanPreference.ShowRegionFlags, R.string.settings_region_flags, R.string.settings_region_flags_summary)
            }
        }
        SettingsCategory.LanguageGuard -> preferenceItem {
            PreferenceGroup { LocaleGuardPreference(showHeading = false) }
        }
        SettingsCategory.AppList -> preferenceItem {
            PreferenceGroup {
                UserPreference(BooleanPreference.ShowPackageNames, R.string.settings_package_names, R.string.settings_package_names_summary)
                UserPreference(BooleanPreference.ShowAppTypes, R.string.settings_app_types, R.string.settings_app_types_summary)
            }
        }
        SettingsCategory.Appearance -> preferenceItem { AppearancePreferences() }
        SettingsCategory.Motion -> preferenceItem {
            PreferenceGroup {
                UserPreference(BooleanPreference.AnimationsEnabled, R.string.settings_animations, R.string.settings_animations_summary)
            }
            val enabled = LocalUserPreferences.current.animationsEnabled
            PreferenceGroup {
                UserPreference(BooleanPreference.ThemeRevealAnimation, R.string.settings_theme_reveal, R.string.settings_theme_reveal_summary, enabled)
                UserPreference(BooleanPreference.ParticleEffects, R.string.settings_particles, R.string.settings_particles_summary, enabled)
                UserPreference(BooleanPreference.PredictiveBackAnimations, R.string.settings_predictive_back, R.string.settings_predictive_back_summary, enabled)
            }
        }
        SettingsCategory.Navigation -> preferenceItem {
            PreferenceGroup {
                UserPreference(BooleanPreference.SwipeBetweenPages, R.string.settings_swipe_pages, R.string.settings_swipe_pages_summary)
                UserPreference(BooleanPreference.DoubleTapToTop, R.string.settings_double_tap, R.string.settings_double_tap_summary)
                UserPreference(BooleanPreference.RememberLastPage, R.string.settings_remember_page, R.string.settings_remember_page_summary)
            }
        }
        SettingsCategory.About -> aboutItems()
    }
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
    AppFormSection(contentPadding = PaddingValues(0.dp), verticalSpacing = 0.dp, content = content)
}

@Composable
private fun AppearancePreferences() {
    val context = LocalContext.current
    val requester = LocalAppearanceRequester.current
    val themeSupportsEffects = AppUiTheme.policy.supportsBackdropEffects
    val deviceSupportsEffects = isEffectRenderingSupported()
    val effectsEnabled = themeSupportsEffects && deviceSupportsEffects
    val unavailableSummary = when {
        !themeSupportsEffects -> stringResource(R.string.visual_effect_theme_unavailable)
        !deviceSupportsEffects -> stringResource(R.string.visual_effect_unavailable)
        else -> null
    }
    PreferenceGroup {
        AppThemePreference(Modifier.fillMaxWidth())
        AppColorModePreference(Modifier.fillMaxWidth())
        UserPreference(BooleanPreference.SystemFontForRetro, R.string.settings_system_font, R.string.settings_system_font_summary)
    }
    PreferenceGroup {
        AppBooleanPreference(
            title = stringResource(R.string.more_blur),
            summary = unavailableSummary ?: stringResource(R.string.more_blur_summary),
            checked = AppThemePreferences.moreBlur, enabled = effectsEnabled,
            onChange = { requester?.requestMoreBlur(it) ?: AppThemePreferences.setMoreBlur(context, it) },
        )
        AppBooleanPreference(
            title = stringResource(R.string.theme_liquid_glass_navigation_bar),
            summary = unavailableSummary ?: stringResource(R.string.theme_liquid_glass_navigation_bar_summary),
            checked = AppThemePreferences.liquidGlassNavigationBar, enabled = effectsEnabled,
            onChange = { requester?.requestGlass(it) ?: AppThemePreferences.setLiquidGlassNavigationBar(context, it) },
        )
    }
}

@Composable
private fun UserPreference(setting: BooleanPreference, title: Int, summary: Int, enabled: Boolean = true) {
    AppBooleanPreference(stringResource(title), stringResource(summary), LocalUserPreferences.current.value(setting), enabled) {
        AppUserPreferences.set(setting, it)
    }
}
