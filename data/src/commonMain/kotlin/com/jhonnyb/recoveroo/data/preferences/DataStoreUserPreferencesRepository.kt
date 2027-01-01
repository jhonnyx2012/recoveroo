package com.jhonnyb.recoveroo.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class DataStoreUserPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
    private val defaultAppLanguageProvider: () -> AppLanguage = { AppLanguage.ENGLISH },
) : UserPreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { storedPreferences ->
            UserPreferences(
                hasAcceptedDisclaimer = storedPreferences[DISCLAIMER_ACCEPTED_KEY] ?: false,
                defaultBreakDurationSeconds = UserPreferences.normalizeBreakDurationSeconds(
                    storedPreferences[DEFAULT_BREAK_DURATION_SECONDS_KEY]
                        ?: UserPreferences.BREAK_DURATION_SHORT_SECONDS,
                ),
                themePreference = parseThemePreference(storedPreferences[THEME_PREFERENCE_KEY]),
                colorThemePreference = parseColorThemePreference(storedPreferences[COLOR_THEME_PREFERENCE_KEY]),
                appLanguage = parseAppLanguage(storedPreferences[APP_LANGUAGE_KEY]),
                selectedVoiceIdsByLanguage = parseSelectedVoiceIds(storedPreferences),
                backgroundAudioMode = parseBackgroundAudioMode(storedPreferences[BACKGROUND_AUDIO_MODE_KEY]),
            )
        }
        .distinctUntilChanged()

    override suspend fun recordDisclaimerAcceptance() {
        dataStore.edit { mutablePreferences ->
            mutablePreferences[DISCLAIMER_ACCEPTED_KEY] = true
        }
    }

    override suspend fun updateDefaultBreakDurationSeconds(durationSeconds: Int) {
        val normalizedDuration = UserPreferences.normalizeBreakDurationSeconds(durationSeconds)
        dataStore.edit { mutablePreferences ->
            mutablePreferences[DEFAULT_BREAK_DURATION_SECONDS_KEY] = normalizedDuration
        }
    }

    override suspend fun updateThemePreference(themePreference: ThemePreference) {
        dataStore.edit { mutablePreferences ->
            mutablePreferences[THEME_PREFERENCE_KEY] = themePreference.name
        }
    }

    override suspend fun updateColorThemePreference(colorThemePreference: ColorThemePreference) {
        dataStore.edit { mutablePreferences ->
            mutablePreferences[COLOR_THEME_PREFERENCE_KEY] = colorThemePreference.name
        }
    }

    override suspend fun updateAppLanguage(appLanguage: AppLanguage) {
        dataStore.edit { mutablePreferences ->
            mutablePreferences[APP_LANGUAGE_KEY] = appLanguage.name
        }
    }

    override suspend fun updateSelectedVoiceId(
        voiceId: String?,
        appLanguage: AppLanguage,
    ) {
        val normalizedVoiceId = UserPreferences.normalizeVoiceId(voiceId)
        val targetKey = voicePreferenceKeyFor(appLanguage)
        dataStore.edit { mutablePreferences ->
            if (normalizedVoiceId == null) {
                mutablePreferences.remove(targetKey)
            } else {
                mutablePreferences[targetKey] = normalizedVoiceId
            }
            if (appLanguage == AppLanguage.ENGLISH) {
                mutablePreferences.remove(LEGACY_SELECTED_VOICE_ID_KEY)
            }
        }
    }

    override suspend fun updateBackgroundAudioMode(backgroundAudioMode: BackgroundAudioMode) {
        dataStore.edit { mutablePreferences ->
            mutablePreferences[BACKGROUND_AUDIO_MODE_KEY] = backgroundAudioMode.name
        }
    }

    private fun parseThemePreference(rawValue: String?): ThemePreference =
        ThemePreference.entries.firstOrNull { it.name == rawValue } ?: ThemePreference.SYSTEM

    private fun parseColorThemePreference(rawValue: String?): ColorThemePreference =
        ColorThemePreference.entries.firstOrNull { it.name == rawValue } ?: ColorThemePreference.MEADOW

    private fun parseAppLanguage(rawValue: String?): AppLanguage =
        AppLanguage.entries.firstOrNull { it.name == rawValue } ?: defaultAppLanguageProvider()

    private fun parseBackgroundAudioMode(rawValue: String?): BackgroundAudioMode =
        BackgroundAudioMode.entries.firstOrNull { it.name == rawValue }
            ?: BackgroundAudioMode.EXTERNAL_OR_SILENCE

    private fun parseSelectedVoiceIds(storedPreferences: Preferences): Map<AppLanguage, String> {
        val voices = mutableMapOf<AppLanguage, String>()
        val englishVoice = UserPreferences.normalizeVoiceId(
            storedPreferences[SELECTED_VOICE_ID_EN_KEY]
                ?: storedPreferences[LEGACY_SELECTED_VOICE_ID_KEY],
        )
        if (englishVoice != null) {
            voices[AppLanguage.ENGLISH] = englishVoice
        }
        val spanishVoice = UserPreferences.normalizeVoiceId(
            storedPreferences[SELECTED_VOICE_ID_ES_KEY],
        )
        if (spanishVoice != null) {
            voices[AppLanguage.SPANISH] = spanishVoice
        }
        return voices.toMap()
    }

    private fun voicePreferenceKeyFor(appLanguage: AppLanguage): Preferences.Key<String> =
        when (appLanguage) {
            AppLanguage.ENGLISH -> SELECTED_VOICE_ID_EN_KEY
            AppLanguage.SPANISH -> SELECTED_VOICE_ID_ES_KEY
        }

    private companion object {
        val DISCLAIMER_ACCEPTED_KEY = booleanPreferencesKey("disclaimer_accepted")
        val DEFAULT_BREAK_DURATION_SECONDS_KEY = intPreferencesKey("default_break_duration_seconds")
        val THEME_PREFERENCE_KEY = stringPreferencesKey("theme_preference")
        val COLOR_THEME_PREFERENCE_KEY = stringPreferencesKey("color_theme_preference")
        val APP_LANGUAGE_KEY = stringPreferencesKey("app_language")
        val LEGACY_SELECTED_VOICE_ID_KEY = stringPreferencesKey("selected_voice_id")
        val SELECTED_VOICE_ID_EN_KEY = stringPreferencesKey("selected_voice_id_en")
        val SELECTED_VOICE_ID_ES_KEY = stringPreferencesKey("selected_voice_id_es")
        val BACKGROUND_AUDIO_MODE_KEY = stringPreferencesKey("background_audio_mode")
    }
}
