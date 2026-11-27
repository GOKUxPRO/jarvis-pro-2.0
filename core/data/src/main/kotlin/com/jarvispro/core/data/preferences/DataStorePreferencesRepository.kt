package com.jarvispro.core.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jarvispro.core.common.model.Personality
import com.jarvispro.core.common.model.RoutingMode
import com.jarvispro.core.common.model.UserPreferences
import com.jarvispro.core.common.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.jarvisPreferences: DataStore<Preferences> by preferencesDataStore(name = "jarvis_preferences")

class DataStorePreferencesRepository(private val context: Context) : PreferencesRepository {

    override fun observe(): Flow<UserPreferences> =
        context.jarvisPreferences.data.map { prefs ->
            UserPreferences(
                nickname = prefs[NICKNAME]?.takeIf { it.isNotBlank() } ?: UserPreferences.DEFAULT_NICKNAME,
                personality = enumOrDefault(prefs[PERSONALITY], Personality.BEST_FRIEND),
                routingMode = enumOrDefault(prefs[ROUTING_MODE], RoutingMode.AUTO),
            )
        }

    override suspend fun setNickname(nickname: String) {
        val cleaned = nickname.trim().take(MAX_NICKNAME_LENGTH).ifEmpty { UserPreferences.DEFAULT_NICKNAME }
        context.jarvisPreferences.edit { it[NICKNAME] = cleaned }
    }

    override suspend fun setPersonality(personality: Personality) {
        context.jarvisPreferences.edit { it[PERSONALITY] = personality.name }
    }

    override suspend fun setRoutingMode(mode: RoutingMode) {
        context.jarvisPreferences.edit { it[ROUTING_MODE] = mode.name }
    }

    private companion object {
        val NICKNAME = stringPreferencesKey("nickname")
        val PERSONALITY = stringPreferencesKey("personality")
        val ROUTING_MODE = stringPreferencesKey("routing_mode")
        const val MAX_NICKNAME_LENGTH = 24
    }
}

/** Reads a stored enum name, falling back when the value is missing or no longer valid. */
private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default
