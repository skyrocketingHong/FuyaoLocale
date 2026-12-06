package ing.fuyaoskyrocket.applocale.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import ing.fuyaoskyrocket.applocale.ui.screen.pageHiltViewModel as hiltViewModel
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.model.BatchApplyState
import ing.fuyaoskyrocket.applocale.model.OperationMode
import ing.fuyaoskyrocket.applocale.ui.components.AppFilterBar
import ing.fuyaoskyrocket.applocale.ui.components.AppNavigationDestination
import ing.fuyaoskyrocket.applocale.ui.components.AppResultsList
import ing.fuyaoskyrocket.applocale.ui.components.SystemDialogWarn
import ing.fuyaoskyrocket.applocale.ui.components.rememberSystemLocaleTag
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppAnimatedChromeHeight
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.listBottomReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.listTopReserve
import ing.fuyaoskyrocket.applocale.ui.screen.LocalTopLevelPageActive
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppCircularProgressIndicator
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppHomeTopAppBar
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPageHeading
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppHomePageActions
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppIcon
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPullToRefresh
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSelectionScaffold
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSelectionState
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppText
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppFormSection
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppTextButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.HomeSearchPart
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.homeSearchEndpoint
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.LocalHomeSearchTransition
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.rememberAppSnackbarHostState
import ing.fuyaoskyrocket.applocale.ui.designsystem.readableContentWidth
import ing.fuyaoskyrocket.applocale.ui.languagepicker.BatchLanguageSheet
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollCoordinator
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollToTopConsumer
import ing.fuyaoskyrocket.applocale.ui.screen.tabScrollToTopKeyAction

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel(),
    navigateToAppScreen: (ing.fuyaoskyrocket.applocale.model.AppModel) -> Unit,
    navigateToSystemLanguages: () -> Unit,
    navigateToConfigurations: () -> Unit,
    hasGrantedShizukuPermission: Boolean,
    onRequestShizukuPermission: () -> Unit,
    onOpenShizuku: () -> Unit,
    showBottomNavigation: Boolean = true,
    tabScrollCoordinator: TabScrollCoordinator? = null,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
) {
    val uiState by viewModel.uiState.collectPageUiState()
    val searchTransition = LocalHomeSearchTransition.current
    LaunchedEffect(uiState.isSelectionMode, searchTransition) {
        if (uiState.isSelectionMode) searchTransition?.finish()
    }
    val openSearch = {
        searchTransition?.start(open = true)
        viewModel.openSearch()
    }
    val closeSearch = {
        searchTransition?.start(open = false)
        viewModel.closeSearch()
    }
    val pageActive = LocalTopLevelPageActive.current
    val ctx = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = rememberAppSnackbarHostState()
    val lazyListState = listState
    val placeholderListState = rememberLazyListState()
    val systemLocaleTag = rememberSystemLocaleTag()

    // Round-8 035: a tab double tap only scrolls the current filtered list back
    // to its top — never a refresh, never touching query/filters/selection.
    if (tabScrollCoordinator != null) {
        TabScrollToTopConsumer(
            coordinator = tabScrollCoordinator,
            destination = AppNavigationDestination.Home,
            listState = lazyListState,
        )
    }

    var showBatchSheet by remember { mutableStateOf(false) }
    var showSystemWarning by remember { mutableStateOf(false) }
    // Hands the batch sheet over only after the warning window has closed, so the
    // two windows never overlap.
    var openBatchAfterWarning by remember { mutableStateOf(false) }

    // Exiting selection or closing the search is in-page state, not navigation: the
    // back event is consumed without deforming the page. While a sheet/dialog window
    // or the IME owns the back gesture, this handler stands down so the window goes
    // first (IME dismiss, then the in-page state on the next back).
    val imeVisible = WindowInsets.isImeVisible
    BackHandler(
        enabled = !imeVisible && !showBatchSheet && !showSystemWarning &&
            (uiState.isSelectionMode || uiState.isSearchActive),
    ) {
        when {
            uiState.isSelectionMode -> viewModel.clearSelection()
            else -> closeSearch()
        }
    }

    val listPresentationKey = listOf(
        uiState.query,
        uiState.modifiedOnly,
        uiState.showSystemApps,
        uiState.sortOption,
        uiState.sortAscending,
    ).joinToString(separator = "|")
    var previousListPresentationKey by rememberSaveable {
        mutableStateOf(listPresentationKey)
    }
    LaunchedEffect(listPresentationKey) {
        if (previousListPresentationKey != listPresentationKey) {
            lazyListState.scrollToItem(0)
            previousListPresentationKey = listPresentationKey
        }
    }

    // Snackbar for batch results
    LaunchedEffect(uiState.batchState, pageActive) {
        val batch = uiState.batchState
        if (pageActive && batch is BatchApplyState.Done) {
            val msg = if (batch.result.isAllSuccess) {
                ctx.getString(R.string.batch_success, batch.result.successCount)
            } else {
                ctx.getString(
                    R.string.batch_partial,
                    batch.result.successCount,
                    batch.result.failedPackages.size,
                )
            }
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeBatchResult()
        }
    }

    val selectedApps = remember(uiState.apps, uiState.selectedPackages) {
        uiState.apps.filter { it.packageName in uiState.selectedPackages }
    }
    val hasSystemAppInSelection = selectedApps.any { it.isSystemApp }
    val horizontalPagePadding = AppUiTheme.spacing.contentInset
    val openBatchFlow = {
        if (hasSystemAppInSelection) showSystemWarning = true else showBatchSheet = true
    }
    val serviceAvailable = uiState.operationMode != OperationMode.NONE
    val canRefresh = serviceAvailable && pageActive && !showBatchSheet && !showSystemWarning && !imeVisible
    val refreshLabel = stringResource(R.string.refresh)

    AppSelectionScaffold(
        modifier = Modifier.onPreviewKeyEvent { event ->
            if (canRefresh && event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0 &&
                (event.isCtrlPressed || event.isMetaPressed) && event.key == Key.R
            ) {
                viewModel.refreshApps()
                true
            } else false
        },
        selection = if (uiState.isSelectionMode) AppSelectionState(
            count = uiState.selectedPackages.size,
            applying = uiState.batchState is BatchApplyState.Applying,
            onClose = viewModel::clearSelection,
            onSelectAll = viewModel::selectAllVisible,
            onClear = viewModel::clearSelection,
            onApply = openBatchFlow,
        ) else null,
        topBar = {
            AppHomeTopAppBar(
                searchExpanded = uiState.isSearchExpanded,
                query = uiState.query,
                onCloseSearch = closeSearch,
                onQueryChange = viewModel::onQueryChange,
            )
        },
        snackbarHostState = snackbarHostState,
        containerColor = AppUiTheme.palette.background,
    ) { innerPadding ->
        val listBottomPadding = listBottomReserve(innerPadding.calculateBottomPadding())
        val showDirectory = serviceAvailable && !uiState.isLoading
        val stateContent: (@Composable () -> Unit)? = when {
            uiState.isLoading -> ({ MainLoadingState() })
            !serviceAvailable -> ({
                MainConnectionState(
                    connecting = hasGrantedShizukuPermission,
                    onRequestPermission = onRequestShizukuPermission,
                    onOpenShizuku = onOpenShizuku,
                )
            })
            uiState.visibleApps.isEmpty() -> ({ EmptyState(onClearFilters = viewModel::clearFilters) })
            else -> null
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .then(
                    if (canRefresh) Modifier.semantics {
                        customActions = listOf(CustomAccessibilityAction(refreshLabel) {
                            viewModel.refreshApps()
                            true
                        })
                    } else Modifier,
                )
                .then(
                    if (tabScrollCoordinator != null) {
                        Modifier.tabScrollToTopKeyAction(
                            coordinator = tabScrollCoordinator,
                            destination = AppNavigationDestination.Home,
                        )
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.TopCenter,
        ) {
            AppPullToRefresh(
                isRefreshing = uiState.isRefreshingLocales,
                onRefresh = { if (serviceAvailable) viewModel.refreshApps() },
                modifier = Modifier.fillMaxHeight().readableContentWidth(),
            ) {
                AppResultsList(
                    apps = if (showDirectory) uiState.visibleApps else emptyList(),
                    animateResults = showDirectory,
                    systemLocaleTag = systemLocaleTag,
                    iconLoader = viewModel.appIconLoader,
                    selectedPackages = uiState.selectedPackages,
                    isSelectionMode = uiState.isSelectionMode,
                    onAppClick = { app ->
                        if (uiState.isSelectionMode) {
                            viewModel.toggleSelection(app.packageName)
                        } else {
                            navigateToAppScreen(app)
                        }
                    },
                    onAppLongClick = { app ->
                        if (!uiState.isSelectionMode) {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                        viewModel.toggleSelection(app.packageName)
                    },
                    query = uiState.query,
                    state = if (showDirectory) lazyListState else placeholderListState,
                    header = {
                        Column {
                            AppAnimatedChromeHeight {
                                if (!uiState.isSelectionMode && !uiState.isSearchActive) {
                                    AppPageHeading(
                                        title = stringResource(R.string.navigation_home),
                                        modifier = Modifier
                                            .padding(horizontal = horizontalPagePadding)
                                            .padding(bottom = AppUiTheme.spacing.sectionGap),
                                        titleModifier = Modifier.homeSearchEndpoint(HomeSearchPart.Heading),
                                        trailing = {
                                            AppHomePageActions(
                                                onOpenSearch = openSearch,
                                                onRefresh = viewModel::refreshApps,
                                                refreshEnabled = canRefresh,
                                            )
                                        },
                                    )
                                }
                            }
                            if (showDirectory) {
                                AppFilterBar(
                                    modifiedOnly = uiState.modifiedOnly,
                                    showSystemApps = uiState.showSystemApps,
                                    onToggleSystemApps = viewModel::toggleShowSystemApps,
                                    modifiedCount = uiState.modifiedCount,
                                    appCount = uiState.apps.size,
                                    sortOption = uiState.sortOption,
                                    sortAscending = uiState.sortAscending,
                                    onToggleModifiedOnly = viewModel::toggleModifiedOnly,
                                    onCycleSortOption = viewModel::cycleSortOption,
                                    onSetSort = viewModel::setSort,
                                    horizontalPadding = horizontalPagePadding,
                                )
                            }
                        }
                    },
                    emptyContent = stateContent,
                    contentPadding = PaddingValues(
                        top = listTopReserve(innerPadding.calculateTopPadding()),
                        bottom = listBottomPadding,
                    ),
                )
            }
        }
    }

    // Batch language sheet (always in composition; the wrapper owns its exit).
    BatchLanguageSheet(
        visible = showBatchSheet,
        onDismiss = { showBatchSheet = false },
        onLocaleSelected = { tag ->
            if (showBatchSheet) {
                showBatchSheet = false
                viewModel.applyBatchLocale(tag)
            }
        },
    )

    // System app confirmation for batch (always in composition; the wrapper owns
    // its exit). Confirming only arms the handoff; the sheet opens from the
    // finished callback once the warning window has actually closed.
    SystemDialogWarn(
        visible = showSystemWarning,
        onClickContinue = {
            if (showSystemWarning) {
                openBatchAfterWarning = true
                showSystemWarning = false
            }
        },
        onClickCancel = {
            if (showSystemWarning) {
                openBatchAfterWarning = false
                showSystemWarning = false
            }
        },
        onDismissFinished = {
            if (openBatchAfterWarning) {
                openBatchAfterWarning = false
                showBatchSheet = true
            }
        },
    )
}

@Composable
private fun EmptyState(
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppUiTheme.palette
    Box(
        modifier = modifier.fillMaxWidth().padding(vertical = AppSpacing.xl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // No miuix glyph for the filter-off metaphor; the project vector is
            // drawn by the backend icon control (asset exception, see 012 record).
            AppIcon(
                imageVector = Icons.Outlined.FilterAltOff,
                contentDescription = null,
                tint = palette.muted,
                modifier = Modifier.padding(bottom = AppSpacing.lg),
            )
            AppText(
                text = stringResource(R.string.no_results),
                style = AppUiTheme.textStyles.itemTitle,
                textAlign = TextAlign.Center,
            )
            AppText(
                text = stringResource(R.string.no_results_description),
                style = AppUiTheme.textStyles.body,
                color = palette.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(
                    horizontal = AppSpacing.xl,
                    vertical = AppSpacing.sm,
                ),
            )
            AppTextButton(
                text = stringResource(R.string.clear_filters),
                onClick = onClearFilters,
            )
        }
    }
}

@Composable
private fun MainLoadingState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        AppCircularProgressIndicator()
        AppText(stringResource(R.string.loading), style = AppUiTheme.textStyles.body,
            color = AppUiTheme.palette.muted)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainConnectionState(
    connecting: Boolean,
    onRequestPermission: () -> Unit,
    onOpenShizuku: () -> Unit,
) {
    AppFormSection {
        if (connecting) AppCircularProgressIndicator()
        AppText(
            text = stringResource(if (connecting) R.string.connecting_to_shizuku else R.string.permissions_required),
            style = AppUiTheme.textStyles.itemTitle,
        )
        AppText(
            text = stringResource(if (connecting) R.string.connecting_to_shizuku_description else R.string.shizuku_required),
            style = AppUiTheme.textStyles.body,
            color = AppUiTheme.palette.muted,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            if (!connecting) {
                AppButton(stringResource(R.string.request_shizuku_permission), onClick = onRequestPermission)
            }
            AppTextButton(stringResource(R.string.open_shizuku), onClick = onOpenShizuku)
        }
    }
}
