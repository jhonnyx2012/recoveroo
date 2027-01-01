package com.jhonnyb.recoveroo.fakes

import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeUserPreferencesRepository(
    initialPreferences: UserPreferences = UserPreferences(),
) : UserPreferencesRepository {

    private val preferencesState = MutableStateFlow(initialPreferences)
    override val preferences: Flow<UserPreferences> = preferencesState.asStateFlow()

    val currentPreferences: UserPreferences
        get() = preferencesState.value

    override suspend fun recordDisclaimerAcceptance() {
        preferencesState.update { it.copy(hasAcceptedDisclaimer = true) }
    }

    override suspend fun updateDefaultBreakDurationSeconds(durationSeconds: Int) {
        val normalized = UserPreferences.normalizeBreakDurationSeconds(durationSeconds)
        preferencesState.update { it.copy(defaultBreakDurationSeconds = normalized) }
    }

    override suspend fun updateThemePreference(themePreference: ThemePreference) {
        preferencesState.update { it.copy(themePreference = themePreference) }
    }

    override suspend fun updateColorThemePreference(colorThemePreference: ColorThemePreference) {
        preferencesState.update { it.copy(colorThemePreference = colorThemePreference) }
    }

    override suspend fun updateAppLanguage(appLanguage: AppLanguage) {
        preferencesState.update { it.copy(appLanguage = appLanguage) }
    }

    override suspend fun updateSelectedVoiceId(
        voiceId: String?,
        appLanguage: AppLanguage,
    ) {
        val normalized = UserPreferences.normalizeVoiceId(voiceId)
        preferencesState.update { current ->
            val updatedMap = current.selectedVoiceIdsByLanguage.toMutableMap()
            if (normalized == null) {
                updatedMap.remove(appLanguage)
            } else {
                updatedMap[appLanguage] = normalized
            }
            current.copy(selectedVoiceIdsByLanguage = updatedMap.toMap())
        }
    }

    override suspend fun updateBackgroundAudioMode(backgroundAudioMode: BackgroundAudioMode) {
        preferencesState.update { it.copy(backgroundAudioMode = backgroundAudioMode) }
    }
}
