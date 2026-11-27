package com.jarvispro.feature.chat

import androidx.compose.runtime.Stable

/** Navigation arguments for the Chat screen. */
data class ChatArgs(
    val conversationId: String?,
    val initialMessage: String?,
)

@Stable
data class ChatMessageUi(
    val id: String,
    val text: String,
    val isUser: Boolean,
)

data class ModelOptionUi(
    val accountId: String,
    val label: String,
)

data class ChatErrorUi(
    val title: String,
    val message: String,
    val showRetry: Boolean,
    val showOpenModels: Boolean,
)

@Stable
data class ChatState(
    val conversationId: String? = null,
    val isLoading: Boolean = false,
    val messages: List<ChatMessageUi> = emptyList(),
    /** Partial assistant text while a reply is streaming; null when no reply is in progress. */
    val streamingText: String? = null,
    val isGenerating: Boolean = false,
    val draft: String = "",
    val error: ChatErrorUi? = null,
    val modelLabel: String = "No model selected",
    val modelOptions: List<ModelOptionUi> = emptyList(),
    val selectedAccountId: String? = null,
)

sealed interface ChatAction {
    data class OnDraftChange(val text: String) : ChatAction
    data object OnSendClick : ChatAction
    data object OnStopClick : ChatAction
    data object OnRetryClick : ChatAction
    data object OnNewConversationClick : ChatAction
    data class OnCopyMessage(val messageId: String) : ChatAction
    data class OnModelSelected(val accountId: String) : ChatAction
    data object OnOpenModelsClick : ChatAction
}

sealed interface ChatUiEvent {
    data class CopyText(val text: String) : ChatUiEvent
    data object NavigateToModels : ChatUiEvent
}
