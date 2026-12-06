package ing.fuyaoskyrocket.applocale.ui.configurations

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.ui.screen.pageHiltViewModel as hiltViewModel
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppModalBottomSheet
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LanguagePickerWindowContent
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LocalePickerAction
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LocalePickerViewModel

/**
 * The single-app language chooser of a configuration detail (round-8 038).
 *
 * It reuses the shared directory, search, sorting, badges and the predictive
 * group return (036) — never a second catalog or navigation stack, and never
 * a write of its own: choosing only reports the tag back; the configuration
 * edit command and its persistence belong to the coordinator via the caller.
 * Its picker state lives in a KEYED view model instance so it cannot leak
 * query or group state into the batch or system sheets.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfigurationLanguageSheet(
    visible: Boolean,
    packageName: String?,
    selectedLanguageTag: String?,
    onDismiss: () -> Unit,
    onLocaleSelected: (String?) -> Unit,
    viewModel: LocalePickerViewModel = hiltViewModel(key = CONFIGURATION_PICKER_KEY),
) {
    val pickerState by viewModel.uiState.collectPageUiState()

    // A fresh session per sheet OPENING (not per package only): reopening the
    // same package must not restore a leftover query or drilled-in group.
    var openCount by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(visible, packageName) {
        if (visible && packageName != null) {
            openCount++
            viewModel.beginSession("$packageName#$openCount", selectedLanguageTag)
        }
    }

    AppModalBottomSheet(
        visible = visible,
        onDismiss = onDismiss,
        title = stringResource(R.string.select_language),
    ) {
        // Same return order as the batch sheet (036): IME → clear the query →
        // predictive group return inside the shared content → native close.
        val imeVisible = WindowInsets.isImeVisible
        BackHandler(
            enabled = visible && !imeVisible && pickerState.query.isNotBlank(),
        ) {
            viewModel.onAction(LocalePickerAction.QueryChanged(""))
        }
        LanguagePickerWindowContent(
            state = pickerState,
            visible = visible,
            onAction = viewModel::onAction,
            // "Follow system" is an explicit, reversible action here —
            // selecting it reports null and may ADD a managed entry.
            onResetToSystemDefault = { onLocaleSelected(null) },
            onSelectLocale = { onLocaleSelected(it.languageTag) },
        )
    }
}

private const val CONFIGURATION_PICKER_KEY = "configuration_language_picker"
