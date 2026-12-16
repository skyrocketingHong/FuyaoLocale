package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.*

@Composable
fun AppSectionHeading(text: String, modifier: Modifier = Modifier) {
    val continuous = AppUiTheme.policy.continuousLists
    AppText(text, modifier.padding(vertical = 8.dp).semantics { heading() },
        style = if (continuous) AppUiTheme.textStyles.metadata else AppUiTheme.textStyles.itemTitle,
        fontWeight = if (continuous) FontWeight.Bold else null,
        color = if (continuous) AppUiTheme.palette.muted else AppUiTheme.palette.accent)
}

/** Sections remain continuous on the page background; children consume their own insets. */
@Composable
fun AppInfoSection(title: String?, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier) {
        if (title != null) AppPreferenceCategory(title)
        content()
    }
}

@Composable
fun AppInfoSectionDivider(modifier: Modifier = Modifier) {
    if (!AppUiTheme.policy.continuousLists) AppDivider(modifier.padding(horizontal = AppUiTheme.spacing.contentInset))
}

@Composable
fun appInfoTopInset(top: Dp): Dp = listTopReserve(top)

@Composable
fun AppBooleanPreference(title: String, summary: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    ing.fuyaoskyrocket.ui.component.FuyaoSwitchPreference(title, checked, onChange, summary = summary, enabled = enabled)
}
