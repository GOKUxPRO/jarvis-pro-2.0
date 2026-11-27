package com.jarvispro.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvispro.core.common.model.Conversation
import com.jarvispro.core.common.model.ModelAssignments
import com.jarvispro.core.common.model.ProviderAccount
import com.jarvispro.core.common.model.UserPreferences
import com.jarvispro.core.common.model.displayLabel
import com.jarvispro.core.common.repository.ChatEvent
import com.jarvispro.core.common.repository.ChatRepository
import com.jarvispro.core.common.repository.ModelRepository
import com.jarvispro.core.common.repository.PreferencesRepository
import com.jarvispro.core.common.system.ConnectivityObserver
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface HomeAction {
    data class OnInputChange(val text: String) : HomeAction
    data object OnSendClick : HomeAction
    data object OnStopClick : HomeAction
    data object OnMicClick : HomeAction
    data class OnQuickActionClick(val action: QuickAction) : HomeAction
    data class OnRecentConversationClick(val conversationId: String) : HomeAction
    data object OnModelChipClick : HomeAction
    data object OnSettingsClick : HomeAction
}

sealed interface HomeEvent {
    data class NavigateToChat(val conversationId: String?, val initialMessage: String?) : HomeEvent
    data object NavigateToModels : HomeEvent
    data object NavigateToSettings : HomeEvent
    data class ShowMessage(val text: String) : HomeEvent
}

/**
 * Sends messages from Home without leaving the screen. The orb follows the real reply state:
 * thinking until the first token arrives, speaking while tokens stream, error on failure.
 */
class HomeViewModel(
    private val chatRepository: ChatRepository,
    private val modelRepository: ModelRepository,
    private val preferencesRepository: PreferencesRepository,
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Conversation that Home messages are added to. Null until the first message is sent from Home. */
    private var homeConversationId: String? = null

    private var generationJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                preferencesRepository.observe(),
                connectivityObserver.observeOnline(),
                modelRepository.observeProviderAccounts(),
                modelRepository.observeAssignments(),
                chatRepository.observeConversations(),
            ) { preferences, online, accounts, assignments, conversations ->
                buildState(preferences, online, accounts, assignments, conversations)
            }.collect { built ->
                // Keep the draft and the current reply activity; everything else comes from the data sources.
                _state.update { current ->
                    built.copy(inputText = current.inputText).withActivity(current.activity)
                }
            }
        }
    }

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.OnInputChange -> _state.update { it.copy(inputText = action.text) }
            HomeAction.OnSendClick -> sendFromHome()
            HomeAction.OnStopClick -> generationJob?.cancel()
            HomeAction.OnMicClick -> emit(HomeEvent.ShowMessage(VOICE_NOT_READY))
            is HomeAction.OnQuickActionClick -> onQuickAction(action.action)
            is HomeAction.OnRecentConversationClick -> emit(HomeEvent.NavigateToChat(action.conversationId, null))
            HomeAction.OnModelChipClick -> emit(HomeEvent.NavigateToModels)
            HomeAction.OnSettingsClick -> emit(HomeEvent.NavigateToSettings)
        }
    }

    private fun sendFromHome() {
        val text = _state.value.inputText.trim()
        if (text.isEmpty() || generationJob?.isActive == true) return

        _state.update { it.copy(inputText = "").withActivity(HomeActivity.THINKING) }
        generationJob = viewModelScope.launch {
            try {
                val conversationId = chatRepository.appendUserMessage(homeConversationId, text)
                homeConversationId = conversationId
                chatRepository.generateReply(conversationId).collect { event ->
                    when (event) {
                        is ChatEvent.Token -> _state.update { it.withActivity(HomeActivity.SPEAKING) }
                        ChatEvent.Completed -> _state.update { it.withActivity(HomeActivity.IDLE) }
                        is ChatEvent.Failed -> _state.update { it.withActivity(HomeActivity.ERROR) }
                    }
                }
            } finally {
                // Runs on Stop and on unexpected cancellation, so the orb cannot stay in a busy state.
                _state.update { if (it.isGenerating) it.withActivity(HomeActivity.IDLE) else it }
            }
        }
    }

    private fun onQuickAction(action: QuickAction) {
        if (action == QuickAction.CHAT) {
            emit(HomeEvent.NavigateToChat(conversationId = null, initialMessage = null))
        } else {
            emit(HomeEvent.ShowMessage("${action.label} arrives in Milestone ${action.availableInMilestone}."))
        }
    }

    private fun buildState(
        preferences: UserPreferences,
        online: Boolean,
        accounts: List<ProviderAccount>,
        assignments: ModelAssignments,
        conversations: List<Conversation>,
    ): HomeState {
        val primary = accounts.firstOrNull { it.id == assignments.primaryAccountId }
        return HomeState(
            nickname = preferences.nickname,
            isOnline = online,
            modelLabel = primary?.displayLabel() ?: "No model selected",
            recentConversations = conversations.take(RECENT_LIMIT).map {
                ConversationSummaryUi(id = it.id, title = it.title, messageCount = it.messages.size)
            },
        )
    }

    /** Applies a reply activity and recomputes the derived fields that depend on it. */
    private fun HomeState.withActivity(newActivity: HomeActivity): HomeState {
        val busy = newActivity == HomeActivity.THINKING || newActivity == HomeActivity.SPEAKING
        return copy(
            activity = newActivity,
            isGenerating = busy,
            orbState = deriveOrbState(
                isOnline = isOnline,
                isListening = false,
                isThinking = newActivity == HomeActivity.THINKING,
                isSpeaking = newActivity == HomeActivity.SPEAKING,
                hasError = newActivity == HomeActivity.ERROR,
            ),
        )
    }

    private fun emit(event: HomeEvent) {
        _events.trySend(event)
    }

    private companion object {
        const val RECENT_LIMIT = 5
        const val VOICE_NOT_READY = "Voice input arrives in Milestone 7."
    }
}
