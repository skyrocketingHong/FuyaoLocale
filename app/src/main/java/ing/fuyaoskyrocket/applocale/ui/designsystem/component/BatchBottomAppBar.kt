package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import ing.fuyaoskyrocket.ui.motion.BusySwap
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppControlFamily
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppLinearProgressIndicator
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSurface

data class AppBatchSelectionActions(val count: Int, val onClose: () -> Unit, val onSelectAll: () -> Unit, val onClear: () -> Unit)

/**
 * Selection-mode bottom bar. Material You keeps the M3 bottom app bar and the Miuix
 * style renders a miuix surface with the miuix button.
 * The selection count remains in the contextual top app bar, leaving enough
 * width here for an unclipped primary action in every supported language.
 *
 * The shared selection panel owns visibility, input handoff and button progress.
 */
@Composable
fun BatchBottomAppBar(
    hasSelection: Boolean,
    isApplying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    selectionActions: AppBatchSelectionActions? = null,
) {
    if (AppUiTheme.policy.controls == AppControlFamily.Eclair) {
        ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.EclairBatchPanel(
            requireNotNull(selectionActions), hasSelection, isApplying, onClick, modifier,
            interactive,
        )
        return
    }
    if (AppUiTheme.policy.controls == AppControlFamily.Material2) {
        androidx.compose.material.Surface(modifier = modifier,
            shape = androidx.compose.ui.graphics.RectangleShape,
            color = AppUiTheme.palette.surface, elevation = AppUiTheme.elevation.toolbar) {
            BatchBarContent(hasSelection, isApplying, interactive, onClick,
                Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = AppSpacing.lg, vertical = AppSpacing.sm))
        }
    } else if (AppUiTheme.policy.controls == AppControlFamily.Miuix ||
        AppUiTheme.style == ing.fuyaoskyrocket.applocale.ui.designsystem.AppThemeStyle.MOCHI) {
        AppSurface(modifier = modifier) {
            BatchBarContent(
                hasSelection = hasSelection,
                isApplying = isApplying,
                interactive = interactive,
                onClick = onClick,
                // Insets and paddings sit on the constant box rather than the
                // button, so the container height is identical in every state.
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
            )
        }
    } else {
        BottomAppBar(modifier = modifier) {
            BatchBarContent(
                hasSelection = hasSelection,
                isApplying = isApplying,
                interactive = interactive,
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.lg),
            )
        }
    }
}

@Composable
private fun BatchBarContent(
    hasSelection: Boolean,
    isApplying: Boolean,
    interactive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BusySwap(isApplying, modifier, action = {
        AppButton(
            text = stringResource(R.string.set_language),
            onClick = onClick,
            enabled = hasSelection && interactive && !isApplying,
            modifier = Modifier.fillMaxWidth(),
        )
    }, progress = { AppLinearProgressIndicator(modifier = Modifier.fillMaxWidth()) })
}
