package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import ing.fuyaoskyrocket.ui.motion.rememberSelectionPanelMotion
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalGlassNavigationBarVisibility
import ing.fuyaoskyrocket.applocale.ui.designsystem.SelectionPresentation
import ing.fuyaoskyrocket.applocale.ui.designsystem.shouldShowBatchBar

/** Selection intent, independent of contextual bars and bottom action panels. */
data class AppSelectionState(
    val count: Int,
    val applying: Boolean,
    val onClose: () -> Unit,
    val onSelectAll: () -> Unit,
    val onClear: () -> Unit,
    val onApply: () -> Unit,
)

@Composable
fun AppSelectionScaffold(
    selection: AppSelectionState?,
    topBar: @Composable () -> Unit,
    snackbarHostState: AppSnackbarHostState,
    containerColor: Color = AppUiTheme.palette.background,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    var lastSelection by remember { mutableStateOf<AppSelectionState?>(null) }
    SideEffect { if (selection != null && lastSelection != selection) lastSelection = selection }
    val renderSelection = selection ?: lastSelection
    val contextBar = AppUiTheme.components.selection == SelectionPresentation.ContextBar
    val dockVacated = shouldShowBatchBar()
    val pageActive = ing.fuyaoskyrocket.applocale.ui.screen.LocalTopLevelPageActive.current
    val showPanel = selection != null && !contextBar && dockVacated && pageActive
    val panel = rememberSelectionPanelMotion(showPanel)
    val keepPanel = !contextBar && panel.mounted
    // Keep the dock out until the selection panel has finished handing back the bottom edge.
    val dockVisibility = LocalGlassNavigationBarVisibility.current
    val suppressDock = pageActive && (selection != null || keepPanel)
    DisposableEffect(dockVisibility, suppressDock) {
        dockVisibility?.isSuppressed = suppressDock
        onDispose { dockVisibility?.isSuppressed = false }
    }
    LaunchedEffect(keepPanel, selection) {
        if (!keepPanel && selection == null) lastSelection = null
    }
    val density = LocalDensity.current
    var panelHeight by remember { mutableStateOf(0.dp) }
    AppScaffold(
        modifier = modifier,
        topLevelNavigation = true,
        contextual = selection != null,
        topBar = {
            if (selection == null) topBar()
            else SelectionTopAppBar(selection.count, selection.onClose, selection.onSelectAll, selection.onClear,
                onApply = if (contextBar) selection.onApply else null, isApplying = selection.applying)
        },
        bottomBar = {
            if (keepPanel && renderSelection != null) Box(
                panel.panel(Modifier.onSizeChanged { panelHeight = with(density) { it.height.toDp() } }),
            ) {
                BatchBottomAppBar(
                    hasSelection = selection != null && selection.count > 0,
                    isApplying = renderSelection.applying,
                    onClick = renderSelection.onApply,
                    interactive = panel.interactive,
                    selectionActions = AppBatchSelectionActions(renderSelection.count, renderSelection.onClose, renderSelection.onSelectAll, renderSelection.onClear),
                )
            }
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState, hostSlotBottom = if (keepPanel) panelHeight else 0.dp) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = containerColor,
        content = content,
    )
}
