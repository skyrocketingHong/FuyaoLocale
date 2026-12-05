package ing.fuyaoskyrocket.applocale.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPageIntro
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPageHeaderInset
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbol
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
    navigateToAbout: () -> Unit,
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
                navigateToAbout = navigateToAbout,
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
                    topBar = { AppPageHeaderInset() },
                    containerColor = AppUiTheme.palette.background,
                ) { innerPadding ->
                    Box(Modifier.fillMaxSize().padding(innerPadding)) { EmptyDetailPane() }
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

@Composable
private fun EmptyDetailPane() {
    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppUiTheme.spacing.contentInset,
                vertical = AppUiTheme.spacing.bodyVerticalPadding),
    ) {
        AppPageIntro(
            title = stringResource(R.string.select_an_app),
            description = stringResource(R.string.select_an_app_description),
            symbol = AppSymbol.Info,
        )
    }
}
