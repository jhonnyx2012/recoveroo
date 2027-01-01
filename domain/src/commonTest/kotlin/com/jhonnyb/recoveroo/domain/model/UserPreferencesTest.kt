package com.jhonnyb.recoveroo.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UserPreferencesTest {

    @Test
    fun defaultPreferencesUseExpectedAudioAndThemeDefaults() {
        val preferences = UserPreferences()

        assertFalse(preferences.hasAcceptedDisclaimer)
        assertEquals(UserPreferences.BREAK_DURATION_SHORT_SECONDS, preferences.defaultBreakDurationSeconds)
        assertEquals(ThemePreference.SYSTEM, preferences.themePreference)
        assertEquals(ColorThemePreference.MEADOW, preferences.colorThemePreference)
        assertEquals(AppLanguage.ENGLISH, preferences.appLanguage)
        assertNull(preferences.selectedVoiceId)
        assertEquals(BackgroundAudioMode.EXTERNAL_OR_SILENCE, preferences.backgroundAudioMode)
        assertFalse(preferences.isBuiltInAmbientEnabled)
    }

    @Test
    fun appLanguageFromLanguageTagResolvesSpanishAndFallsBackToEnglish() {
        assertEquals(AppLanguage.SPANISH, AppLanguage.fromLanguageTag("es"))
        assertEquals(AppLanguage.SPANISH, AppLanguage.fromLanguageTag("es-MX"))
        assertEquals(AppLanguage.SPANISH, AppLanguage.fromLanguageTag("ES_ES"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("en-US"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("fr-FR"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag(""))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag(null))
    }

    @Test
    fun normalizeBreakDurationSecondsSnapsToFiveAndTenSecondPresets() {
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(0))
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(5))
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(9))
        assertEquals(10, UserPreferences.normalizeBreakDurationSeconds(10))
        assertEquals(10, UserPreferences.normalizeBreakDurationSeconds(15))
    }

    @Test
    fun normalizeVoiceIdTrimsAndTreatsBlankAsSystemDefault() {
        assertNull(UserPreferences.normalizeVoiceId(null))
        assertNull(UserPreferences.normalizeVoiceId(""))
        assertNull(UserPreferences.normalizeVoiceId("   "))
        assertEquals("en-us-x-sfg-local", UserPreferences.normalizeVoiceId("  en-us-x-sfg-local  "))
    }

    @Test
    fun isBuiltInAmbientEnabledReflectsBackgroundAudioMode() {
        val ambientPreferences = UserPreferences(
            backgroundAudioMode = BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
        )

        assertTrue(ambientPreferences.isBuiltInAmbientEnabled)
    }
}
