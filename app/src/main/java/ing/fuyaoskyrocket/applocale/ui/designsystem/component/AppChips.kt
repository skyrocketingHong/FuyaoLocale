package ing.fuyaoskyrocket.applocale.ui.designsystem.component
import ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected

@Composable
fun AppFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    widthSample: String? = null,
) = ing.fuyaoskyrocket.ui.component.FuyaoFilterChip(selected, onClick, label, modifier, leadingIcon, widthSample)

@Composable
fun AppAssistChip(
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) = ing.fuyaoskyrocket.ui.component.FuyaoAssistChip(onClick, label, modifier, leadingIcon)
