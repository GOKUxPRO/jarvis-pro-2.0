package com.jarvispro.feature.settings

import androidx.compose.runtime.Stable
import com.jarvispro.core.common.model.Personality
import com.jarvispro.core.common.model.RoutingMode
import com.jarvispro.core.common.model.UserPreferences

enum class SettingsDialog { NICKNAME, PERSONALITY }

@Stable
data class SettingsState(
    val nickname: String = UserPreferences.DEFAULT_NICKNAME,
    val personality: Personality = Personality.BEST_FRIEND,
    val routingMode: RoutingMode = RoutingMode.AUTO,
    val isOnline: Boolean = true,
    val microphoneGranted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val androidVersion: String = "",
    val dialog: SettingsDialog? = null,
    val nicknameDraft: String = "",
)

sealed interface SettingsAction {
    data object OnResume : SettingsAction
    data object OnNicknameClick : SettingsAction
    data class OnNicknameDraftChange(val text: String) : SettingsAction
    data object OnNicknameSave : SettingsAction
    data object OnPersonalityClick : SettingsAction
    data class OnPersonalitySelected(val personality: Personality) : SettingsAction
    data class OnRoutingModeSelected(val mode: RoutingMode) : SettingsAction
    data object OnDialogDismiss : SettingsAction
    data object OnOpenAppSettingsClick : SettingsAction
}

sealed interface SettingsUiEvent {
    data object OpenAppSettings : SettingsUiEvent
}
