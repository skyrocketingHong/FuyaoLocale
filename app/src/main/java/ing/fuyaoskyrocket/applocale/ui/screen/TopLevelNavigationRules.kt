package ing.fuyaoskyrocket.applocale.ui.screen


internal val topLevelRoutes = listOf(
    Destinations.HOME, Destinations.SYSTEM_LANGUAGES, Destinations.CONFIGURATIONS,
    Destinations.SETTINGS,
)

internal fun topLevelPageIndex(index: Int): Int = index.coerceIn(topLevelRoutes.indices)

internal fun restoredTopLevelRoute(rememberLastPage: Boolean, savedRoute: String): String {
    if (!rememberLastPage) return Destinations.HOME
    if (savedRoute == Destinations.ABOUT) return Destinations.SETTINGS
    return savedRoute.takeIf { it in topLevelRoutes } ?: Destinations.HOME
}
