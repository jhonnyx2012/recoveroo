package com.jhonnyb.recoveroo.presentation.shell

import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import com.jhonnyb.recoveroo.fakes.FakeAudioCueService
import com.jhonnyb.recoveroo.fakes.FakeExerciseCatalogRepository
import com.jhonnyb.recoveroo.fakes.FakeUserPreferencesRepository
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ApplicationShellViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun firstLaunchLoadsUnacceptedDisclaimerSystemThemeAndSeedsCatalog() {
        val exerciseCatalogRepository = FakeExerciseCatalogRepository()
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            exerciseCatalogRepository = exerciseCatalogRepository,
        )

        assertEquals(1, exerciseCatalogRepository.seedInvocationCount)
        assertTrue(viewModel.state.value.isPreferencesLoaded)
        assertFalse(viewModel.state.value.hasAcceptedDisclaimer)
        assertEquals(ThemePreference.SYSTEM, viewModel.state.value.themePreference)
        assertEquals(ColorThemePreference.MEADOW, viewModel.state.value.colorThemePreference)
        assertEquals(TopLevelDestination.TODAY, viewModel.state.value.selectedDestination)
        assertFalse(viewModel.state.value.isSafetyDialogVisible)
    }

    @Test
    fun returningUserWithAcceptedDisclaimerAndDarkThemeHydratesImmediately() {
        val preferencesRepository = FakeUserPreferencesRepository(
            initialPreferences = UserPreferences(
                hasAcceptedDisclaimer = true,
                themePreference = ThemePreference.DARK,
            ),
        )

        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = preferencesRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
        )

        assertTrue(viewModel.state.value.isPreferencesLoaded)
        assertTrue(viewModel.state.value.hasAcceptedDisclaimer)
        assertEquals(ThemePreference.DARK, viewModel.state.value.themePreference)
    }

    @Test
    fun themePreferenceUpdatesPropagateReactivelyToShellState() = runTest {
        val preferencesRepository = FakeUserPreferencesRepository()
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = preferencesRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
        )

        preferencesRepository.updateThemePreference(ThemePreference.LIGHT)
        preferencesRepository.updateColorThemePreference(ColorThemePreference.TERRACOTTA)

        assertEquals(ThemePreference.LIGHT, viewModel.state.value.themePreference)
        assertEquals(ColorThemePreference.TERRACOTTA, viewModel.state.value.colorThemePreference)
    }

    @Test
    fun appLanguageUpdatesPropagateToShellStateAndAudioCueService() = runTest {
        val preferencesRepository = FakeUserPreferencesRepository()
        val audioCueService = FakeAudioCueService()
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = preferencesRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
            audioCueService = audioCueService,
        )

        assertEquals(AppLanguage.ENGLISH, viewModel.state.value.appLanguage)
        assertEquals("en", audioCueService.currentPreferredLanguageTag)

        preferencesRepository.updateAppLanguage(AppLanguage.SPANISH)

        assertEquals(AppLanguage.SPANISH, viewModel.state.value.appLanguage)
        assertEquals("es", audioCueService.currentPreferredLanguageTag)
    }

    @Test
    fun acceptingDisclaimerPersistsChoiceAndEmitsOnboardingNavigationEffect() = runTest {
        val preferencesRepository = FakeUserPreferencesRepository()
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = preferencesRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
        )
        val emittedEffects = mutableListOf<ApplicationShellEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(ApplicationShellIntent.AcceptDisclaimer)

        assertTrue(preferencesRepository.currentPreferences.hasAcceptedDisclaimer)
        assertTrue(viewModel.state.value.hasAcceptedDisclaimer)
        assertEquals(
            listOf<ApplicationShellEffect>(ApplicationShellEffect.NavigateToTodayAfterOnboarding),
            emittedEffects,
        )
    }

    @Test
    fun selectingTopLevelDestinationsUpdatesStateDirectlyWithoutBuildingNavStackEffects() = runTest {
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
        )
        val emittedEffects = mutableListOf<ApplicationShellEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(
            ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.PROGRESS),
        )
        assertEquals(TopLevelDestination.PROGRESS, viewModel.state.value.selectedDestination)

        viewModel.onIntent(
            ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.ROUTINES),
        )
        assertEquals(TopLevelDestination.ROUTINES, viewModel.state.value.selectedDestination)

        // Back from any non-Today tab routes straight back to Today, and re-selecting Routines still works.
        viewModel.onIntent(
            ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.TODAY),
        )
        assertEquals(TopLevelDestination.TODAY, viewModel.state.value.selectedDestination)

        viewModel.onIntent(
            ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.ROUTINES),
        )
        assertEquals(TopLevelDestination.ROUTINES, viewModel.state.value.selectedDestination)
        assertTrue(emittedEffects.isEmpty())
    }

    @Test
    fun openingAndDismissingSafetyDialogUpdatesVisibilityWithoutEmittingNavigation() = runTest {
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
        )
        val emittedEffects = mutableListOf<ApplicationShellEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(ApplicationShellIntent.OpenSafetyDialog)
        assertTrue(viewModel.state.value.isSafetyDialogVisible)

        viewModel.onIntent(ApplicationShellIntent.DismissSafetyDialog)
        assertFalse(viewModel.state.value.isSafetyDialogVisible)
        assertTrue(emittedEffects.isEmpty())
    }

    @Test
    fun startingSessionEmitsGuidedPlayerNavigationForRoutine() = runTest {
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
        )
        val emittedEffects = mutableListOf<ApplicationShellEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(ApplicationShellIntent.StartSession("shoulder-mobility"))

        assertEquals(
            listOf<ApplicationShellEffect>(
                ApplicationShellEffect.NavigateToGuidedSession("shoulder-mobility"),
            ),
            emittedEffects,
        )
    }
}
