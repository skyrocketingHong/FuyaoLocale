package ing.fuyaoskyrocket.applocale.ui.components

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ing.fuyaoskyrocket.applocale.data.system.AppIconLoader
import ing.fuyaoskyrocket.applocale.model.AppModel
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppVerticalScrollBar
import ing.fuyaoskyrocket.applocale.ui.designsystem.readableContentWidth

/**
 * Reusable, keyed installed-app list. Filtering and sorting are deliberately
 * completed before this composable receives [apps], keeping scrolling cheap. The
 * rows are continuous — no inter-row card gaps; position feedback comes from the
 * scrollbar bound to the same [LazyListState]. [header] renders as the first
 * item so the introduction and filters scroll with the directory. Loading,
 * connection and empty content keep this same list and its inset contract.
 */
@Composable
fun AppResultsList(
    apps: List<AppModel>,
    systemLocaleTag: String,
    iconLoader: AppIconLoader,
    selectedPackages: Set<String>,
    isSelectionMode: Boolean,
    onAppClick: (AppModel) -> Unit,
    onAppLongClick: (AppModel) -> Unit,
    modifier: Modifier = Modifier,
    query: String = "",
    state: LazyListState = rememberLazyListState(),
    header: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(),
    emptyContent: (@Composable () -> Unit)? = null,
    animateResults: Boolean = true,
) {
    val spatial = LocalAppMotionEnabled.current
    val duration = when {
        !spatial -> 150
        LocalInputModeManager.current.inputMode == InputMode.Keyboard -> 110
        LocalConfiguration.current.screenWidthDp >= 600 -> 150
        else -> 220
    }
    var hadResults by remember(state) { mutableStateOf(false) }
    // Read the previous layout once per result batch, before LazyColumn measures the new order.
    val previousViewport = remember(state, apps, animateResults) {
        if (hadResults && animateResults) {
            val layout = state.layoutInfo
            layout.visibleItemsInfo.filter {
                it.contentType == "app" && it.offset < layout.viewportEndOffset &&
                    it.offset + it.size > layout.viewportStartOffset
            }.mapTo(mutableSetOf()) { it.key }
        } else null
    }
    SideEffect { if (animateResults && apps.isNotEmpty()) hadResults = true }
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxHeight(),
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (header != null) {
                item(key = "list_header", contentType = "header") {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(modifier = Modifier.readableContentWidth()) {
                            header()
                        }
                    }
                }
            }
            if (apps.isEmpty() && emptyContent != null) {
                item(key = "list_state", contentType = "state") {
                    Box(
                        modifier = Modifier.readableContentWidth()
                            .padding(horizontal = AppUiTheme.spacing.contentInset),
                    ) {
                        emptyContent()
                    }
                }
            }
            items(
                items = apps,
                key = { it.packageName },
                contentType = { "app" },
            ) { app ->
                AppListItem(
                    app = app,
                    systemLocaleTag = systemLocaleTag,
                    iconLoader = iconLoader,
                    isSelected = app.packageName in selectedPackages,
                    isSelectionMode = isSelectionMode,
                    onClick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) },
                    query = query,
                    modifier = Modifier
                        .then(
                            if (animateResults) Modifier.animateItem(
                                fadeInSpec = when {
                                    previousViewport == null -> null
                                    spatial -> tween(duration / 2, delayMillis = duration / 2)
                                    else -> tween(150)
                                },
                                placementSpec = if (spatial && (previousViewport == null || app.packageName in previousViewport))
                                    tween(duration, easing = EaseInOut) else null,
                                fadeOutSpec = tween(if (spatial) duration * 3 / 10 else 150),
                            ) else Modifier,
                        )
                        .readableContentWidth()
                        .padding(horizontal = AppUiTheme.spacing.rowOuterInset),
                )
            }
        }
        AppVerticalScrollBar(
            listState = state,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}
