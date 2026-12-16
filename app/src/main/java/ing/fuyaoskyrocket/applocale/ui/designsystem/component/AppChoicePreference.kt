package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AppPreferenceOption<T : Any>(
    val value: T,
    val title: String,
    val summary: String? = null,
    val section: String? = null,
)

/** A setting with a current value and a theme-native single-choice window. */
@Composable
fun <T : Any> AppChoicePreference(
    title: String,
    selected: T,
    options: List<AppPreferenceOption<T>>,
    onSelected: (T, FocusRequester) -> Unit,
    modifier: Modifier = Modifier,
) {
    ing.fuyaoskyrocket.ui.component.FuyaoChoicePreference(title, selected,
        options.map { ing.fuyaoskyrocket.ui.component.AppPreferenceOption(it.value, it.title, it.summary, it.section) },
        onSelected, modifier)
}

internal const val ChoiceSheetOptionContentType = "choice"

internal class ChoiceSheetKeyboardFocus {
    val trigger = FocusRequester()
    var openedWithKeyboard by mutableStateOf(false)
        private set
    private var opening = 0

    fun open(inputMode: InputMode) {
        opening++
        openedWithKeyboard = inputMode == InputMode.Keyboard
    }

    fun close(scope: CoroutineScope, restore: Boolean) {
        val restoreTrigger = restore && openedWithKeyboard
        openedWithKeyboard = false
        if (restoreTrigger) {
            val closedOpening = opening
            scope.launch {
                // A native window may still be disposing in the finish callback.
                withFrameNanos { }
                if (opening == closedOpening) runCatching { trigger.requestFocus() }
            }
        }
    }
}

@Composable
internal fun initialChoiceFocusKey(state: LazyListState, enabled: Boolean): Any? {
    var key by remember(state, enabled) { mutableStateOf<Any?>(null) }
    LaunchedEffect(state, enabled) {
        if (enabled) {
            key = snapshotFlow {
                state.layoutInfo.visibleItemsInfo.firstOrNull {
                    it.contentType == ChoiceSheetOptionContentType
                }?.key
            }.filterNotNull().first()
        }
    }
    return key
}

@Composable
internal fun Modifier.focusChoiceOnOpen(enabled: Boolean): Modifier {
    if (!enabled) return this
    val requester = remember { FocusRequester() }
    LaunchedEffect(requester) {
        withFrameNanos { }
        runCatching { requester.requestFocus() }
    }
    return focusRequester(requester)
}
