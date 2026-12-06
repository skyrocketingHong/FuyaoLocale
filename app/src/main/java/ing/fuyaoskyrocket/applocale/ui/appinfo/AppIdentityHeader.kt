package ing.fuyaoskyrocket.applocale.ui.appinfo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.appIdentity
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.LocalIdentityRoute
import ing.fuyaoskyrocket.applocale.ui.designsystem.motion.focusOnRouteEntry
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.data.system.AppIconLoader
import ing.fuyaoskyrocket.applocale.ui.components.AppIcon
import ing.fuyaoskyrocket.applocale.ui.components.LocaleBadge
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppLayout
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.animateLayoutSize
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppText
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppPageSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSectionRole
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSectionSurface
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSymbol
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppToolbarIconButton

/** App identity and the language actually applied; neither is a directory choice. */
@Composable
fun AppIdentityHeader(
    packageName: String,
    label: String,
    currentLocaleTag: String?,
    systemLocaleTag: String,
    iconLoader: AppIconLoader,
    modifier: Modifier = Modifier,
    currentLocaleName: String? = null,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    AppSectionSurface(AppSectionRole.Group, modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppPageSpacing.cardInset),
            verticalArrangement = Arrangement.spacedBy(AppPageSpacing.content),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppToolbarIconButton(AppSymbol.Back, stringResource(R.string.back), onBack,
                    modifier = Modifier.focusOnRouteEntry(LocalIdentityRoute.current != null))
                Spacer(Modifier.weight(1f))
                actions()
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth < 280.dp || LocalDensity.current.fontScale >= 1.5f
                if (stacked) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                        AppIcon(packageName, iconLoader, Modifier.appIdentity(packageName, title = false).size(AppLayout.appHeaderIconSize))
                        IdentityText(label, packageName)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppLayout.homeListIconTextGap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(packageName, iconLoader, Modifier.appIdentity(packageName, title = false).size(AppLayout.appHeaderIconSize))
                        IdentityText(label, packageName, Modifier.weight(1f))
                    }
                }
            }
            AppText(
                text = stringResource(R.string.about_usage_note),
                style = AppUiTheme.textStyles.body,
                color = AppUiTheme.palette.muted,
            )
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                AppText(
                    text = stringResource(R.string.current_language),
                    style = AppUiTheme.textStyles.metadata,
                    color = AppUiTheme.palette.muted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().animateLayoutSize(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val effectiveTag = currentLocaleTag?.takeIf { it.isNotBlank() } ?: systemLocaleTag
                    LocaleBadge(effectiveTag, preferRegion = true)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        AppText(
                            text = if (currentLocaleTag.isNullOrBlank()) stringResource(R.string.follow_system_language)
                                else currentLocaleName ?: currentLocaleTag,
                            style = AppUiTheme.textStyles.itemTitle,
                            maxLines = Int.MAX_VALUE,
                        )
                        if (effectiveTag.isNotBlank() && effectiveTag != currentLocaleName) {
                            SelectionContainer {
                                AppText(
                                    text = effectiveTag,
                                    style = AppUiTheme.textStyles.metadata.copy(fontFamily = FontFamily.Monospace),
                                    color = AppUiTheme.palette.muted,
                                    maxLines = Int.MAX_VALUE,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IdentityText(label: String, packageName: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        AppText(
            text = label,
            modifier = Modifier.appIdentity(packageName, title = true).semantics { heading() },
            style = AppUiTheme.textStyles.pageTitle,
            maxLines = Int.MAX_VALUE,
        )
        SelectionContainer {
            AppText(
                text = packageName,
                style = AppUiTheme.textStyles.metadata.copy(fontFamily = FontFamily.Monospace),
                color = AppUiTheme.palette.muted,
                maxLines = Int.MAX_VALUE,
            )
        }
    }
}
