package com.jarvispro.feature.models

import androidx.compose.runtime.Stable
import com.jarvispro.core.common.model.ProviderId

@Stable
data class ProviderCardUi(
    val providerId: ProviderId,
    val name: String,
    val description: String,
    val configuredCount: Int,
)

@Stable
data class AccountUi(
    val id: String,
    val label: String,
    val providerName: String,
    val modelLabel: String,
    val statusLabel: String,
    val isPrimary: Boolean,
    val isBackup: Boolean,
)

/**
 * The add-key form. The key is held in memory only. Saving is not yet possible because secure
 * storage is added in Milestone 4, so the form cannot persist anything.
 */
@Stable
data class ProviderEditorState(
    val providerId: ProviderId,
    val displayName: String = providerId.displayName,
    val apiKey: String = "",
    val baseUrl: String = "",
    val showKey: Boolean = false,
)

@Stable
data class ModelsState(
    val providers: List<ProviderCardUi> = emptyList(),
    val accounts: List<AccountUi> = emptyList(),
    val primaryLabel: String = "Not set",
    val backupLabel: String = "Not set",
    val editor: ProviderEditorState? = null,
)

sealed interface ModelsAction {
    data class OnAddKeyClick(val providerId: ProviderId) : ModelsAction
    data object OnEditorDismiss : ModelsAction
    data class OnEditorNameChange(val text: String) : ModelsAction
    data class OnEditorApiKeyChange(val text: String) : ModelsAction
    data class OnEditorBaseUrlChange(val text: String) : ModelsAction
    data object OnToggleKeyVisibility : ModelsAction
    data class OnSetPrimary(val accountId: String) : ModelsAction
    data class OnSetBackup(val accountId: String) : ModelsAction
}
