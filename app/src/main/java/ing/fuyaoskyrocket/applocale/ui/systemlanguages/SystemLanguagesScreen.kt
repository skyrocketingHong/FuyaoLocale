package ing.fuyaoskyrocket.applocale.ui.systemlanguages

import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppReorderRow
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppDragSurface
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppToolbarAction
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppToolbarActions
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.Save
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.zIndex
import ing.fuyaoskyrocket.applocale.ui.screen.pageHiltViewModel as hiltViewModel
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.model.LocaleOption
import ing.fuyaoskyrocket.applocale.ui.components.AppNavigationDestination
import ing.fuyaoskyrocket.applocale.ui.components.LocaleBadge
import ing.fuyaoskyrocket.applocale.ui.components.ShizukuRequiredWarning
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppComponentDefaults
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppLayout
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppMotion
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalBottomDockMetrics
import ing.fuyaoskyrocket.applocale.ui.designsystem.listBottomReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.listTopReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppCircularProgressIndicator
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppDropdownItem
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppDropdownMenu
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppIcon
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppIconButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPullToRefresh
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPageHeaderInset
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPageIntro
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppScaffold
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSnackbarHost
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSurface
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbol
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbolIcon
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppText
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.rememberAppSnackbarHostState
import ing.fuyaoskyrocket.applocale.ui.designsystem.readableContentWidth
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollCoordinator
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollToTopConsumer
import ing.fuyaoskyrocket.applocale.ui.screen.tabScrollToTopKeyAction



@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun SystemLanguagesScreen(
    navigateToHome: () -> Unit,
    navigateToConfigurations: () -> Unit,
    navigateToAbout: () -> Unit,
    hasGrantedShizukuPermission: Boolean,
    onRequestShizukuPermission: () -> Unit,
    onOpenShizuku: () -> Unit,
    showBottomNavigation: Boolean,
    viewModel: SystemLanguagesViewModel = hiltViewModel(),
    tabScrollCoordinator: TabScrollCoordinator? = null,
) {
    val uiState by viewModel.uiState.collectPageUiState()
    val snackbarHostState = rememberAppSnackbarHostState()
    val context = LocalContext.current
    var showLanguagePicker by rememberSaveable { mutableStateOf(false) }

    // The reorder state is hoisted to this screen so the Scaffold's floating FAB —
    // an occluder of the edge auto-scroll sensing zone — can report its measured
    // bounds into the same host coordinate system the list rows use.
    val listState = rememberLazyListState()
    val reorderScope = rememberCoroutineScope()
    val motionEnabled = LocalAppMotionEnabled.current
    val latestMotionEnabled by rememberUpdatedState(motionEnabled)
    val latestLocales by rememberUpdatedState(uiState.locales)
    val density = LocalDensity.current
    val latestDensity by rememberUpdatedState(density)
    // While the host's bottom dock is present its footprint occludes the list
    // bottom; a native bottom slot is already outside the list rect and is not
    // subtracted here.
    val dockMetrics = LocalBottomDockMetrics.current
    val glassOcclusionPx = if (dockMetrics.isPresent) {
        with(density) { dockMetrics.occupiedHeight.toPx() }
    } else {
        0f
    }
    val latestGlassOcclusionPx by rememberUpdatedState(glassOcclusionPx)
    val reorderState = rememberSystemLocaleReorderState(
        scope = reorderScope,
        listState = listState,
        locales = { latestLocales },
        onMove = viewModel::moveLocaleByTag,
        density = { latestDensity },
        bottomOcclusionPx = { latestGlassOcclusionPx },
        motionEnabled = { latestMotionEnabled },
    )
    LaunchedEffect(reorderState, motionEnabled) { reorderState.onMotionPolicyChanged() }

    // Round-8 035: a tab double tap scrolls to the top but stands down while a
    // reorder drag is settling — the request stays pending until the list is
    // free again. It never refreshes, saves, or drops the draft order.
    if (tabScrollCoordinator != null) {
        TabScrollToTopConsumer(
            coordinator = tabScrollCoordinator,
            destination = AppNavigationDestination.SystemLanguages,
            listState = listState,
            isReady = { reorderState.phase == SystemLocaleReorderPhase.Idle },
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(hasGrantedShizukuPermission) {
        if (hasGrantedShizukuPermission) viewModel.load()
    }
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.events.collect { event ->
            val message = when (event) {
                SystemLanguagesEvent.Saved -> R.string.system_languages_saved
                SystemLanguagesEvent.LoadFailed -> R.string.system_languages_load_failed
                SystemLanguagesEvent.SaveFailed -> R.string.system_languages_save_failed
                SystemLanguagesEvent.CannotRemoveLastLocale -> R.string.system_languages_cannot_remove_last
                SystemLanguagesEvent.LocaleAlreadyAdded -> R.string.system_languages_already_added
                SystemLanguagesEvent.RefreshBlockedByDraft -> R.string.save_languages_before_refresh
            }
            snackbarHostState.showSnackbar(message = context.getString(message))
        }
        }
    }

    val pageActions: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            AppToolbarActions(listOf(
                AppToolbarAction(stringResource(R.string.refresh), viewModel::refresh, symbol = AppSymbol.Refresh,
                    enabled = !uiState.isSaving, refreshAlternative = true),
                AppToolbarAction(stringResource(R.string.add_system_language), { showLanguagePicker = true }, symbol = AppSymbol.Add,
                    enabled = hasGrantedShizukuPermission && !uiState.isLoading && !uiState.isSaving && !uiState.isRefreshing),
                AppToolbarAction(stringResource(R.string.save_system_languages), viewModel::save, icon = Icons.Outlined.Save,
                    enabled = hasGrantedShizukuPermission && uiState.hasUnsavedChanges && !uiState.isSaving && !uiState.isRefreshing,
                    loading = uiState.isSaving),
            ))
        }
    }
    AppScaffold(
        topLevelNavigation = true,
        topBar = { AppPageHeaderInset() },
        bottomBar = {
            // The navigation dock is owned by AppChromeHost.
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = AppUiTheme.palette.background,
    ) { innerPadding ->
        when {
            !hasGrantedShizukuPermission || uiState.isLoading -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().consumeWindowInsets(innerPadding),
                    contentPadding = PaddingValues(
                        top = listTopReserve(innerPadding.calculateTopPadding()),
                        bottom = listBottomReserve(innerPadding.calculateBottomPadding()),
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    item("intro", contentType = "intro") {
                        SystemLanguagesIntro(
                            modifier = Modifier.readableContentWidth().padding(horizontal = AppUiTheme.spacing.contentInset),
                            actions = pageActions,
                        )
                    }
                    item("state", contentType = "state") {
                        Box(
                            modifier = Modifier.readableContentWidth().padding(horizontal = AppUiTheme.spacing.contentInset),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!hasGrantedShizukuPermission) {
                                ShizukuRequiredWarning(
                                    onRequestPermission = onRequestShizukuPermission,
                                    onOpenShizuku = onOpenShizuku,
                                )
                            } else {
                                AppCircularProgressIndicator(Modifier.padding(vertical = AppSpacing.xxl))
                            }
                        }
                    }
                }
            }
            else -> {
                val imeVisible = WindowInsets.isImeVisible
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .consumeWindowInsets(innerPadding)
                        // Ctrl+R (initial KeyDown only): a page-local keyboard
                        // equivalent of the pull gesture, standing down while a
                        // sheet, dialog or the IME owns the window above.
                        .onPreviewKeyEvent { event ->
                            val invokesRefresh = event.type == KeyEventType.KeyDown &&
                                event.nativeKeyEvent.repeatCount == 0 &&
                                (event.isCtrlPressed || event.isMetaPressed) &&
                                event.key == Key.R &&
                                !showLanguagePicker &&
                                !imeVisible
                            if (invokesRefresh) {
                                viewModel.refresh()
                                true
                            } else {
                                false
                            }
                        }
                        .then(
                            if (tabScrollCoordinator != null) {
                                Modifier.tabScrollToTopKeyAction(
                                    coordinator = tabScrollCoordinator,
                                    destination = AppNavigationDestination.SystemLanguages,
                                )
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    AppPullToRefresh(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = viewModel::refresh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        SystemLanguagesList(
                            locales = uiState.locales,
                            hasUnsavedChanges = uiState.hasUnsavedChanges,
                            dragEnabled = !uiState.isRefreshing && !uiState.isSaving,
                            onMove = viewModel::moveLocaleByTag,
                            onRemove = viewModel::removeLocale,
                            onRefresh = viewModel::refresh,
                            introActions = pageActions,
                            listState = listState,
                            reorderState = reorderState,
                            contentPadding = PaddingValues(
                                top = listTopReserve(innerPadding.calculateTopPadding()),
                                bottom = listBottomReserve(innerPadding.calculateBottomPadding()),
                            ),
                            modifier = Modifier.readableContentWidth(),
                        )
                    }
                }
            }
        }
    }

    // Always in composition; the wrapper owns the picker window's exit.
    SystemLanguagePickerSheet(
        visible = showLanguagePicker,
        existingLocales = uiState.locales,
        onDismiss = { showLanguagePicker = false },
        onLocaleSelected = { locale ->
            if (showLanguagePicker) {
                showLanguagePicker = false
                viewModel.addLocale(locale)
            }
        },
    )
}

@Composable
private fun SystemLanguagesIntro(
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit,
) {
    AppPageIntro(
        title = stringResource(R.string.system_languages),
        description = stringResource(R.string.system_languages_summary),
        symbol = AppSymbol.Sort,
        modifier = modifier,
    ) {
        AppText(
            text = stringResource(R.string.system_languages_reorder_hint),
            style = AppUiTheme.textStyles.metadata,
            color = AppUiTheme.palette.muted,
        )
        actions()
    }
}

@Composable
private fun SystemLanguagesList(
    locales: List<LocaleOption>,
    hasUnsavedChanges: Boolean,
    dragEnabled: Boolean,
    onMove: (String, String) -> Unit,
    onRemove: (LocaleOption) -> Unit,
    onRefresh: () -> Unit,
    introActions: @Composable () -> Unit,
    listState: LazyListState,
    reorderState: SystemLocaleReorderState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val motionEnabled = LocalAppMotionEnabled.current
    val latestLocales by rememberUpdatedState(locales)
    val density = LocalDensity.current
    // The complete refresh affordance description — gesture AND keyboard path —
    // as one whole sentence for assistive tech (never spliced fragments).
    val refreshActionLabel = stringResource(R.string.system_languages_refresh_hint_keyboard)

    // Stable host Box: the single coordinate origin for pointer events, row and
    // handle rectangles, and the drag overlay. Keeping the gesture here means the
    // source item can be disposed by auto-scroll without cancelling the drag.
    // The horizontal list inset lives on this Box, not in the LazyColumn content
    // padding, so the overlay's x origin lines up with every row's left edge.
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = AppUiTheme.spacing.contentInset)
            .onGloballyPositioned(reorderState::hostPositioned)
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(refreshActionLabel) {
                        onRefresh()
                        true
                    },
                )
            }
            .pointerInput(dragEnabled) {
                if (dragEnabled) {
                    detectSystemLocaleReorder(reorderState)
                }
            },
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                // The measured rect of the list itself is the base of the edge
                // auto-scroll viewport.
                .onGloballyPositioned(reorderState::reportViewport),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(AppUiTheme.spacing.listGap),
        ) {
            item(key = "system_languages_summary") {
                SystemLanguagesIntro(actions = introActions)
            }
            item(key = "system_languages_header") {
                Column(
                    Modifier.padding(top = AppSpacing.sm, bottom = AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    AppText(
                        text = stringResource(R.string.system_language_order),
                        style = AppUiTheme.textStyles.itemTitle,
                        modifier = Modifier.semantics { heading() },
                    )
                    Box(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                        AppText(
                            text = stringResource(R.string.system_languages_current_order),
                            style = AppUiTheme.textStyles.metadata,
                            color = if (hasUnsavedChanges) Color.Transparent else AppUiTheme.palette.muted,
                            modifier = if (hasUnsavedChanges) Modifier.clearAndSetSemantics {} else Modifier,
                        )
                        AppText(
                            text = stringResource(R.string.system_languages_unsaved),
                            style = AppUiTheme.textStyles.metadata,
                            color = if (hasUnsavedChanges) AppUiTheme.palette.accent else Color.Transparent,
                            modifier = if (hasUnsavedChanges) Modifier else Modifier.clearAndSetSemantics {},
                        )
                    }
                }
            }
            // Non-touch moves resolve their neighbours from the latest draft so menu
            // commands and drag reorder always agree on the current order.
            val moveUpByTag: (String) -> Unit = { tag ->
                val index = locales.indexOfFirst { it.languageTag == tag }
                if (index > 0) onMove(tag, locales[index - 1].languageTag)
            }
            val moveDownByTag: (String) -> Unit = { tag ->
                val index = locales.indexOfFirst { it.languageTag == tag }
                if (index >= 0 && index < locales.lastIndex) {
                    onMove(tag, locales[index + 1].languageTag)
                }
            }
            itemsIndexed(
                items = locales,
                key = { _, locale -> systemLocaleItemKey(locale.languageTag) },
                contentType = { _, _ -> "system_locale" },
            ) { index, locale ->
                val tag = locale.languageTag
                val isDragSource = motionEnabled && reorderState.draggingTag == tag &&
                    reorderState.phase != SystemLocaleReorderPhase.Idle
                DisposableEffect(tag) {
                    onDispose { reorderState.removeRow(tag) }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { reorderState.reportRow(tag, it) }
                        .then(
                            if (isDragSource || !motionEnabled) {
                                // The source slot freezes at its measured height; only
                                // the overlay translates, never the placeholder row.
                                Modifier
                            } else {
                                Modifier.animateItem(
                                    fadeInSpec = null,
                                    fadeOutSpec = null,
                                    placementSpec = spring(
                                        dampingRatio = AppMotion.ReturnDampingRatio,
                                        stiffness = AppMotion.ReturnStiffness,
                                    ),
                                )
                            },
                        ),
                ) {
                    if (isDragSource) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(with(density) { reorderState.overlayHeight.toDp() }),
                        )
                    } else {
                        SystemLocaleRow(
                            locale = locale,
                            enabled = dragEnabled,
                            canMoveUp = dragEnabled && index > 0,
                            canMoveDown = dragEnabled && index < locales.lastIndex,
                            canRemove = dragEnabled && locales.size > 1,
                            reorderState = reorderState,
                            onMoveUp = { moveUpByTag(tag) },
                            onMoveDown = { moveDownByTag(tag) },
                            onRemove = { onRemove(locale) },
                        )
                    }
                }
            }
        }

        if (motionEnabled && reorderState.phase != SystemLocaleReorderPhase.Idle) {
            SystemLocaleDragOverlay(
                state = reorderState,
                locales = latestLocales,
            )
        }
    }
}

@Composable
private fun SystemLocaleRow(
    locale: LocaleOption,
    enabled: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canRemove: Boolean,
    reorderState: SystemLocaleReorderState,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
) {
    val moveUpLabel = stringResource(R.string.move_language_up)
    val moveDownLabel = stringResource(R.string.move_language_down)
    var showMoveMenu by remember { mutableStateOf(false) }
    // Long-press drag and the short-press menu are mutually exclusive; starting any
    // drag closes row menus.
    val dragActive = reorderState.phase != SystemLocaleReorderPhase.Idle
    LaunchedEffect(dragActive) {
        if (dragActive) showMoveMenu = false
    }

    // Normal list rows stay transparent like every other long list (020); only
    // the floating drag overlay is allowed its temporarily elevated container.
    AppSurface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                customActions = buildList {
                    if (canMoveUp) add(CustomAccessibilityAction(moveUpLabel) { onMoveUp(); true })
                    if (canMoveDown) add(CustomAccessibilityAction(moveDownLabel) { onMoveDown(); true })
                }
            },
        shape = AppComponentDefaults.rowShape,
        color = androidx.compose.ui.graphics.Color.Transparent,
    ) {
        SystemLocaleRowContent(
            locale = locale,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        // Short press opens the move menu; the long-press drag is
                        // detected on the stable host Box through this 56dp target.
                        AppIconButton(
                            onClick = { showMoveMenu = true },
                            enabled = enabled,
                            modifier = Modifier
                                .size(AppLayout.standardListItemMinHeight)
                                .onGloballyPositioned {
                                    reorderState.reportHandle(locale.languageTag, it)
                                },
                        ) {
                            AppIcon(
                                imageVector = Icons.Outlined.DragHandle,
                                contentDescription = stringResource(R.string.reorder_system_language),
                            )
                        }
                        DisposableEffect(locale.languageTag) {
                            onDispose { reorderState.removeHandle(locale.languageTag) }
                        }
                        AppDropdownMenu(
                            expanded = showMoveMenu,
                            onDismiss = { showMoveMenu = false },
                            items = buildList {
                                if (canMoveUp) {
                                    add(AppDropdownItem(text = moveUpLabel) {
                                        onMoveUp()
                                        showMoveMenu = false
                                    })
                                }
                                if (canMoveDown) {
                                    add(AppDropdownItem(text = moveDownLabel) {
                                        onMoveDown()
                                        showMoveMenu = false
                                    })
                                }
                                if (canRemove) {
                                    add(AppDropdownItem(text = stringResource(R.string.remove_system_language)) {
                                        showMoveMenu = false
                                        onRemove()
                                    })
                                }
                            },
                        )
                    }
                }
            },
        )
    }
}

/** Layout shared by the interactive row and the drag overlay so both measure alike. */
@Composable
private fun SystemLocaleRowContent(
    locale: LocaleOption,
    trailing: @Composable () -> Unit,
) {
    AppReorderRow(locale.localizedDisplayName, "${locale.languageTag} · ${locale.displayName}",
        leading = { LocaleBadge(locale.languageTag, preferRegion = true) }, trailing = trailing)
}

/**
 * The single floating row shown while Dragging or Settling. It draws at the size
 * captured at grab time, is purely visual (no buttons, no focusable or duplicate
 * accessibility nodes), and never registers itself as a reorder target.
 */
@Composable
private fun SystemLocaleDragOverlay(
    state: SystemLocaleReorderState,
    locales: List<LocaleOption>,
) {
    val tag = state.draggingTag ?: return
    // Live draft content while the tag exists; the grab snapshot only covers the
    // release tail if the entry disappears mid-settle.
    val locale = locales.firstOrNull { it.languageTag == tag } ?: state.overlaySnapshot ?: return
    val density = LocalDensity.current
    val width = with(density) { state.overlayWidth.toDp() }
    val height = with(density) { state.overlayHeight.toDp() }
    Box(
        modifier = Modifier
            .zIndex(1f)
            .graphicsLayer {
                val frame = state.frame
                transformOrigin = TransformOrigin(
                    frame.pivot.x / state.overlayWidth,
                    frame.pivot.y / state.overlayHeight,
                )
                translationX = frame.position.x
                translationY = frame.position.y
                scaleX = frame.scale
                scaleY = frame.scale
            }
            .size(width, height),
    ) {
        AppDragSurface(Modifier.fillMaxSize().clearAndSetSemantics { }) {
            SystemLocaleRowContent(
                locale = locale,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Static icon footprints mirror the interactive trailing row so
                        // the overlay wraps text exactly like the row it replaced.
                        Box(
                            modifier = Modifier.size(AppLayout.standardListItemMinHeight),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppIcon(
                                imageVector = Icons.Outlined.DragHandle,
                                contentDescription = null,
                            )
                        }
                    }
                },
            )
        }
    }
}

internal fun systemLocaleItemKey(languageTag: String): String = "system_locale_$languageTag"
