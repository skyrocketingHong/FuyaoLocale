package ing.fuyaoskyrocket.applocale.ui.designsystem.holo

import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.abs

internal data class HoloMenuPlacement(val offset: IntOffset, val pivot: TransformOrigin)

internal fun holoMenuPlacement(
    anchor: IntRect,
    window: IntSize,
    menu: IntSize,
    direction: LayoutDirection,
): HoloMenuPlacement {
    val x = anchor.left.coerceIn(0, (window.width - menu.width).coerceAtLeast(0))
    val below = anchor.bottom + menu.height <= window.height
    val y = if (below) anchor.bottom else (anchor.top - menu.height).coerceAtLeast(0)
    val leftGap = abs(anchor.left - x)
    val rightGap = abs(anchor.right - (x + menu.width))
    val edge = if (rightGap < leftGap || (rightGap == leftGap && direction == LayoutDirection.Rtl)) anchor.right else anchor.left
    val pivotX = if (menu.width > 0) ((edge - x).toFloat() / menu.width).coerceIn(0f, 1f) else 0f
    return HoloMenuPlacement(IntOffset(x, y), TransformOrigin(pivotX, if (below) 0f else 1f))
}

internal class HoloMenuTiming(val panelMillis: Int, count: Int, val spatial: Boolean) {
    private val fadeMillis = (panelMillis / 5).coerceAtLeast(1)
    val totalMillis = if (spatial) maxOf(panelMillis, panelMillis / 2 + (count - 1).coerceAtLeast(0) * 25 + fadeMillis)
        else panelMillis

    fun panel(progress: Float) = (progress * totalMillis / panelMillis).coerceIn(0f, 1f)

    fun row(progress: Float, index: Int): Float = if (spatial) {
        ((progress * totalMillis - panelMillis / 2 - index * 25) / fadeMillis).coerceIn(0f, 1f)
    } else 1f
}
