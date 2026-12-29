package com.pacer.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.PomodoroPresets
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.pacerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pacer_preferences"
)

interface PreferencesRepository {
    val preferencesFlow: Flow<UserPreferences>

    suspend fun setTheme(theme: AppTheme)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setTimerPreset(focusMinutes: Int, breakMinutes: Int)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setVibrationEnabled(enabled: Boolean)
    suspend fun setAutoStartNextPhase(enabled: Boolean)
}

class PacerPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) : PreferencesRepository {

    constructor(context: Context) : this(context.applicationContext.pacerDataStore)

    private object Keys {
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
        val BREAK_MINUTES = intPreferencesKey("break_minutes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val AUTO_START_NEXT_PHASE = booleanPreferencesKey("auto_start_next_phase")
    }

    override val preferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val focus = (prefs[Keys.FOCUS_MINUTES] ?: PomodoroPresets.CLASSIC.focusMinutes)
                .coerceIn(PomodoroPresets.MIN_FOCUS_MINUTES, PomodoroPresets.MAX_FOCUS_MINUTES)
            val rest = (prefs[Keys.BREAK_MINUTES] ?: PomodoroPresets.CLASSIC.breakMinutes)
                .coerceIn(PomodoroPresets.MIN_BREAK_MINUTES, PomodoroPresets.MAX_BREAK_MINUTES)

            UserPreferences(
                selectedTheme = AppTheme.fromStorageKey(prefs[Keys.SELECTED_THEME]),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                focusMinutes = focus,
                breakMinutes = rest,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
                autoStartNextPhase = prefs[Keys.AUTO_START_NEXT_PHASE] ?: false
            )
        }

    override suspend fun setTheme(theme: AppTheme) {
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME] = theme.storageKey
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun setTimerPreset(focusMinutes: Int, breakMinutes: Int) {
        val safeFocus = focusMinutes.coerceIn(
            PomodoroPresets.MIN_FOCUS_MINUTES,
            PomodoroPresets.MAX_FOCUS_MINUTES
        )
        val safeBreak = breakMinutes.coerceIn(
            PomodoroPresets.MIN_BREAK_MINUTES,
            PomodoroPresets.MAX_BREAK_MINUTES
        )
        dataStore.edit { prefs ->
            prefs[Keys.FOCUS_MINUTES] = safeFocus
            prefs[Keys.BREAK_MINUTES] = safeBreak
        }
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    override suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.VIBRATION_ENABLED] = enabled
        }
    }

    override suspend fun setAutoStartNextPhase(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.AUTO_START_NEXT_PHASE] = enabled
        }
    }
}
