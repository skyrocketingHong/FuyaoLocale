package ing.fuyaoskyrocket.applocale.ui.designsystem.component
import ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme

@Composable
fun AppLocaleChoiceRow(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(
        start = AppUiTheme.spacing.contentInset - AppUiTheme.spacing.rowOuterInset,
        top = AppSpacing.md,
        end = 0.dp,
        bottom = AppSpacing.md,
    ),
    titleMaxLines: Int = 2,
    subtitleMaxLines: Int = 2,
) = ing.fuyaoskyrocket.ui.component.FuyaoChoiceRow(title, subtitle, selected, onSelect, modifier, leading, trailingAction, contentPadding, titleMaxLines, subtitleMaxLines)
