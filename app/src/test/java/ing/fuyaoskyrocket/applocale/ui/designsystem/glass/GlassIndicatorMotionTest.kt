package ing.fuyaoskyrocket.applocale.ui.designsystem.glass

import ing.fuyaoskyrocket.ui.dockPosition
import ing.fuyaoskyrocket.ui.navigationCapabilities
import ing.fuyaoskyrocket.ui.Appearance
import ing.fuyaoskyrocket.ui.NavigationForm
import org.junit.Assert.assertEquals
import org.junit.Test

/** The library tests release/cancel physics. Exercise the host geometry and sampling boundary here. */
class GlassIndicatorMotionTest {
    @Test fun swipeAndReversedSwipeHaveSymmetricPositions() {
        for (pixel in 0..307) {
            val ltr = dockPosition(pixel.toFloat(), 307f, 4, false)
            val rtl = dockPosition(pixel.toFloat(), 307f, 4, true)
            assertEquals(3f, ltr + rtl, .0001f)
        }
    }

    @Test fun firstAndLastPillsAlignWithinInsetsAtFractionalDensities() {
        val available = 307f
        for (page in 0..3) {
            val center = (page + .5f) * available / 4
            assertEquals(page.toFloat(), dockPosition(center, available, 4, false), .0001f)
        }
    }

    @Test fun sharedDockOnlyAppearsForSafeCompactRootPages() {
        val look = Appearance(glass = true)
        fun form(active: Boolean = true, rail: Boolean = false, safe: Boolean = true) =
            navigationCapabilities(look, active, rail, true, safe, true, true).form
        assertEquals(NavigationForm.Glass, form())
        assertEquals(NavigationForm.Bar, form(safe = false))
        assertEquals(NavigationForm.Hidden, form(active = false))
        assertEquals(NavigationForm.Rail, form(rail = true))
    }
}
