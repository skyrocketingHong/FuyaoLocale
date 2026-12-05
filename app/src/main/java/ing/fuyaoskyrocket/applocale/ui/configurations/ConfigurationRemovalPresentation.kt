// Ported from skyrocketingHong/FuyaoPhotos at eaf3172, ui/LensProfilesScreen.kt.
// SPDX-License-Identifier: AGPL-3.0-only
package ing.fuyaoskyrocket.applocale.ui.configurations

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ing.fuyaoskyrocket.applocale.model.SavedLocaleConfiguration
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalUserPreferences
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.PhotoMotionTokens
import kotlinx.coroutines.delay

private data class DepartingConfiguration(
    val configuration: SavedLocaleConfiguration,
    val index: Int,
    val deadline: Long,
)

internal class ConfigurationRemovalPresentation(
    val displayed: List<SavedLocaleConfiguration>,
    val removedIds: Set<String>,
    val delete: (String) -> Unit,
    val finish: (String) -> Unit,
)

@Composable
internal fun rememberConfigurationRemovalPresentation(
    configurations: List<SavedLocaleConfiguration>,
    onDelete: (String) -> Unit,
): ConfigurationRemovalPresentation {
    val motion = LocalAppMotionEnabled.current && LocalUserPreferences.current.particleEffects
    var departing by remember { mutableStateOf(emptyList<DepartingConfiguration>()) }
    val currentIds = remember(configurations) { configurations.mapTo(mutableSetOf()) { it.id } }
    val displayed = remember(configurations, departing) {
        configurations.toMutableList().apply {
            departing.sortedBy { it.index }.forEach { item ->
                if (none { it.id == item.configuration.id }) add(item.index.coerceIn(0, size), item.configuration)
            }
        }
    }
    LaunchedEffect(departing, motion) {
        if (!motion) {
            departing = emptyList()
            return@LaunchedEffect
        }
        val deadline = departing.minOfOrNull { it.deadline } ?: return@LaunchedEffect
        delay((deadline - SystemClock.uptimeMillis()).coerceAtLeast(0))
        departing = departing.filter { it.deadline > SystemClock.uptimeMillis() }
    }
    return ConfigurationRemovalPresentation(
        displayed = displayed,
        // A failed repository delete leaves the live row interactive and never starts a dissolve.
        removedIds = departing.mapNotNullTo(mutableSetOf()) { item ->
            item.configuration.id.takeUnless { it in currentIds }
        },
        delete = { id ->
            val index = configurations.indexOfFirst { it.id == id }
            if (index >= 0) {
                if (motion) departing = (departing.filterNot { it.configuration.id == id } +
                    DepartingConfiguration(
                        configurations[index], index,
                        SystemClock.uptimeMillis() + PhotoMotionTokens.dissolveMillis + 120,
                    )).takeLast(3)
                onDelete(id)
            }
        },
        finish = { id -> departing = departing.filterNot { it.configuration.id == id } },
    )
}
