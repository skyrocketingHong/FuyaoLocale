package ing.fuyaoskyrocket.applocale.ui.screen

import android.net.Uri
import androidx.compose.animation.togetherWith
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.*
import ing.fuyaoskyrocket.ui.Destination
import ing.fuyaoskyrocket.ui.LocalAppearance
import ing.fuyaoskyrocket.ui.BackAnimation
import ing.fuyaoskyrocket.applocale.ui.screen.settings.localeMotionOptions
import ing.fuyaoskyrocket.applocale.ui.designsystem.localeThemeCatalog
import ing.fuyaoskyrocket.applocale.ui.screen.about.localeAbout
import ing.fuyaoskyrocket.ui.app.LocalTabAnimation
import ing.fuyaoskyrocket.ui.app.SettingsPages
import ing.fuyaoskyrocket.ui.app.fuyaoPage
import ing.fuyaoskyrocket.ui.glass.FuyaoGlassNavigation
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppThemeStyle
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppColorMode
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppearanceRequester
import ing.fuyaoskyrocket.applocale.data.preferences.BooleanPreference
import ing.fuyaoskyrocket.applocale.R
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
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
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
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.Lifecycle
import androidx.window.core.layout.WindowSizeClass
import ing.fuyaoskyrocket.applocale.ui.appinfo.AppInfoScreen
import ing.fuyaoskyrocket.applocale.ui.components.AppNavigationDestination
import ing.fuyaoskyrocket.applocale.ui.configurations.ConfigurationsScreen
import ing.fuyaoskyrocket.applocale.ui.configurations.ConfigurationDetailScreen
import ing.fuyaoskyrocket.applocale.ui.configurations.ConfigurationDraftExitGuard
import ing.fuyaoskyrocket.applocale.ui.configurations.LocalConfigurationDraftExitGuard
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import ing.fuyaoskyrocket.applocale.ui.main.LargeHomeScreen
import ing.fuyaoskyrocket.applocale.ui.main.MainScreen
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
    LaunchedEffect(pagerState) {
        // Saved PagerState from the five-tab layout may still point to the old About index.
        val page = pagerState.currentPage
        val restoredPage = topLevelPageIndex(page)
        if (page != restoredPage) pagerState.requestScrollToPage(restoredPage)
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
    val currentRoute = if (currentNavRoute == Destinations.HOME) topLevelRoutes[topLevelPageIndex(pagerState.settledPage)] else currentNavRoute
    val currentDestination = when (currentRoute) {
        Destinations.SYSTEM_LANGUAGES -> AppNavigationDestination.SystemLanguages
        Destinations.CONFIGURATIONS,
        "${Destinations.CONFIGURATION_DETAIL}/{configuration_id}"
        -> AppNavigationDestination.Configurations
        Destinations.SETTINGS,
        Destinations.ABOUT,
        "${Destinations.SETTINGS_CATEGORY}/{category}" -> AppNavigationDestination.Settings
        else -> AppNavigationDestination.Home
    }
    // The floating glass tab bar only belongs to the top-level destinations;
    // detail routes (app info, configuration detail) keep their bottom edge free.
    val isTopLevelDestination = (currentRoute == Destinations.HOME &&
        (useWideLayout || selectedHomeApp == null)) ||
        currentRoute == Destinations.SYSTEM_LANGUAGES ||
        currentRoute == Destinations.CONFIGURATIONS ||
        currentRoute == Destinations.SETTINGS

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

    val effect = LocalTabAnimation.current
    fun navigateToTopLevel(route: String) {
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
                if (motion) pagerState.animateScrollToPage(page, animationSpec = effect.spec)
                else pagerState.scrollToPage(page)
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

    // Only historical top tabs consume the host presentation. A modern swipe must
    // not replace the entire NavHost when the finger crosses the halfway point.
    val topLevelNavigation = if (ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme.usesTopTabs) {
        val destinations = topLevelDestinations()
        val displayed = if (currentNavRoute == Destinations.HOME) {
            destinations[topLevelPageIndex(pagerState.currentPage)].first
        } else currentDestination
        TopLevelNavigationState(displayed, destinations, ::navigateToDestination, tabScrollCoordinator::request)
    } else null

    CompositionLocalProvider(
        LocalTopLevelNavigation provides topLevelNavigation,
        LocalConfigurationDraftExitGuard provides configurationDraftExitGuard,
    ) {
        FuyaoGlassNavigation { bar ->
            LocaleGraph(
                navController = navController, selectedHomeApp = selectedHomeApp,
                onSelectHomeApp = { selectedHomeApp = it },
                isCompact = isCompact, useWideLayout = useWideLayout,
                hasGrantedShizukuPermission = hasGrantedShizukuPermission,
                onRequestShizukuPermission = onRequestShizukuPermission,
                onOpenShizuku = onOpenShizuku, navigateToTopLevel = ::navigateToTopLevel,
                tabScrollCoordinator = tabScrollCoordinator, pagerState = pagerState,
                // Retain the home dock and its exact padding behind a predictive detail. The
                // destination itself owns the dock and leaves composition with it.
                showTopLevelNavigation = isTopLevelDestination || currentNavRoute != Destinations.HOME,
                swipeEnabled = userPreferences.swipeBetweenPages && isTopLevelDestination && !configurationDraftExitGuard.isBlocking,
                blocked = configurationDraftExitGuard.isBlocking, glass = bar,
            )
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

@Composable
private fun LocaleGraph(
    glass: ing.fuyaoskyrocket.ui.GlassBar?,
    blocked: Boolean,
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
    val appMotionEnabled = LocalAppMotionEnabled.current
    val motion = appMotionEnabled
    val settingsIndex = rememberLazyListState()
    val settingsPane = remember(settingsIndex) { SettingsPaneState(settingsIndex) }
    val settingsRoute = "${Destinations.SETTINGS_CATEGORY}/{category}"
    fun localSettingsTransition(from: NavBackStackEntry, to: NavBackStackEntry) = isSettingsPaneTransition(
        wide = settingsPane.wide,
        from = from.destination.route,
        to = to.destination.route,
        pagerPage = topLevelRoutes[topLevelPageIndex(pagerState.settledPage)],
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
    val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val identityMillis = when {
        !motion -> 150
        keyboard -> 200
        !isCompact -> 300
        else -> 450
    }
    fun hasRowSource(entry: NavBackStackEntry): Boolean =
        !useWideLayout && entry.destination.route == "${Destinations.APP_INFO}/{app_id}" &&
            entry.savedStateHandle.contains("row.label")

    val destinations = topLevelDestinations().mapIndexed { index, (id, label) ->
        val symbol = when (id) {
            AppNavigationDestination.Home -> Icons.TwoTone.Translate
            AppNavigationDestination.SystemLanguages -> Icons.TwoTone.Language
            AppNavigationDestination.Configurations -> Icons.TwoTone.Bookmarks
            AppNavigationDestination.Settings -> Icons.TwoTone.Settings
        }
        val dockLabel = when (id) {
            AppNavigationDestination.Home -> R.string.fuyao_locale_dock_apps
            AppNavigationDestination.SystemLanguages -> R.string.fuyao_locale_dock_system
            AppNavigationDestination.Configurations -> R.string.fuyao_locale_dock_profiles
            AppNavigationDestination.Settings -> label
        }
        Destination(topLevelRoutes[index], stringResource(dockLabel), symbol)
    }
    val context = LocalContext.current
    val store = remember(context) { context.getSharedPreferences("app_theme", 0) }
    val current = LocalAppearance.current
    val request = LocalAppearanceRequester.current
    val catalog = remember { localeThemeCatalog() }
    val user = LocalUserPreferences.current
    val about = localeAbout()
    val shared = SettingsPages(navController, store, catalog, current, { next ->
        // Keep locale/appearance hand-offs and their failure recovery in the existing transaction.
        if (next.style != current.style) {
            AppThemeStyle.entries.firstOrNull { it.name == next.style.name }?.let { request?.requestTheme(it) }
        }
        if (next.mode != current.mode) request?.requestColorMode(AppColorMode.valueOf(next.mode.name))
        if (next.glass != current.glass) request?.requestGlass(next.glass)
        if (next.blur != current.blur) request?.requestMoreBlur(next.blur)
        if (next.systemFont != current.systemFont) AppUserPreferences.set(BooleanPreference.SystemFontForRetro, next.systemFont)
        if (next.motion != current.motion) AppUserPreferences.set(BooleanPreference.AnimationsEnabled, next.motion)
        if (next.backAnimation != current.backAnimation) {
            AppUserPreferences.set(BooleanPreference.PredictiveBackAnimations, next.backAnimation != BackAnimation.Disabled)
        }
        val extra = next.copy(style = current.style, mode = current.mode, glass = current.glass,
            blur = current.blur, motion = current.motion, systemFont = current.systemFont)
        if (extra != current) catalog.save(store, current, extra)
        // Old installs without a dedicated dock key must not follow future top blur changes.
        if (next.blur != current.blur && !store.contains("transparent_navigation")) {
            store.edit().putBoolean("transparent_navigation", next.transparentBar).apply()
        }
    }, destinations, glass, about, motionOptions = localeMotionOptions(), appIcons = localeAppIcons())
    SharedTransitionLayout(modifier.clipToBounds()) {
        val identityLayout = this
        ing.fuyaoskyrocket.ui.app.FuyaoNavHost(navController, Destinations.HOME, transition = { from, to ->
            when {
                !motion -> EnterTransition.None togetherWith ExitTransition.None
                localSettingsTransition(from, to) || hasRowSource(from) || hasRowSource(to) ->
                    EnterTransition.None togetherWith fadeOut(tween(identityMillis), targetAlpha = 1f)
                else -> null
            }
        }) {
            shared.install(this)
            fuyaoPage(route = Destinations.HOME) { homeEntry ->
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
                    modifier = if (appMotionEnabled && !useWideLayout && focusReturn != null)
                        Modifier.identityPage(homeVisibility, identityPair, detail = false, identityMillis) else Modifier,
                    state = pagerState,
                    swipeEnabled = swipeEnabled,
                    showNavigation = showTopLevelNavigation, useRail = !isCompact,
                    destinations = destinations, glass = glass,
                    onBlocked = if (blocked) navigateToTopLevel else null,
                    onReselect = { id ->
                        if (user.doubleTapToTop) topLevelDestinations().getOrNull(topLevelRoutes.indexOf(id))?.let {
                            tabScrollCoordinator.request(it.first)
                        }
                    },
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
                                sharedSettings = shared.rows(homeEntry),
                                pane = settingsPane,
                                shared = identityLayout,
                                route = homeVisibility,
                                onOpenCategory = { openSettingsCategory(homeEntry, it) },
                                tabScrollCoordinator = tabScrollCoordinator,
                            )
                        }
                    }
                }
            }

            fuyaoPage(
                route = "${Destinations.SETTINGS_CATEGORY}/{category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType }),
            ) { entry ->
                val category = SettingsCategory.entries.firstOrNull { it.name == entry.arguments?.getString("category") }
                    ?: SettingsCategory.AppList
                SettingsScreen(
                    sharedSettings = shared.rows(entry),
                    category = category,
                    pane = settingsPane,
                    shared = identityLayout,
                    route = this,
                    onOpenCategory = { openSettingsCategory(entry, it) },
                    navigateBack = {
                        val required = if (settingsPane.wide) Lifecycle.State.STARTED else Lifecycle.State.RESUMED
                        if (entry.lifecycle.currentState.isAtLeast(required) && navController.currentBackStackEntry == entry) {
                            navController.popBackStack()
                        }
                    },
                )
            }

            fuyaoPage(
                route = "${Destinations.CONFIGURATION_DETAIL}/{configuration_id}",
                arguments = listOf(navArgument("configuration_id") { type = NavType.StringType }),
            ) { backStackEntry ->
                val configurationId = backStackEntry.arguments
                    ?.getString("configuration_id")
                    ?: return@fuyaoPage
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

            fuyaoPage(
                route = "${Destinations.APP_INFO}/{app_id}",
                arguments = listOf(navArgument("app_id") { type = NavType.StringType }),
            ) { backStackEntry ->
                val appId = backStackEntry.arguments?.getString("app_id") ?: return@fuyaoPage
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
                val pageModifier = if (appMotionEnabled && anchored) {
                    Modifier.identityPage(this, identityPair, detail = true, identityMillis)
                } else Modifier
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
            composable(Destinations.ABOUT) {
                LaunchedEffect(Unit) { navigateToTopLevel(Destinations.SETTINGS) }
            }
        }
    }
}
