package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ing.fuyaoskyrocket.applocale.BuildConfig
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.components.AppNavigationDestination
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppearanceFailures
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.listBottomReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.listTopReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.readableContentWidth
import ing.fuyaoskyrocket.applocale.ui.screen.LocalTopLevelPageActive
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollCoordinator
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollToTopConsumer
import ing.fuyaoskyrocket.applocale.ui.screen.tabScrollToTopKeyAction

@Composable
internal fun SettingsScreen(
    pane: SettingsPaneState,
    shared: SharedTransitionScope,
    route: AnimatedVisibilityScope,
    onOpenCategory: (SettingsCategory) -> Unit,
    onOpenAbout: () -> Unit,
    category: SettingsCategory? = null,
    navigateBack: (() -> Unit)? = null,
    tabScrollCoordinator: TabScrollCoordinator? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val overviewState = rememberLazyListState()
    val contentState = key(category) { rememberLazyListState() }
    val snackbarHostState = rememberAppSnackbarHostState()
    val appearanceFailures = LocalAppearanceFailures.current
    AppScaffold(
        topLevelNavigation = category == null,
        topBar = { AppPageHeaderInset() },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = AppUiTheme.palette.background,
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().consumeWindowInsets(padding)) {
            val wide = maxWidth >= 840.dp && LocalDensity.current.fontScale <= 1.4f
            val activePage = LocalTopLevelPageActive.current
            val routeVisible = route.transition.targetState == EnterExitState.Visible
            val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
            if (activePage && routeVisible) SideEffect { pane.wide = wide }
            if ((!wide || routeVisible) && activePage) {
                LaunchedEffect(appearanceFailures, lifecycleOwner) {
                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        appearanceFailures?.collect {
                            snackbarHostState.showSnackbar(context.getString(R.string.appearance_change_failed))
                        }
                    }
                }
            }
            val indexState = if (wide && activePage) pane.overview else overviewState
            if (tabScrollCoordinator != null && routeVisible) {
                TabScrollToTopConsumer(tabScrollCoordinator, AppNavigationDestination.Settings, indexState)
            }
            val selectedCategory = category ?: SettingsCategory.Languages
            val overview: @Composable (Modifier) -> Unit = { modifier ->
                SettingsIndex(
                    state = indexState,
                    padding = padding,
                    selectedCategory = selectedCategory.takeIf { wide },
                    onOpenCategory = { option ->
                        if (wide) pane.keyboardCategory = option.takeIf { keyboard }
                        onOpenCategory(option)
                    },
                    restoreFocus = if (wide && keyboard && activePage && routeVisible) pane.keyboardCategory else null,
                    onOpenAbout = onOpenAbout,
                    modifier = modifier.then(
                        if (tabScrollCoordinator != null) Modifier.tabScrollToTopKeyAction(tabScrollCoordinator, AppNavigationDestination.Settings)
                        else Modifier,
                    ),
                )
            }
            val detail: @Composable (SettingsCategory, Modifier) -> Unit = { selected, modifier ->
                SettingsPageList(contentState, padding, modifier) {
                    item("intro", contentType = "category_intro") {
                        AppPageIntro(
                            title = stringResource(selected.title),
                            description = stringResource(selected.description),
                            symbol = selected.symbol,
                            navigationIcon = if (category == null) null else ({
                                AppIconButton(onClick = { navigateBack?.invoke() }) {
                                    AppSymbolIcon(AppSymbol.Back, stringResource(R.string.back))
                                }
                            }),
                        )
                    }
                    item("options", contentType = "preferences") { SettingsSection(selected) }
                }
            }
            when {
                wide -> Row(Modifier.widthIn(max = 1120.dp).fillMaxSize().align(Alignment.TopCenter)) {
                    val paneBounds = with(shared) { rememberSharedContentState("wide-settings-detail") }
                    val indexModifier = Modifier.width(280.dp)
                    if (!activePage || routeVisible) {
                        overview(with(shared) {
                            indexModifier.renderInSharedTransitionScopeOverlay(
                                zIndexInOverlay = 1f,
                                renderInOverlay = {
                                    activePage && paneBounds.isMatchFound && route.transition.currentState != route.transition.targetState
                                },
                            )
                        })
                    } else Spacer(indexModifier)
                    Spacer(
                        Modifier.padding(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding())
                            .fillMaxHeight().width(1.dp).background(AppUiTheme.palette.divider),
                    )
                    if (activePage) {
                        with(shared) {
                            SettingsDetailPane(route, paneBounds, stringResource(selectedCategory.title), Modifier.weight(1f).fillMaxSize()) {
                                detail(selectedCategory, Modifier.fillMaxSize())
                            }
                        }
                    } else detail(selectedCategory, Modifier.weight(1f))
                }
                category != null -> detail(category, Modifier.readableContentWidth().align(Alignment.TopCenter))
                else -> overview(Modifier.readableContentWidth().align(Alignment.TopCenter))
            }
        }
    }
}

@Composable
private fun SettingsIndex(
    state: LazyListState,
    padding: PaddingValues,
    selectedCategory: SettingsCategory?,
    restoreFocus: SettingsCategory?,
    onOpenCategory: (SettingsCategory) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier,
) {
    SettingsPageList(state, padding, modifier) {
        item("intro", contentType = "settings_intro") {
            AppPageIntro(
                title = stringResource(R.string.settings_category),
                description = stringResource(R.string.settings_overview_description),
                symbol = AppSymbol.Settings,
            )
        }
        item("categories", contentType = "category_index") {
            val categories: @Composable () -> Unit = {
                SettingsCategory.entries.forEach { option ->
                    val focus = remember(option) { FocusRequester() }
                    if (option == restoreFocus) LaunchedEffect(focus) { focus.requestFocus() }
                    AppSettingsCategoryItem(
                        modifier = Modifier.focusRequester(focus),
                        title = stringResource(option.title),
                        summary = if (selectedCategory == null) stringResource(option.description) else null,
                        symbol = option.symbol,
                        selected = selectedCategory?.let { it == option },
                        onClick = { onOpenCategory(option) },
                    )
                }
            }
            if (selectedCategory == null) {
                AppFormSection(contentPadding = PaddingValues(0.dp), verticalSpacing = 0.dp) { categories() }
            } else {
                Column(
                    Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(AppUiTheme.spacing.listGap),
                ) { categories() }
            }
        }
        item("about", contentType = "version_link") {
            if (selectedCategory == null) {
                AppFormSection(contentPadding = PaddingValues(0.dp), verticalSpacing = 0.dp) { SettingsVersionEntry(onOpenAbout) }
            } else {
                SettingsVersionEntry(onOpenAbout)
            }
        }
    }
}

@Composable
private fun SettingsVersionEntry(onOpenAbout: () -> Unit) {
    AppSettingsRow(
        title = stringResource(R.string.app_name),
        summary = stringResource(R.string.version, BuildConfig.MARKETING_VERSION, BuildConfig.BUILD_NUMBER),
        titleMaxLines = Int.MAX_VALUE,
        summaryMaxLines = Int.MAX_VALUE,
        leading = { AppSymbolIcon(AppSymbol.Info, null) },
        trailing = { AppSymbolIcon(AppSymbol.Forward, null, tint = AppUiTheme.palette.muted) },
        onClick = onOpenAbout,
    )
}

@Composable
private fun SettingsPageList(
    state: LazyListState,
    padding: PaddingValues,
    modifier: Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        state = state,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AppUiTheme.spacing.contentInset,
            end = AppUiTheme.spacing.contentInset,
            top = listTopReserve(padding.calculateTopPadding()),
            bottom = listBottomReserve(padding.calculateBottomPadding()),
        ),
        verticalArrangement = Arrangement.spacedBy(AppUiTheme.spacing.sectionGap),
        content = content,
    )
}
