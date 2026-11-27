package com.jarvispro.core.common.repository

import com.jarvispro.core.common.model.Personality
import com.jarvispro.core.common.model.RoutingMode
import com.jarvispro.core.common.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    fun observe(): Flow<UserPreferences>

    suspend fun setNickname(nickname: String)

    suspend fun setPersonality(personality: Personality)

    suspend fun setRoutingMode(mode: RoutingMode)
}
