// Ported from skyrocketingHong/FuyaoPhotos at eaf3172, ui/components/ThemeReveal.kt.
// SPDX-License-Identifier: AGPL-3.0-only
package ing.fuyaoskyrocket.applocale.ui.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.PhotoMotionTokens
import kotlinx.coroutines.CancellationException
import kotlin.math.hypot

/** The existing appearance transaction owns capture and reveal timing. */
@Stable
internal class AppThemeRevealState(private val layer: GraphicsLayer) {
    var size by mutableStateOf(IntSize.Zero)
    var snapshot by mutableStateOf<ImageBitmap?>(null)
        private set
    var capturing by mutableStateOf(false)
        private set
    val progress = Animatable(1f)
    private var generation = -1L

    suspend fun capture(generation: Long): Boolean {
        discard()
        this.generation = generation
        if (size.width == 0 || size.height == 0 ||
            size.width.toLong() * size.height > PhotoMotionTokens.snapshotPixelLimit) return false
        capturing = true
        try {
            val image = layer.toImageBitmap()
            if (this.generation != generation || image.width != size.width || image.height != size.height) return false
            snapshot = image
            progress.snapTo(0f)
            return true
        } catch (cancelled: CancellationException) {
            discard(generation)
            throw cancelled
        } catch (_: RuntimeException) {
            discard(generation)
            return false
        } finally {
            if (this.generation == generation) capturing = false
        }
    }

    suspend fun reveal(generation: Long) {
        try {
            if (this.generation == generation && snapshot != null) {
                withFrameNanos { }
                progress.animateTo(1f, tween(PhotoMotionTokens.themeMillis, easing = FastOutSlowInEasing))
            }
        } finally {
            discard(generation)
        }
    }

    fun discard(generation: Long? = null) {
        if (generation != null && generation != this.generation) return
        this.generation = -1L
        snapshot = null
        capturing = false
    }
}

@Composable
internal fun AppThemeReveal(
    enabled: Boolean,
    content: @Composable (AppThemeRevealState) -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val state = remember(layer) { AppThemeRevealState(layer) }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    val visible = lifecycle.isAtLeast(Lifecycle.State.STARTED)
    LaunchedEffect(enabled, state.size, visible) {
        if (!enabled || !visible || state.snapshot?.let {
                it.width != state.size.width || it.height != state.size.height
            } == true) state.discard()
    }
    DisposableEffect(state) { onDispose { state.discard() } }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().onSizeChanged { state.size = it }.drawWithContent {
            when {
                state.capturing -> drawLayer(layer)
                state.snapshot != null || !enabled -> drawContent()
                else -> {
                    layer.record { this@drawWithContent.drawContent() }
                    drawLayer(layer)
                }
            }
        }) { content(state) }
        if (state.capturing || state.snapshot != null) Canvas(
            Modifier.fillMaxSize().clearAndSetSemantics { },
        ) {
            state.snapshot?.let { image ->
                val origin = Offset(size.width * .85f, size.height)
                val radius = hypot(size.width, size.height) * state.progress.value
                val hole = Path().apply {
                    addOval(Rect(origin.x - radius, origin.y - radius, origin.x + radius, origin.y + radius))
                }
                clipPath(hole, ClipOp.Difference) { drawImage(image) }
            }
        }
    }
}
