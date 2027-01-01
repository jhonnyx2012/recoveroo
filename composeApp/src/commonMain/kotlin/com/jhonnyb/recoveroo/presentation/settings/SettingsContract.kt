package com.jhonnyb.recoveroo.presentation.settings

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.VoiceOption

@Immutable
data class SettingsState(
    val isLoaded: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val colorThemePreference: ColorThemePreference = ColorThemePreference.MEADOW,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val backgroundAudioMode: BackgroundAudioMode = BackgroundAudioMode.EXTERNAL_OR_SILENCE,
    val selectedVoiceId: String? = null,
    val availableVoices: List<VoiceOption> = emptyList(),
    val isLoadingVoices: Boolean = true,
    val isVoicePickerVisible: Boolean = false,
) {
    val selectedVoiceOption: VoiceOption?
        get() = selectedVoiceId?.let { id -> availableVoices.firstOrNull { it.id == id } }
}

sealed interface SettingsIntent {
    data class SelectTheme(val themePreference: ThemePreference) : SettingsIntent
    data class SelectColorTheme(val colorThemePreference: ColorThemePreference) : SettingsIntent
    data class SelectAppLanguage(val appLanguage: AppLanguage) : SettingsIntent
    data class SelectBackgroundAudioMode(val backgroundAudioMode: BackgroundAudioMode) : SettingsIntent
    data object OpenVoicePicker : SettingsIntent
    data object DismissVoicePicker : SettingsIntent
    data object RefreshVoices : SettingsIntent
    data object StopVoicePreview : SettingsIntent
    data class SelectVoice(val voiceId: String?) : SettingsIntent
    data class PreviewVoice(
        val voiceId: String?,
        val sampleText: String,
    ) : SettingsIntent

    data class SelectAndPreviewVoice(
        val voiceId: String?,
        val sampleText: String,
    ) : SettingsIntent

    data object OpenSafetyNotice : SettingsIntent
}

sealed interface SettingsEffect {
    data object OpenSafetyNotice : SettingsEffect
}
