package com.jarvispro.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvispro.core.common.model.ChatMessage
import com.jarvispro.core.common.model.Conversation
import com.jarvispro.core.common.model.MessageRole
import com.jarvispro.core.common.model.ModelAssignments
import com.jarvispro.core.common.model.ProviderAccount
import com.jarvispro.core.common.model.displayLabel
import com.jarvispro.core.common.repository.ChatError
import com.jarvispro.core.common.repository.ChatEvent
import com.jarvispro.core.common.repository.ChatRepository
import com.jarvispro.core.common.repository.ModelRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    args: ChatArgs,
    private val chatRepository: ChatRepository,
    private val modelRepository: ModelRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        ChatState(
            conversationId = args.conversationId,
            isLoading = args.conversationId != null,
        ),
    )
    val state: StateFlow<ChatState> = _state.asStateFlow()

    private val _events = Channel<ChatUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Drives which conversation is observed. Changing it switches the message list. */
    private val activeConversationId = MutableStateFlow(args.conversationId)

    private var generationJob: Job? = null

    init {
        viewModelScope.launch {
            activeConversationId
                .flatMapLatest { id -> conversationFlow(id) }
                .collect { conversation ->
                    _state.update { it.copy(messages = conversation?.messages.orEmpty().map(ChatMessage::toUi), isLoading = false) }
                }
        }

        viewModelScope.launch {
            combine(
                modelRepository.observeProviderAccounts(),
                modelRepository.observeAssignments(),
            ) { accounts, assignments -> accounts to assignments }
                .collect { (accounts, assignments) -> applyModels(accounts, assignments) }
        }

        args.initialMessage?.let { send(it) }
    }

    fun onAction(action: ChatAction) {
        when (action) {
            is ChatAction.OnDraftChange -> _state.update { it.copy(draft = action.text) }
            ChatAction.OnSendClick -> send(_state.value.draft)
            ChatAction.OnStopClick -> generationJob?.cancel()
            ChatAction.OnRetryClick -> retry()
            ChatAction.OnNewConversationClick -> startNewConversation()
            is ChatAction.OnCopyMessage -> copyMessage(action.messageId)
            is ChatAction.OnModelSelected -> selectModel(action.accountId)
            ChatAction.OnOpenModelsClick -> emit(ChatUiEvent.NavigateToModels)
        }
    }

    private fun conversationFlow(id: String?): Flow<Conversation?> =
        if (id == null) flowOf(null) else chatRepository.observeConversation(id)

    private fun send(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || generationJob?.isActive == true) return

        _state.update { it.copy(draft = "", error = null, isGenerating = true, streamingText = null) }
        generationJob = viewModelScope.launch {
            val conversationId = chatRepository.appendUserMessage(activeConversationId.value, text)
            activeConversationId.value = conversationId
            _state.update { it.copy(conversationId = conversationId) }
            generateReply(conversationId)
        }
    }

    private fun retry() {
        val conversationId = _state.value.conversationId ?: return
        if (generationJob?.isActive == true) return
        _state.update { it.copy(error = null, isGenerating = true, streamingText = null) }
        generationJob = viewModelScope.launch { generateReply(conversationId) }
    }

    /**
     * Collects the reply stream. Cancelling the job (the Stop button) ends collection; the finally
     * block always clears the generating state so the UI cannot get stuck.
     */
    private suspend fun generateReply(conversationId: String) {
        try {
            chatRepository.generateReply(conversationId).collect { event ->
                when (event) {
                    is ChatEvent.Token -> _state.update { it.copy(streamingText = it.streamingText.orEmpty() + event.text) }
                    ChatEvent.Completed -> _state.update { it.copy(streamingText = null) }
                    is ChatEvent.Failed -> _state.update { it.copy(error = event.error.toUi()) }
                }
            }
        } finally {
            _state.update { it.copy(isGenerating = false, streamingText = null) }
        }
    }

    private fun startNewConversation() {
        generationJob?.cancel()
        activeConversationId.value = null
        _state.update { current ->
            ChatState(
                modelLabel = current.modelLabel,
                modelOptions = current.modelOptions,
                selectedAccountId = current.selectedAccountId,
            )
        }
    }

    private fun copyMessage(messageId: String) {
        val text = _state.value.messages.firstOrNull { it.id == messageId }?.text ?: return
        emit(ChatUiEvent.CopyText(text))
    }

    private fun selectModel(accountId: String) {
        viewModelScope.launch { modelRepository.setPrimary(accountId) }
    }

    private fun applyModels(accounts: List<ProviderAccount>, assignments: ModelAssignments) {
        val primary = accounts.firstOrNull { it.id == assignments.primaryAccountId }
        _state.update {
            it.copy(
                modelLabel = primary?.displayLabel() ?: "No model selected",
                modelOptions = accounts
                    .filter { account -> account.modelId != null }
                    .map { account -> ModelOptionUi(accountId = account.id, label = account.displayLabel()) },
                selectedAccountId = assignments.primaryAccountId,
            )
        }
    }

    private fun emit(event: ChatUiEvent) {
        _events.trySend(event)
    }
}

private fun ChatMessage.toUi(): ChatMessageUi =
    ChatMessageUi(id = id, text = text, isUser = role == MessageRole.USER)

private fun ChatError.toUi(): ChatErrorUi = when (this) {
    ChatError.NoProviderConfigured -> ChatErrorUi(
        title = "No AI provider connected",
        message = "Add an API key in the Models tab to start talking with Jarvis.",
        showRetry = false,
        showOpenModels = true,
    )
    is ChatError.Unknown -> ChatErrorUi(
        title = "Something went wrong",
        message = "Jarvis could not get a reply. Check your connection and try again.",
        showRetry = true,
        showOpenModels = false,
    )
}
