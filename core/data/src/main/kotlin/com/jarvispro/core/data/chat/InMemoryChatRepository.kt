package com.jarvispro.core.data.chat

import com.jarvispro.core.common.model.ChatMessage
import com.jarvispro.core.common.model.Conversation
import com.jarvispro.core.common.model.MessageRole
import com.jarvispro.core.common.repository.ChatError
import com.jarvispro.core.common.repository.ChatEvent
import com.jarvispro.core.common.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Keeps conversations in memory only, so they are lost when the process ends.
 * Persistence arrives with Room in Milestone 5.
 *
 * No AI provider is connected yet, so [generateReply] reports that state instead of
 * producing a made-up response.
 */
class InMemoryChatRepository : ChatRepository {

    private val conversations = MutableStateFlow<List<Conversation>>(emptyList())

    override fun observeConversations(): Flow<List<Conversation>> =
        conversations.map { list -> list.sortedByDescending { it.updatedAtMillis } }

    override fun observeConversation(conversationId: String): Flow<Conversation?> =
        conversations.map { list -> list.firstOrNull { it.id == conversationId } }

    override suspend fun appendUserMessage(conversationId: String?, text: String): String {
        val now = System.currentTimeMillis()
        val targetId = conversationId ?: UUID.randomUUID().toString()
        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = MessageRole.USER,
            text = text,
            createdAtMillis = now,
        )
        conversations.update { list ->
            if (list.any { it.id == targetId }) {
                list.map { conversation ->
                    if (conversation.id == targetId) {
                        conversation.copy(updatedAtMillis = now, messages = conversation.messages + message)
                    } else {
                        conversation
                    }
                }
            } else {
                list + Conversation(
                    id = targetId,
                    title = text.take(TITLE_MAX_LENGTH),
                    updatedAtMillis = now,
                    messages = listOf(message),
                )
            }
        }
        return targetId
    }

    override fun generateReply(conversationId: String): Flow<ChatEvent> = flow {
        emit(ChatEvent.Failed(ChatError.NoProviderConfigured))
    }

    private companion object {
        const val TITLE_MAX_LENGTH = 40
    }
}
