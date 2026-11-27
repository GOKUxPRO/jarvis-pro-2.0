package com.jarvispro.feature.settings

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvispro.core.common.model.AppPermission
import com.jarvispro.core.common.repository.PreferencesRepository
import com.jarvispro.core.common.system.ConnectivityObserver
import com.jarvispro.core.common.system.PermissionChecker
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val connectivityObserver: ConnectivityObserver,
    private val permissionChecker: PermissionChecker,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SettingsState(androidVersion = "Android ${Build.VERSION.RELEASE}"),
    )
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _events = Channel<SettingsUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(preferencesRepository.observe(), connectivityObserver.observeOnline()) { preferences, online ->
                preferences to online
            }.collect { (preferences, online) ->
                _state.update {
                    it.copy(
                        nickname = preferences.nickname,
                        personality = preferences.personality,
                        routingMode = preferences.routingMode,
                        isOnline = online,
                    )
                }
            }
        }
        refreshPermissions()
    }

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.OnResume -> refreshPermissions()
            SettingsAction.OnNicknameClick -> _state.update {
                it.copy(dialog = SettingsDialog.NICKNAME, nicknameDraft = it.nickname)
            }
            is SettingsAction.OnNicknameDraftChange -> _state.update { it.copy(nicknameDraft = action.text) }
            SettingsAction.OnNicknameSave -> saveNickname()
            SettingsAction.OnPersonalityClick -> _state.update { it.copy(dialog = SettingsDialog.PERSONALITY) }
            is SettingsAction.OnPersonalitySelected -> {
                viewModelScope.launch { preferencesRepository.setPersonality(action.personality) }
                _state.update { it.copy(dialog = null) }
            }
            is SettingsAction.OnRoutingModeSelected -> viewModelScope.launch {
                preferencesRepository.setRoutingMode(action.mode)
            }
            SettingsAction.OnDialogDismiss -> _state.update { it.copy(dialog = null, nicknameDraft = "") }
            SettingsAction.OnOpenAppSettingsClick -> _events.trySend(SettingsUiEvent.OpenAppSettings)
        }
    }

    private fun saveNickname() {
        val draft = _state.value.nicknameDraft
        if (draft.isBlank()) return
        viewModelScope.launch { preferencesRepository.setNickname(draft) }
        _state.update { it.copy(dialog = null, nicknameDraft = "") }
    }

    /** Reads the current grant state. Called on resume, so changes made in Android settings show up. */
    private fun refreshPermissions() {
        _state.update {
            it.copy(
                microphoneGranted = permissionChecker.isGranted(AppPermission.MICROPHONE),
                notificationsGranted = permissionChecker.isGranted(AppPermission.NOTIFICATIONS),
            )
        }
    }
}
