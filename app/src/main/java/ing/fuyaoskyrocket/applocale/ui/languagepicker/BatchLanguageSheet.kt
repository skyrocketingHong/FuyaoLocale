package ing.fuyaoskyrocket.applocale.ui.languagepicker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.ui.screen.pageHiltViewModel as hiltViewModel
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppModalBottomSheet

/**
 * Modal bottom sheet for batch language setting.
 * Uses [LocalePickerViewModel] — the Composable never touches LocaleRepository.
 * Pin/unpin are disabled in batch mode.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchLanguageSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onLocaleSelected: (String?) -> Unit,
    viewModel: LocalePickerViewModel = hiltViewModel(),
) {
    val pickerState by viewModel.uiState.collectPageUiState()
    val displayLocaleTag = LocalConfiguration.current.locales[0].toLanguageTag()

    LaunchedEffect(visible, displayLocaleTag) {
        if (visible) viewModel.refreshDisplayLocale()
    }

    AppModalBottomSheet(
        visible = visible,
        onDismiss = onDismiss,
        title = stringResource(R.string.select_language),
    ) {
        // Round-8 036 return order: IME → clear the query → leave the group
        // (predictive, owned by LanguagePickerContent's transition) → the
        // sheet's own native back-dismiss. This plain handler therefore ONLY
        // clears a non-blank query and never exits the group; the visible gate
        // keeps it silent while the exit animation is still running.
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
            onResetToSystemDefault = { onLocaleSelected(null) },
            onSelectLocale = { onLocaleSelected(it.languageTag) },
        )
    }
}
