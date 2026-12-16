package ing.fuyaoskyrocket.applocale.ui.designsystem.component
import ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ing.fuyaoskyrocket.ui.component.AppSymbol as SharedSymbol

@Composable
fun AppIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) = ing.fuyaoskyrocket.ui.component.FuyaoIconButton(onClick, modifier, enabled, content)

@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoTextButton(text, onClick, modifier, enabled)

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    busyLabel: String? = null,
) = ing.fuyaoskyrocket.ui.component.FuyaoButton(text, onClick, modifier, enabled, busyLabel)

@Composable
fun AppFilledTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoTonalButton(text, onClick, modifier, enabled)

@Composable
fun AppOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    busyLabel: String? = null,
) = ing.fuyaoskyrocket.ui.component.FuyaoOutlinedButton(text, onClick, modifier, enabled, busyLabel)

@Composable
fun AppFilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) = ing.fuyaoskyrocket.ui.component.FuyaoTonalIconButton(onClick, modifier, enabled, content)

@Composable
fun AppOutlinedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) = ing.fuyaoskyrocket.ui.component.FuyaoOutlinedIconButton(onClick, modifier, enabled, content)

@Composable
fun AppIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) = ing.fuyaoskyrocket.ui.component.FuyaoIcon(imageVector, contentDescription, modifier, tint)

@Composable
fun AppSymbolIcon(
    symbol: AppSymbol,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    /** Modern-backend tint; the pre-coloured era bitmaps ignore it. */
    tint: Color = Color.Unspecified,
) = ing.fuyaoskyrocket.ui.component.AppSymbolIcon(SharedSymbol.valueOf(symbol.name), contentDescription, modifier, tint)

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoSwitch(checked, onCheckedChange, modifier, enabled)

@Composable
fun AppCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoCheckbox(checked, onCheckedChange, modifier, enabled)

@Composable
fun AppRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoRadioButton(selected, onClick, modifier, enabled)

@Composable
fun AppCircularProgressIndicator(
    modifier: Modifier = Modifier,
    strokeWidth: androidx.compose.ui.unit.Dp? = null,
) = ing.fuyaoskyrocket.ui.component.FuyaoCircularProgress(modifier, strokeWidth)

@Composable
fun AppLinearProgressIndicator(
    modifier: Modifier = Modifier,
) = ing.fuyaoskyrocket.ui.component.FuyaoLinearProgress(modifier)
