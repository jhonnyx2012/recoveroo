package com.jhonnyb.recoveroo.domain.model

enum class AppLanguage(val languageTag: String) {
    ENGLISH(languageTag = "en"),
    SPANISH(languageTag = "es"),
    ;

    companion object {
        fun fromLanguageTag(languageTag: String?): AppLanguage {
            val normalizedPrimaryCode = languageTag
                ?.trim()
                ?.substringBefore('-')
                ?.substringBefore('_')
                ?.lowercase()
            return entries.firstOrNull { it.languageTag == normalizedPrimaryCode } ?: ENGLISH
        }
    }
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class ColorThemePreference {
    MEADOW,
    TERRACOTTA,
    COASTAL,
    LAVENDER,
}

enum class BackgroundAudioMode {
    EXTERNAL_OR_SILENCE,
    BUILT_IN_CALM_AMBIENT,
}

data class VoiceOption(
    val id: String,
    val displayName: String,
    val localeTag: String,
    val isEnhancedQuality: Boolean = false,
)

data class UserPreferences(
    val hasAcceptedDisclaimer: Boolean = false,
    val defaultBreakDurationSeconds: Int = BREAK_DURATION_SHORT_SECONDS,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val colorThemePreference: ColorThemePreference = ColorThemePreference.MEADOW,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val selectedVoiceIdsByLanguage: Map<AppLanguage, String> = emptyMap(),
    val backgroundAudioMode: BackgroundAudioMode = BackgroundAudioMode.EXTERNAL_OR_SILENCE,
) {
    val selectedVoiceId: String?
        get() = selectedVoiceIdsByLanguage[appLanguage]

    fun selectedVoiceIdFor(language: AppLanguage): String? =
        selectedVoiceIdsByLanguage[language]

    val isBuiltInAmbientEnabled: Boolean
        get() = backgroundAudioMode == BackgroundAudioMode.BUILT_IN_CALM_AMBIENT

    companion object {
        const val BREAK_DURATION_SHORT_SECONDS: Int = 5
        const val BREAK_DURATION_LONG_SECONDS: Int = 10

        fun normalizeBreakDurationSeconds(durationSeconds: Int): Int =
            if (durationSeconds >= BREAK_DURATION_LONG_SECONDS) {
                BREAK_DURATION_LONG_SECONDS
            } else {
                BREAK_DURATION_SHORT_SECONDS
            }

        fun normalizeVoiceId(voiceId: String?): String? =
            voiceId?.trim()?.takeIf { it.isNotEmpty() }
    }
}
