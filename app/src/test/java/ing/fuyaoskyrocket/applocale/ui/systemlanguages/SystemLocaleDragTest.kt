package ing.fuyaoskyrocket.applocale.ui.systemlanguages

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemLocaleDragTest {
    private val row = Rect(0f, 0f, 320f, 96f)
    private val handle = Rect(252f, 20f, 308f, 76f)

    @Test fun theGrabbedPointStaysUnderTheFingerWhenTheRowShrinksAndMoves() {
        val pointer = Offset(287f, 152f)
        val grab = LocaleDragFrame(position = Offset(0f, 110f)).grabbedAt(pointer)
        val held = grab.copy(scale = 0.82f).following(182f)
        val anchor = held.project(Rect(grab.pivot, grab.pivot)).topLeft
        assertEquals(pointer.x, anchor.x, 0.001f)
        assertEquals(182f, anchor.y, 0.001f)
        assertEquals(row.height * 0.82f, held.project(row).height, 0.001f)
    }

    @Test fun takingOverTheMovingHandlePreservesTheEntireFrame() {
        val settling = LocaleDragFrame(Offset(3f, 91f), Offset(279f, 58f), 0.91f)
        val visibleHandle = settling.project(handle)
        val pointer = visibleHandle.center + Offset(10f, -7f)
        assertTrue(visibleHandle.contains(pointer))
        val grabbed = settling.grabbedAt(pointer)
        val before = settling.project(row)
        val after = grabbed.project(row)
        assertEquals(before.left, after.left, 0.001f)
        assertEquals(before.top, after.top, 0.001f)
        assertEquals(before.right, after.right, 0.001f)
        assertEquals(before.bottom, after.bottom, 0.001f)
        val movedHandle = grabbed.following(pointer.y - 18f).project(handle)
        assertEquals(visibleHandle.top - 18f, movedHandle.top, 0.001f)
    }

    @Test fun offscreenLandingResolvesTheLazySlotWithLeadingHeaders() {
        assertEquals(2, localeRowListIndex(localeIndex = 0, localeCount = 8, layoutItemCount = 10))
        assertEquals(9, localeRowListIndex(localeIndex = 7, localeCount = 8, layoutItemCount = 10))
        assertEquals(3, localeRowListIndex(localeIndex = 3, localeCount = 8, layoutItemCount = 8))
    }
}
