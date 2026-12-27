package ing.fuyaoskyrocket.applocale.ui.designsystem.motion

import androidx.compose.runtime.*
import ing.fuyaoskyrocket.ui.motion.mediaAnchor
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

internal val LocalDetailRoute = staticCompositionLocalOf { false }

internal val LocalIdentityAnchors = staticCompositionLocalOf { false }

@Composable
internal fun Modifier.identityAnchor(id: String, title: Boolean): Modifier =
    if (LocalIdentityAnchors.current) mediaAnchor(id to title) else this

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
