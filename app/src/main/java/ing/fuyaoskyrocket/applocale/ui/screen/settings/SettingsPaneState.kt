package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The index survives a same-level route replacement. Only the foreground index attaches it. */
internal class SettingsPaneState(val overview: LazyListState) {
    var wide by mutableStateOf(false)
    var keyboardCategory: SettingsCategory? = null
}
