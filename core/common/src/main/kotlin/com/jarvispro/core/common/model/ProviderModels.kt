package com.jarvispro.core.common.model

/** The AI providers named in the product spec. Adapters for each are added in Milestone 4. */
enum class ProviderId(
    val displayName: String,
    val description: String,
    val requiresBaseUrl: Boolean = false,
) {
    GROQ("Groq", "Fast hosted open-source models"),
    GEMINI("Google Gemini", "Google's multimodal models"),
    OPENAI("OpenAI", "GPT and reasoning models"),
    OPENROUTER("OpenRouter", "One key for many hosted models"),
    DEEPSEEK("DeepSeek", "Cost-efficient reasoning and chat models"),
    CUSTOM("Custom API", "Any OpenAI-compatible endpoint", requiresBaseUrl = true),
}

enum class ConnectionStatus { NOT_TESTED, CONNECTED, FAILED }

/** One configured account: a provider, a label, and the model it should use. */
data class ProviderAccount(
    val id: String,
    val providerId: ProviderId,
    val label: String,
    val modelId: String?,
    val status: ConnectionStatus,
)

data class ModelAssignments(
    val primaryAccountId: String? = null,
    val backupAccountId: String? = null,
)

fun ProviderAccount.displayLabel(): String = modelId?.let { "$label · $it" } ?: label
