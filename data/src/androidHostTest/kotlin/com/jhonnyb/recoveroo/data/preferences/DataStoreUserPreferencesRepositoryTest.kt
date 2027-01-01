package com.jhonnyb.recoveroo.data.preferences

import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DataStoreUserPreferencesRepositoryTest {

    @Test
    fun freshStoreEmitsDefaultUserPreferences() = runTest {
        val preferencesFile = createTempPreferencesFile()
        val storeScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val repository = DataStoreUserPreferencesRepository(
                dataStore = createAppPreferencesDataStore(scope = storeScope) {
                    preferencesFile.absolutePath
                },
            )

            val initialPreferences = repository.preferences.first()

            assertFalse(initialPreferences.hasAcceptedDisclaimer)
            assertEquals(UserPreferences.BREAK_DURATION_SHORT_SECONDS, initialPreferences.defaultBreakDurationSeconds)
            assertEquals(ThemePreference.SYSTEM, initialPreferences.themePreference)
            assertEquals(ColorThemePreference.MEADOW, initialPreferences.colorThemePreference)
            assertEquals(AppLanguage.ENGLISH, initialPreferences.appLanguage)
            assertNull(initialPreferences.selectedVoiceId)
            assertEquals(BackgroundAudioMode.EXTERNAL_OR_SILENCE, initialPreferences.backgroundAudioMode)
        } finally {
            storeScope.cancel()
        }
    }

    @Test
    fun updatesPersistAcrossRepositoryReinstantiation() = runTest {
        val preferencesFile = createTempPreferencesFile()
        val firstJob = SupervisorJob()
        val firstScope = CoroutineScope(Dispatchers.IO + firstJob)
        val firstRepository = DataStoreUserPreferencesRepository(
            dataStore = createAppPreferencesDataStore(scope = firstScope) {
                preferencesFile.absolutePath
            },
        )

        firstRepository.recordDisclaimerAcceptance()
        firstRepository.updateDefaultBreakDurationSeconds(UserPreferences.BREAK_DURATION_LONG_SECONDS)
        firstRepository.updateThemePreference(ThemePreference.DARK)
        firstRepository.updateColorThemePreference(ColorThemePreference.COASTAL)
        firstRepository.updateAppLanguage(AppLanguage.SPANISH)
        firstRepository.updateSelectedVoiceId("  en-us-x-sfg-local  ", AppLanguage.ENGLISH)
        firstRepository.updateSelectedVoiceId("  es-mx-paulina  ", AppLanguage.SPANISH)
        firstRepository.updateBackgroundAudioMode(BackgroundAudioMode.BUILT_IN_CALM_AMBIENT)

        val updated = firstRepository.preferences.first()
        assertTrue(updated.hasAcceptedDisclaimer)
        assertEquals(UserPreferences.BREAK_DURATION_LONG_SECONDS, updated.defaultBreakDurationSeconds)
        assertEquals(ThemePreference.DARK, updated.themePreference)
        assertEquals(ColorThemePreference.COASTAL, updated.colorThemePreference)
        assertEquals(AppLanguage.SPANISH, updated.appLanguage)
        assertEquals("es-mx-paulina", updated.selectedVoiceId)
        assertEquals("en-us-x-sfg-local", updated.selectedVoiceIdFor(AppLanguage.ENGLISH))
        assertEquals("es-mx-paulina", updated.selectedVoiceIdFor(AppLanguage.SPANISH))
        assertEquals(BackgroundAudioMode.BUILT_IN_CALM_AMBIENT, updated.backgroundAudioMode)

        firstJob.cancel()
        firstJob.join()

        val reloadedScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val reloadedRepository = DataStoreUserPreferencesRepository(
                dataStore = createAppPreferencesDataStore(scope = reloadedScope) {
                    preferencesFile.absolutePath
                },
            )
            val reloaded = reloadedRepository.preferences.first()
            assertEquals(updated, reloaded)

            reloadedRepository.updateSelectedVoiceId("   ", AppLanguage.SPANISH)
            assertNull(reloadedRepository.preferences.first().selectedVoiceId)
            assertEquals("en-us-x-sfg-local", reloadedRepository.preferences.first().selectedVoiceIdFor(AppLanguage.ENGLISH))
        } finally {
            reloadedScope.cancel()
        }
    }

    @Test
    fun invalidBreakDurationNormalizesToSupportedFiveAndTenSecondPresets() = runTest {
        val preferencesFile = createTempPreferencesFile()
        val storeScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val repository = DataStoreUserPreferencesRepository(
                dataStore = createAppPreferencesDataStore(scope = storeScope) {
                    preferencesFile.absolutePath
                },
            )

            repository.updateDefaultBreakDurationSeconds(25)
            assertEquals(
                UserPreferences.BREAK_DURATION_LONG_SECONDS,
                repository.preferences.first().defaultBreakDurationSeconds,
            )

            repository.updateDefaultBreakDurationSeconds(3)
            assertEquals(
                UserPreferences.BREAK_DURATION_SHORT_SECONDS,
                repository.preferences.first().defaultBreakDurationSeconds,
            )
        } finally {
            storeScope.cancel()
        }
    }

    @Test
    fun freshStoreUsesDefaultAppLanguageProviderWhenUnset() = runTest {
        val preferencesFile = createTempPreferencesFile()
        val storeScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val repository = DataStoreUserPreferencesRepository(
                dataStore = createAppPreferencesDataStore(scope = storeScope) {
                    preferencesFile.absolutePath
                },
                defaultAppLanguageProvider = { AppLanguage.SPANISH },
            )

            assertEquals(AppLanguage.SPANISH, repository.preferences.first().appLanguage)

            repository.updateAppLanguage(AppLanguage.ENGLISH)
            assertEquals(AppLanguage.ENGLISH, repository.preferences.first().appLanguage)
        } finally {
            storeScope.cancel()
        }
    }

    private fun createTempPreferencesFile(): File {
        val tempDirectory = Files.createTempDirectory("app-datastore-test").toFile()
        tempDirectory.deleteOnExit()
        return File(tempDirectory, APP_PREFERENCES_FILE_NAME).apply {
            deleteOnExit()
        }
    }
}
