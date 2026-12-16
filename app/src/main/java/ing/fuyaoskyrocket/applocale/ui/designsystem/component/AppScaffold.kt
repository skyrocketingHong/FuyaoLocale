package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme

internal val LocalAppContentPadding = compositionLocalOf<PaddingValues> { PaddingValues() }

/** FuyaoUI measures the system edges, toolbar, selection panel and navigation dock once. */
@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    containerColor: Color = AppUiTheme.palette.surface,
    topLevelNavigation: Boolean = false,
    contextual: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    Box(modifier.fillMaxSize()) {
        ing.fuyaoskyrocket.ui.component.FuyaoScaffold(
            safeToRecord = !contextual, topBar = topBar, bottomBar = bottomBar,
        ) { padding ->
            CompositionLocalProvider(LocalAppContentPadding provides padding) {
                content(padding)
                Box(Modifier.align(Alignment.BottomEnd).padding(padding)) { floatingActionButton() }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter)) { snackbarHost() }
    }
}
