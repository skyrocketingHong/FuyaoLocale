package ing.fuyaoskyrocket.applocale.ui.designsystem.component
import ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppControlFamily
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme

@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = AppUiTheme.textStyles.body,
    color: Color = appDefaultTextColor(),
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
    fontWeight: FontWeight? = null,
    softWrap: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoText(text, modifier, style, color, maxLines, overflow, textAlign, fontWeight, softWrap)

@Composable
fun AppText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = AppUiTheme.textStyles.body,
    color: Color = appDefaultTextColor(),
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
    fontWeight: FontWeight? = null,
    softWrap: Boolean = true,
) = ing.fuyaoskyrocket.ui.component.FuyaoText(text, modifier, style, color, maxLines, overflow, textAlign, fontWeight, softWrap)

@Composable
fun AppDivider(modifier: Modifier = Modifier) = ing.fuyaoskyrocket.ui.component.FuyaoDivider(modifier)

@Composable
private fun appDefaultTextColor(): Color = if (AppUiTheme.policy.controls == AppControlFamily.Lollipop)
    LocalLollipopContentColor.current.takeOrElse { AppUiTheme.palette.foreground } else AppUiTheme.palette.foreground
