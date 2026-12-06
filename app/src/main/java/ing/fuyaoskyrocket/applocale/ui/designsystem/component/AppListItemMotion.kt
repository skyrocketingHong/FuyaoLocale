package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import ing.fuyaoskyrocket.applocale.ui.designsystem.LocalAppMotionEnabled
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppMotion

@Composable
internal fun AppSelectionSlot(visible: Boolean, content: @Composable () -> Unit) {
    if (LocalAppMotionEnabled.current) {
        AnimatedVisibility(
            visible = visible,
            enter = expandHorizontally(
                animationSpec = tween(AppMotion.BarVisibilityMillis, easing = AppMotion.StateEasing),
            ) + fadeIn(tween(AppMotion.StateColorMillis)),
            exit = shrinkHorizontally(
                animationSpec = tween(AppMotion.BarVisibilityMillis, easing = AppMotion.StateEasing),
                shrinkTowards = Alignment.End,
            ) + fadeOut(tween(AppMotion.StateColorMillis)),
        ) { content() }
    } else if (visible) {
        content()
    }
}
