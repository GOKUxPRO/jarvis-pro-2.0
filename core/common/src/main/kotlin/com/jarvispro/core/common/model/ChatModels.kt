package com.jarvispro.core.common.model

enum class MessageRole { USER, ASSISTANT }

data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val text: String,
    val createdAtMillis: Long,
)

data class Conversation(
    val id: String,
    val title: String,
    val updatedAtMillis: Long,
    val messages: List<ChatMessage>,
)
