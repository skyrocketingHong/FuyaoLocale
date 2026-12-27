package ing.fuyaoskyrocket.applocale.ui.designsystem

import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.LayerBackdrop

/**
 * The bottom dock's footprint as measured/derived by the host. [occupiedHeight]
 * includes the current system bottom inset exactly once (the dock bars reserve
 * it internally); [listEndPadding] is the TOTAL bottom contentPadding a
 * scrollable list needs — dock reserve plus its trailing breathing room — so a
 * page must not add anything on top of it. Floating feedback (FAB, Snackbar)
 * uses [occupiedHeight] minus whatever the host has already consumed for it,
 * floored at zero.
 */
data class BottomDockMetrics(
    val occupiedHeight: Dp,
    val listEndPadding: Dp,
    val isPresent: Boolean,
)

/**
 * True while the compact [AppChromeHost] owns the bottom edge: top-level pages
 * must skip their own in-slot navigation bar. Wide layouts and detail routes
 * read false (rail stays native; detail has no dock).
 */
val LocalBottomDockOwner = staticCompositionLocalOf<Boolean> { false }

val LocalBottomDockMetrics = compositionLocalOf {
    BottomDockMetrics(occupiedHeight = 0.dp, listEndPadding = 0.dp, isPresent = false)
}

/**
 * The single scene recording layer of the compact window: page content (and its
 * top chrome) are recorded here for every background effect. Effects may only
 * sample from it; nothing records an effect's own output back into it.
 */
val LocalSceneBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/** Selection temporarily replaces the dock. FuyaoNavigationHost owns its actual presence. */
class GlassNavigationBarVisibility {
    var isSuppressed by mutableStateOf(false)
}

val LocalGlassNavigationBarVisibility =
    staticCompositionLocalOf<GlassNavigationBarVisibility?> { null }

/** True while the host's bottom dock still occupies the bottom edge. */
@Composable
fun isGlassNavigationBarVisible(): Boolean =
    LocalBottomDockMetrics.current.isPresent

/**
 * Whether the home screen's batch bar may show its interactive content. Without
 * a host the bottom slot is plain; with one, the content waits until the dock
 * has finished vacating the bottom edge — the slot itself stays reserved
 * either way. The caller combines this with its own selection state.
 */
@Composable
fun shouldShowBatchBar(): Boolean =
    !LocalBottomDockMetrics.current.isPresent

/**
 * The dock's occupied footprint for floating elements (FABs, snackbars); add
 * only what the host has not already reserved underneath the element.
 */
@Composable
fun glassNavigationBarClearance(): Dp = LocalBottomDockMetrics.current.occupiedHeight
