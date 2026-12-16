package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppPickerPresentation
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.animateLayoutSize

/**
 * Theme-aware modal bottom sheet. The Miuix style shows the native miuix window
 * bottom sheet; the other styles keep the Material 3 modal sheet.
 *
 * The wrapper stays in composition while hidden so the exit animation survives:
 * [onDismiss] only asks the parent to flip [visible] back to false, and
 * [onDismissFinished] runs once after the window has actually finished closing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModalBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    onDismissFinished: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    ing.fuyaoskyrocket.ui.component.FuyaoScrollableSheet(
        visible, onDismiss, title, modifier, onDismissFinished,
    ) { padding ->
        androidx.compose.runtime.CompositionLocalProvider(LocalAppContentPadding provides padding, content = content)
    }
}

/** Keeps the native sheet viewport fixed and lets centered dialogs wrap shorter lists. */
@Composable
internal fun AppPickerWindowContent(isLoading: Boolean, content: @Composable (Modifier) -> Unit) {
    val nativeSheet = AppUiTheme.policy.picker == AppPickerPresentation.NativeBottomSheet
    val viewport = if (nativeSheet) Modifier.fillMaxHeight(0.9f)
        else Modifier.animateLayoutSize(Alignment.TopCenter)
    Box(Modifier.fillMaxWidth().then(viewport), contentAlignment = Alignment.TopCenter) {
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                AppCircularProgressIndicator()
            }
        } else {
            content(if (nativeSheet) Modifier.fillMaxHeight() else Modifier)
        }
    }
}
