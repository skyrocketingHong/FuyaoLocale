package ing.fuyaoskyrocket.applocale.ui.designsystem.holo

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import ing.fuyaoskyrocket.applocale.ui.designsystem.legacy.AnchoredMenuTiming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HoloMenuMotionTest {
    private val window = IntSize(400, 600)
    private val menu = IntSize(200, 160)

    @Test fun panelKeepsItsStaticPositionAndOpensFromTheFacingCorner() {
        val below = holoMenuPlacement(IntRect(24, 10, 72, 58), window, menu, LayoutDirection.Ltr)
        assertEquals(IntOffset(24, 58), below.offset)
        assertEquals(0f, below.pivot.pivotFractionX, 0f)
        assertEquals(0f, below.pivot.pivotFractionY, 0f)

        val above = holoMenuPlacement(IntRect(352, 500, 400, 548), window, menu, LayoutDirection.Rtl)
        assertEquals(IntOffset(200, 340), above.offset)
        assertEquals(1f, above.pivot.pivotFractionX, 0f)
        assertEquals(1f, above.pivot.pivotFractionY, 0f)
    }

    @Test fun equallyCloseEdgesRespectReadingDirectionWithoutShiftingTheWindow() {
        val anchor = IntRect(0, 0, 200, 48)
        val ltr = holoMenuPlacement(anchor, window, menu, LayoutDirection.Ltr)
        val rtl = holoMenuPlacement(anchor, window, menu, LayoutDirection.Rtl)
        assertEquals(ltr.offset, rtl.offset)
        assertEquals(0f, ltr.pivot.pivotFractionX, 0f)
        assertEquals(1f, rtl.pivot.pivotFractionX, 0f)
    }

    @Test fun rowsStartAfterHalfTimeWithTwentyFiveMillisBetweenNeighbours() {
        val timing = AnchoredMenuTiming(350, 8, spatial = true)
        fun at(ms: Int) = ms.toFloat() / timing.totalMillis
        assertEquals(0f, timing.row(at(175), 0), .0001f)
        assertEquals(0f, timing.row(at(200), 1), .0001f)
        assertEquals(timing.row(at(195), 0), timing.row(at(220), 1), .0001f)
        assertEquals(1f, timing.row(1f, 7), 0f)
        assertEquals(1f, timing.panel(1f), 0f)
        assertEquals(0f, timing.row(0f, 0), 0f)
    }

    @Test fun pointerPressWaitsForTheRespectiveRowToFinishRevealing() {
        val timing = AnchoredMenuTiming(350, 8, spatial = true)
        fun at(ms: Int) = ms.toFloat() / timing.totalMillis
        assertFalse(timing.isRowRevealed(at(175), 0))
        assertFalse(timing.isRowRevealed(at(210), 0))
        assertTrue(timing.isRowRevealed(at(246), 0))
        assertFalse(timing.isRowRevealed(at(246), 1))
        assertTrue(timing.isRowRevealed(1f, 7))
    }

    @Test fun rowsAreImmediatelyRevealedWithoutMotion() {
        val timing = AnchoredMenuTiming(150, 8, spatial = false)
        assertEquals(150, timing.totalMillis)
        assertTrue(timing.isRowRevealed(0f, 7))
    }
}
