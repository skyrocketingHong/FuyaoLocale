package ing.fuyaoskyrocket.applocale.ui.appinfo

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import ing.fuyaoskyrocket.applocale.ui.languagepicker.rememberLanguagePickerListStates
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import ing.fuyaoskyrocket.applocale.ui.screen.pageHiltViewModel as hiltViewModel
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppCircularProgressIndicator
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppScaffold
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppSnackbarHost
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.rememberAppSnackbarHostState
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LocalePickerAction
import ing.fuyaoskyrocket.applocale.ui.languagepicker.LocalePickerEvent
import kotlinx.coroutines.flow.collect

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppInfoScreen(
    appId: String,
    navigateBack: () -> Unit,
    viewModel: AppInfoViewModel = hiltViewModel(),
    backEnabled: Boolean = true,
    interceptNavigationBack: Boolean = false,
    initialIdentity: AppInfoUiState? = null,
) {
    val loadedState by viewModel.uiState.collectPageUiState()
    val appInfoState = if (loadedState.packageName == appId) loadedState else initialIdentity ?: AppInfoUiState()
    val pickerState by viewModel.pickerState.collectPageUiState()
    val ctx = LocalContext.current
    val displayLocaleTag = LocalConfiguration.current.locales[0].toLanguageTag()
    val snackbarHostState = rememberAppSnackbarHostState()

    LaunchedEffect(appId, displayLocaleTag) {
        viewModel.initFromPackage(appId)
    }

    // One collector handles picker feedback and language-write failures.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.events.collect { event ->
            val msg = when (event) {
                is LocalePickerEvent.Pinned ->
                    ctx.getString(R.string.pinned_ok, event.displayName)
                is LocalePickerEvent.Unpinned ->
                    ctx.getString(R.string.unpinned, event.displayName)
                LocalePickerEvent.ChangeFailed ->
                    ctx.getString(R.string.configuration_edit_apply_failed)
            }
            snackbarHostState.showSnackbar(msg)
        }
        }
    }

    var searchExpanded by rememberSaveable(appId) { mutableStateOf(false) }
    val searchActive = searchExpanded || pickerState.query.isNotBlank()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val listStates = rememberLanguagePickerListStates(pickerState, contentKey = appId)
    val closeSearch = {
        searchExpanded = false
        viewModel.onPickerAction(LocalePickerAction.QueryChanged(""))
        keyboard?.hide()
        focusManager.clearFocus()
    }
    val handleTopBarBack: () -> Unit = {
        when {
            searchActive -> closeSearch()
            pickerState.isInGroup -> viewModel.onPickerAction(LocalePickerAction.BackToGroups)
            else -> navigateBack()
        }
    }
    val openApp: () -> Unit = {
        viewModel.getOpenIntent()
            ?.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
            ?.let { ctx.startActivity(it) }
    }
    val openSettings: () -> Unit = {
        ctx.startActivity(viewModel.getSettingsIntent().apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK })
    }
    // Group back is owned by the seekable child transition below. Search/IME
    // close independently; phone route back stays with the outer NavHost.
    val imeVisible = WindowInsets.isImeVisible
    BackHandler(
        enabled = backEnabled && !imeVisible &&
            (searchActive || (interceptNavigationBack && !pickerState.isInGroup)),
        onBack = handleTopBarBack,
    )
    AppScaffold(
        topBar = {
            AppDetailTopBar(
                state = appInfoState,
                showNavigationBar = (appInfoState.isLoading && initialIdentity == null) || pickerState.isInGroup,
                searchExpanded = searchExpanded,
                query = pickerState.query,
                onBack = handleTopBarBack,
                onOpenSearch = { searchExpanded = true },
                onCloseSearch = closeSearch,
                onQueryChange = { viewModel.onPickerAction(LocalePickerAction.QueryChanged(it)) },
                onOpen = openApp,
                onForceStop = { viewModel.forceStop() },
                onSettings = openSettings,
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = AppUiTheme.palette.background,
    ) { innerPadding ->
        if (appInfoState.isLoading && initialIdentity == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                AppCircularProgressIndicator()
            }
            return@AppScaffold
        }

        AppDetailContent(
            appInfoState = appInfoState,
            pickerState = pickerState,
            iconLoader = viewModel.appIconLoader,
            listStates = listStates,
            backEnabled = backEnabled && !searchActive,
            onPickerAction = viewModel::onPickerAction,
            onResetLocale = { viewModel.onResetLocale() },
            searchActive = searchActive,
            onBack = handleTopBarBack,
            onOpenSearch = { searchExpanded = true },
            onOpen = openApp,
            onForceStop = { viewModel.forceStop() },
            onSettings = openSettings,
            onSelectLocale = { option ->
                // Business write first, then the search presentation collapses
                // (query, focus, IME), and only then the return-to-directory move.
                viewModel.onSelectLocale(option)
                if (searchActive) closeSearch()
                viewModel.onPickerAction(
                    LocalePickerAction.BackToGroups
                )
            },
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
        )
    }
}
