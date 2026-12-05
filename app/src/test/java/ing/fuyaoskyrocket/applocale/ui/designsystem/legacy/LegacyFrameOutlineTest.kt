package ing.fuyaoskyrocket.applocale.ui.designsystem.legacy

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntRect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LegacyFrameOutlineTest {
    @Test fun fullFrameUsesTheSameCornerCentersAfterAsymmetricPadding() {
        val outer = Rect(30f, 32f, 290f, 270f)
        val origin = Offset(32f, 35f)
        val radius = 3.4142f
        val inner = requireNotNull(legacyContentRoundRect(outer, radius, origin))
        assertEquals(-2f, inner.left, 0f)
        assertEquals(-3f, inner.top, 0f)
        assertEquals(258f, inner.right, 0f)
        assertEquals(235f, inner.bottom, 0f)
        assertEquals(CornerRadius(radius), inner.topLeftCornerRadius)
        assertEquals(outer.left + radius, origin.x + inner.left + inner.topLeftCornerRadius.x, .0001f)
        assertEquals(outer.bottom - radius, origin.y + inner.bottom - inner.bottomLeftCornerRadius.y, .0001f)
    }

    @Test fun squareAndEmptyOutlinesKeepTheExistingRectangularContentClip() {
        assertNull(legacyContentRoundRect(Rect(0f, 0f, 40f, 80f), 0f, Offset.Zero))
        assertNull(legacyContentRoundRect(Rect.Zero, 3.4142f, Offset.Zero))
    }

    @Test fun menuBackingYieldsToBakedEdgesOnTheirActualSides() {
        val face = IntRect(2, 1, 12, 9)
        val body = 0xf2efefef.toInt()
        val antialias = 0xc8efefef.toInt()
        val originalBottomEdge = 0x73efefef
        val protected = uniformFaceInsets(face) { x, y ->
            when {
                y == 8 -> originalBottomEdge
                y == 7 && (x == 2 || x == 11) -> antialias
                else -> body
            }
        }
        assertEquals(FaceInsets(0, 0, 0, 2), protected)
        assertEquals(FaceInsets.None, uniformFaceInsets(face) { _, _ -> body })
    }
}
