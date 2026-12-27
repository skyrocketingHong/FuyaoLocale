package ing.fuyaoskyrocket.applocale.ui.configurations

import ing.fuyaoskyrocket.ui.component.deleteRow
import ing.fuyaoskyrocket.ui.component.deleteViewport
import ing.fuyaoskyrocket.ui.component.rememberDeleteEffects
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppListRow
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppDropdownItem
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppDropdownMenu
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppOutlinedButton
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ing.fuyaoskyrocket.ui.component.FuyaoScrollEdge
import ing.fuyaoskyrocket.ui.component.FuyaoTopAppBar
import ing.fuyaoskyrocket.ui.app.NavigationTitleSource
import ing.fuyaoskyrocket.ui.app.linkTitle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.ui.screen.pageHiltViewModel as hiltViewModel
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.model.ConfigurationEditCommand
import ing.fuyaoskyrocket.applocale.model.SavedLocaleConfiguration
import ing.fuyaoskyrocket.applocale.ui.components.AppNavigationDestination
import ing.fuyaoskyrocket.ui.component.DeleteEffects
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppLayout
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.ui.animateLayoutSize
import ing.fuyaoskyrocket.applocale.ui.designsystem.listBottomReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.listTopReserve
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollCoordinator
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollToTopConsumer
import ing.fuyaoskyrocket.applocale.ui.screen.tabScrollToTopKeyAction
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppIcon
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppIconButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppScaffold
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSnackbarHost
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppTextButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbol
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbolIcon
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppText
import ing.fuyaoskyrocket.ui.component.animateListRow
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.rememberAppSnackbarHostState
import ing.fuyaoskyrocket.applocale.ui.designsystem.readableContentWidth
import ing.fuyaoskyrocket.applocale.ui.designsystem.wideContentWidth
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Saved locale presets. Compact layouts open a dedicated difference screen;
 * expanded layouts keep the preset list and the difference detail side by side.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfigurationsScreen(
    navigateToHome: () -> Unit,
    navigateToSystemLanguages: () -> Unit,
    onOpenConfiguration: (String) -> Unit,
    showBottomNavigation: Boolean,
    useWideLayout: Boolean,
    viewModel: ConfigurationsViewModel = hiltViewModel(),
    tabScrollCoordinator: TabScrollCoordinator? = null,
) {
    val uiState by viewModel.uiState.collectPageUiState()
    val context = LocalContext.current
    val snackbarHostState = rememberAppSnackbarHostState()
    val draftExit = ConfigurationDraftExitHandler(viewModel)
    val requestExit = draftExit.requestExit
    val removals = rememberDeleteEffects(uiState.configurations.map { it.id })
    val delete: (String) -> Unit = { id ->
        val confirmed = {
            removals.capture(id)
            viewModel.delete(id)
        }
        if (id == uiState.selectedConfigurationId) requestExit(confirmed) else confirmed()
    }
    val latestDraftExit by rememberUpdatedState(draftExit)
    val showInlineDetail = !useWideLayout && uiState.selectedConfigurationId != null
    // Round-8 038: the wide pane's single-app chooser and the package anchor
    // kept across an auto-saved derived configuration.
    var editingPackage by remember { mutableStateOf<String?>(null) }
    var detailAnchorPackage by remember { mutableStateOf<String?>(null) }
    // One list state for whichever configuration list is currently shown
    // (round-8 035): the compact route and the wide master pane are never both
    // mounted, so only the visible layout ever consumes scroll requests.
    val configurationsListState = rememberLazyListState()
    val detailStateHolder = rememberSaveableStateHolder()
    val latestUiState by rememberUpdatedState(uiState)
    // Move one detail subtree between panes; each configuration keeps its own
    // saved filter, search, expansion and list position when selection changes.
    val detailContent = remember(viewModel) {
        movableContentOf<PaddingValues> { detailPadding ->
            val state = latestUiState
            val selectedId = state.selectedConfigurationId
            val configuration = state.draftConfiguration?.takeIf { it.id == selectedId }
                ?: state.configurations.firstOrNull { it.id == selectedId }
            val content: @Composable () -> Unit = {
                SavedConfigurationDetailContent(
                    configuration = configuration,
                    detailRows = state.detailRows,
                    isComparing = state.isComparing,
                    comparisonFailed = state.comparisonFailed,
                    isApplying = selectedId != null && state.applyingConfigurationId == selectedId,
                    iconLoader = viewModel.appIconLoader,
                    onApply = { selectedId?.let(viewModel::apply) },
                    onRefresh = viewModel::refreshSelectedComparison,
                    onSaveDraft = { selectedId?.let { viewModel.saveDraft(it) } },
                    onRemoveEntry = { packageName ->
                        selectedId?.let { viewModel.removeDraftEntry(it, packageName) }
                    },
                    isDraftDirty = state.isDraftDirty,
                    isSavingDraft = state.isSavingDraft,
                    onEditApp = { editingPackage = it },
                    editingPackageName = state.editingPackageName,
                    editBusy = state.isEditBusy,
                    anchorPackage = detailAnchorPackage,
                    onAnchorConsumed = { detailAnchorPackage = null },
                    contentPadding = detailPadding,
                    onNavigateBack = if (selectedId == null) null else ({ latestDraftExit.requestExit(viewModel::clearSelection) }),
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (selectedId == null) {
                content()
            } else {
                detailStateHolder.SaveableStateProvider(selectedId, content)
            }
        }
    }
    if (tabScrollCoordinator != null) {
        TabScrollToTopConsumer(
            coordinator = tabScrollCoordinator,
            destination = AppNavigationDestination.Configurations,
            listState = configurationsListState,
        )
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let(viewModel::importConfiguration) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
        onResult = viewModel::completeExport,
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
        launch {
            viewModel.exportRequests.collect { fileName -> exportLauncher.launch(fileName) }
        }
        viewModel.events.collect { event ->
            if (event is ConfigurationsEvent.DraftSaved &&
                event.sourceConfigurationId == viewModel.uiState.value.selectedConfigurationId
            ) {
                if (!latestDraftExit.handleSaved(event)) {
                    viewModel.selectConfiguration(event.newConfigurationId)
                }
            }
            snackbarHostState.showSnackbar(context.configurationEventMessage(event))
            // The ViewModel has already switched the selection to the derived
            // configuration; the anchor keeps the edited row's scroll position.
            if (event is ConfigurationsEvent.EditCompleted && event.newConfigurationId != null) {
                detailAnchorPackage = event.packageName
            }
        }
        }
    }

    val openImportPicker = {
        requestExit { importLauncher.launch(arrayOf("application/json", "text/*")) }
    }
    val exportConfiguration: (SavedLocaleConfiguration) -> Unit = { configuration ->
        viewModel.exportConfiguration(configuration.id, configuration.exportFileName())
    }

    // Wide-screen selection is in-page state: back clears it without page motion.
    // The IME goes first; compact layouts navigate via the NavHost route instead.
    val imeVisible = WindowInsets.isImeVisible
    BackHandler(
        enabled = uiState.selectedConfigurationId != null && !imeVisible,
        onBack = { requestExit(viewModel::clearSelection) },
    )

    val pageActions: @Composable () -> Unit = {
        ConfigurationPageActions(
            isSaving = uiState.isSaving,
            isImporting = uiState.isImporting,
            onSave = viewModel::saveCurrentChanges,
            onImport = openImportPicker,
        )
    }
    AppScaffold(
        topLevelNavigation = true,
        topBar = { FuyaoTopAppBar(stringResource(R.string.configurations)) },
        bottomBar = {
            // The navigation dock is owned by AppChromeHost.
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = AppUiTheme.palette.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (tabScrollCoordinator != null) {
                        Modifier.tabScrollToTopKeyAction(
                            coordinator = tabScrollCoordinator,
                            destination = AppNavigationDestination.Configurations,
                        )
                    } else {
                        Modifier
                    },
                ),
        ) {
            if (useWideLayout) {
                WideConfigurationsContent(
                    uiState = uiState,
                    pageActions = pageActions,
                    listState = configurationsListState,
                    detailContent = detailContent,
                    onSelect = { id ->
                        if (id == uiState.selectedConfigurationId) Unit
                        else requestExit { viewModel.selectConfiguration(id) }
                    },
                    removals = removals,
                    onDelete = delete,
                    onExport = exportConfiguration,
                    onRetryPendingSave = viewModel::retryPendingSave,
                    onRecheckPendingEdit = viewModel::recheckPendingEdit,
                    onDiscardPendingEdit = viewModel::discardPendingEdit,
                    insets = innerPadding,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (showInlineDetail) {
                detailContent(innerPadding)
            } else {
                CompactConfigurationsContent(
                    configurations = uiState.configurations,
                    pageActions = pageActions,
                    pendingEdit = uiState.pendingEdit,
                    pendingEditOutcomeUnknown = uiState.pendingEditOutcomeUnknown,
                    onRetryPendingSave = viewModel::retryPendingSave,
                    onRecheckPendingEdit = viewModel::recheckPendingEdit,
                    onDiscardPendingEdit = viewModel::discardPendingEdit,
                    deleteEnabled = !uiState.isEditBusy,
                    listState = configurationsListState,
                    onOpen = { id -> requestExit { onOpenConfiguration(id) } },
                    removals = removals,
                    onDelete = delete,
                    onExport = exportConfiguration,
                    modifier = Modifier
                        .fillMaxSize()
                        .consumeWindowInsets(innerPadding),
                    contentPadding = PaddingValues(
                        top = listTopReserve(innerPadding.calculateTopPadding()),
                        bottom = listBottomReserve(innerPadding.calculateBottomPadding()),
                    ),
                )
            }
        }
    }

    // The wide pane's single-app chooser (round-8 038), same contract as the
    // phone detail's sheet.
    ConfigurationLanguageSheet(
        visible = editingPackage != null,
        packageName = editingPackage,
        selectedLanguageTag = uiState.detailRows
            ?.firstOrNull { it.packageName == editingPackage }
            ?.let { row -> if (row.isManaged) row.savedLocaleTag else row.currentLocaleTag },
        onDismiss = { editingPackage = null },
        onLocaleSelected = { tag ->
            val packageName = editingPackage
            val sourceId = uiState.selectedConfigurationId
            if (packageName != null && sourceId != null) {
                editingPackage = null
                viewModel.editDraft(
                    sourceConfigurationId = sourceId,
                    packageName = packageName,
                    targetLocaleTag = tag,
                )
            }
        },
    )
}

@Composable
private fun CompactConfigurationsContent(
    configurations: List<SavedLocaleConfiguration>,
    pageActions: @Composable () -> Unit,
    pendingEdit: ConfigurationEditCommand?,
    pendingEditOutcomeUnknown: Boolean,
    onRetryPendingSave: () -> Unit,
    onRecheckPendingEdit: () -> Unit,
    onDiscardPendingEdit: () -> Unit,
    deleteEnabled: Boolean,
    listState: LazyListState,
    onOpen: (String) -> Unit,
    removals: DeleteEffects,
    onDelete: (String) -> Unit,
    onExport: (SavedLocaleConfiguration) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val rowInset = AppUiTheme.spacing.rowOuterInset
    val contentInset = AppUiTheme.spacing.contentInset

    // Round-8 037: the host list keeps NO horizontal inset — rows frame
    // themselves with the shared 4dp outer margin (16dp foreground, selected
    // background 4dp from the frame edge), and the empty state uses the 16dp
    // content frame.
    LazyColumn(
        state = listState,
        modifier = modifier.FuyaoScrollEdge(contentPadding.calculateTopPadding(), listState).deleteViewport(removals),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(AppUiTheme.spacing.listGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "configuration_intro", contentType = "intro") {
            Column(Modifier.readableContentWidth().padding(horizontal = contentInset)) {
                ConfigurationPageHeading(Modifier, pageActions)
                PendingEditBannerSlot(
                    visible = pendingEdit != null,
                    outcomeUnknown = pendingEditOutcomeUnknown,
                    onRetrySave = onRetryPendingSave,
                    onRecheck = onRecheckPendingEdit,
                    onDiscard = onDiscardPendingEdit,
                    bannerModifier = Modifier.padding(top = AppUiTheme.spacing.listGap),
                )
            }
        }
        configurationListItems(
            configurations = configurations,
            selectedConfigurationId = null,
            onOpen = onOpen,
            removals = removals,
            onDelete = onDelete,
            onExport = onExport,
            deleteEnabled = deleteEnabled,
            rowModifier = Modifier.readableContentWidth()
                .padding(horizontal = rowInset),
            emptyStateModifier = Modifier.readableContentWidth()
                .padding(horizontal = contentInset),
        )
    }
}

@Composable
private fun WideConfigurationsContent(
    insets: PaddingValues,
    uiState: ConfigurationsUiState,
    pageActions: @Composable () -> Unit,
    listState: LazyListState,
    detailContent: @Composable (PaddingValues) -> Unit,
    onSelect: (String) -> Unit,
    removals: DeleteEffects,
    onDelete: (String) -> Unit,
    onExport: (SavedLocaleConfiguration) -> Unit,
    onRetryPendingSave: () -> Unit,
    onRecheckPendingEdit: () -> Unit,
    onDiscardPendingEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val direction = androidx.compose.ui.platform.LocalLayoutDirection.current
    val vertical = PaddingValues(top = insets.calculateTopPadding(), bottom = insets.calculateBottomPadding())
    Box(
        modifier = modifier.padding(start = insets.calculateStartPadding(direction), end = insets.calculateEndPadding(direction)),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Round-8 037: no rounded card shells around the panes — a plain row,
        // one quiet vertical divider, and each pane framing its own content
        // (16dp foreground / 4dp selected-background edge). The row itself
        // contributes no horizontal padding.
        Row(
            modifier = Modifier
                .wideContentWidth()
                .fillMaxHeight()
                .padding(horizontal = AppUiTheme.spacing.paneOuterInset),
            horizontalArrangement = Arrangement.spacedBy(AppUiTheme.spacing.paneGap),
        ) {
            Column(
                modifier = Modifier
                    .width(AppLayout.listPaneWidth)
                    .fillMaxHeight(),
            ) {
                ConfigurationList(
                    configurations = uiState.configurations,
                    contentPadding = vertical,
                    pageActions = {
                        Column {
                            PendingEditBannerSlot(
                                visible = uiState.pendingEdit != null,
                                outcomeUnknown = uiState.pendingEditOutcomeUnknown,
                                onRetrySave = onRetryPendingSave,
                                onRecheck = onRecheckPendingEdit,
                                onDiscard = onDiscardPendingEdit,
                                bannerModifier = Modifier.padding(
                                    horizontal = AppLayout.contentFrameMargin,
                                    vertical = AppSpacing.sm,
                                ),
                            )
                            pageActions()
                        }
                    },
                    listState = listState,
                    selectedConfigurationId = uiState.selectedConfigurationId,
                    onOpen = onSelect,
                    removals = removals,
                    onDelete = onDelete,
                    onExport = onExport,
                    deleteEnabled = !uiState.isEditBusy,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(AppUiTheme.palette.divider),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                detailContent(vertical)
            }
        }
    }
}

private fun LazyListScope.configurationListItems(
    configurations: List<SavedLocaleConfiguration>,
    selectedConfigurationId: String?,
    onOpen: (String) -> Unit,
    removals: DeleteEffects,
    onDelete: (String) -> Unit,
    onExport: (SavedLocaleConfiguration) -> Unit,
    deleteEnabled: Boolean,
    rowModifier: Modifier = Modifier,
    emptyStateModifier: Modifier = Modifier,
) {
    if (configurations.isEmpty()) {
        // The empty state frames itself on the 16dp content edge, never on the
        // 4dp row margin.
        item(key = "empty") {
            EmptyConfigurationsState(modifier = emptyStateModifier)
        }
    } else {
        items(configurations, key = { it.id }, contentType = { "configuration" }) { configuration ->
            Box(animateListRow(move = !removals.removing, fadeOut = !removals.removing)) {
                ConfigurationListItem(
                    configuration = configuration,
                    isSelected = selectedConfigurationId == configuration.id,
                    onOpen = { onOpen(configuration.id) },
                    onDelete = { onDelete(configuration.id) },
                    onExport = { onExport(configuration) },
                    deleteEnabled = deleteEnabled,
                    modifier = rowModifier.deleteRow(removals, configuration.id),
                )
            }
        }
    }
}

@Composable
private fun ConfigurationList(
    contentPadding: PaddingValues,
    configurations: List<SavedLocaleConfiguration>,
    pageActions: @Composable () -> Unit,
    listState: LazyListState,
    selectedConfigurationId: String?,
    onOpen: (String) -> Unit,
    removals: DeleteEffects,
    onDelete: (String) -> Unit,
    onExport: (SavedLocaleConfiguration) -> Unit,
    deleteEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val rowInset = AppUiTheme.spacing.rowOuterInset
    val contentInset = AppUiTheme.spacing.contentInset

    // Round-8 037: the 320dp pane keeps the rows full-width with their own 4dp
    // outer margin — no 840dp box inside a constrained pane, no host inset.
    LazyColumn(
        state = listState,
        modifier = modifier.FuyaoScrollEdge(contentPadding.calculateTopPadding(), listState).deleteViewport(removals),
        contentPadding = PaddingValues(top = listTopReserve(contentPadding.calculateTopPadding()),
            bottom = listBottomReserve(contentPadding.calculateBottomPadding())),
        verticalArrangement = Arrangement.spacedBy(AppUiTheme.spacing.listGap),
    ) {
        item(key = "configuration_intro", contentType = "intro") {
            ConfigurationPageHeading(Modifier.fillMaxWidth().padding(horizontal = contentInset), pageActions)
        }
        configurationListItems(
            configurations = configurations,
            selectedConfigurationId = selectedConfigurationId,
            onOpen = onOpen,
            removals = removals,
            onDelete = onDelete,
            onExport = onExport,
            deleteEnabled = deleteEnabled,
            rowModifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = rowInset),
            emptyStateModifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = contentInset),
        )
    }
}

@Composable
private fun ConfigurationPageHeading(modifier: Modifier, actions: @Composable () -> Unit) {
    Box(modifier.padding(bottom = (AppUiTheme.spacing.sectionGap - AppUiTheme.spacing.listGap).coerceAtLeast(0.dp))) {
        actions()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfigurationPageActions(
    isSaving: Boolean,
    isImporting: Boolean,
    onSave: () -> Unit,
    onImport: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        AppButton(
            text = stringResource(R.string.save_current_changes),
            onClick = onSave,
            enabled = !isSaving && !isImporting,
            modifier = Modifier.heightIn(min = 48.dp),
            busyLabel = if (isSaving) stringResource(R.string.configuration_saving) else null,
        )
        AppOutlinedButton(
            text = stringResource(R.string.import_configuration),
            onClick = onImport,
            enabled = !isSaving && !isImporting,
            modifier = Modifier.heightIn(min = 48.dp),
            busyLabel = if (isImporting) stringResource(R.string.configuration_importing) else null,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConfigurationListItem(
    configuration: SavedLocaleConfiguration,
    isSelected: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onExport: () -> Unit,
    deleteEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val formattedDate = remember(configuration.createdAt) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(configuration.createdAt))
    }
    NavigationTitleSource(onOpen) { open ->
        AppListRow(
            title = stringResource(R.string.configuration_saved_at, formattedDate),
            subtitle = stringResource(R.string.configuration_app_count, configuration.appCount),
            titleModifier = Modifier.linkTitle(),
            selected = isSelected, onClick = open, onLongClick = onExport, modifier = modifier,
            trailing = {
                Box {
                    var expanded by remember { mutableStateOf(false) }
                    AppIconButton(onClick = { expanded = true }, modifier = Modifier.size(48.dp)) {
                        AppSymbolIcon(AppSymbol.Menu, stringResource(R.string.more_actions), modifier = Modifier.size(24.dp))
                    }
                    AppDropdownMenu(
                        expanded = expanded,
                        onDismiss = { expanded = false },
                        items = listOf(
                            AppDropdownItem(text = stringResource(R.string.export_configuration)) {
                                expanded = false
                                onExport()
                            },
                            AppDropdownItem(text = stringResource(R.string.delete_configuration), enabled = deleteEnabled) {
                                expanded = false
                                onDelete()
                            },
                        ),
                    )
                }
            },
        )
    }
}

private fun SavedLocaleConfiguration.exportFileName(): String {
    val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US)
        .format(Date(createdAt))
    return "FuyaoLocale-$timestamp.json"
}

@Composable
private fun EmptyConfigurationsState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = AppSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        // Bookmark motif keeps its project vector (asset exception).
        AppIcon(
            imageVector = Icons.Outlined.Bookmarks,
            contentDescription = null,
            tint = AppUiTheme.palette.muted,
            modifier = Modifier.size(AppSpacing.xl),
        )
        AppText(
            text = stringResource(R.string.no_saved_configurations),
            style = AppUiTheme.textStyles.itemTitle,
        )
        AppText(
            text = stringResource(R.string.no_saved_configurations_description),
            style = AppUiTheme.textStyles.body,
            color = AppUiTheme.palette.muted,
        )
    }
}

@Composable
private fun PendingEditBannerSlot(
    visible: Boolean,
    outcomeUnknown: Boolean,
    onRetrySave: () -> Unit,
    onRecheck: () -> Unit,
    onDiscard: () -> Unit,
    bannerModifier: Modifier,
) {
    Box(Modifier.fillMaxWidth().animateLayoutSize()) {
        if (visible) {
            PendingEditBanner(outcomeUnknown, onRetrySave, onRecheck, onDiscard, bannerModifier)
        }
    }
}

/**
 * The unresolved-edit banner (round-8 038): a save that can be retried
 * WITHOUT another Binder call, or an unclear outcome that can only be
 * rechecked or explicitly discarded. Both keep new edits locked until
 * resolved; nothing here rolls the app language back.
 */
@Composable
private fun PendingEditBanner(
    outcomeUnknown: Boolean,
    onRetrySave: () -> Unit,
    onRecheck: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        AppText(
            text = stringResource(
                if (outcomeUnknown) {
                    R.string.configuration_edit_outcome_unknown
                } else {
                    R.string.configuration_edit_pending_banner
                },
            ),
            style = AppUiTheme.textStyles.body,
            color = if (outcomeUnknown) {
                AppUiTheme.palette.surfaceContent
            } else {
                AppUiTheme.palette.muted
            },
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            if (outcomeUnknown) {
                AppTextButton(
                    text = stringResource(R.string.configuration_edit_recheck),
                    onClick = onRecheck,
                )
            } else {
                AppTextButton(
                    text = stringResource(R.string.configuration_edit_retry_save),
                    onClick = onRetrySave,
                )
            }
            AppTextButton(
                text = stringResource(R.string.configuration_edit_discard),
                onClick = onDiscard,
            )
        }
    }
}
