package ing.fuyaoskyrocket.applocale.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.ui.AppIconOption

internal object LocaleLauncherAliases {
    const val Default = "ing.fuyaoskyrocket.applocale.LauncherDefault"
    const val Azure = "ing.fuyaoskyrocket.applocale.LauncherAzure"
    const val Obsidian = "ing.fuyaoskyrocket.applocale.LauncherObsidian"
    const val Monet = "ing.fuyaoskyrocket.applocale.LauncherMonet"
    const val Classic = "ing.fuyaoskyrocket.applocale.LauncherClassic"

    val all = listOf(Default, Azure, Obsidian, Monet, Classic)
}

@Composable
internal fun localeAppIcons(): List<AppIconOption> = listOf(
    AppIconOption(
        id = "ceramic",
        aliasName = LocaleLauncherAliases.Default,
        label = stringResource(R.string.app_icon_ceramic_label),
        previewRes = R.mipmap.ic_launcher,
        summary = stringResource(R.string.app_icon_ceramic_summary),
        isDefault = true,
    ),
    AppIconOption(
        id = "azure",
        aliasName = LocaleLauncherAliases.Azure,
        label = stringResource(R.string.app_icon_azure_label),
        previewRes = R.mipmap.ic_launcher_azure,
        summary = stringResource(R.string.app_icon_azure_summary),
    ),
    AppIconOption(
        id = "obsidian",
        aliasName = LocaleLauncherAliases.Obsidian,
        label = stringResource(R.string.app_icon_obsidian_label),
        previewRes = R.mipmap.ic_launcher_obsidian,
        summary = stringResource(R.string.app_icon_obsidian_summary),
    ),
    AppIconOption(
        id = "monet",
        aliasName = LocaleLauncherAliases.Monet,
        label = stringResource(R.string.app_icon_monet_label),
        previewRes = R.mipmap.ic_launcher_monet,
        summary = stringResource(R.string.app_icon_monet_summary),
    ),
    AppIconOption(
        id = "classic",
        aliasName = LocaleLauncherAliases.Classic,
        label = stringResource(R.string.app_icon_classic_label),
        previewRes = R.mipmap.ic_launcher_classic,
        summary = stringResource(R.string.app_icon_classic_summary),
    ),
)
