package ing.fuyaoskyrocket.applocale.ui.screen

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.repeatOnLifecycle
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.AppIdentityPair
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.identityPage
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.LocalDetailIcon
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.LocalIdentityDuration
import androidx.navigation.NavBackStackEntry
import ing.fuyaoskyrocket.applocale.ui.appinfo.AppInfoUiState
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.LocalIdentityLayout
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.LocalIdentityRoute
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.LocalReturnToAppRow
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.ReturnToAppRow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import ing.fuyaoskyrocket.applocale.data.preferences.AppUserPreferences
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalUserPreferences
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.Lifecycle
import androidx.window.core.layout.WindowSizeClass
import ing.fuyaoskyrocket.applocale.ui.appinfo.AppInfoScreen
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppNavigationBar
import ing.fuyaoskyrocket.applocale.ui.components.AppNavigationDestination
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppNavigationRail
import ing.fuyaoskyrocket.applocale.ui.configurations.ConfigurationsScreen
import ing.fuyaoskyrocket.applocale.ui.configurations.ConfigurationDetailScreen
import ing.fuyaoskyrocket.applocale.ui.configurations.ConfigurationDraftExitGuard
import ing.fuyaoskyrocket.applocale.ui.configurations.LocalConfigurationDraftExitGuard
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalGlassBackdrop
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppChromeHost
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.PhotoMotionTokens
import ing.fuyaoskyrocket.applocale.ui.main.LargeHomeScreen
import ing.fuyaoskyrocket.applocale.ui.main.MainScreen
import ing.fuyaoskyrocket.applocale.ui.screen.about.AboutScreen
import ing.fuyaoskyrocket.applocale.ui.screen.settings.SettingsPaneState
import ing.fuyaoskyrocket.applocale.ui.screen.settings.SettingsScreen
import ing.fuyaoskyrocket.applocale.ui.screen.settings.SettingsCategory
import ing.fuyaoskyrocket.applocale.ui.systemlanguages.SystemLanguagesScreen

object Destinations {
    const val HOME = "home"
    const val SYSTEM_LANGUAGES = "system_languages"
    const val CONFIGURATIONS = "configurations"
    const val CONFIGURATION_DETAIL = "configuration_detail"
    const val APP_INFO = "app_info"
    const val SETTINGS = "settings"
    const val SETTINGS_CATEGORY = "settings_category"
    const val ABOUT = "about"
}

/**
 * Top-level adaptive navigation. Compact windows use the bottom navigation
 * bar inside each top-level screen; wider windows keep a persistent M3 rail
 * beside their content.
 */
@Composable
fun Navigation(
    hasGrantedShizukuPermission: Boolean,
    onRequestShizukuPermission: () -> Unit,
    onOpenShizuku: () -> Unit,
    pendingAppPackage: String? = null,
    onAppPackageConsumed: () -> Unit = {},
) {
    val navController = rememberNavController()
    val configurationDraftExitGuard = remember { ConfigurationDraftExitGuard() }
    val motion = LocalAppMotionEnabled.current
    val userPreferences = LocalUserPreferences.current
    val initialRoute = remember {
        restoredTopLevelRoute(userPreferences.rememberLastPage, userPreferences.lastPage)
    }
    val pagerState = rememberPagerState(initialPage = topLevelRoutes.indexOf(initialRoute).coerceAtLeast(0)) {
        topLevelRoutes.size
    }
    val navigationScope = rememberCoroutineScope()
    // Keep the selected master/detail app outside the width-dependent host branches.
    // Narrowing a tablet window continues showing that same detail and ViewModel.
    var selectedHomeApp by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(pendingAppPackage) {
        pendingAppPackage?.let { packageName ->
            configurationDraftExitGuard.requestExit {
                selectedHomeApp = null
                navController.navigate("${Destinations.APP_INFO}/${Uri.encode(packageName)}") {
                    launchSingleTop = true
                }
            }
            onAppPackageConsumed()
        }
    }
    val windowInfo = currentWindowAdaptiveInfo()
    val isCompact = !windowInfo.windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
    )
    val useWideLayout = windowInfo.windowSizeClass.isAtLeastBreakpoint(
        widthDpBreakpoint = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
        heightDpBreakpoint = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentNavRoute = backStackEntry?.destination?.route
    val currentRoute = if (currentNavRoute == Destinations.HOME) topLevelRoutes[pagerState.settledPage] else currentNavRoute
    val currentDestination = when (currentRoute) {
        Destinations.SYSTEM_LANGUAGES -> AppNavigationDestination.SystemLanguages
        Destinations.CONFIGURATIONS,
        "${Destinations.CONFIGURATION_DETAIL}/{configuration_id}"
        -> AppNavigationDestination.Configurations
        Destinations.SETTINGS,
        "${Destinations.SETTINGS_CATEGORY}/{category}" -> AppNavigationDestination.Settings
        Destinations.ABOUT -> AppNavigationDestination.About
        else -> AppNavigationDestination.Home
    }
    val displayedDestination = if (currentNavRoute == Destinations.HOME) {
        topLevelDestinations()[pagerState.currentPage].first
    } else currentDestination
    // The floating glass tab bar only belongs to the five top-level destinations;
    // detail routes (app info, configuration detail) keep their bottom edge free.
    val isTopLevelDestination = (currentRoute == Destinations.HOME &&
        (useWideLayout || selectedHomeApp == null)) ||
        currentRoute == Destinations.SYSTEM_LANGUAGES ||
        currentRoute == Destinations.CONFIGURATIONS ||
        currentRoute == Destinations.SETTINGS ||
        currentRoute == Destinations.ABOUT

    // Round-8 035: the page-level scroll-to-top request hub. A double tap only
    // scrolls; it never refreshes or clears page state. A pending request lives
    // exactly as long as the matching top-level route stays visible.
    val tabScrollCoordinator = rememberTabScrollCoordinator()
    LaunchedEffect(currentRoute, isTopLevelDestination) {
        if (isTopLevelDestination) {
            tabScrollCoordinator.onTopLevelRouteChanged(currentDestination)
        } else {
            tabScrollCoordinator.onLeftTopLevelRoutes()
        }
    }

    fun navigateToTopLevel(route: String, glassDurationMillis: Int? = null) {
        val page = topLevelRoutes.indexOf(route)
        if (page < 0) return
        if (navController.currentDestination?.route == Destinations.HOME &&
            !pagerState.isScrollInProgress && pagerState.currentPage == page && pagerState.currentPageOffsetFraction == 0f
        ) return
        configurationDraftExitGuard.requestExit {
            if (navController.currentDestination?.route != Destinations.HOME) {
                navController.navigate(Destinations.HOME) {
                    popUpTo(Destinations.HOME) { inclusive = false }
                    launchSingleTop = true
                }
            }
            navigationScope.launch(start = CoroutineStart.UNDISPATCHED) {
                when {
                    !motion -> pagerState.scrollToPage(page)
                    glassDurationMillis != null -> pagerState.scrollGlassDockToPage(page, glassDurationMillis)
                    else -> pagerState.animateScrollToPage(page)
                }
            }
        }
    }

    fun navigateToDestination(destination: AppNavigationDestination) {
        navigateToTopLevel(
            when (destination) {
                AppNavigationDestination.Home -> Destinations.HOME
                AppNavigationDestination.SystemLanguages -> Destinations.SYSTEM_LANGUAGES
                AppNavigationDestination.Configurations -> Destinations.CONFIGURATIONS
                AppNavigationDestination.Settings -> Destinations.SETTINGS
                AppNavigationDestination.About -> Destinations.ABOUT
            },
        )
    }

    LaunchedEffect(currentRoute, userPreferences.rememberLastPage) {
        if (currentNavRoute == Destinations.HOME && currentRoute in topLevelRoutes) {
            AppUserPreferences.rememberPage(checkNotNull(currentRoute))
        }
    }
    // Page-level back handlers register below this fallback and keep first refusal.
    BackHandler(currentNavRoute == Destinations.HOME && pagerState.settledPage != 0) {
        navigateToTopLevel(Destinations.HOME)
    }

    // The neutral top-level facts every presenter (the Holo top tabs) shares;
    // the NavController above stays the single navigation owner.
    val topLevelNavigation = TopLevelNavigationState(
        currentDestination = displayedDestination,
        destinations = topLevelDestinations(),
        navigate = ::navigateToDestination,
        onTabDoubleTap = tabScrollCoordinator::request,
    )

    CompositionLocalProvider(
        LocalTopLevelNavigation provides topLevelNavigation,
        LocalConfigurationDraftExitGuard provides configurationDraftExitGuard,
    ) {
        if (isCompact) {
            // One fixed chrome host for the whole compact window: the NavHost exists
            // once inside it; the bottom dock (glass or standard) is an overlay the
            // host owns, regardless of any effect or glass preference. Under Holo
            // the host's dock branch is inert and the pages carry the top tabs.
            AppChromeHost(
                isTopLevelDestination = isTopLevelDestination,
                navigationBar = {
                    val glassDuration = if (LocalGlassBackdrop.current != null) {
                        if (LocalInputModeManager.current.inputMode == InputMode.Keyboard) 210 else 420
                    } else null
                    AppNavigationBar(
                        currentDestination = displayedDestination,
                        onHomeClick = { navigateToTopLevel(Destinations.HOME, glassDuration) },
                        onSystemLanguagesClick = { navigateToTopLevel(Destinations.SYSTEM_LANGUAGES, glassDuration) },
                        onConfigurationsClick = { navigateToTopLevel(Destinations.CONFIGURATIONS, glassDuration) },
                        onSettingsClick = { navigateToTopLevel(Destinations.SETTINGS, glassDuration) },
                        onAboutClick = { navigateToTopLevel(Destinations.ABOUT, glassDuration) },
                        onTabDoubleTap = tabScrollCoordinator::request,
                        pagerState = pagerState,
                        settledDestination = currentDestination,
                    )
                },
            ) {
                FuyaoNavHost(
                    navController = navController,
                    selectedHomeApp = selectedHomeApp,
                    onSelectHomeApp = { selectedHomeApp = it },
                    isCompact = true,
                    useWideLayout = false,
                    hasGrantedShizukuPermission = hasGrantedShizukuPermission,
                    onRequestShizukuPermission = onRequestShizukuPermission,
                    onOpenShizuku = onOpenShizuku,
                    navigateToTopLevel = { navigateToTopLevel(it) },
                    tabScrollCoordinator = tabScrollCoordinator,
                    pagerState = pagerState,
                    showTopLevelNavigation = isTopLevelDestination,
                    swipeEnabled = userPreferences.swipeBetweenPages && isTopLevelDestination && !configurationDraftExitGuard.isBlocking,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                // Holo keeps a single top tab strip even on wide windows; the
                // modern NavigationRail does not compose there (round-9 042).
                    AppNavigationRail(
                        currentDestination = displayedDestination,
                        onHomeClick = { navigateToTopLevel(Destinations.HOME) },
                        onSystemLanguagesClick = { navigateToTopLevel(Destinations.SYSTEM_LANGUAGES) },
                        onConfigurationsClick = { navigateToTopLevel(Destinations.CONFIGURATIONS) },
                        onSettingsClick = { navigateToTopLevel(Destinations.SETTINGS) },
                        onAboutClick = { navigateToTopLevel(Destinations.ABOUT) },
                        onTabDoubleTap = tabScrollCoordinator::request,
                    )
                FuyaoNavHost(
                    navController = navController,
                    selectedHomeApp = selectedHomeApp,
                    onSelectHomeApp = { selectedHomeApp = it },
                    isCompact = false,
                    useWideLayout = useWideLayout,
                    hasGrantedShizukuPermission = hasGrantedShizukuPermission,
                    onRequestShizukuPermission = onRequestShizukuPermission,
                    onOpenShizuku = onOpenShizuku,
                    navigateToTopLevel = { navigateToTopLevel(it) },
                    tabScrollCoordinator = tabScrollCoordinator,
                    pagerState = pagerState,
                    showTopLevelNavigation = isTopLevelDestination,
                    swipeEnabled = userPreferences.swipeBetweenPages && isTopLevelDestination && !configurationDraftExitGuard.isBlocking,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

internal fun isSettingsPaneTransition(wide: Boolean, from: String?, to: String?, pagerPage: String): Boolean {
    if (!wide) return false
    val category = "${Destinations.SETTINGS_CATEGORY}/{category}"
    val index = pagerPage == Destinations.SETTINGS
    return (from == category && (to == category || (index && to == Destinations.HOME))) ||
        (to == category && index && from == Destinations.HOME)
}

/** Traverse all five pages continuously, including long jumps from one end of the bar to the other. */
private suspend fun PagerState.scrollGlassDockToPage(page: Int, durationMillis: Int) {
    scroll {
        updateTargetPage(page)
        val start = currentPage + currentPageOffsetFraction
        animate(start, page.toFloat(), animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)) { position, _ ->
            val current = currentPage + currentPageOffsetFraction
            scrollBy((position - current) * (layoutInfo.pageSize + layoutInfo.pageSpacing))
        }
        updateCurrentPage(page)
    }
}

@Composable
private fun FuyaoNavHost(
    navController: androidx.navigation.NavHostController,
    isCompact: Boolean,
    useWideLayout: Boolean,
    selectedHomeApp: String?,
    onSelectHomeApp: (String?) -> Unit,
    hasGrantedShizukuPermission: Boolean,
    onRequestShizukuPermission: () -> Unit,
    onOpenShizuku: () -> Unit,
    navigateToTopLevel: (String) -> Unit,
    tabScrollCoordinator: TabScrollCoordinator,
    pagerState: PagerState,
    showTopLevelNavigation: Boolean,
    swipeEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val motion = LocalAppMotionEnabled.current && LocalUserPreferences.current.predictiveBackAnimations
    val detailRoutes = setOf(
        "${Destinations.APP_INFO}/{app_id}",
        "${Destinations.CONFIGURATION_DETAIL}/{configuration_id}",
        "${Destinations.SETTINGS_CATEGORY}/{category}",
    )
    val settingsIndex = rememberLazyListState()
    val settingsPane = remember(settingsIndex) { SettingsPaneState(settingsIndex) }
    val settingsRoute = "${Destinations.SETTINGS_CATEGORY}/{category}"
    fun localSettingsTransition(from: NavBackStackEntry, to: NavBackStackEntry) = isSettingsPaneTransition(
        wide = settingsPane.wide,
        from = from.destination.route,
        to = to.destination.route,
        pagerPage = topLevelRoutes[pagerState.settledPage],
    )
    fun openSettingsCategory(source: NavBackStackEntry, category: SettingsCategory) {
        val entry = navController.currentBackStackEntry ?: return
        val required = if (settingsPane.wide) Lifecycle.State.STARTED else Lifecycle.State.RESUMED
        if (entry != source || !entry.lifecycle.currentState.isAtLeast(required)) return
        val isCategory = entry.destination.route == settingsRoute
        if (isCategory && entry.arguments?.getString("category") == category.name) return
        navController.navigate("${Destinations.SETTINGS_CATEGORY}/${category.name}") {
            if (isCategory) popUpTo(entry.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    val identityPair = remember { AppIdentityPair() }
    val identityMillis = when {
        !motion -> 150
        LocalInputModeManager.current.inputMode == InputMode.Keyboard -> 200
        !isCompact -> 300
        else -> 450
    }
    fun hasRowSource(entry: NavBackStackEntry): Boolean =
        !useWideLayout && entry.destination.route == "${Destinations.APP_INFO}/{app_id}" &&
            entry.savedStateHandle.contains("row.label")

    // FuyaoPhotos EditorScreen (eaf3172): Navigation Compose owns predictive progress.
    SharedTransitionLayout(modifier.clipToBounds()) {
        val identityLayout = this
        NavHost(
            navController = navController,
            startDestination = Destinations.HOME,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                if (localSettingsTransition(initialState, targetState)) EnterTransition.None
                else if (hasRowSource(targetState)) EnterTransition.None
                else if (motion && targetState.destination.route in detailRoutes)
                    fadeIn(tween(PhotoMotionTokens.controlMillis)) +
                        scaleIn(tween(PhotoMotionTokens.containerMillis), initialScale = .96f)
                else EnterTransition.None
            },
            exitTransition = {
                if (localSettingsTransition(initialState, targetState)) ExitTransition.KeepUntilTransitionsFinished
                else if (hasRowSource(targetState)) ExitTransition.KeepUntilTransitionsFinished
                else ExitTransition.None
            },
            popEnterTransition = {
                if (localSettingsTransition(initialState, targetState)) EnterTransition.None
                else if (hasRowSource(initialState)) EnterTransition.None
                else EnterTransition.None
            },
            popExitTransition = {
                if (localSettingsTransition(initialState, targetState)) ExitTransition.KeepUntilTransitionsFinished
                else if (hasRowSource(initialState)) ExitTransition.KeepUntilTransitionsFinished
                else if (motion && initialState.destination.route in detailRoutes)
                    fadeOut(tween(PhotoMotionTokens.controlMillis)) +
                        scaleOut(tween(PhotoMotionTokens.containerMillis), targetScale = .96f)
                else ExitTransition.None
            },
        ) {
            composable(route = Destinations.HOME) { homeEntry ->
                val homeVisibility = this
                val focusPackage by homeEntry.savedStateHandle.getStateFlow<String?>("row.focus", null).collectAsState()
                val focusReturn = remember(focusPackage) {
                    focusPackage?.let { ReturnToAppRow(it) { homeEntry.savedStateHandle.set<String?>("row.focus", null) } }
                }
                val appListState = rememberLazyListState()
                LaunchedEffect(focusReturn, homeEntry) {
                    val target = focusReturn ?: return@LaunchedEffect
                    homeEntry.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        withFrameNanos { }
                        if (appListState.layoutInfo.visibleItemsInfo.any { it.key == target.packageName }) {
                            target.requester?.requestFocus()
                        }
                        target.consumed()
                    }
                }
                TopLevelPagerHost(
                    modifier = if (!useWideLayout && focusReturn != null)
                        Modifier.identityPage(homeVisibility, identityPair, detail = false, identityMillis) else Modifier,
                    state = pagerState,
                    swipeEnabled = swipeEnabled,
                    showNavigation = showTopLevelNavigation,
                    useWideLayout = useWideLayout,
                ) { page ->
                    when (topLevelRoutes[page]) {
                        Destinations.HOME -> {
                            if ((isCompact || !useWideLayout) && selectedHomeApp != null) {
                                AppInfoScreen(appId = selectedHomeApp, navigateBack = { onSelectHomeApp(null) }, interceptNavigationBack = true)
                            } else if (isCompact || !useWideLayout) {
                                CompositionLocalProvider(
                                    LocalIdentityLayout provides identityLayout.takeIf { motion },
                                    LocalIdentityDuration provides identityMillis,
                                    LocalIdentityRoute provides homeVisibility,
                                    LocalReturnToAppRow provides focusReturn,
                                ) {
                                    MainScreen(
                                        listState = appListState,
                                        navigateToAppScreen = { app ->
                                            if (navController.currentBackStackEntry == homeEntry) {
                                                navController.navigate("${Destinations.APP_INFO}/${Uri.encode(app.packageName)}")
                                                homeEntry.savedStateHandle["row.focus"] = app.packageName
                                                navController.currentBackStackEntry?.savedStateHandle?.apply {
                                                    set("row.label", app.label)
                                                    set("row.locale", app.localeTag)
                                                    set("row.system", app.isSystemApp)
                                                }
                                            }
                                        },
                                        navigateToSystemLanguages = {
                                            navigateToTopLevel(Destinations.SYSTEM_LANGUAGES)
                                        },
                                        navigateToConfigurations = {
                                            navigateToTopLevel(Destinations.CONFIGURATIONS)
                                        },
                                        navigateToAbout = { navigateToTopLevel(Destinations.ABOUT) },
                                        hasGrantedShizukuPermission = hasGrantedShizukuPermission,
                                        onRequestShizukuPermission = onRequestShizukuPermission,
                                        onOpenShizuku = onOpenShizuku,
                                        showBottomNavigation = isCompact,
                                        tabScrollCoordinator = tabScrollCoordinator,
                                    )
                                }
                            } else {
                                LargeHomeScreen(
                                    selectedApp = selectedHomeApp,
                                    onSelectApp = { onSelectHomeApp(it) },
                                    onCloseApp = { onSelectHomeApp(null) },
                                    mainListState = appListState,
                                    tabScrollCoordinator = tabScrollCoordinator,
                                    navigateToSystemLanguages = {
                                        navigateToTopLevel(Destinations.SYSTEM_LANGUAGES)
                                    },
                                    navigateToConfigurations = {
                                        navigateToTopLevel(Destinations.CONFIGURATIONS)
                                    },
                                    navigateToAbout = { navigateToTopLevel(Destinations.ABOUT) },
                                    hasGrantedShizukuPermission = hasGrantedShizukuPermission,
                                    onRequestShizukuPermission = onRequestShizukuPermission,
                                    onOpenShizuku = onOpenShizuku,
                                )
                            }
                        }
                        Destinations.SYSTEM_LANGUAGES -> {
                            SystemLanguagesScreen(
                                navigateToHome = { navigateToTopLevel(Destinations.HOME) },
                                navigateToConfigurations = {
                                    navigateToTopLevel(Destinations.CONFIGURATIONS)
                                },
                                navigateToAbout = { navigateToTopLevel(Destinations.ABOUT) },
                                hasGrantedShizukuPermission = hasGrantedShizukuPermission,
                                onRequestShizukuPermission = onRequestShizukuPermission,
                                onOpenShizuku = onOpenShizuku,
                                showBottomNavigation = isCompact,
                                tabScrollCoordinator = tabScrollCoordinator,
                            )
                        }
                        Destinations.CONFIGURATIONS -> {
                            ConfigurationsScreen(
                                navigateToHome = { navigateToTopLevel(Destinations.HOME) },
                                navigateToSystemLanguages = {
                                    navigateToTopLevel(Destinations.SYSTEM_LANGUAGES)
                                },
                                navigateToAbout = { navigateToTopLevel(Destinations.ABOUT) },
                                onOpenConfiguration = { configurationId ->
                                    navController.navigate(
                                        "${Destinations.CONFIGURATION_DETAIL}/${Uri.encode(configurationId)}",
                                    )
                                },
                                showBottomNavigation = isCompact,
                                useWideLayout = useWideLayout,
                                tabScrollCoordinator = tabScrollCoordinator,
                            )
                        }
                        Destinations.SETTINGS -> {
                            SettingsScreen(
                                pane = settingsPane,
                                shared = identityLayout,
                                route = homeVisibility,
                                onOpenCategory = { openSettingsCategory(homeEntry, it) },
                                onOpenAbout = { navigateToTopLevel(Destinations.ABOUT) },
                                tabScrollCoordinator = tabScrollCoordinator,
                            )
                        }
                        Destinations.ABOUT -> {
                            AboutScreen(tabScrollCoordinator = tabScrollCoordinator)
                        }
                    }
                }
            }

            composable(
                route = "${Destinations.SETTINGS_CATEGORY}/{category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType }),
            ) { entry ->
                val category = SettingsCategory.entries.firstOrNull { it.name == entry.arguments?.getString("category") }
                    ?: SettingsCategory.Languages
                SettingsScreen(
                    category = category,
                    pane = settingsPane,
                    shared = identityLayout,
                    route = this,
                    onOpenCategory = { openSettingsCategory(entry, it) },
                    onOpenAbout = { navigateToTopLevel(Destinations.ABOUT) },
                    navigateBack = {
                        val required = if (settingsPane.wide) Lifecycle.State.STARTED else Lifecycle.State.RESUMED
                        if (entry.lifecycle.currentState.isAtLeast(required) && navController.currentBackStackEntry == entry) {
                            navController.popBackStack()
                        }
                    },
                )
            }

            composable(
                route = "${Destinations.CONFIGURATION_DETAIL}/{configuration_id}",
                arguments = listOf(navArgument("configuration_id") { type = NavType.StringType }),
            ) { backStackEntry ->
                val configurationId = backStackEntry.arguments
                    ?.getString("configuration_id")
                    ?: return@composable
                // Round-8 038: a completed live edit REPLACES this route with the
                // derived configuration instead of stacking a second detail on
                // top, and hands the edited row's package to the new page as its
                // scroll anchor (consumed exactly once, then cleared).
                var detailAnchorPackage by remember { mutableStateOf<String?>(null) }
                ConfigurationDetailScreen(
                    configurationId = configurationId,
                    navigateBack = { navController.navigateUp() },
                    onConfigurationReplaced = { newConfigurationId, anchorPackage ->
                        detailAnchorPackage = anchorPackage.takeIf(String::isNotBlank)
                        val currentEntryId = navController.currentBackStackEntry?.id
                        navController.navigate(
                            "${Destinations.CONFIGURATION_DETAIL}/${Uri.encode(newConfigurationId)}",
                        ) {
                            if (currentEntryId != null) {
                                popUpTo(currentEntryId) { inclusive = true }
                            }
                            launchSingleTop = true
                        }
                    },
                    anchorPackage = detailAnchorPackage,
                    onAnchorConsumed = { detailAnchorPackage = null },
                )
            }

            composable(
                route = "${Destinations.APP_INFO}/{app_id}",
                arguments = listOf(navArgument("app_id") { type = NavType.StringType }),
            ) { backStackEntry ->
                val appId = backStackEntry.arguments?.getString("app_id") ?: return@composable
                val sourceLabel = backStackEntry.savedStateHandle.get<String>("row.label")
                val initialIdentity = sourceLabel?.let {
                    AppInfoUiState(
                        packageName = appId,
                        label = it,
                        currentLocaleTag = backStackEntry.savedStateHandle["row.locale"],
                        isSystemApp = backStackEntry.savedStateHandle["row.system"] ?: false,
                    )
                }
                val anchored = hasRowSource(backStackEntry)
                val iconKey = if (anchored && motion) identityLayout.rememberSharedContentState(appId to false) else null
                DisposableEffect(iconKey) {
                    identityPair.icon = iconKey
                    onDispose { if (identityPair.icon === iconKey) identityPair.icon = null }
                }
                val pageModifier = if (anchored) Modifier.identityPage(this, identityPair, detail = true, identityMillis) else Modifier
                CompositionLocalProvider(
                    LocalDetailIcon provides iconKey,
                    LocalIdentityLayout provides identityLayout.takeIf { motion && anchored },
                    LocalIdentityDuration provides identityMillis,
                    LocalIdentityRoute provides this,
                ) {
                    Box(Modifier.fillMaxSize().then(pageModifier)) {
                        AppInfoScreen(appId = appId, navigateBack = { navController.navigateUp() }, initialIdentity = initialIdentity)
                    }
                }
            }

            // Accept a saved pre-pager destination after an app upgrade.
            topLevelRoutes.drop(1).forEach { route ->
                composable(route) {
                    LaunchedEffect(route) { navigateToTopLevel(route) }
                }
            }
        }
    }
}
