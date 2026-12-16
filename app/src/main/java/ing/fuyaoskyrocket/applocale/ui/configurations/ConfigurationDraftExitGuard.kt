package ing.fuyaoskyrocket.applocale.ui.configurations

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import ing.fuyaoskyrocket.ui.component.FuyaoScrollEdge
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.LocalAppContentPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppSpacing
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppFilledTonalButton
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppModalBottomSheet
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppText
import ing.fuyaoskyrocket.applocale.ui.designsystem.component.AppTextButton
import ing.fuyaoskyrocket.applocale.ui.screen.collectPageUiState

@Stable
class ConfigurationDraftExitGuard {
    private val handlers = linkedMapOf<Any, (() -> Unit) -> Unit>()
    var isBlocking by mutableStateOf(false)
        private set

    fun requestExit(onExit: () -> Unit) {
        val handler = handlers.values.lastOrNull()
        if (handler == null) onExit() else handler(onExit)
    }

    internal fun register(owner: Any, handler: (() -> Unit) -> Unit) {
        handlers[owner] = handler
        isBlocking = handlers.isNotEmpty()
    }

    internal fun unregister(owner: Any) {
        handlers.remove(owner)
        isBlocking = handlers.isNotEmpty()
    }
}

val LocalConfigurationDraftExitGuard = staticCompositionLocalOf<ConfigurationDraftExitGuard?> { null }

private data class PendingDraftExit(val id: String, val onExit: () -> Unit)

internal class ConfigurationDraftExitController(
    val requestExit: (() -> Unit) -> Unit,
    val handleSaved: (ConfigurationsEvent.DraftSaved) -> Boolean,
)

@Composable
internal fun ConfigurationDraftExitHandler(
    viewModel: ConfigurationsViewModel,
    enabled: Boolean = true,
): ConfigurationDraftExitController {
    val uiState by viewModel.uiState.collectPageUiState()
    val latestState by rememberUpdatedState(uiState)
    val guard = LocalConfigurationDraftExitGuard.current
    val owner = remember { Any() }
    val alive = remember { AtomicBoolean(true) }
    DisposableEffect(Unit) { onDispose { alive.set(false) } }
    val lifecycleOwner = LocalLifecycleOwner.current
    var pendingExit by remember { mutableStateOf<PendingDraftExit?>(null) }
    var finishingExit by remember { mutableStateOf<(() -> Unit)?>(null) }
    val requestExit: (() -> Unit) -> Unit = { onExit ->
        when {
            latestState.isSavingDraft || pendingExit != null || finishingExit != null -> Unit
            enabled && latestState.isDraftDirty -> {
                pendingExit = PendingDraftExit(UUID.randomUUID().toString(), onExit)
            }
            else -> onExit()
        }
    }
    val latestRequest by rememberUpdatedState(requestExit)
    val handleSaved: (ConfigurationsEvent.DraftSaved) -> Boolean = { event ->
        val matchingExit = pendingExit?.takeIf { it.id == event.exitRequestId }
        if (matchingExit == null) {
            false
        } else {
            finishingExit = matchingExit.onExit
            pendingExit = null
            true
        }
    }
    val blocking = enabled && (uiState.isDraftDirty || uiState.isSavingDraft ||
        pendingExit != null || finishingExit != null)
    DisposableEffect(guard, lifecycleOwner, blocking) {
        fun update() {
            if (blocking && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                guard?.register(owner) { latestRequest(it) }
            } else {
                guard?.unregister(owner)
            }
        }
        val observer = LifecycleEventObserver { _, _ -> update() }
        lifecycleOwner.lifecycle.addObserver(observer)
        update()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            guard?.unregister(owner)
        }
    }

    AppModalBottomSheet(
        visible = pendingExit != null,
        title = stringResource(R.string.configuration_unsaved_title),
        onDismiss = { if (!uiState.isSavingDraft) pendingExit = null },
        onDismissFinished = {
            val continuation = finishingExit
            finishingExit = null
            if (alive.get() && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                continuation?.invoke()
            }
        },
    ) {
        val scroll = rememberScrollState()
        val padding = LocalAppContentPadding.current
        Column(
            modifier = Modifier.fillMaxWidth().FuyaoScrollEdge(padding.calculateTopPadding(), scroll)
                .verticalScroll(scroll, overscrollEffect = null).padding(padding).padding(AppUiTheme.spacing.contentInset),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            AppText(stringResource(R.string.configuration_unsaved_message), style = AppUiTheme.textStyles.body)
            if (uiState.draftConfiguration?.entries?.isEmpty() == true) {
                AppText(stringResource(R.string.configuration_empty_draft), style = AppUiTheme.textStyles.body)
            }
            AppFilledTonalButton(
                text = stringResource(R.string.configuration_save_as_new),
                enabled = !uiState.isEditBusy && uiState.draftConfiguration?.entries?.isNotEmpty() == true,
                onClick = {
                    uiState.selectedConfigurationId?.let { id ->
                        pendingExit?.let { viewModel.saveDraft(id, it.id) }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            AppTextButton(
                text = stringResource(R.string.configuration_discard_changes),
                enabled = !uiState.isSavingDraft,
                onClick = {
                    uiState.selectedConfigurationId?.let(viewModel::discardDraft)
                    finishingExit = pendingExit?.onExit
                    pendingExit = null
                },
                modifier = Modifier.fillMaxWidth(),
            )
            AppTextButton(
                text = stringResource(R.string.configuration_continue_editing),
                enabled = !uiState.isSavingDraft,
                onClick = { pendingExit = null },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    return ConfigurationDraftExitController(requestExit, handleSaved)
}
