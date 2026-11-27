package com.jarvispro.feature.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvispro.core.common.model.ConnectionStatus
import com.jarvispro.core.common.model.ModelAssignments
import com.jarvispro.core.common.model.ProviderAccount
import com.jarvispro.core.common.model.ProviderId
import com.jarvispro.core.common.model.displayLabel
import com.jarvispro.core.common.repository.ModelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ModelsViewModel(
    private val modelRepository: ModelRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ModelsState(providers = buildProviderCards(emptyList())))
    val state: StateFlow<ModelsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                modelRepository.observeProviderAccounts(),
                modelRepository.observeAssignments(),
            ) { accounts, assignments -> accounts to assignments }
                .collect { (accounts, assignments) ->
                    _state.update { current ->
                        current.copy(
                            providers = buildProviderCards(accounts),
                            accounts = accounts.map { it.toUi(assignments) },
                            primaryLabel = accounts.firstOrNull { it.id == assignments.primaryAccountId }?.displayLabel()
                                ?: "Not set",
                            backupLabel = accounts.firstOrNull { it.id == assignments.backupAccountId }?.displayLabel()
                                ?: "Not set",
                        )
                    }
                }
        }
    }

    fun onAction(action: ModelsAction) {
        when (action) {
            is ModelsAction.OnAddKeyClick -> _state.update {
                it.copy(editor = ProviderEditorState(providerId = action.providerId))
            }
            ModelsAction.OnEditorDismiss -> _state.update { it.copy(editor = null) }
            is ModelsAction.OnEditorNameChange -> updateEditor { it.copy(displayName = action.text) }
            is ModelsAction.OnEditorApiKeyChange -> updateEditor { it.copy(apiKey = action.text) }
            is ModelsAction.OnEditorBaseUrlChange -> updateEditor { it.copy(baseUrl = action.text) }
            ModelsAction.OnToggleKeyVisibility -> updateEditor { it.copy(showKey = !it.showKey) }
            is ModelsAction.OnSetPrimary -> viewModelScope.launch { modelRepository.setPrimary(action.accountId) }
            is ModelsAction.OnSetBackup -> viewModelScope.launch { modelRepository.setBackup(action.accountId) }
        }
    }

    private fun updateEditor(transform: (ProviderEditorState) -> ProviderEditorState) {
        _state.update { current ->
            val editor = current.editor ?: return@update current
            current.copy(editor = transform(editor))
        }
    }
}

private fun buildProviderCards(accounts: List<ProviderAccount>): List<ProviderCardUi> =
    ProviderId.entries.map { id ->
        ProviderCardUi(
            providerId = id,
            name = id.displayName,
            description = id.description,
            configuredCount = accounts.count { it.providerId == id },
        )
    }

private fun ProviderAccount.toUi(assignments: ModelAssignments): AccountUi =
    AccountUi(
        id = id,
        label = label,
        providerName = providerId.displayName,
        modelLabel = modelId ?: "No model chosen",
        statusLabel = when (status) {
            ConnectionStatus.NOT_TESTED -> "Not tested"
            ConnectionStatus.CONNECTED -> "Connected"
            ConnectionStatus.FAILED -> "Failed"
        },
        isPrimary = assignments.primaryAccountId == id,
        isBackup = assignments.backupAccountId == id,
    )
