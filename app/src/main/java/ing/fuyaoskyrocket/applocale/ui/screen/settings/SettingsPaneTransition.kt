package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalUserPreferences
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.DetailEasing

/** The index survives a same-level route replacement. Only the foreground index attaches it. */
internal class SettingsPaneState(val overview: LazyListState) {
    var wide by mutableStateOf(false)
    var keyboardCategory: SettingsCategory? = null
}

@Composable
internal fun SharedTransitionScope.SettingsDetailPane(
    route: AnimatedVisibilityScope,
    bounds: SharedTransitionScope.SharedContentState,
    title: String,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val visible = route.transition.targetState == EnterExitState.Visible
    val paneModifier = if (LocalAppMotionEnabled.current) {
        val spatial = LocalUserPreferences.current.predictiveBackAnimations
        val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
        val duration = if (!spatial || keyboard) 150 else 220
        val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
        val travel = with(LocalDensity.current) { 12.dp.roundToPx() } * direction
        val enter = if (spatial) {
            slideInHorizontally(tween(duration, easing = DetailEasing)) { travel } +
                fadeIn(tween(duration / 2, delayMillis = duration / 2))
        } else fadeIn(tween(duration, easing = LinearEasing))
        val exit = if (spatial) {
            slideOutHorizontally(tween(duration, easing = DetailEasing)) { -travel } +
                fadeOut(tween(duration * 3 / 10))
        } else fadeOut(tween(duration, easing = LinearEasing))
        val frame = rememberGraphicsLayer()
        modifier.sharedBounds(
            bounds,
            route,
            boundsTransform = BoundsTransform { _, _ -> if (spatial) tween(duration, easing = DetailEasing) else snap() },
            enter = enter,
            exit = exit,
            clipInOverlayDuringTransition = OverlayClip(RectangleShape),
        ).clipToBounds().drawWithContent {
            // Keep the outgoing pixels while its preferences, actions and collectors leave.
            if (visible) frame.record { this@drawWithContent.drawContent() }
            drawLayer(frame)
        }
    } else modifier.clipToBounds()
    Box(paneModifier) {
        if (visible) Box(Modifier.fillMaxSize().semantics { paneTitle = title }) { content() }
    }
}
