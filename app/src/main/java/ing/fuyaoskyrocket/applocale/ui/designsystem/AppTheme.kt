package ing.fuyaoskyrocket.applocale.ui.designsystem

import ing.fuyaoskyrocket.ui.rememberSystemMotionEnabled
import ing.fuyaoskyrocket.ui.LocalAppMotionEnabled

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import ing.fuyaoskyrocket.ui.Appearance
import ing.fuyaoskyrocket.ui.BackAnimation
import ing.fuyaoskyrocket.ui.FuyaoAppearanceHost
import ing.fuyaoskyrocket.ui.FuyaoTheme
import ing.fuyaoskyrocket.ui.DisplayMode
import ing.fuyaoskyrocket.ui.AppUiTheme as SharedTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ing.fuyaoskyrocket.applocale.data.preferences.AppUserPreferences
import androidx.compose.runtime.staticCompositionLocalOf
import ing.fuyaoskyrocket.applocale.ui.designsystem.holo.HoloAppTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.kitkat.KitKatAppTheme

/**
 * Non-null while the Liquid Glass navigation bar preference is enabled and supported:
 * [LiquidGlassScaffold] captures the page content into this backdrop layer and the
 * floating overlay tab bar refracts it. Top-level screens must skip their own in-slot
 * bottom navigation bar while this is non-null. Components rendered in their own
 * window (dialogs, sheets, dropdown menus) must clear it so they fall back to their
 * normal theme rendering.
 */
val LocalGlassBackdrop = staticCompositionLocalOf<top.yukonga.miuix.kmp.blur.LayerBackdrop?> { null }

/**
 * App theme with selectable interface styles. Each style installs only its native
 * backend — miuix/ renders the MIUIX tree through MiuixTheme alone, material/
 * installs the Material 3 theme — and every backend also provides the neutral
 * [LocalAppUiTheme] roles. The MIUIX runtime path never installs a MaterialTheme.
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = AppThemePreferences.colorMode.isDark(isSystemInDarkTheme()),
    style: AppThemeStyle = AppThemePreferences.style,
    content: @Composable () -> Unit,
) {
    AppSystemBars(style = style, darkTheme = darkTheme)

    AppThemeProvider(darkTheme, style, content = content)
}

/** Provider-only entry used inside the appearance transaction's stable content slot. */
@Composable
internal fun AppThemeProvider(
    darkTheme: Boolean,
    style: AppThemeStyle,
    systemMotionEnabled: Boolean = rememberSystemMotionEnabled(),
    content: @Composable () -> Unit,
) {
    val preferences by AppUserPreferences.state.collectAsStateWithLifecycle()
    CompositionLocalProvider(
        LocalUserPreferences provides preferences,
        LocalAppMotionEnabled provides (systemMotionEnabled && preferences.animationsEnabled),
    ) {
    val context = LocalContext.current
    val store = remember(context) { context.getSharedPreferences("app_theme", 0) }
    val defaults = Appearance(blur = true, systemFont = preferences.systemFontForRetro, motion = preferences.animationsEnabled)
    val catalog = remember { localeThemeCatalog() }
    val provideRoles: @Composable () -> Unit = {
        val roles = AppUiThemeValues(SharedTheme.palette, SharedTheme.textStyles, style,
            SharedTheme.metrics, SharedTheme.policy)
        CompositionLocalProvider(LocalAppUiTheme provides roles, content = content)
    }
    val shared: @Composable () -> Unit = {
        FuyaoAppearanceHost(store, catalog, defaults) { saved, _ ->
            // Respect the committed transaction and isolated gallery previews during hand-off.
            val resolved = saved.copy(style = style.sharedStyle ?: catalog.default,
                mode = DisplayMode.valueOf(AppThemePreferences.colorMode.name),
                motion = preferences.animationsEnabled, systemFont = preferences.systemFontForRetro,
                backAnimation = if (preferences.predictiveBackAnimations) saved.backAnimation else BackAnimation.Disabled)
            val requestedDark = when (resolved.mode) {
                DisplayMode.LIGHT -> false
                DisplayMode.DARK -> true
                DisplayMode.SYSTEM -> isSystemInDarkTheme()
            }
            if (resolved == saved && requestedDark == darkTheme) provideRoles()
            else {
                val effective = if (requestedDark == darkTheme) resolved else
                    resolved.copy(mode = if (darkTheme) DisplayMode.DARK else DisplayMode.LIGHT)
                FuyaoTheme(effective, content = provideRoles)
            }
        }
    }
    // Only the remaining vintage menus and nine-patches need host-specific drawable locals.
    when (style) {
        AppThemeStyle.MATERIAL_LOLLIPOP -> ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.LollipopAppTheme(darkTheme, shared)
        AppThemeStyle.HOLO_HONEYCOMB -> ing.fuyaoskyrocket.applocale.ui.designsystem.honeycomb.HoneycombAppTheme(darkTheme, shared)
        AppThemeStyle.ECLAIR -> ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.EclairAppTheme(darkTheme, content = shared)
        AppThemeStyle.FROYO -> ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.EclairAppTheme(darkTheme, era = style, content = shared)
        AppThemeStyle.GINGERBREAD -> ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.EclairAppTheme(darkTheme, era = style, content = shared)
        AppThemeStyle.MATERIAL_ROUNDED, AppThemeStyle.MIUIX, AppThemeStyle.MOCHI,
        AppThemeStyle.MATERIAL_YOU, AppThemeStyle.MATERIAL3_EXPRESSIVE -> shared()
        AppThemeStyle.HOLO_ICS -> HoloAppTheme(darkTheme = darkTheme, content = shared)
        AppThemeStyle.HOLO_KITKAT -> KitKatAppTheme(darkTheme = darkTheme, content = shared)
    }
    }
}
