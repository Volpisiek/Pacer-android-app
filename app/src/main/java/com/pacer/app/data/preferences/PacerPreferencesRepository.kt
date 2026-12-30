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
import com.pacer.app.data.model.ClockFont
import com.pacer.app.data.model.ClockWeight
import com.pacer.app.data.model.Corners
import com.pacer.app.data.model.CustomThemeConfig
import com.pacer.app.data.model.CompletionSoundMode
import com.pacer.app.data.model.PomodoroPresets
import com.pacer.app.data.model.QuoteAuthorFilter
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.pacerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pacer_preferences"
)

interface PreferencesRepository {
    val preferencesFlow: Flow<UserPreferences>

    suspend fun setTheme(theme: AppTheme) = setCustomTheme(CustomThemeConfig(theme))
    suspend fun setCustomTheme(config: CustomThemeConfig)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setTimerPreset(focusMinutes: Int, breakMinutes: Int)
    suspend fun setCompletionSoundMode(mode: CompletionSoundMode)
    suspend fun setVibrationEnabled(enabled: Boolean)
    suspend fun setAutoStartNextPhase(enabled: Boolean)
    suspend fun setQuoteAuthorFilter(filter: QuoteAuthorFilter)
}

class PacerPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) : PreferencesRepository {

    constructor(context: Context) : this(context.applicationContext.pacerDataStore)

    private object Keys {
        val ACCENT = stringPreferencesKey("theme_accent")
        val FONT = stringPreferencesKey("clock_font")
        val WEIGHT = stringPreferencesKey("clock_weight")
        val CORNERS = stringPreferencesKey("theme_corners")
        val WIDGET_BASE = stringPreferencesKey("widget_base")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
        val BREAK_MINUTES = intPreferencesKey("break_minutes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val COMPLETION_SOUND_MODE = stringPreferencesKey("completion_sound_mode")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val AUTO_START_NEXT_PHASE = booleanPreferencesKey("auto_start_next_phase")
        val QUOTE_AUTHOR_FILTER = stringPreferencesKey("quote_author_filter")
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

            val legacySoundEnabled = prefs[Keys.SOUND_ENABLED]
            val vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true
            val resolvedSoundMode = prefs[Keys.COMPLETION_SOUND_MODE]
                ?.let { CompletionSoundMode.fromStorageKey(it) }
                ?: when {
                    legacySoundEnabled == false && vibrationEnabled -> CompletionSoundMode.VIBRATION_ONLY
                    legacySoundEnabled == false -> CompletionSoundMode.SILENT
                    else -> CompletionSoundMode.GONG
                }

            val base = AppTheme.fromStorageKey(prefs[Keys.SELECTED_THEME])
            UserPreferences(
                selectedTheme = base,
                customTheme = CustomThemeConfig(
                    base = base,
                    accentHex = prefs[Keys.ACCENT]?.takeIf(CustomThemeConfig.hexPattern::matches),
                    font = ClockFont.entries.find { it.name == prefs[Keys.FONT] },
                    weight = ClockWeight.entries.find { it.name == prefs[Keys.WEIGHT] } ?: ClockWeight.MEDIUM,
                    corners = Corners.entries.find { it.name == prefs[Keys.CORNERS] },
                    widgetBase = AppTheme.entries.find { it.storageKey == prefs[Keys.WIDGET_BASE] }
                ),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                focusMinutes = focus,
                breakMinutes = rest,
                completionSoundMode = resolvedSoundMode,
                vibrationEnabled = vibrationEnabled,
                autoStartNextPhase = prefs[Keys.AUTO_START_NEXT_PHASE] ?: false,
                quoteAuthorFilter = QuoteAuthorFilter.fromStorageKey(prefs[Keys.QUOTE_AUTHOR_FILTER])
            )
        }

    override suspend fun setCustomTheme(config: CustomThemeConfig) {
        require(config.accentHex == null || CustomThemeConfig.hexPattern.matches(config.accentHex))
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME] = config.base.storageKey
            prefs[Keys.ACCENT] = config.accentHex.orEmpty()
            prefs[Keys.FONT] = config.font?.name.orEmpty()
            prefs[Keys.WEIGHT] = config.weight.name
            prefs[Keys.CORNERS] = config.corners?.name.orEmpty()
            prefs[Keys.WIDGET_BASE] = config.widgetBase?.storageKey.orEmpty()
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

    override suspend fun setCompletionSoundMode(mode: CompletionSoundMode) {
        dataStore.edit { prefs ->
            prefs[Keys.COMPLETION_SOUND_MODE] = mode.storageKey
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

    override suspend fun setQuoteAuthorFilter(filter: QuoteAuthorFilter) {
        dataStore.edit { prefs ->
            prefs[Keys.QUOTE_AUTHOR_FILTER] = filter.storageKey
        }
    }
}
