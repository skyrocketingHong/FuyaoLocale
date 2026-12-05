// Based on FuyaoPhotos eaf3172c1aecdd67df80bdec16f45a6d852bf8e4,
// FuyaoPage.kt and FuyaoFormSection.kt. AGPL-3.0-only.
// FuyaoLocale adapts the introduction and grouping to its native theme backends.
package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppControlFamily
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme

object AppPageSpacing {
    val content = 20.dp
    val cardInset = 20.dp
    val compact = 12.dp
    val small = 8.dp
}

@Composable
fun AppPageIntro(
    title: String,
    description: String,
    symbol: AppSymbol,
    modifier: Modifier = Modifier,
    showTitle: Boolean = true,
    navigationIcon: (@Composable () -> Unit)? = null,
    actionsInSeparateColumn: Boolean = false,
    titleModifier: Modifier = Modifier,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
) {
    PageSurface(modifier.fillMaxWidth(), intro = true) {
        BoxWithConstraints(Modifier.padding(AppPageSpacing.cardInset)) {
            val heading: @Composable (Modifier) -> Unit = { headingModifier ->
                Column(headingModifier.then(titleModifier), verticalArrangement = Arrangement.spacedBy(AppPageSpacing.compact)) {
                    if (showTitle) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (navigationIcon != null) navigationIcon()
                            else Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                AppSymbolIcon(symbol, null, Modifier.size(24.dp), tint = AppUiTheme.palette.accent)
                            }
                            AppText(
                                title,
                                Modifier.weight(1f).semantics { heading() },
                                style = if (AppUiTheme.policy.controls == AppControlFamily.Material3) MaterialTheme.typography.headlineSmall
                                else AppUiTheme.textStyles.pageTitle,
                            )
                        }
                    }
                    if (description.isNotBlank()) {
                        AppText(description, style = AppUiTheme.textStyles.body, color = AppUiTheme.palette.muted)
                    }
                }
            }
            if (actions != null && actionsInSeparateColumn && maxWidth >= 640.dp && LocalDensity.current.fontScale <= 1.3f) {
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.Top) {
                    heading(Modifier.weight(1f))
                    Column(Modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(AppPageSpacing.compact), content = actions)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(AppPageSpacing.content)) {
                    heading(Modifier)
                    if (actions != null) Column(verticalArrangement = Arrangement.spacedBy(AppPageSpacing.compact), content = actions)
                }
            }
        }
    }
}

@Composable
fun AppFormSection(
    title: String? = null,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(AppPageSpacing.cardInset),
    verticalSpacing: Dp = AppPageSpacing.compact,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppPageSpacing.small)) {
        if (title != null) AppPreferenceCategory(title)
        val body: @Composable () -> Unit = {
            Column(Modifier.padding(contentPadding), verticalArrangement = Arrangement.spacedBy(verticalSpacing), content = content)
        }
        if (AppUiTheme.policy.continuousLists) body()
        else PageSurface(Modifier.fillMaxWidth(), intro = false, body)
    }
}

@Composable
private fun PageSurface(modifier: Modifier, intro: Boolean, content: @Composable () -> Unit) {
    if (AppUiTheme.policy.controls == AppControlFamily.Material3) {
        Surface(
            modifier = modifier,
            shape = if (intro) MaterialTheme.shapes.extraLarge else MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            content = content,
        )
    } else {
        AppSectionSurface(AppSectionRole.Group, modifier, content)
    }
}

/** Historical scaffolds own their status inset; modern pages reserve it once. */
@Composable
fun AppPageHeaderInset() {
    if (!AppUiTheme.policy.continuousLists) {
        Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars.union(WindowInsets.captionBar)))
    }
}
