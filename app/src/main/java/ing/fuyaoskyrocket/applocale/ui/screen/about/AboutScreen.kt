package ing.fuyaoskyrocket.applocale.ui.screen.about

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ing.fuyaoskyrocket.applocale.BuildConfig
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.ui.app.About
import ing.fuyaoskyrocket.ui.app.AppRow
import ing.fuyaoskyrocket.ui.app.AppSection

private const val PROJECT_REPOSITORY_URL =
    "https://github.com/skyrocketingHong/FuyaoLocale"
private const val ORIGINAL_PROJECT_URL =
    "https://github.com/VegaBobo/Language-Selector"
private const val MULTILOCALE_URL =
    "https://github.com/Nightdavisao/MultiLocale"
private const val LIQUID_GLASS_URL =
    "https://github.com/Kyant0/AndroidLiquidGlass"
private const val MIUIX_URL =
    "https://github.com/compose-miuix-ui/miuix"

@Composable
internal fun localeAbout(): About {
    @Composable
    fun feature(id: String, title: Int, summary: Int) =
        AppRow.Info(id, stringResource(title), stringResource(summary))

    @Composable
    fun reference(url: String, name: Int, summary: Int) =
        AppRow.Link(url, stringResource(name), url, stringResource(summary))

    return About(
        description = stringResource(R.string.about_summary),
        author = "扶摇skyrocketing",
        version = stringResource(R.string.version, BuildConfig.MARKETING_VERSION, BuildConfig.BUILD_NUMBER),
        projectUrl = PROJECT_REPOSITORY_URL,
        sections = listOf(
            AppSection(stringResource(R.string.about_features), listOf(
                feature("apps", R.string.about_feature_per_app, R.string.about_feature_per_app_summary),
                feature("system", R.string.about_feature_system_languages, R.string.about_feature_system_languages_summary),
                feature("profiles", R.string.about_feature_batch, R.string.about_feature_batch_summary),
            )),
            AppSection(stringResource(R.string.about_usage_notes), listOf(
                AppRow.Info("requirements", stringResource(R.string.about_requirements),
                    listOf(stringResource(R.string.about_requirement_android), stringResource(R.string.about_requirement_shizuku),
                        stringResource(R.string.about_usage_note)).joinToString("\n")),
                feature("region", R.string.about_regional_display_statement, R.string.about_regional_display_statement_body),
            )),
            AppSection(stringResource(R.string.about_credits_and_references), listOf(
                feature("license", R.string.about_this_project, R.string.about_license),
                feature("credits", R.string.about_reference_projects, R.string.about_credits),
                reference(LIQUID_GLASS_URL, R.string.credit_liquidglass, R.string.credit_liquidglass_summary),
                reference(MIUIX_URL, R.string.credit_miuix, R.string.credit_miuix_summary),
                reference(ORIGINAL_PROJECT_URL, R.string.original_project, R.string.original_project_summary),
                reference(MULTILOCALE_URL, R.string.credit_multilocale, R.string.credit_multilocale_summary),
            )),
        ),
    )
}
