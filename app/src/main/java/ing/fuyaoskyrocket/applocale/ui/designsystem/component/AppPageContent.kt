// Based on FuyaoPhotos eaf3172c1aecdd67df80bdec16f45a6d852bf8e4,
// FuyaoPage.kt and FuyaoFormSection.kt. AGPL-3.0-only.
// FuyaoLocale adapts the introduction and grouping to its native theme backends.
package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppControlFamily
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme

object AppPageSpacing {
    val cardInset = 20.dp
    val compact = 12.dp
    val small = 8.dp
}

/** A page's title, relevant context, and actions aligned to the content frame. */
@Composable
fun AppPageHeading(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    titleModifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppPageSpacing.small)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppPageSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationIcon?.invoke()
            AppText(
                text = title,
                modifier = Modifier.weight(1f).then(titleModifier).semantics { heading() },
                style = AppUiTheme.textStyles.pageTitle,
                maxLines = Int.MAX_VALUE,
            )
            trailing?.invoke(this)
        }
        if (!description.isNullOrBlank()) {
            AppText(description, style = AppUiTheme.textStyles.body, color = AppUiTheme.palette.muted)
        }
        content?.invoke(this)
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
        else PageSurface(Modifier.fillMaxWidth(), body)
    }
}

@Composable
private fun PageSurface(modifier: Modifier, content: @Composable () -> Unit) {
    if (AppUiTheme.policy.controls == AppControlFamily.Material3) {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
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
