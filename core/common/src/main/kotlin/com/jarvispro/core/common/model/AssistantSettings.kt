package com.jarvispro.core.common.model

enum class RoutingMode(val label: String) {
    AUTO("Auto"),
    ONLINE("Online"),
    OFFLINE("Offline"),
}

enum class Personality(val label: String, val summary: String) {
    BEST_FRIEND("Best friend", "Warm, playful and loyal"),
    PROFESSIONAL("Professional", "Concise and precise"),
    FUNNY("Funny", "Light jokes and banter"),
    SARCASTIC("Sarcastic", "Dry wit, still helpful"),
    CALM("Calm", "Slow, reassuring tone"),
    ENERGETIC("Energetic", "Upbeat and quick"),
}

data class UserPreferences(
    val nickname: String = DEFAULT_NICKNAME,
    val personality: Personality = Personality.BEST_FRIEND,
    val routingMode: RoutingMode = RoutingMode.AUTO,
) {
    companion object {
        const val DEFAULT_NICKNAME = "Buddy"
    }
}
