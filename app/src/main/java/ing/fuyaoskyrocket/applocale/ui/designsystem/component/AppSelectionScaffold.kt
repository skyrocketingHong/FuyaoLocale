package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppMotion
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalGlassNavigationBarVisibility
import ing.fuyaoskyrocket.applocale.ui.designsystem.SelectionPresentation
import ing.fuyaoskyrocket.applocale.ui.designsystem.shouldShowBatchBar
import kotlin.math.roundToInt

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
    val motionEnabled = LocalAppMotionEnabled.current
    val showPanel = selection != null && !contextBar && dockVacated && pageActive
    val visible = remember { MutableTransitionState(false) }
    SideEffect {
        visible.targetState = showPanel
    }
    val transition = rememberTransition(visible, label = "SelectionPanel")
    val duration = if (motionEnabled) AppUiTheme.motion.batchEnterMillis else 0
    val animatedProgress by transition.animateFloat(
        transitionSpec = { tween(duration, easing = AppMotion.StateEasing) },
        label = "SelectionPanelProgress",
    ) {
        if (it) 1f else 0f
    }
    val progress = { if (motionEnabled) animatedProgress else if (showPanel) 1f else 0f }
    val keepPanel = !contextBar && (showPanel || (motionEnabled &&
        (visible.currentState || visible.targetState || !visible.isIdle)))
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
                Modifier.onSizeChanged { panelHeight = with(density) { it.height.toDp() } }
                    .clipToBounds()
                    .layout { measurable, constraints ->
                        val panel = measurable.measure(constraints)
                        val height = (panel.height * progress()).roundToInt()
                            .coerceIn(constraints.minHeight, constraints.maxHeight)
                        layout(panel.width, height) { panel.placeRelative(0, 0) }
                    },
            ) {
                BatchBottomAppBar(
                    hasSelection = selection != null && selection.count > 0,
                    isApplying = renderSelection.applying,
                    onClick = renderSelection.onApply,
                    presentationProgress = progress,
                    interactive = showPanel,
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
