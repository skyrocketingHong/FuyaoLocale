package ing.fuyaoskyrocket.applocale.ui.main

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.ui.screen.pageHiltViewModel as hiltViewModel
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.appinfo.AppInfoScreen
import androidx.compose.runtime.key
import ing.fuyaoskyrocket.applocale.ui.appinfo.AppInfoViewModel
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppListDetailLayout
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppScaffold

/**
 * Canonical list-detail layout for expanded window widths.
 * Left: app list (uses [MainScreen] with internal selection state).
 * Right: app detail content or empty state.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LargeHomeScreen(
    navigateToSystemLanguages: () -> Unit,
    navigateToConfigurations: () -> Unit,
    hasGrantedShizukuPermission: Boolean,
    onRequestShizukuPermission: () -> Unit,
    onOpenShizuku: () -> Unit,
    selectedApp: String?,
    onSelectApp: (String) -> Unit,
    onCloseApp: () -> Unit,
    mainListState: androidx.compose.foundation.lazy.LazyListState,
    tabScrollCoordinator: ing.fuyaoskyrocket.applocale.ui.screen.TabScrollCoordinator,
    mainViewModel: MainViewModel = hiltViewModel(),
    detailViewModel: AppInfoViewModel = hiltViewModel(),
) {
    val mainUiState by mainViewModel.uiState.collectPageUiState()

    AppListDetailLayout(contextual = mainUiState.isSelectionMode, list = {
            MainScreen(
                viewModel = mainViewModel,
                navigateToAppScreen = { onSelectApp(it.packageName) },
                listState = mainListState,
                tabScrollCoordinator = tabScrollCoordinator,
                navigateToSystemLanguages = navigateToSystemLanguages,
                navigateToConfigurations = navigateToConfigurations,
                hasGrantedShizukuPermission = hasGrantedShizukuPermission,
                onRequestShizukuPermission = onRequestShizukuPermission,
                onOpenShizuku = onOpenShizuku,
                showBottomNavigation = false,
            )
    }, detail = {
            val appId = selectedApp
            if (appId == null) {
                AppScaffold(
                    topLevelNavigation = true,
                    topBar = { ing.fuyaoskyrocket.ui.component.FuyaoTopAppBar(stringResource(R.string.select_an_app_description)) },
                    containerColor = AppUiTheme.palette.background,
                ) { innerPadding ->
                    ing.fuyaoskyrocket.ui.component.FuyaoPage(padding = innerPadding) {}
                }
            } else {
                key(appId) {
                    AppInfoScreen(
                        appId = appId,
                        navigateBack = onCloseApp,
                        viewModel = detailViewModel,
                        backEnabled = !mainUiState.isSelectionMode && !mainUiState.isSearchActive,
                        interceptNavigationBack = true,
                    )
                }
            }
    })
}
