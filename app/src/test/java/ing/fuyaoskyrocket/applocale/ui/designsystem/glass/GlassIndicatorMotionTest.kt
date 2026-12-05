package ing.fuyaoskyrocket.applocale.ui.designsystem.glass

import org.junit.Assert.assertEquals
import org.junit.Test

class GlassIndicatorMotionTest {
    @Test fun releasedPreviewStartsAtTheFingerAndMeetsThePagerInBothDirections() {
        assertEquals(2.8f, glassReleasePosition(2.8f, 1f, 1f, 3), 0.0001f)
        assertEquals(2.9f, glassReleasePosition(2.8f, 1f, 2f, 3), 0.0001f)
        assertEquals(3f, glassReleasePosition(2.8f, 1f, 3f, 3), 0.0001f)
        assertEquals(0.2f, glassReleasePosition(0.4f, 3f, 1.5f, 0), 0.0001f)
        assertEquals(0f, glassReleasePosition(0.4f, 3f, -0.1f, 0), 0.0001f)
    }

    @Test fun firstAndLastPillsAlignWithinInsetsAtFractionalDensities() {
        val available = 307f
        val measuredPill = 61f
        assertEquals(0f, glassTabOffset(0f, available, 5), 0f)
        assertEquals(available, glassTabOffset(4f, available, 5) + measuredPill, 0f)
        assertEquals((available - measuredPill) / 2f, glassTabOffset(2f, available, 5), 0f)
    }

    @Test fun indicatorRestoresItsSizeAtEveryTabAndStretchesReversiblyBetweenTabs() {
        for (page in 0..4) assertEquals(0f, glassIndicatorStretch(page.toFloat()), 0f)
        assertEquals(1f, glassIndicatorStretch(2.5f), 0f)
        assertEquals(glassIndicatorStretch(1.25f), glassIndicatorStretch(1.75f), 0f)
    }
}
