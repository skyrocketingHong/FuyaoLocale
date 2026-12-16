package ing.fuyaoskyrocket.applocale.ui.screen

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.ui.FuyaoNavigationHost
import ing.fuyaoskyrocket.ui.LocalDockHeight
import ing.fuyaoskyrocket.applocale.ui.designsystem.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.HomeSearchTransitionHost

/** Whether this page, rather than an adjacent preview, owns input and foreground work. */
val LocalTopLevelPageActive = compositionLocalOf { true }
internal val LocalPagerPageScaffold = staticCompositionLocalOf<PagerPageScaffoldScope?> { null }
internal val LocalPagerStateLifecycleOwner = staticCompositionLocalOf<LifecycleOwner?> { null }

internal class PagerPageScaffoldScope(val page: Int)

@Composable
internal fun TopLevelPagerHost(
    state: PagerState, swipeEnabled: Boolean, showNavigation: Boolean, useRail: Boolean,
    destinations: List<ing.fuyaoskyrocket.ui.Destination>, glass: ing.fuyaoskyrocket.ui.GlassBar?,
    onReselect: (String) -> Unit, onBlocked: ((String) -> Unit)?,
    modifier: Modifier = Modifier, pageContent: @Composable (Int) -> Unit,
) {
    val parent = LocalLifecycleOwner.current
    val active = topLevelPageIndex(state.settledPage)
    val dock = remember { GlassNavigationBarVisibility() }
    val visible = showNavigation && !dock.isSuppressed
    HomeSearchTransitionHost(active = active == 0 && !state.isScrollInProgress, modifier = modifier) {
        FuyaoNavigationHost(destinations, state, visible = visible,
            userScrollEnabled = swipeEnabled && visible, glassBar = glass, useRail = useRail,
            onReselect = onReselect, intercept = onBlocked, safeToRecord = { true },
            // Only the four lightweight root pages. Each inactive page keeps
            // its own capped lifecycle and cannot act on a back event.
            beyondViewportPageCount = (destinations.size - 1).coerceIn(0, 3)) { page, _ ->
            val height = LocalDockHeight.current
            PagerPageLifecycle(active = page == active) {
                CompositionLocalProvider(
                    LocalPagerPageScaffold provides remember(page) { PagerPageScaffoldScope(page) },
                    LocalTopLevelPageActive provides (page == active),
                    LocalPagerStateLifecycleOwner provides parent,
                    LocalBottomDockOwner provides !useRail,
                    LocalGlassNavigationBarVisibility provides dock,
                    LocalBottomDockMetrics provides BottomDockMetrics(height, height, height > 0.dp),
                ) { pageContent(page) }
            }
        }
    }
}

private class PagerLifecycleOwner : LifecycleOwner {
    val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry
}

/** Adjacent pages may render previews, but cannot own back handling or foreground collectors. */
@Composable
private fun PagerPageLifecycle(active: Boolean, content: @Composable () -> Unit) {
    val parent = LocalLifecycleOwner.current
    val owner = remember(parent) { PagerLifecycleOwner() }
    val latestActive by rememberUpdatedState(active)
    fun update() {
        val parentState = parent.lifecycle.currentState
        owner.registry.currentState = pageInteractionLifecycle(parentState, latestActive)
    }
    DisposableEffect(parent, owner) {
        val observer = LifecycleEventObserver { _, _ -> update() }
        parent.lifecycle.addObserver(observer)
        update()
        onDispose {
            parent.lifecycle.removeObserver(observer)
            owner.registry.currentState = Lifecycle.State.DESTROYED
        }
    }
    SideEffect { update() }
    CompositionLocalProvider(LocalLifecycleOwner provides owner, content = content)
}

internal fun pageInteractionLifecycle(parent: Lifecycle.State, active: Boolean): Lifecycle.State = when {
    parent == Lifecycle.State.DESTROYED -> Lifecycle.State.DESTROYED
    active -> parent
    parent.isAtLeast(Lifecycle.State.CREATED) -> Lifecycle.State.CREATED
    else -> parent
}
