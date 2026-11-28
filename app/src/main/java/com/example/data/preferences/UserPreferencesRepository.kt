package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class NexusThemeMode(val label: String, val subtitle: String) {
    COSMIC_DARK("Cosmic Dark", "Deep ink with neon violet & cyan"),
    MIDNIGHT_BLUE("Midnight Nebula", "Navy slate with electric teal"),
    CLEAN_LIGHT("Daylight Glass", "Crisp bright surface for daytime")
}

private val Context.dataStore by preferencesDataStore(name = "nexus_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACTIVE_SESSION_ID = longPreferencesKey("active_session_id")
    }

    val themeMode: Flow<NexusThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE]
        NexusThemeMode.entries.firstOrNull { it.name == raw } ?: NexusThemeMode.COSMIC_DARK
    }

    val activeSessionId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_SESSION_ID]?.takeIf { it > 0L }
    }

    suspend fun setThemeMode(mode: NexusThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setActiveSessionId(sessionId: Long?) {
        context.dataStore.edit { prefs ->
            if (sessionId != null && sessionId > 0L) {
                prefs[Keys.ACTIVE_SESSION_ID] = sessionId
            } else {
                prefs.remove(Keys.ACTIVE_SESSION_ID)
            }
        }
    }
}
