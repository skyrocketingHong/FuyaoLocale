package ing.fuyaoskyrocket.applocale.ui.designsystem

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged

/** Geometry only: navigation and page state remain owned by their existing callers. */
@Stable
internal class AppPaneChromeState(val fallbackTitleHeightPx: Int, val fallbackTabHeightPx: Int) {
    private val titleHeights = mutableStateMapOf<Int, Int>()
    var measuredTabHeightPx by mutableIntStateOf(0)
    val maxTitleHeightPx: Int get() = maxOf(fallbackTitleHeightPx, titleHeights.values.maxOrNull() ?: 0)
    val tabHeightPx: Int get() = measuredTabHeightPx.takeIf { it > 0 } ?: fallbackTabHeightPx
    fun reportTitle(pane: Int, height: Int) { titleHeights[pane] = height }
    fun removePane(pane: Int) { titleHeights.remove(pane) }
    fun contentGapPx(pane: Int, navigationVisible: Boolean): Int =
        (maxTitleHeightPx - (titleHeights[pane] ?: fallbackTitleHeightPx)).coerceAtLeast(0) +
            if (navigationVisible) tabHeightPx else 0
}

internal data class AppPaneChrome(val state: AppPaneChromeState, val pane: Int, val navigationVisible: Boolean)
internal val LocalAppPaneChrome = staticCompositionLocalOf<AppPaneChrome?> { null }

@Composable
internal fun rememberAppPaneChrome(): AppPaneChrome? {
    val pane = LocalAppPaneChrome.current
    DisposableEffect(pane?.state, pane?.pane) {
        onDispose { if (pane != null) pane.state.removePane(pane.pane) }
    }
    return pane
}

/** Modern scaffolds place the body behind the full, already measured toolbar. */
@Composable
internal fun rememberAppChromeContentPadding(padding: PaddingValues): PaddingValues {
    if (!LocalAppMotionEnabled.current || AppUiTheme.policy.continuousLists) return padding
    val top = animateDpAsState(
        targetValue = padding.calculateTopPadding(),
        animationSpec = tween(AppMotion.BarVisibilityMillis, easing = AppMotion.StateEasing),
        label = "ChromeContentTop",
    )
    return remember(padding, top) {
        object : PaddingValues by padding {
            override fun calculateTopPadding() = top.value
        }
    }
}

/** Keep the real toolbar and its shared elements fully measured while the body moves below it. */
@Composable
internal fun AppAnimatedChromeHeight(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val motionEnabled = LocalAppMotionEnabled.current
    var measuredHeight by remember { mutableIntStateOf(-1) }
    val height = if (motionEnabled && measuredHeight >= 0) {
        animateIntAsState(
            targetValue = measuredHeight,
            animationSpec = tween(AppMotion.BarVisibilityMillis, easing = AppMotion.StateEasing),
            label = "ChromeHeight",
        )
    } else null
    Box(
        modifier.fillMaxWidth()
            .layout { measurable, constraints ->
                val child = measurable.measure(constraints)
                val viewportHeight = (height?.value ?: child.height).coerceIn(constraints.minHeight, constraints.maxHeight)
                layout(child.width, viewportHeight) { child.placeRelative(0, 0) }
            }
            .onSizeChanged { measuredHeight = it.height },
    ) {
        content()
    }
}
