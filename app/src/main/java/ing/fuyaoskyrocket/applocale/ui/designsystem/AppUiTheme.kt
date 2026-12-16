package ing.fuyaoskyrocket.applocale.ui.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

typealias AppPalette = ing.fuyaoskyrocket.ui.AppPalette
typealias AppTextStyles = ing.fuyaoskyrocket.ui.AppTextStyles
typealias AppControlFamily = ing.fuyaoskyrocket.ui.AppControlFamily
typealias AppNavigationPresentation = ing.fuyaoskyrocket.ui.AppNavigationPresentation
typealias AppPickerPresentation = ing.fuyaoskyrocket.ui.AppPickerPresentation
typealias AppPresentationPolicy = ing.fuyaoskyrocket.ui.AppPresentationPolicy
typealias AppUiMetrics = ing.fuyaoskyrocket.ui.AppUiMetrics

/** The values installed by the active theme backend; treat as read-only. */
class AppUiThemeValues internal constructor(
    palette: AppPalette,
    textStyles: AppTextStyles,
    /** The style whose backend actually installed these values. */
    val style: AppThemeStyle,
    metrics: AppUiMetrics,
    policy: AppPresentationPolicy,
) {
    val spec = makeThemeSpec(palette, textStyles, style, metrics, policy)
    val palette get() = spec.colors
    val textStyles get() = spec.typography
    val metrics get() = spec.spacing.metrics
    val policy get() = spec.components.policy
}

/**
 * Installed by [AppTheme] through the material/, miuix/ and holo/ backends.
 * Reading it outside an installed theme fails fast instead of silently
 * rendering with library-default colours.
 */
val LocalAppUiTheme = staticCompositionLocalOf<AppUiThemeValues> {
    error("AppUiTheme is not installed; wrap content in AppTheme first.")
}

/** Read-only access to the neutral palette and text roles of the current theme. */
object AppUiTheme {
    val usesTopTabs: Boolean @Composable get() = policy.continuousLists
    val spec: AppThemeSpec @Composable get() = LocalAppUiTheme.current.spec
    val shapes: AppShapeTokens @Composable get() = spec.shapes
    val spacing: AppSpacingTokens @Composable get() = spec.spacing
    val elevation: AppElevationTokens @Composable get() = spec.elevation
    val motion: AppMotionTokens @Composable get() = spec.motion
    val icons: AppIconTokens @Composable get() = spec.icons
    val components: AppComponentTokens @Composable get() = spec.components
    val palette: AppPalette
        @Composable get() = LocalAppUiTheme.current.palette

    val textStyles: AppTextStyles
        @Composable get() = LocalAppUiTheme.current.textStyles

    /** The style of the provider that is actually rendering right now. */
    val style: AppThemeStyle
        @Composable get() = LocalAppUiTheme.current.style

    val metrics: AppUiMetrics
        @Composable get() = LocalAppUiTheme.current.metrics

    val policy: AppPresentationPolicy
        @Composable get() = LocalAppUiTheme.current.policy
}
