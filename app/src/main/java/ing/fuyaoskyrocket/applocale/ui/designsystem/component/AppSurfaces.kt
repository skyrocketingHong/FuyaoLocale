package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import ing.fuyaoskyrocket.ui.component.FuyaoCard
import ing.fuyaoskyrocket.ui.component.FuyaoSurface
import ing.fuyaoskyrocket.ui.component.AppPanel as SharedPanel
import ing.fuyaoskyrocket.ui.component.AppSectionSurface as SharedSection
import ing.fuyaoskyrocket.ui.component.AppSectionRole as SharedRole
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppComponentDefaults
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    containerColor: Color = AppUiTheme.palette.secondarySurface,
    content: @Composable ColumnScope.() -> Unit,
) = FuyaoCard(modifier, containerColor, content)

@Composable
fun AppSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    color: Color = AppUiTheme.palette.surface,
    contentColor: Color = AppUiTheme.palette.surfaceContent,
    content: @Composable () -> Unit,
) = FuyaoSurface(modifier, shape, color, contentColor, content)

@Composable
fun AppPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = AppComponentDefaults.sectionCornerRadius,
    color: Color = AppUiTheme.palette.secondarySurface,
    contentColor: Color = AppUiTheme.palette.surfaceContent,
    content: @Composable () -> Unit,
) = SharedPanel(modifier, cornerRadius, color, contentColor, content)

typealias AppSectionRole = SharedRole

@Composable
fun AppSectionSurface(
    role: AppSectionRole,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) = SharedSection(role, modifier, content)
