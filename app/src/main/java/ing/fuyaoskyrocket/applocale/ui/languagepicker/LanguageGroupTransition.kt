package ing.fuyaoskyrocket.applocale.ui.languagepicker

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalUserPreferences
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.DetailEasing
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.sharedTitleBounds

private class GroupFocusRequest(val groupId: String)

private class GroupTransitionLayer(
    val layout: SharedTransitionScope,
    val visibility: AnimatedVisibilityScope,
    val spatialDuration: Int?,
    val focusRequest: GroupFocusRequest?,
)

private val LocalGroupTransitionLayer = staticCompositionLocalOf<GroupTransitionLayer?> { null }

@Composable
internal fun Modifier.languageGroupTitle(groupId: String): Modifier {
    val layer = LocalGroupTransitionLayer.current ?: return this
    val duration = layer.spatialDuration ?: return this
    return sharedTitleBounds(layer.layout, layer.visibility, groupId, duration)
}

@Composable
internal fun Modifier.languageGroupFocus(groupId: String): Modifier {
    val request = LocalGroupTransitionLayer.current?.focusRequest ?: return this
    if (request.groupId != groupId) return this
    val focus = remember { FocusRequester() }
    LaunchedEffect(request, focus) { focus.requestFocus() }
    return focusRequester(focus)
}

/**
 * A language group is a child destination; search cancellation is not. The
 * [content] receives the group's identity for that layer. The chosen layer
 * handles input immediately, while an active predictive gesture owns input
 * until it is committed or cancelled.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguageGroupTransition(
    groupId: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backEnabled: Boolean = true,
    content: @Composable (groupId: String?, interactive: Boolean) -> Unit,
) {
    val transitionState = remember { SeekableTransitionState(groupId) }
    val transition = rememberTransition(transitionState, label = "Language group")
    var seeking by remember { mutableStateOf(false) }
    var previousGroup by remember { mutableStateOf(groupId) }
    var focusRequest by remember { mutableStateOf<GroupFocusRequest?>(null) }
    val spatial = LocalAppMotionEnabled.current
    val seekMotion = spatial && LocalUserPreferences.current.predictiveBackAnimations
    val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val duration = when {
        keyboard -> 200
        LocalConfiguration.current.screenWidthDp >= 600 -> 300
        else -> 450
    }
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1

    // Runs for a toolbar/selection return as well as forward navigation. On a
    // cancelled gesture the unchanged model animates back from the seek fraction.
    LaunchedEffect(groupId, seeking, spatial) {
        if (!seeking) {
            if (previousGroup != groupId) {
                focusRequest = if (keyboard) (groupId ?: previousGroup)?.let(::GroupFocusRequest) else null
                previousGroup = groupId
            }
            if (spatial) transitionState.animateTo(groupId) else transitionState.snapTo(groupId)
            if (focusRequest != null) {
                // A snap does not wait for the new layer to attach its requester.
                if (!spatial) withFrameNanos { }
                withFrameNanos { }
                focusRequest = null
            }
        }
    }
    val imeVisible = WindowInsets.isImeVisible
    val latestGroupId by rememberUpdatedState(groupId)
    val latestOnBack by rememberUpdatedState(onBack)
    PredictiveBackHandler(enabled = backEnabled && groupId != null && !imeVisible) { events ->
        // Commit only if the gesture still targets the group it started from;
        // an external state change mid-gesture must not receive a stale return.
        val startGroupId = latestGroupId
        try {
            seeking = true
            events.collect { event ->
                if (seekMotion) transitionState.seekTo(event.progress.coerceIn(0f, 1f), targetState = null)
            }
            if (latestGroupId == startGroupId) latestOnBack()
        } finally {
            // Cancellation never mutates the picker selection or parent scroll.
            seeking = false
        }
    }
    SharedTransitionLayout(modifier.clipToBounds()) {
        val layout = this
        transition.AnimatedContent(
            transitionSpec = {
                if (!spatial) {
                    (EnterTransition.None togetherWith ExitTransition.None).using(null)
                } else {
                    val sign = if (targetState != null) direction else -direction
                    val enter = slideInHorizontally(tween(duration, easing = DetailEasing)) { sign * it / 5 } +
                        fadeIn(tween(duration / 2, delayMillis = duration / 2))
                    val exit = slideOutHorizontally(tween(duration, easing = DetailEasing)) { -sign * it / 5 } +
                        fadeOut(tween(duration * 3 / 10))
                    (enter togetherWith exit).using(null)
                }
            },
        ) { visibleGroup ->
            val interactive = !seeking && visibleGroup == groupId
            val layer = GroupTransitionLayer(
                layout = layout,
                visibility = this,
                spatialDuration = duration.takeIf { spatial },
                focusRequest = focusRequest.takeIf { interactive },
            )
            CompositionLocalProvider(LocalGroupTransitionLayer provides layer) {
                Box(
                    modifier = if (interactive) Modifier else Modifier.blockLanguageGroupInput(),
                ) {
                    content(visibleGroup, interactive)
                }
            }
        }
    }
}

private fun Modifier.blockLanguageGroupInput(): Modifier = this
    .focusProperties { canFocus = false }
    .onPreviewKeyEvent { true }
    .clearAndSetSemantics { }
    .pointerInput(Unit) {
        awaitEachGesture {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                event.changes.forEach { it.consume() }
            }
        }
    }
