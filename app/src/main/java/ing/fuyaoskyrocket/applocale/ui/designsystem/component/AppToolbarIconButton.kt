package ing.fuyaoskyrocket.applocale.ui.designsystem.component
import ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import ing.fuyaoskyrocket.ui.component.AppSymbol as SharedSymbol

@Composable
fun AppToolbarIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoToolbarAction(icon, contentDescription, onClick, modifier, enabled)

@Composable
fun AppToolbarIconButton(
    symbol: AppSymbol,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoToolbarAction(SharedSymbol.valueOf(symbol.name), contentDescription, onClick, modifier, enabled)
