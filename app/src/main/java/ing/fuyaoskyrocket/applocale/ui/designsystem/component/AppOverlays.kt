package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.ui.component.FuyaoDialog
import ing.fuyaoskyrocket.ui.component.FuyaoDropdownMenu
import ing.fuyaoskyrocket.ui.component.FuyaoSnackbar

typealias AppSnackbarHostState = ing.fuyaoskyrocket.ui.component.AppSnackbarHostState
typealias AppDropdownItem = ing.fuyaoskyrocket.ui.component.AppDropdownItem

@Composable
fun AppAlertDialog(
    visible: Boolean, title: String, message: String, confirmText: String, onConfirm: () -> Unit,
    dismissText: String? = null, onDismiss: () -> Unit, onDismissFinished: () -> Unit = {},
) = FuyaoDialog(visible, title, message, confirmText, onConfirm, dismissText, onDismiss, onDismissFinished)

@Composable
fun rememberAppSnackbarHostState() = ing.fuyaoskyrocket.ui.component.rememberAppSnackbarHostState()

@Composable
fun AppSnackbarHost(state: AppSnackbarHostState, modifier: Modifier = Modifier, hostSlotBottom: Dp = 0.dp) =
    FuyaoSnackbar(state, modifier, hostSlotBottom)

@Composable
fun AppDropdownMenu(expanded: Boolean, onDismiss: () -> Unit, items: List<AppDropdownItem>) =
    FuyaoDropdownMenu(expanded, onDismiss, items)
