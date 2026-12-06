package ing.fuyaoskyrocket.applocale.ui.designsystem.motion

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer

internal val LocalIdentityLayout = staticCompositionLocalOf<SharedTransitionScope?> { null }
internal val LocalIdentityRoute = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

internal val LocalIdentityDuration = staticCompositionLocalOf { 450 }

internal class AppIdentityPair {
    var icon by mutableStateOf<SharedTransitionScope.SharedContentState?>(null)
}

internal val LocalDetailIcon = staticCompositionLocalOf<SharedTransitionScope.SharedContentState?> { null }

@Composable
internal fun Modifier.identityPage(
    route: AnimatedVisibilityScope,
    pair: AppIdentityPair,
    detail: Boolean,
    duration: Int,
): Modifier {
    val visibility = route.transition.animateFloat(
        transitionSpec = { tween(duration, easing = LinearEasing) }, label = "App identity",
    ) { if (it == EnterExitState.Visible) 1f else 0f }
    return graphicsLayer {
        val visible = visibility.value
        alpha = when {
            pair.icon?.isMatchFound != true -> if (detail) visible else 1f
            detail -> ((visible - .5f) / .5f).coerceIn(0f, 1f)
            else -> ((visible - .7f) / .3f).coerceIn(0f, 1f)
        }
    }
}

internal val DetailEasing = CubicBezierEasing(.32f, .72f, 0f, 1f)

@Composable
internal fun Modifier.appIdentity(packageName: String, title: Boolean): Modifier {
    val layout = LocalIdentityLayout.current ?: return this
    val route = LocalIdentityRoute.current ?: return this
    val duration = LocalIdentityDuration.current
    if (title) return sharedTitleBounds(layout, route, packageName to true, duration)
    return with(layout) {
        val key = LocalDetailIcon.current ?: rememberSharedContentState(packageName to false)
        val bounds = BoundsTransform { _, _ -> tween(duration, easing = DetailEasing) }
        sharedElement(key, route, boundsTransform = bounds)
    }
}

@Composable
internal fun Modifier.sharedTitleBounds(
    layout: SharedTransitionScope,
    route: AnimatedVisibilityScope,
    key: Any,
    duration: Int,
): Modifier = with(layout) {
    val state = rememberSharedContentState(key)
    sharedBounds(
        sharedContentState = state,
        animatedVisibilityScope = route,
        enter = EnterTransition.None,
        exit = ExitTransition.None,
        boundsTransform = BoundsTransform { _, _ -> tween(duration, easing = DetailEasing) },
        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit, Alignment.CenterStart),
    ).drawWithContent {
        // Both layouts supply bounds; draw just the destination's measured glyphs.
        if (!state.isMatchFound || !isTransitionActive || route.transition.targetState == EnterExitState.Visible) drawContent()
    }
}

internal class ReturnToAppRow(val packageName: String, val consumed: () -> Unit) {
    var requester: FocusRequester? = null
}

@Composable
internal fun Modifier.appRowFocus(packageName: String): Modifier {
    val target = LocalReturnToAppRow.current ?: return this
    if (target.packageName != packageName) return this
    val requester = remember { FocusRequester() }
    DisposableEffect(target, requester) {
        target.requester = requester
        onDispose { target.requester = null }
    }
    return focusRequester(requester)
}
internal val LocalReturnToAppRow = staticCompositionLocalOf<ReturnToAppRow?> { null }

@Composable
internal fun Modifier.focusOnRouteEntry(enabled: Boolean): Modifier {
    if (!enabled) return this
    val requester = remember { FocusRequester() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(requester, lifecycle) {
        var done = false
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (!done && requester.requestFocus()) {
                done = true
            }
        }
    }
    return focusRequester(requester)
}
