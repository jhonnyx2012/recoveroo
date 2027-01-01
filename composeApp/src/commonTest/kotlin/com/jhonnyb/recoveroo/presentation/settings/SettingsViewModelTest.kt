package com.jhonnyb.recoveroo.presentation.settings

import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.fakes.FakeAudioCueService
import com.jhonnyb.recoveroo.fakes.FakeUserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val sampleVoices = listOf(
        VoiceOption(
            id = "en-us-calm",
            displayName = "Samantha",
            localeTag = "en-US",
            isEnhancedQuality = true,
        ),
        VoiceOption(
            id = "en-gb-warm",
            displayName = "Daniel",
            localeTag = "en-GB",
            isEnhancedQuality = true,
        ),
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun hydratesPersistedPreferencesAndResolvesSelectedVoiceOptionOnInit() = runTest {
        val preferencesRepository = FakeUserPreferencesRepository(
            initialPreferences = UserPreferences(
                hasAcceptedDisclaimer = true,
                themePreference = ThemePreference.DARK,
                colorThemePreference = ColorThemePreference.LAVENDER,
                selectedVoiceIdsByLanguage = mapOf(AppLanguage.ENGLISH to "en-us-calm"),
                backgroundAudioMode = BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
            ),
        )
        val audioCueService = FakeAudioCueService(availableVoices = sampleVoices)

        val viewModel = SettingsViewModel(
            userPreferencesRepository = preferencesRepository,
            audioCueService = audioCueService,
        )

        val state = viewModel.state.value
        assertTrue(state.isLoaded)
        assertFalse(state.isLoadingVoices)
        assertFalse(state.isVoicePickerVisible)
        assertEquals(ThemePreference.DARK, state.themePreference)
        assertEquals(ColorThemePreference.LAVENDER, state.colorThemePreference)
        assertEquals(BackgroundAudioMode.BUILT_IN_CALM_AMBIENT, state.backgroundAudioMode)
        assertEquals("en-us-calm", state.selectedVoiceId)
        assertEquals(sampleVoices.first(), state.selectedVoiceOption)
        assertEquals(sampleVoices, state.availableVoices)
    }

    @Test
    fun voiceLoadingFailureFallsBackToEmptyListSoSystemDefaultRemainsUsable() = runTest {
        val failingAudioService = object : AudioCueService {
            override fun playCue(cueKey: String, spokenText: String?, voiceId: String?) = Unit
            override fun previewVoice(voiceId: String?, sampleText: String) = Unit
            override suspend fun getAvailableVoices(): List<VoiceOption> = error("TTS unavailable")
            override fun setAmbientPlaybackEnabled(enabled: Boolean) = Unit
            override fun release() = Unit
        }
        val viewModel = SettingsViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            audioCueService = failingAudioService,
        )

        val state = viewModel.state.value
        assertFalse(state.isLoadingVoices)
        assertTrue(state.availableVoices.isEmpty())
        assertNull(state.selectedVoiceId)
        assertNull(state.selectedVoiceOption)
    }

    @Test
    fun selectingPreferencesPersistsValuesAndVoiceSelectionClosesPicker() = runTest {
        val preferencesRepository = FakeUserPreferencesRepository()
        val viewModel = SettingsViewModel(
            userPreferencesRepository = preferencesRepository,
            audioCueService = FakeAudioCueService(availableVoices = sampleVoices),
        )

        viewModel.onIntent(SettingsIntent.SelectTheme(ThemePreference.LIGHT))
        viewModel.onIntent(SettingsIntent.SelectColorTheme(ColorThemePreference.COASTAL))
        viewModel.onIntent(SettingsIntent.SelectBackgroundAudioMode(BackgroundAudioMode.BUILT_IN_CALM_AMBIENT))
        viewModel.onIntent(SettingsIntent.OpenVoicePicker)
        assertTrue(viewModel.state.value.isVoicePickerVisible)

        viewModel.onIntent(SettingsIntent.SelectVoice("  en-gb-warm  "))

        val updatedState = viewModel.state.value
        assertEquals(ThemePreference.LIGHT, updatedState.themePreference)
        assertEquals(ColorThemePreference.COASTAL, updatedState.colorThemePreference)
        assertEquals(BackgroundAudioMode.BUILT_IN_CALM_AMBIENT, updatedState.backgroundAudioMode)
        assertEquals("en-gb-warm", updatedState.selectedVoiceId)
        assertEquals(sampleVoices[1], updatedState.selectedVoiceOption)
        assertFalse(updatedState.isVoicePickerVisible)

        assertEquals(ThemePreference.LIGHT, preferencesRepository.currentPreferences.themePreference)
        assertEquals(ColorThemePreference.COASTAL, preferencesRepository.currentPreferences.colorThemePreference)
        assertEquals(
            BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
            preferencesRepository.currentPreferences.backgroundAudioMode,
        )
        assertEquals("en-gb-warm", preferencesRepository.currentPreferences.selectedVoiceId)

        viewModel.onIntent(SettingsIntent.OpenVoicePicker)
        viewModel.onIntent(SettingsIntent.DismissVoicePicker)
        assertFalse(viewModel.state.value.isVoicePickerVisible)

        viewModel.onIntent(SettingsIntent.SelectVoice("   "))
        assertNull(viewModel.state.value.selectedVoiceId)
        assertNull(preferencesRepository.currentPreferences.selectedVoiceId)
    }

    @Test
    fun previewVoiceDelegatesNormalizedVoiceAndIgnoresBlankSampleText() = runTest {
        val audioCueService = FakeAudioCueService(availableVoices = sampleVoices)
        val viewModel = SettingsViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            audioCueService = audioCueService,
        )

        viewModel.onIntent(SettingsIntent.PreviewVoice(voiceId = "en-us-calm", sampleText = "   "))
        assertTrue(audioCueService.previewedVoices.isEmpty())

        viewModel.onIntent(
            SettingsIntent.PreviewVoice(
                voiceId = "  en-us-calm  ",
                sampleText = "  Take a gentle breath and begin.  ",
            ),
        )
        viewModel.onIntent(
            SettingsIntent.PreviewVoice(
                voiceId = "  ",
                sampleText = "System default preview.",
            ),
        )

        assertEquals(
            listOf(
                "en-us-calm" to "Take a gentle breath and begin.",
                null to "System default preview.",
            ),
            audioCueService.previewedVoices,
        )
    }

    @Test
    fun openSafetyNoticeEmitsOneOffEffect() = runTest {
        val viewModel = SettingsViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            audioCueService = FakeAudioCueService(),
        )
        val emittedEffects = mutableListOf<SettingsEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(SettingsIntent.OpenSafetyNotice)

        assertEquals<List<SettingsEffect>>(listOf(SettingsEffect.OpenSafetyNotice), emittedEffects)
        collector.cancel()
    }

    @Test
    fun selectingAppLanguagePreservesIndependentVoicePerLanguageAndReloadsVoices() = runTest {
        val spanishVoices = listOf(
            VoiceOption(
                id = "es-mx-paulina",
                displayName = "Paulina",
                localeTag = "es-MX",
                isEnhancedQuality = true,
            ),
        )
        val preferencesRepository = FakeUserPreferencesRepository(
            initialPreferences = UserPreferences(
                appLanguage = AppLanguage.ENGLISH,
                selectedVoiceIdsByLanguage = mapOf(AppLanguage.ENGLISH to "en-us-calm"),
            ),
        )
        val audioCueService = FakeAudioCueService().apply {
            voicesProvider = { tag ->
                if (tag == "es") spanishVoices else sampleVoices
            }
        }
        val viewModel = SettingsViewModel(
            userPreferencesRepository = preferencesRepository,
            audioCueService = audioCueService,
        )

        assertEquals(AppLanguage.ENGLISH, viewModel.state.value.appLanguage)
        assertEquals("en-us-calm", viewModel.state.value.selectedVoiceId)
        assertEquals(sampleVoices, viewModel.state.value.availableVoices)

        // Switching to Spanish shows no Spanish voice selected yet, without erasing the English voice.
        viewModel.onIntent(SettingsIntent.SelectAppLanguage(AppLanguage.SPANISH))
        assertEquals(AppLanguage.SPANISH, viewModel.state.value.appLanguage)
        assertEquals("es", audioCueService.currentPreferredLanguageTag)
        assertEquals(spanishVoices, viewModel.state.value.availableVoices)
        assertNull(viewModel.state.value.selectedVoiceId)
        assertEquals("en-us-calm", preferencesRepository.currentPreferences.selectedVoiceIdFor(AppLanguage.ENGLISH))

        // Select a Spanish voice, then switch back to English and verify both are preserved.
        viewModel.onIntent(SettingsIntent.SelectVoice("es-mx-paulina"))
        assertEquals("es-mx-paulina", viewModel.state.value.selectedVoiceId)

        viewModel.onIntent(SettingsIntent.SelectAppLanguage(AppLanguage.ENGLISH))
        assertEquals("en-us-calm", viewModel.state.value.selectedVoiceId)
        assertEquals(sampleVoices, viewModel.state.value.availableVoices)

        viewModel.onIntent(SettingsIntent.SelectAppLanguage(AppLanguage.SPANISH))
        assertEquals("es-mx-paulina", viewModel.state.value.selectedVoiceId)
    }

    @Test
    fun openingVoicePickerAndForegroundRefreshReloadNewlyDownloadedVoices() = runTest {
        val dynamicVoices = mutableListOf(sampleVoices.first())
        val audioCueService = FakeAudioCueService().apply {
            voicesProvider = { dynamicVoices.toList() }
        }
        val viewModel = SettingsViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            audioCueService = audioCueService,
        )

        assertEquals(listOf(sampleVoices.first()), viewModel.state.value.availableVoices)

        // Simulate user downloading a new voice in system settings, then returning to foreground.
        val siriVoice = VoiceOption(
            id = "com.apple.voice.compact.en-US.Siri",
            displayName = "Siri",
            localeTag = "en-US",
            isEnhancedQuality = true,
        )
        dynamicVoices += siriVoice

        viewModel.onIntent(SettingsIntent.RefreshVoices)
        assertEquals(listOf(sampleVoices.first(), siriVoice), viewModel.state.value.availableVoices)

        // Opening the voice picker also reloads voices without waiting for a restart.
        dynamicVoices += sampleVoices[1]
        viewModel.onIntent(SettingsIntent.OpenVoicePicker)
        assertEquals(listOf(sampleVoices.first(), siriVoice, sampleVoices[1]), viewModel.state.value.availableVoices)
    }

    @Test
    fun leavingVoicePickerOrSettingsStopsActiveVoicePreview() = runTest {
        val audioCueService = FakeAudioCueService(availableVoices = sampleVoices)
        val viewModel = SettingsViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            audioCueService = audioCueService,
        )

        viewModel.onIntent(SettingsIntent.OpenVoicePicker)
        viewModel.onIntent(SettingsIntent.PreviewVoice("en-us-calm", "Hello"))
        assertEquals(0, audioCueService.stopVoicePreviewCallCount)

        viewModel.onIntent(SettingsIntent.DismissVoicePicker)
        assertEquals(1, audioCueService.stopVoicePreviewCallCount)

        viewModel.onIntent(SettingsIntent.StopVoicePreview)
        assertEquals(2, audioCueService.stopVoicePreviewCallCount)

        viewModel.onIntent(SettingsIntent.SelectVoice("en-gb-warm"))
        assertEquals(3, audioCueService.stopVoicePreviewCallCount)
    }

    @Test
    fun selectAndPreviewVoicePersistsNormalizedVoiceAndSpeaksSample() = runTest {
        val preferencesRepository = FakeUserPreferencesRepository()
        val audioCueService = FakeAudioCueService(availableVoices = sampleVoices)
        val viewModel = SettingsViewModel(
            userPreferencesRepository = preferencesRepository,
            audioCueService = audioCueService,
        )

        viewModel.onIntent(
            SettingsIntent.SelectAndPreviewVoice(
                voiceId = "  en-gb-warm  ",
                sampleText = "  Take a gentle breath and begin when ready.  ",
            ),
        )

        assertEquals("en-gb-warm", viewModel.state.value.selectedVoiceId)
        assertEquals("en-gb-warm", preferencesRepository.currentPreferences.selectedVoiceId)
        assertEquals(
            listOf("en-gb-warm" to "Take a gentle breath and begin when ready."),
            audioCueService.previewedVoices,
        )

        viewModel.onIntent(
            SettingsIntent.SelectAndPreviewVoice(
                voiceId = "   ",
                sampleText = "   ",
            ),
        )

        assertNull(viewModel.state.value.selectedVoiceId)
        assertNull(preferencesRepository.currentPreferences.selectedVoiceId)
        assertEquals(1, audioCueService.previewedVoices.size)
    }
}
