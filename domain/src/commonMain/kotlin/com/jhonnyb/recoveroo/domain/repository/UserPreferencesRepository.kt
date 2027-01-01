package com.jhonnyb.recoveroo.domain.repository

import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun recordDisclaimerAcceptance()

    suspend fun updateDefaultBreakDurationSeconds(durationSeconds: Int)

    suspend fun updateThemePreference(themePreference: ThemePreference)

    suspend fun updateColorThemePreference(colorThemePreference: ColorThemePreference)

    suspend fun updateAppLanguage(appLanguage: AppLanguage)

    suspend fun updateSelectedVoiceId(
        voiceId: String?,
        appLanguage: AppLanguage = AppLanguage.ENGLISH,
    )

    suspend fun updateBackgroundAudioMode(backgroundAudioMode: BackgroundAudioMode)
}
