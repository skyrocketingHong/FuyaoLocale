package ing.fuyaoskyrocket.applocale.ui.appinfo

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppDropdownItem
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppDropdownMenu
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSearchableTopAppBar
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbol
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppToolbarIconButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppTopAppBar
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.LocalIdentityRoute
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.focusOnRouteEntry

/** Search remains composed so opening it can request focus from the same owner. */
@Composable
fun AppDetailTopBar(
    state: AppInfoUiState,
    searchExpanded: Boolean,
    query: String,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onQueryChange: (String) -> Unit,
    onOpen: () -> Unit,
    onForceStop: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSearchableTopAppBar(
        searchExpanded = searchExpanded,
        query = query,
        onCloseSearch = onCloseSearch,
        onQueryChange = onQueryChange,
        searchLabel = stringResource(R.string.search_languages),
        modifier = modifier,
    ) {
        AppTopAppBar(
            title = stringResource(R.string.app_language),
            modifier = modifier,
            navigationIcon = {
                AppToolbarIconButton(
                    AppSymbol.Back,
                    stringResource(R.string.back),
                    onBack,
                    modifier = Modifier.focusOnRouteEntry(LocalIdentityRoute.current != null),
                )
            },
            actions = {
                AppDetailActions(state.packageName, !state.isLoading, onOpenSearch, onOpen, onForceStop, onSettings)
            },
        )
    }
}

@Composable
private fun AppDetailActions(
    packageName: String,
    enabled: Boolean,
    onOpenSearch: () -> Unit,
    onOpen: () -> Unit,
    onForceStop: () -> Unit,
    onSettings: () -> Unit,
) {
    var menuExpanded by remember(packageName) { mutableStateOf(false) }
    AppToolbarIconButton(
        AppSymbol.Search, stringResource(R.string.search_languages), onOpenSearch, enabled = enabled,
    )
    Box {
        AppToolbarIconButton(
            AppSymbol.Menu, stringResource(R.string.more_actions), { menuExpanded = true }, enabled = enabled,
        )
        AppDropdownMenu(
            expanded = menuExpanded && enabled,
            onDismiss = { menuExpanded = false },
            items = listOf(
                AppDropdownItem(stringResource(R.string.open), onClick = { menuExpanded = false; onOpen() }),
                AppDropdownItem(stringResource(R.string.close), onClick = { menuExpanded = false; onForceStop() }),
                AppDropdownItem(stringResource(R.string.settings), onClick = { menuExpanded = false; onSettings() }),
            ),
        )
    }
}
