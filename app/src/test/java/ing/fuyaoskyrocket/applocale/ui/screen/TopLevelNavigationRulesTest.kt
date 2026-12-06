package ing.fuyaoskyrocket.applocale.ui.screen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TopLevelNavigationRulesTest {
    @Test fun launchPreferenceRestoresOnlyAValidMainPage() {
        assertEquals(Destinations.SETTINGS, restoredTopLevelRoute(true, Destinations.SETTINGS))
        assertEquals(Destinations.HOME, restoredTopLevelRoute(false, Destinations.SETTINGS))
        assertEquals(Destinations.HOME, restoredTopLevelRoute(true, "configuration_detail/123"))
        assertEquals(Destinations.HOME, restoredTopLevelRoute(true, "unknown"))
    }

    @Test fun legacyAboutRestoresToSettingsWithoutChangingExistingPagerIndices() {
        assertEquals(
            listOf(Destinations.HOME, Destinations.SYSTEM_LANGUAGES, Destinations.CONFIGURATIONS, Destinations.SETTINGS),
            topLevelRoutes,
        )
        assertEquals(Destinations.SETTINGS, restoredTopLevelRoute(true, Destinations.ABOUT))
        assertEquals(Destinations.HOME, restoredTopLevelRoute(false, Destinations.ABOUT))
        assertEquals(Destinations.SETTINGS, topLevelRoutes[topLevelPageIndex(4)])
        assertEquals(listOf(0, 1, 2, 3), (0..3).map(::topLevelPageIndex))
    }

    @Test fun wideSettingsOnlyAnimatesThePaneForRelatedDestinations() {
        val category = "${Destinations.SETTINGS_CATEGORY}/{category}"
        assertTrue(isSettingsPaneTransition(true, Destinations.HOME, category, Destinations.SETTINGS))
        assertTrue(isSettingsPaneTransition(true, category, Destinations.HOME, Destinations.SETTINGS))
        assertTrue(isSettingsPaneTransition(true, category, category, Destinations.SETTINGS))
        assertFalse(isSettingsPaneTransition(false, category, category, Destinations.SETTINGS))
        assertFalse(isSettingsPaneTransition(true, Destinations.HOME, category, Destinations.ABOUT))
        assertFalse(isSettingsPaneTransition(true, category, Destinations.APP_INFO, Destinations.SETTINGS))
        assertFalse(isSettingsPaneTransition(true, Destinations.HOME, Destinations.HOME, Destinations.SETTINGS))
    }
}
