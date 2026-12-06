package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.service.LocaleGuardStatus
import ing.fuyaoskyrocket.applocale.ui.designsystem.animateLayoutSize
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppBooleanPreference
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPreferenceCategory
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSettingsRow
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState
import ing.fuyaoskyrocket.applocale.ui.screen.pageHiltViewModel

@Composable
internal fun LocaleGuardPreference(showHeading: Boolean = true, viewModel: LocaleGuardViewModel = pageHiltViewModel()) {
    val preferences by viewModel.preferences.collectPageUiState()
    val status by viewModel.status.collectPageUiState()
    val changing by viewModel.isChanging.collectPageUiState()
    if (showHeading) AppPreferenceCategory(stringResource(R.string.locale_guard_title))
    AppBooleanPreference(
        title = stringResource(R.string.locale_guard_enabled),
        summary = stringResource(R.string.locale_guard_summary),
        checked = preferences.enabled,
        enabled = !changing,
        onChange = viewModel::setEnabled,
    )
    val statusText = when {
        preferences.pendingDisable -> stringResource(R.string.locale_guard_stop_pending)
        preferences.pendingSelections.isNotEmpty() -> stringResource(
            R.string.locale_guard_unfinished, preferences.pendingSelections.sorted().joinToString(", "),
        )
        preferences.persistenceFailed -> stringResource(R.string.locale_guard_attention)
        status == LocaleGuardStatus.NeedsAttention -> stringResource(R.string.locale_guard_attention)
        !preferences.enabled -> stringResource(R.string.locale_guard_stopped)
        else -> when (status) {
            LocaleGuardStatus.Stopped, LocaleGuardStatus.WaitingForAuthorization -> stringResource(R.string.locale_guard_waiting)
            LocaleGuardStatus.Starting -> stringResource(R.string.locale_guard_starting)
            LocaleGuardStatus.Monitoring -> stringResource(R.string.locale_guard_monitoring, preferences.targets.size)
            LocaleGuardStatus.NeedsAttention -> stringResource(R.string.locale_guard_attention)
        }
    }
    AppSettingsRow(
        title = statusText,
        modifier = Modifier.animateLayoutSize().semantics { liveRegion = LiveRegionMode.Polite },
        summary = if (preferences.targets.isEmpty()) {
            stringResource(R.string.locale_guard_no_targets)
        } else {
            stringResource(R.string.locale_guard_scope)
        },
        titleMaxLines = Int.MAX_VALUE,
        summaryMaxLines = Int.MAX_VALUE,
    )
    AppSettingsRow(
        title = stringResource(R.string.locale_guard_connect_root),
        summary = stringResource(R.string.locale_guard_connect_root_summary),
        titleMaxLines = Int.MAX_VALUE,
        summaryMaxLines = Int.MAX_VALUE,
        onClick = viewModel::connectRoot,
    )
}
