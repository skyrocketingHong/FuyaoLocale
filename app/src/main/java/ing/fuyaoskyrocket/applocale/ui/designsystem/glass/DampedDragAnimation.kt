// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0
//
// Ported from the miuix example (component/animation/DampedDragAnimation.kt):
// https://github.com/compose-miuix-ui/miuix — Apache-2.0.
// Adapted from Kyant0/AndroidLiquidGlass — https://github.com/Kyant0/AndroidLiquidGlass (Apache 2.0).

package ing.fuyaoskyrocket.applocale.ui.designsystem.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

internal class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    val pagePosition: () -> Float,
    val pagerMovingTo: (Int) -> Boolean,
    val valueRange: ClosedRange<Float>,
    val initialScale: Float,
    val pressedScale: Float,
    val motionEnabled: Boolean = true,
    val canDrag: (Offset) -> Boolean = { true },
    val onDragStarted: DampedDragAnimation.(position: Offset) -> Unit,
    val onDragStopped: DampedDragAnimation.() -> Unit,
    val onDragCancelled: DampedDragAnimation.() -> Unit = onDragStopped,
    /**
     * Optional tap classification for the SAME gesture stream (round-8 035):
     * a single-pointer press released within the long-press timeout whose
     * maximum displacement stayed inside touch slop. At most one tap per
     * gesture; drags, multi-pointer presses and cancellations never fire it.
     */
    val onTap: DampedDragAnimation.(position: Offset) -> Unit = {},
    val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit,
) {

    private val pressProgressAnimationSpec = if (motionEnabled) spring(1f, 1000f, 0.001f) else snap()
    private val scaleXAnimationSpec = if (motionEnabled) spring(0.6f, 250f, 0.001f) else snap()
    private val scaleYAnimationSpec = if (motionEnabled) spring(0.7f, 250f, 0.001f) else snap()

    private val pressProgressAnimation = Animatable(0f, 0.001f)
    private val scaleXAnimation = Animatable(initialScale, 0.001f)
    private val scaleYAnimation = Animatable(initialScale, 0.001f)
    private var pressJob: Job? = null
    private var previewJob: Job? = null
    private var previewPage by mutableStateOf<Float?>(null)
    private var pickupOffset by mutableFloatStateOf(0f)

    val value: Float get() = previewPage?.let { (it + pickupOffset).coerceIn(valueRange) } ?: pagePosition()
    val pressProgress: Float get() = pressProgressAnimation.value
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value

    val modifier: Modifier = Modifier.pointerInput(this) {
        try {
            inspectDragGestures(
                onDragStart = { down ->
                    onDragStarted(down.position)
                    press()
                },
                onDragEnd = {
                    onDragStopped()
                    release()
                },
                onDragCancel = {
                    onDragCancelled()
                    release()
                },
                onTap = { down ->
                    this@DampedDragAnimation.onTap(down.position)
                },
            ) { change, dragAmount ->
                val isInside = canDrag(change.position)
                val wasInside = canDrag(change.previousPosition)
                if (isInside && wasInside) {
                    onDrag(size, dragAmount)
                }
            }
        } finally {
            onDragCancelled()
            release()
        }
    }

    private fun press() {
        pressJob?.cancel()
        if (!motionEnabled) return
        pressJob = animationScope.launch {
            launch { pressProgressAnimation.animateTo(1f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(pressedScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(pressedScale, scaleYAnimationSpec) }
        }
    }

    private fun release() {
        pressJob?.cancel()
        if (!motionEnabled) return
        pressJob = animationScope.launch {
            launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(initialScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(initialScale, scaleYAnimationSpec) }
        }
    }

    /** The grab offset decays once. Subsequent finger deltas translate the preview directly. */
    fun startPreview(position: Float) {
        if (!motionEnabled) return
        val from = value
        previewJob?.cancel()
        previewPage = position
        pickupOffset = from - position
        if (pickupOffset != 0f) previewJob = animationScope.launch {
            animate(pickupOffset, 0f, animationSpec = tween(160)) { offset, _ -> pickupOffset = offset }
        }
    }

    fun movePreview(position: Float) {
        if (motionEnabled) previewPage = position.coerceIn(valueRange)
    }

    fun finishPreview(targetPage: Int?) {
        if (previewPage == null) return
        val from = value
        val pagerStart = pagePosition()
        previewJob?.cancel()
        pickupOffset = 0f
        previewPage = from
        previewJob = animationScope.launch {
            // Navigate and start the Pager scroll before checking whether the draft guard accepted it.
            withFrameMillis { }
            if (targetPage != null && pagerStart != targetPage.toFloat()) {
                while (pagerMovingTo(targetPage)) {
                    val page = pagePosition()
                    previewPage = glassReleasePosition(from, pagerStart, page, targetPage)
                    withFrameMillis { }
                }
            }
            val handoff = value
            if (abs(handoff - pagePosition()) > 0.001f) {
                // Cancelled, blocked, or redirected: blend back to the live page from this frame.
                animate(0f, 1f, animationSpec = tween(160)) { progress, _ ->
                    previewPage = lerp(handoff, pagePosition(), progress)
                }
            }
            previewPage = null
        }
    }
}

internal fun glassIndicatorStretch(page: Float): Float {
    val fraction = page - kotlin.math.floor(page)
    return 4f * fraction * (1f - fraction)
}

internal fun glassReleasePosition(preview: Float, pagerStart: Float, page: Float, target: Int): Float {
    val distance = target - pagerStart
    if (distance == 0f) return page
    val fraction = ((page - pagerStart) / distance).coerceIn(0f, 1f)
    return lerp(preview, target.toFloat(), fraction)
}

internal suspend fun PointerInputScope.inspectDragGestures(
    onDragStart: (down: PointerInputChange) -> Unit = {},
    onDragEnd: (change: PointerInputChange) -> Unit = {},
    onDragCancel: () -> Unit = {},
    onTap: (down: PointerInputChange) -> Unit = {},
    onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit,
) {
    awaitEachGesture {
        val initialDown = awaitFirstDown(false, PointerEventPass.Initial)
        val down = awaitFirstDown(false)
        onDragStart(down)
        onDrag(initialDown, Offset.Zero)
        var maxDistance = 0f
        var multiPointer = false
        val upEvent = drag(
            pointerId = initialDown.id,
            onEvent = { event ->
                if (event.changes.count { it.pressed } > 1) multiPointer = true
            },
            onDrag = { change ->
                maxDistance = maxOf(
                    maxDistance,
                    hypot(
                        change.position.x - down.position.x,
                        change.position.y - down.position.y,
                    ),
                )
                onDrag(change, change.positionChange())
            },
        )
        if (upEvent == null) {
            onDragCancel()
        } else {
            // The drag helper hands over to another pointer when the tracked one
            // lifts mid-gesture, so a returned id mismatch means multi-pointer.
            val switchedPointer = upEvent.id != initialDown.id
            val isTap = !multiPointer &&
                !switchedPointer &&
                maxDistance <= viewConfiguration.touchSlop &&
                upEvent.uptimeMillis - down.uptimeMillis <=
                viewConfiguration.longPressTimeoutMillis
            if (isTap) onTap(down)
            onDragEnd(upEvent)
        }
    }
}

private suspend inline fun AwaitPointerEventScope.drag(
    pointerId: PointerId,
    onEvent: (PointerEvent) -> Unit = {},
    onDrag: (PointerInputChange) -> Unit,
): PointerInputChange? {
    val isPointerUp = currentEvent.changes.fastFirstOrNull { it.id == pointerId }?.pressed != true
    if (isPointerUp) return null
    var pointer = pointerId
    while (true) {
        val change = awaitDragOrUp(pointer, onEvent) ?: return null
        if (change.isConsumed) return null
        if (change.changedToUpIgnoreConsumed()) return change
        onDrag(change)
        pointer = change.id
    }
}

private suspend inline fun AwaitPointerEventScope.awaitDragOrUp(
    pointerId: PointerId,
    onEvent: (PointerEvent) -> Unit = {},
): PointerInputChange? {
    var pointer = pointerId
    while (true) {
        val event = awaitPointerEvent()
        onEvent(event)
        val dragEvent = event.changes.fastFirstOrNull { it.id == pointer } ?: return null
        if (dragEvent.changedToUpIgnoreConsumed()) {
            val otherDown = event.changes.fastFirstOrNull { it.pressed }
            if (otherDown == null) {
                return dragEvent
            } else {
                pointer = otherDown.id
            }
        } else {
            val hasDragged = dragEvent.previousPosition != dragEvent.position
            if (hasDragged) return dragEvent
        }
    }
}
