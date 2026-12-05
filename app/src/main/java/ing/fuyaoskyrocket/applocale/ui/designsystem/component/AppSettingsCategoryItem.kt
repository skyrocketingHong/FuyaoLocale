package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppControlFamily
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppComponentDefaults
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme

@Composable
fun AppSettingsCategoryItem(
    title: String,
    summary: String?,
    symbol: AppSymbol,
    selected: Boolean?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (selected == null) {
        AppSettingsRow(
            title = title,
            summary = summary,
            titleMaxLines = Int.MAX_VALUE,
            summaryMaxLines = Int.MAX_VALUE,
            leading = { AppSymbolIcon(symbol, null) },
            trailing = { AppSymbolIcon(AppSymbol.Forward, null, tint = AppUiTheme.palette.muted) },
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
        )
        return
    }
    if (AppUiTheme.policy.controls == AppControlFamily.Material3) {
        NavigationDrawerItem(
            label = { Text(title, style = MaterialTheme.typography.labelLarge) },
            selected = selected,
            onClick = onClick,
            icon = { AppSymbolIcon(symbol, null, Modifier.size(24.dp)) },
            modifier = modifier.fillMaxWidth(),
        )
    } else if (AppUiTheme.policy.continuousLists) {
        AppListRow(
            title = title,
            subtitle = summary,
            selected = selected,
            onClick = onClick,
            leading = { AppSymbolIcon(symbol, null, Modifier.size(24.dp)) },
            leadingSize = 24.dp,
            modifier = modifier.fillMaxWidth().semantics { this.selected = selected },
        )
    } else {
        val contentColor = if (selected) AppUiTheme.palette.onSelected else AppUiTheme.palette.foreground
        AppSurface(
            shape = AppComponentDefaults.rowShape,
            modifier = modifier.fillMaxWidth(),
            color = if (selected) AppUiTheme.palette.selected else Color.Transparent,
            contentColor = contentColor,
        ) {
            AppSettingsRow(
                title = title,
                summary = summary,
                titleMaxLines = Int.MAX_VALUE,
                summaryMaxLines = Int.MAX_VALUE,
                titleColor = contentColor,
                summaryColor = if (selected) contentColor else AppUiTheme.palette.muted,
                leading = { AppSymbolIcon(symbol, null, Modifier.size(24.dp), tint = contentColor) },
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().semantics { this.selected = selected },
            )
        }
    }
}
