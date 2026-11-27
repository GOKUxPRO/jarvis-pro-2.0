package com.jarvispro.core.common.repository

import com.jarvispro.core.common.model.Conversation
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun observeConversations(): Flow<List<Conversation>>

    fun observeConversation(conversationId: String): Flow<Conversation?>

    /**
     * Stores the user's message. Creates a conversation when [conversationId] is null.
     * Returns the id of the conversation the message was stored in.
     */
    suspend fun appendUserMessage(conversationId: String?, text: String): String

    /**
     * Produces the assistant reply to the latest user message. Cancelling the collector stops generation.
     */
    fun generateReply(conversationId: String): Flow<ChatEvent>
}

sealed interface ChatEvent {
    data class Token(val text: String) : ChatEvent
    data object Completed : ChatEvent
    data class Failed(val error: ChatError) : ChatEvent
}

sealed interface ChatError {
    data object NoProviderConfigured : ChatError
    data class Unknown(val reason: String) : ChatError
}
