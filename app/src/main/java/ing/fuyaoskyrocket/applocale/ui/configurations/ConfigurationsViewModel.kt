package ing.fuyaoskyrocket.applocale.ui.configurations

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ing.fuyaoskyrocket.applocale.data.local.FixedIdSaveResult
import ing.fuyaoskyrocket.applocale.data.repository.ApplySavedLocaleConfigurationUseCase
import ing.fuyaoskyrocket.applocale.data.repository.ConfigurationEditCoordinator
import ing.fuyaoskyrocket.applocale.data.repository.LocaleChangeNotifier
import ing.fuyaoskyrocket.applocale.data.repository.SavedLocaleConfigurationsRepository
import ing.fuyaoskyrocket.applocale.data.system.AppIconLoader
import ing.fuyaoskyrocket.applocale.data.system.DocumentAccess
import ing.fuyaoskyrocket.applocale.model.BatchLocaleResult
import ing.fuyaoskyrocket.applocale.model.ConfigurationAppProjection
import ing.fuyaoskyrocket.applocale.model.ConfigurationEditCommand
import ing.fuyaoskyrocket.applocale.model.ConfigurationEditPhase
import ing.fuyaoskyrocket.applocale.model.ConfigurationEditRejection
import ing.fuyaoskyrocket.applocale.model.ConfigurationEditState
import ing.fuyaoskyrocket.applocale.model.ConfigurationImportResult
import ing.fuyaoskyrocket.applocale.model.SavedLocaleConfiguration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.util.UUID

data class ConfigurationsUiState(
    val configurations: List<SavedLocaleConfiguration> = emptyList(),
    val isSaving: Boolean = false,
    val isImporting: Boolean = false,
    val isExporting: Boolean = false,
    val draftConfiguration: SavedLocaleConfiguration? = null,
    val isDraftDirty: Boolean = false,
    val isSavingDraft: Boolean = false,
    val applyingConfigurationId: String? = null,
    val selectedConfigurationId: String? = null,
    /** The last successful comparison for the selected configuration. */
    val detailRows: List<ConfigurationAppProjection>? = null,
    val isComparing: Boolean = false,
    val comparisonFailed: Boolean = false,
    /** Round-8 038: the live edit command's target row while it runs. */
    val editingPackageName: String? = null,
    val editingPhase: ConfigurationEditPhase? = null,
    /** An unresolved pending record (save failed or outcome unknown) blocking new edits. */
    val pendingEdit: ConfigurationEditCommand? = null,
    val pendingEditOutcomeUnknown: Boolean = false,
) {
    /** Any live or unresolved command: edit rows, apply and delete stand down. */
    val isEditBusy: Boolean
        get() = editingPackageName != null || pendingEdit != null || isSavingDraft
}

sealed interface ConfigurationsEvent {
    data class Saved(val appCount: Int) : ConfigurationsEvent
    data class DraftSaved(
        val sourceConfigurationId: String,
        val newConfigurationId: String,
        val appCount: Int,
        val exitRequestId: String?,
    ) : ConfigurationsEvent
    data object NothingToSave : ConfigurationsEvent
    data class Imported(val importedCount: Int, val replacedCount: Int) : ConfigurationsEvent
    data object ImportInvalid : ConfigurationsEvent
    data class Applied(val result: BatchLocaleResult) : ConfigurationsEvent
    data object Deleted : ConfigurationsEvent
    data object Exported : ConfigurationsEvent
    data object ExportFailed : ConfigurationsEvent
    data object Failed : ConfigurationsEvent

    /** Round-8 038 live-edit outcomes. */
    data class EditCompleted(
        val sourceConfigurationId: String,
        val packageName: String,
        val newConfigurationId: String?,
        val appliedLocaleChange: Boolean,
    ) : ConfigurationsEvent

    data class EditRejected(val reason: ConfigurationEditRejection) : ConfigurationsEvent
    data object EditApplyFailed : ConfigurationsEvent
    data object EditSaveFailed : ConfigurationsEvent
    data object EditOutcomeUnknown : ConfigurationsEvent
}

@HiltViewModel
class ConfigurationsViewModel @Inject constructor(
    private val configurationsRepository: SavedLocaleConfigurationsRepository,
    private val applySavedConfiguration: ApplySavedLocaleConfigurationUseCase,
    private val localeChangeNotifier: LocaleChangeNotifier,
    private val editCoordinator: ConfigurationEditCoordinator,
    val appIconLoader: AppIconLoader,
    private val documents: DocumentAccess,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfigurationsUiState(
        configurations = configurationsRepository.configurations.value,
        isExporting = savedStateHandle.get<String>(PENDING_EXPORT) != null,
    ))
    val uiState: StateFlow<ConfigurationsUiState> = _uiState.asStateFlow()

    private val _events = Channel<ConfigurationsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _exportRequests = Channel<String>(Channel.BUFFERED)
    val exportRequests = _exportRequests.receiveAsFlow()

    /**
     * Detail projection requests carry a generation (round-8 038): a stale job
     * for an older source configuration — or an older refresh of the same id —
     * can never overwrite a newer result.
     */
    private var detailJob: Job? = null
    private var detailGeneration = 0
    private val drafts = mutableMapOf<String, ConfigurationDraft>()
    private val comparisonRows = mutableMapOf<String, List<ConfigurationAppProjection>>()

    init {
        // The coordinator's app-level state drives this surface's mirrors and
        // one-shot events; terminal outcomes are acknowledged here exactly
        // once, so a rotation or route change never replays them.
        viewModelScope.launch {
            editCoordinator.state.collect { state ->
                when (state) {
                    is ConfigurationEditState.Running -> _uiState.update {
                        it.copy(
                            editingPackageName = state.command.packageName,
                            editingPhase = state.phase,
                            pendingEdit = null,
                            pendingEditOutcomeUnknown = false,
                        )
                    }

                    is ConfigurationEditState.Rejected -> {
                        _uiState.update { it.copy(editingPackageName = null, editingPhase = null) }
                        _events.send(ConfigurationsEvent.EditRejected(state.reason))
                        editCoordinator.acknowledge()
                    }

                    is ConfigurationEditState.ApplyFailed -> {
                        _uiState.update { it.copy(editingPackageName = null, editingPhase = null) }
                        _events.send(ConfigurationsEvent.EditApplyFailed)
                        editCoordinator.acknowledge()
                    }

                    is ConfigurationEditState.OutcomeUnknown -> _uiState.update {
                        it.copy(
                            editingPackageName = null,
                            editingPhase = null,
                            pendingEdit = state.command,
                            pendingEditOutcomeUnknown = true,
                        )
                    }

                    is ConfigurationEditState.AppliedPendingSave -> _uiState.update {
                        it.copy(
                            editingPackageName = null,
                            editingPhase = null,
                            pendingEdit = state.command,
                            pendingEditOutcomeUnknown = false,
                        )
                    }

                    is ConfigurationEditState.Completed -> {
                        _uiState.update {
                            it.copy(editingPackageName = null, editingPhase = null, pendingEdit = null)
                        }
                        _events.send(
                            ConfigurationsEvent.EditCompleted(
                                sourceConfigurationId = state.command.sourceConfigurationId,
                                packageName = state.command.packageName,
                                newConfigurationId = state.newConfigurationId,
                                appliedLocaleChange = state.appliedLocaleChange,
                            ),
                        )
                        // The wide pane's selection switches to the derived
                        // configuration here; the phone detail route follows
                        // from the event consumer.
                        state.newConfigurationId?.let(::loadDetail)
                        editCoordinator.acknowledge()
                    }

                    ConfigurationEditState.Idle -> _uiState.update {
                        it.copy(
                            editingPackageName = null,
                            editingPhase = null,
                            pendingEdit = null,
                            pendingEditOutcomeUnknown = false,
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            configurationsRepository.configurations.collect { configurations ->
                configurations.forEach { configuration ->
                    val draft = drafts[configuration.id]
                    if (draft != null && !draft.isDirty && draft.source != configuration) {
                        drafts[configuration.id] = ConfigurationDraft(configuration)
                    }
                }
                _uiState.update { state ->
                    val selectedId = state.selectedConfigurationId
                        ?.takeIf { selected -> configurations.any { it.id == selected } }
                    state.copy(
                        configurations = configurations,
                        selectedConfigurationId = selectedId,
                        draftConfiguration = selectedId?.let { drafts[it]?.configuration },
                        isDraftDirty = selectedId?.let { drafts[it]?.isDirty } == true,
                        detailRows = state.detailRows?.takeIf {
                            state.selectedConfigurationId == selectedId
                        },
                        isComparing = selectedId != null && state.isComparing,
                        comparisonFailed = selectedId != null && state.comparisonFailed,
                    )
                }
            }
        }
    }

    fun saveCurrentChanges() {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val configuration = configurationsRepository.saveCurrentModifiedApps()
                _events.send(
                    if (configuration == null) {
                        ConfigurationsEvent.NothingToSave
                    } else {
                        ConfigurationsEvent.Saved(configuration.appCount)
                    },
                )
            } catch (_: Exception) {
                _events.send(ConfigurationsEvent.Failed)
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun apply(configurationId: String) {
        if (_uiState.value.applyingConfigurationId != null || _uiState.value.isEditBusy ||
            drafts[configurationId]?.isDirty == true
        ) return
        val configuration = _uiState.value.configurations.firstOrNull { it.id == configurationId } ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(applyingConfigurationId = configurationId) }
            try {
                val result = applySavedConfiguration(configuration)
                val changedPackages = configuration.entries
                    .map { it.packageName }
                    .filterNot { it in result.failedPackages }
                localeChangeNotifier.publish(changedPackages)
                _events.send(ConfigurationsEvent.Applied(result))
            } catch (_: Exception) {
                _events.send(ConfigurationsEvent.Failed)
            } finally {
                _uiState.update { it.copy(applyingConfigurationId = null) }
            }
            if (_uiState.value.selectedConfigurationId == configurationId) {
                refreshSelectedComparison()
            }
        }
    }

    fun importConfiguration(uri: Uri) {
        if (_uiState.value.isImporting) return
        _uiState.update { it.copy(isImporting = true) }
        viewModelScope.launch {
            try {
                val serialized = documents.read(uri)
                when (val result = configurationsRepository.importSerialized(serialized)) {
                    is ConfigurationImportResult.Success -> {
                        _events.send(ConfigurationsEvent.Imported(result.importedCount, result.replacedCount))
                        refreshSelectedComparison()
                    }
                    ConfigurationImportResult.InvalidFormat -> _events.send(ConfigurationsEvent.ImportInvalid)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _events.send(ConfigurationsEvent.ImportInvalid)
            } finally {
                _uiState.update { it.copy(isImporting = false) }
            }
        }
    }

    // IntentX ProfileExportViewModel: stage the snapshot before opening the picker.
    // The SavedStateHandle stores only a cache identifier across Activity recreation.
    fun exportConfiguration(configurationId: String, fileName: String) {
        if (_uiState.value.isExporting) return
        _uiState.update { it.copy(isExporting = true) }
        viewModelScope.launch {
            try {
                val serialized = withContext(Dispatchers.Default) {
                    requireNotNull(configurationsRepository.serializeConfiguration(configurationId))
                }
                savedStateHandle[PENDING_EXPORT] = documents.stageExport(serialized)
                _exportRequests.send(fileName)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update { it.copy(isExporting = false) }
                _events.send(ConfigurationsEvent.ExportFailed)
            }
        }
    }

    fun completeExport(uri: Uri?) {
        val id = savedStateHandle.remove<String>(PENDING_EXPORT) ?: return
        viewModelScope.launch {
            try {
                documents.completeExport(uri, id)
                if (uri != null) _events.send(ConfigurationsEvent.Exported)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _events.send(ConfigurationsEvent.ExportFailed)
            } finally {
                _uiState.update { it.copy(isExporting = false) }
            }
        }
    }

    fun selectConfiguration(configurationId: String) {
        loadDetail(configurationId)
    }

    fun refreshSelectedComparison() {
        _uiState.value.selectedConfigurationId?.let(::loadDetail)
    }

    fun editDraft(sourceConfigurationId: String, packageName: String, targetLocaleTag: String?) {
        if (!canEditComparison(sourceConfigurationId)) return
        val draft = draftFor(sourceConfigurationId) ?: return
        val row = comparisonRows[sourceConfigurationId]?.firstOrNull { it.packageName == packageName } ?: return
        val label = draft.source.entries.firstOrNull { it.packageName == packageName }?.label
            ?: draft.entries.firstOrNull { it.packageName == packageName }?.label ?: row.label
        drafts[sourceConfigurationId] = draft.edit(packageName, label, targetLocaleTag)
        publishDraft(sourceConfigurationId)
    }

    fun removeDraftEntry(sourceConfigurationId: String, packageName: String) {
        if (!canEditComparison(sourceConfigurationId)) return
        val draft = draftFor(sourceConfigurationId) ?: return
        drafts[sourceConfigurationId] = draft.remove(packageName)
        publishDraft(sourceConfigurationId)
    }

    fun discardDraft(sourceConfigurationId: String) {
        if (_uiState.value.isSavingDraft) return
        drafts.remove(sourceConfigurationId)
        publishDraft(sourceConfigurationId)
    }

    fun saveDraft(sourceConfigurationId: String, exitRequestId: String? = null) {
        if (_uiState.value.isEditBusy) return
        val draft = draftFor(sourceConfigurationId) ?: return
        if (!draft.isDirty || draft.entries.isEmpty()) return
        val snapshot = SavedLocaleConfiguration(
            id = UUID.randomUUID().toString(),
            createdAt = System.currentTimeMillis(),
            entries = draft.entries.toList(),
        )
        _uiState.update { it.copy(isSavingDraft = true) }
        viewModelScope.launch {
            try {
                when (configurationsRepository.saveWithFixedId(snapshot)) {
                    is FixedIdSaveResult.Saved, FixedIdSaveResult.Identical -> {
                        drafts.remove(sourceConfigurationId)
                        publishDraft(sourceConfigurationId)
                        _uiState.update { it.copy(isSavingDraft = false) }
                        _events.send(ConfigurationsEvent.DraftSaved(
                            sourceConfigurationId = sourceConfigurationId,
                            newConfigurationId = snapshot.id,
                            appCount = snapshot.appCount,
                            exitRequestId = exitRequestId,
                        ))
                    }
                    FixedIdSaveResult.Failed, FixedIdSaveResult.Refused ->
                        _events.send(ConfigurationsEvent.Failed)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _events.send(ConfigurationsEvent.Failed)
            } finally {
                _uiState.update { it.copy(isSavingDraft = false) }
            }
        }
    }

    private fun draftFor(configurationId: String): ConfigurationDraft? {
        drafts[configurationId]?.let { return it }
        val source = configurationsRepository.findConfiguration(configurationId) ?: return null
        return ConfigurationDraft(source).also { drafts[configurationId] = it }
    }

    private fun canEditComparison(configurationId: String): Boolean {
        val state = _uiState.value
        return state.selectedConfigurationId == configurationId &&
            state.detailRows != null && !state.isComparing && !state.comparisonFailed &&
            !state.isEditBusy && state.applyingConfigurationId == null
    }

    private fun publishDraft(configurationId: String) {
        if (_uiState.value.selectedConfigurationId != configurationId) return
        val draft = draftFor(configurationId)
        _uiState.update {
            it.copy(
                draftConfiguration = draft?.configuration,
                isDraftDirty = draft?.isDirty == true,
                detailRows = comparisonRows[configurationId]?.let { rows -> draft?.project(rows) ?: rows },
            )
        }
    }

    fun retryPendingSave() {
        editCoordinator.retrySave()
    }

    fun recheckPendingEdit() {
        editCoordinator.recheckPendingOutcome()
    }

    fun discardPendingEdit() {
        editCoordinator.discardPendingEdit()
    }

    fun clearSelection() {
        detailJob?.cancel()
        _uiState.update {
            it.copy(
                selectedConfigurationId = null,
                detailRows = null,
                draftConfiguration = null,
                isDraftDirty = false,
                isComparing = false,
                comparisonFailed = false,
            )
        }
    }

    private fun loadDetail(configurationId: String) {
        val configuration = configurationsRepository.findConfiguration(configurationId) ?: return
        val draft = draftFor(configurationId) ?: return
        detailJob?.cancel()
        val generation = ++detailGeneration
        _uiState.update { state ->
            val refreshingSelection = state.selectedConfigurationId == configurationId
            state.copy(
                selectedConfigurationId = configurationId,
                draftConfiguration = draft.configuration,
                isDraftDirty = draft.isDirty,
                detailRows = state.detailRows.takeIf { refreshingSelection },
                isComparing = true,
                comparisonFailed = refreshingSelection && state.comparisonFailed,
            )
        }

        detailJob = viewModelScope.launch {
            try {
                val rows = configurationsRepository.buildAppProjection(configuration)
                if (detailGeneration == generation) {
                    comparisonRows[configurationId] = rows
                    _uiState.update { state ->
                        if (state.selectedConfigurationId == configurationId) {
                            state.copy(
                                detailRows = draftFor(configurationId)?.project(rows) ?: rows,
                                isComparing = false,
                                comparisonFailed = false,
                            )
                        } else {
                            state
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (detailGeneration == generation && _uiState.value.selectedConfigurationId == configurationId) {
                    _uiState.update { it.copy(isComparing = false, comparisonFailed = true) }
                    _events.send(ConfigurationsEvent.Failed)
                }
            }
        }
    }

    fun delete(configurationId: String) {
        // An unresolved edit command must not be overwritten by a deletion.
        if (_uiState.value.isEditBusy) return
        _uiState.update { state ->
            if (state.selectedConfigurationId == configurationId) {
                state.copy(
                    selectedConfigurationId = null,
                    detailRows = null,
                    draftConfiguration = null,
                    isDraftDirty = false,
                    isComparing = false,
                )
            } else {
                state
            }
        }
        viewModelScope.launch {
            try {
                configurationsRepository.delete(configurationId)
                drafts.remove(configurationId)
                comparisonRows.remove(configurationId)
                _events.send(ConfigurationsEvent.Deleted)
            } catch (_: Exception) {
                _events.send(ConfigurationsEvent.Failed)
            }
        }
    }
    private companion object {
        const val PENDING_EXPORT = "pending_configuration_export"
    }
}
