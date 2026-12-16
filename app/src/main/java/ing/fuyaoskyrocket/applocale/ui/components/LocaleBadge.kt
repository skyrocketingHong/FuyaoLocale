package ing.fuyaoskyrocket.applocale.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalUserPreferences
import ing.fuyaoskyrocket.ui.component.FuyaoLocaleBadge

/**
 * Shared language/region marker for locale lists.
 *
 * Directory rows show the complete language subtag (including three-letter ISO codes).
 * Locale variants prefer a regional flag and fall back to region, script, or language letters.
 */
@Composable
fun LocaleBadge(
    languageTag: String,
    preferRegion: Boolean,
    modifier: Modifier = Modifier,
) {
    FuyaoLocaleBadge(languageTag, preferRegion, LocalUserPreferences.current.showRegionFlags, modifier)
}
