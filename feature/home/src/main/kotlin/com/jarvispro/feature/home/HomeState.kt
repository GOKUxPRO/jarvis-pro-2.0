package com.jarvispro.feature.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import com.jarvispro.core.common.model.UserPreferences

/** Visual state of the AI orb on the Home screen. */
enum class OrbState { IDLE, LISTENING, THINKING, SPEAKING, ERROR, OFFLINE }

/**
 * Chooses the orb state from the current conditions. Errors take priority, then active work,
 * then connectivity. Listening and speaking are driven by voice features added in Milestone 7.
 */
fun deriveOrbState(
    isOnline: Boolean,
    isListening: Boolean,
    isThinking: Boolean,
    isSpeaking: Boolean,
    hasError: Boolean,
): OrbState = when {
    hasError -> OrbState.ERROR
    isSpeaking -> OrbState.SPEAKING
    isListening -> OrbState.LISTENING
    isThinking -> OrbState.THINKING
    !isOnline -> OrbState.OFFLINE
    else -> OrbState.IDLE
}

fun OrbState.statusLabel(): String = when (this) {
    OrbState.IDLE -> "Ready"
    OrbState.LISTENING -> "Listening..."
    OrbState.THINKING -> "Thinking..."
    OrbState.SPEAKING -> "Speaking..."
    OrbState.ERROR -> "Something went wrong"
    OrbState.OFFLINE -> "Offline. On-device features only."
}

/** Quick actions from the spec. Only Chat works in this milestone; the rest name the milestone that adds them. */
enum class QuickAction(
    val label: String,
    val icon: ImageVector,
    val availableInMilestone: Int,
) {
    CHAT("Chat", Icons.AutoMirrored.Filled.Chat, availableInMilestone = 2),
    OPEN_APP("Open app", Icons.Filled.Apps, availableInMilestone = 9),
    CREATE_NOTE("Create note", Icons.Filled.NoteAdd, availableInMilestone = 12),
    SET_REMINDER("Set reminder", Icons.Filled.Alarm, availableInMilestone = 12),
    RUN_ROUTINE("Run routine", Icons.Filled.PlayArrow, availableInMilestone = 10),
    SCREEN_UNDERSTANDING("Screen understanding", Icons.Filled.Visibility, availableInMilestone = 11),
}

data class ConversationSummaryUi(
    val id: String,
    val title: String,
    val messageCount: Int,
)

/** What the assistant is doing with a message sent from Home. */
enum class HomeActivity { IDLE, THINKING, SPEAKING, ERROR }

@Stable
data class HomeState(
    val nickname: String = UserPreferences.DEFAULT_NICKNAME,
    val isOnline: Boolean = true,
    val modelLabel: String = "No model selected",
    val inputText: String = "",
    val recentConversations: List<ConversationSummaryUi> = emptyList(),
    val activity: HomeActivity = HomeActivity.IDLE,
    /** True while a reply is being generated. The input bar shows Stop instead of Send. */
    val isGenerating: Boolean = false,
    val orbState: OrbState = OrbState.IDLE,
)
