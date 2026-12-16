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
import ing.fuyaoskyrocket.ui.component.FuyaoSettingsGroup
import ing.fuyaoskyrocket.ui.component.FuyaoTopAppBar
import ing.fuyaoskyrocket.ui.component.FuyaoScrollEdge
import ing.fuyaoskyrocket.ui.app.SettingsScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.*
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.components.AppNavigationDestination
import ing.fuyaoskyrocket.applocale.ui.components.AppLanguagePreference
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppearanceFailures
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.listBottomReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.readableContentWidth
import ing.fuyaoskyrocket.applocale.ui.screen.LocalTopLevelPageActive
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollCoordinator
import ing.fuyaoskyrocket.applocale.ui.screen.TabScrollToTopConsumer
import ing.fuyaoskyrocket.applocale.ui.screen.tabScrollToTopKeyAction

@Composable
internal fun SettingsScreen(
    sharedSettings: SettingsScope,
    pane: SettingsPaneState,
    shared: SharedTransitionScope,
    route: AnimatedVisibilityScope,
    onOpenCategory: (SettingsCategory) -> Unit,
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
        topBar = {
            FuyaoTopAppBar(stringResource(category?.title ?: R.string.settings_category), back = navigateBack)
        },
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
            val selectedCategory = category ?: SettingsCategory.AppList
            val overview: @Composable (Modifier) -> Unit = { modifier ->
                SettingsIndex(
                    sharedSettings = sharedSettings,
                    state = indexState,
                    padding = padding,
                    selectedCategory = selectedCategory.takeIf { wide },
                    onOpenCategory = { option ->
                        pane.keyboardCategory = option.takeIf { keyboard }
                        onOpenCategory(option)
                    },
                    restoreFocus = if (keyboard && activePage && routeVisible) pane.keyboardCategory else null,
                    modifier = modifier.then(
                        if (tabScrollCoordinator != null) Modifier.tabScrollToTopKeyAction(tabScrollCoordinator, AppNavigationDestination.Settings)
                        else Modifier,
                    ),
                )
            }
            val detail: @Composable (SettingsCategory, Modifier) -> Unit = { selected, modifier ->
                SettingsPageList(contentState, padding, modifier) {
                    if (wide && category == null) item("title") {
                        ing.fuyaoskyrocket.ui.component.FuyaoSectionHeading(stringResource(selected.title))
                    }
                    settingsSection(selected)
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
    sharedSettings: SettingsScope,
    state: LazyListState,
    padding: PaddingValues,
    selectedCategory: SettingsCategory?,
    restoreFocus: SettingsCategory?,
    onOpenCategory: (SettingsCategory) -> Unit,
    modifier: Modifier,
) {
    SettingsPageList(state, padding, modifier) {
        item("categories", contentType = "category_index") {
            val categories: @Composable () -> Unit = {
                SettingsCategory.entries.forEach { option ->
                    val focus = remember(option) { FocusRequester() }
                    if (option == restoreFocus) LaunchedEffect(focus) { focus.requestFocus() }
                    val summary = if (selectedCategory == null) stringResource(option.description) else null
                    if (selectedCategory == null) {
                        val icon = when (option) {
                            SettingsCategory.LanguageGuard -> Icons.TwoTone.Shield
                            SettingsCategory.AppList -> Icons.TwoTone.Apps
                        }
                        androidx.compose.foundation.layout.Box(Modifier.focusRequester(focus)) {
                            ing.fuyaoskyrocket.ui.component.FuyaoNavigationPreference(
                                stringResource(option.title), { onOpenCategory(option) }, summary, icon)
                        }
                    } else AppSettingsCategoryItem(
                        modifier = Modifier.focusRequester(focus),
                        title = stringResource(option.title),
                        summary = summary,
                        symbol = option.symbol,
                        selected = selectedCategory == option,
                        onClick = { onOpenCategory(option) },
                    )
                }
            }
            if (selectedCategory == null) {
                FuyaoSettingsGroup(stringResource(R.string.app_name)) { categories() }
            } else {
                Column(
                    Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(AppUiTheme.spacing.listGap),
                ) { categories() }
            }
        }
        item("shared_settings") {
            Column { sharedSettings.Content { AppLanguagePreference() } }
        }
    }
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
        modifier = modifier.fillMaxSize().FuyaoScrollEdge(padding.calculateTopPadding(), state),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding(),
            bottom = listBottomReserve(padding.calculateBottomPadding()),
        ),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        content = content,
    )
}
