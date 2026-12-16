package ing.fuyaoskyrocket.applocale.ui.designsystem

import androidx.compose.animation.core.MutableTransitionState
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

/**
 * Shared presence state of the host's bottom dock (glass or standard form).
 * The host writes [isRouteAllowed] from its top-level-destination check; a
 * screen whose own bottom surface takes over the edge (for example selection
 * mode) sets [isSuppressed]. [isVisible] is the derived target;
 * [isPresent] stays true while the exit transition still runs, and is what
 * bottom reservations wait for.
 */
class GlassNavigationBarVisibility(initialPresent: Boolean = false) {
    var isRouteAllowed by mutableStateOf(false)
    var isSuppressed by mutableStateOf(false)
    val isVisible: Boolean get() = isRouteAllowed && !isSuppressed

    /**
     * The single transition source for the dock's presence. Only the host
     * retargets it, from [isVisible]; consumers read [isPresent] instead of
     * writing animation state of their own.
     */
    internal val presence = MutableTransitionState(initialPresent)

    /** True while the dock still occupies the bottom edge, including its exits. */
    val isPresent: Boolean get() = presence.currentState || presence.targetState

    /** Whether the dock may accept interaction right now. */
    internal var isPresentationReady by mutableStateOf(true)
    val canInteract: Boolean get() = isVisible && isPresentationReady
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
