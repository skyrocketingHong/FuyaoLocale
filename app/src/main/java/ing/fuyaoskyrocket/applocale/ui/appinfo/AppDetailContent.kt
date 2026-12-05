package ing.fuyaoskyrocket.applocale.ui.appinfo

import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppCircularProgressIndicator
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ing.fuyaoskyrocket.applocale.data.system.AppIconLoader
import ing.fuyaoskyrocket.applocale.model.LocaleOption
import ing.fuyaoskyrocket.applocale.ui.components.rememberSystemLocaleTag
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.listBottomReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.listTopReserve
import ing.fuyaoskyrocket.applocale.ui.designsystem.readableContentWidth
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LanguageGroupTransition
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LanguagePickerListStates
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LocalePickerAction
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LocalePickerUiState
import ing.fuyaoskyrocket.applocale.ui.languagepicker.languagePickerItems

/** Identity leads the directory; search and child groups give their space to choices. */
@Composable
fun AppDetailContent(
    appInfoState: AppInfoUiState,
    pickerState: LocalePickerUiState,
    iconLoader: AppIconLoader,
    listStates: LanguagePickerListStates,
    onPickerAction: (LocalePickerAction) -> Unit,
    onResetLocale: () -> Unit,
    onSelectLocale: (LocaleOption) -> Unit,
    searchActive: Boolean,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpen: () -> Unit,
    onForceStop: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    backEnabled: Boolean = true,
) {
    val systemLocaleTag = rememberSystemLocaleTag()
    val rowInset = AppUiTheme.spacing.rowOuterInset
    val contentInset = AppUiTheme.spacing.contentInset
    val currentLocaleName = remember(appInfoState.currentLocaleTag, pickerState.localeGroups) {
        pickerState.localeGroups.asSequence().flatMap { it.options.asSequence() }
            .firstOrNull { it.languageTag == appInfoState.currentLocaleTag }?.localizedDisplayName
    }
    LanguageGroupTransition(
        groupId = pickerState.selectedGroupId,
        onBack = { onPickerAction(LocalePickerAction.BackToGroups) },
        backEnabled = backEnabled,
        modifier = modifier.fillMaxSize(),
    ) { groupId, interactive ->
        // Each animated layer projects its own group; never feed the outgoing
        // layer the incoming directory. Their scroll states are independently owned.
        val visibleState = pickerState.copy(selectedGroupId = groupId)
        LazyColumn(
            state = listStates.forState(visibleState),
            modifier = Modifier.fillMaxSize().consumeWindowInsets(contentPadding),
            // Text and choice rows frame themselves using the same theme inset;
            // the list consumes only its real top and bottom chrome.
            contentPadding = PaddingValues(
                top = listTopReserve(contentPadding.calculateTopPadding()),
                bottom = listBottomReserve(contentPadding.calculateBottomPadding()),
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!searchActive && !pickerState.isInGroup && !visibleState.isInGroup) {
                item(key = "header", contentType = "identity") {
                    AppIdentityHeader(
                        packageName = appInfoState.packageName,
                        label = appInfoState.label,
                        currentLocaleTag = appInfoState.currentLocaleTag,
                        systemLocaleTag = systemLocaleTag,
                        iconLoader = iconLoader,
                        currentLocaleName = currentLocaleName,
                        onBack = { if (interactive) onBack() },
                        actions = {
                            AppDetailActions(appInfoState.packageName, interactive && !appInfoState.isLoading,
                                onOpenSearch, onOpen, onForceStop, onSettings)
                        },
                        modifier = Modifier
                            .readableContentWidth()
                            .padding(horizontal = contentInset)
                            .padding(bottom = AppUiTheme.spacing.sectionGap),
                    )
                }
            }
            if (appInfoState.isLoading) {
                item(key = "loading") { AppCircularProgressIndicator() }
            } else languagePickerItems(
                state = visibleState,
                // The transition's interactive permit is the single gate: sort,
                // group open, pin, reset and select all route through it, so a
                // touch, key press or TalkBack action on an exiting layer is inert.
                onAction = { action -> if (interactive) onPickerAction(action) },
                onResetToSystemDefault = { if (interactive) onResetLocale() },
                onSelectLocale = { option -> if (interactive) onSelectLocale(option) },
                canPin = true,
                systemLocaleTag = systemLocaleTag,
                contentModifier = Modifier
                    .readableContentWidth()
                    .padding(horizontal = contentInset),
                rowModifier = Modifier
                    .readableContentWidth()
                    .padding(horizontal = rowInset),
                showSearchField = false,
            )
        }
    }
}
