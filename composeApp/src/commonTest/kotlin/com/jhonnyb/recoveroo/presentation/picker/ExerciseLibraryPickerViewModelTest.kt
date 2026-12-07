package com.jhonnyb.recoveroo.presentation.picker

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.fakes.FakeExerciseCatalogRepository
import com.jhonnyb.recoveroo.presentation.editor.PickedExerciseConfiguration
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
class ExerciseLibraryPickerViewModelTest {

    private val catalog = listOf(
        sampleExercise(
            id = "ex-cat-cow",
            name = "Cat-Cow",
            bodyArea = BodyArea.LOWER_BACK,
        ),
        sampleExercise(
            id = "ex-bird-dog",
            name = "Bird Dog",
            bodyArea = BodyArea.CORE,
            isBilateral = true,
        ),
        sampleExercise(
            id = "ex-glute-bridge",
            name = "Glute Bridge",
            bodyArea = BodyArea.HIPS_GLUTES,
        ),
        sampleExercise(
            id = "ex-wall-slide",
            name = "Wall Slide",
            bodyArea = BodyArea.UPPER_BACK_SHOULDERS,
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
    fun initialLoadMarksValidPreselectedExercisesAndStripsUnknownOrDuplicateIds() = runTest {
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            initialSelectedExerciseIds = listOf("ex-bird-dog", "ex-bird-dog", "unknown-id"),
        )

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(listOf("ex-bird-dog"), state.selectedExerciseIds)
        assertEquals(1, state.selectedCount)
        assertEquals(4, state.exercises.size)
        assertTrue(state.exercises.first { it.id == "ex-bird-dog" }.isSelected)
        assertFalse(state.exercises.first { it.id == "ex-cat-cow" }.isSelected)
    }

    @Test
    fun searchQueryFiltersByExerciseNameAndBodyAreaCaseInsensitively() = runTest {
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
        )

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("shoulders"))
        assertEquals(listOf("ex-wall-slide"), viewModel.state.value.exercises.map { it.id })
        assertTrue(viewModel.state.value.hasActiveFilters)

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("BRIDGE"))
        assertEquals(listOf("ex-glute-bridge"), viewModel.state.value.exercises.map { it.id })
    }

    @Test
    fun searchQueryMatchesLocalizedSpanishTitlesAndBodyAreasAccentInsensitively() = runTest {
        val localizedCatalog = listOf(
            catalog[0].copy(mediaKey = "cat_cow"),
            catalog[2].copy(mediaKey = "glute_bridge"),
            catalog[3].copy(mediaKey = "wall_slide"),
        )
        val spanishTitles = mapOf(
            "glute_bridge" to "Puente de Glúteos",
            "cat_cow" to "Gato-Vaca",
        )
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(localizedCatalog),
            localizedTitleResolver = { mediaKey -> spanishTitles[mediaKey] },
        )

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("gluteos"))
        assertEquals(listOf("ex-glute-bridge"), viewModel.state.value.exercises.map { it.id })

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("hombros"))
        assertEquals(listOf("ex-wall-slide"), viewModel.state.value.exercises.map { it.id })

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("gato"))
        assertEquals(listOf("ex-cat-cow"), viewModel.state.value.exercises.map { it.id })
    }

    @Test
    fun bodyAreaChipCombinesWithSearchAndClearFiltersRestoresFullCatalog() = runTest {
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
        )

        viewModel.onIntent(ExerciseLibraryPickerIntent.SelectBodyArea(BodyArea.CORE))
        assertEquals(listOf("ex-bird-dog"), viewModel.state.value.exercises.map { it.id })

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("cat"))
        assertTrue(viewModel.state.value.exercises.isEmpty())

        viewModel.onIntent(ExerciseLibraryPickerIntent.ClearFilters)
        val clearedState = viewModel.state.value
        assertEquals("", clearedState.searchQuery)
        assertNull(clearedState.selectedBodyArea)
        assertFalse(clearedState.hasActiveFilters)
        assertEquals(4, clearedState.exercises.size)
    }

    @Test
    fun togglingSelectionPreservesOrderIgnoresUnknownIdsAndEmitsConfirmedSelection() = runTest {
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            initialSelectedExerciseIds = listOf("ex-cat-cow"),
        )
        val emittedEffects = mutableListOf<ExerciseLibraryPickerEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection("ex-glute-bridge"))
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection("ex-bird-dog"))
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection("ex-cat-cow"))
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection("missing-id"))
        viewModel.onIntent(ExerciseLibraryPickerIntent.ConfirmSelection)

        assertEquals(listOf("ex-glute-bridge", "ex-bird-dog"), viewModel.state.value.selectedExerciseIds)
        assertEquals<List<ExerciseLibraryPickerEffect>>(
            listOf(
                ExerciseLibraryPickerEffect.ReturnSelection(
                    selectedExerciseIds = listOf("ex-glute-bridge", "ex-bird-dog"),
                ),
            ),
            emittedEffects,
        )
        collector.cancel()
    }

    @Test
    fun previewSheetLoadsDefaultsForNewExerciseSavesCustomOptionsAndAutoDismisses() = runTest {
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            initialSelectedExerciseIds = listOf("ex-cat-cow"),
            initialConfigurations = listOf(
                PickedExerciseConfiguration(
                    exerciseId = "ex-cat-cow",
                    targetRepetitions = 12,
                    sets = 3,
                    holdSeconds = 6,
                    repetitionPaceSeconds = 7,
                    practitionerNote = "Slow exhale",
                ),
            ),
        )
        val emittedEffects = mutableListOf<ExerciseLibraryPickerEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview("unknown-id"))
        assertNull(viewModel.state.value.previewingExerciseDraft)

        // Existing selected exercise loads its customized options
        viewModel.onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview("ex-cat-cow"))
        val existingDraft = viewModel.state.value.previewingExerciseDraft
        assertTrue(viewModel.state.value.isPreviewingExerciseSelected)
        assertEquals(12, existingDraft?.targetRepetitions)
        assertEquals(3, existingDraft?.sets)
        assertEquals(6, existingDraft?.holdSeconds)
        assertEquals(7, existingDraft?.repetitionPaceSeconds)
        assertEquals("Slow exhale", existingDraft?.practitionerNote)
        viewModel.onIntent(ExerciseLibraryPickerIntent.DismissExercisePreview)
        assertNull(viewModel.state.value.previewingExerciseDraft)

        // New exercise loads catalog defaults, edits cleanly, saves + auto-dismisses
        viewModel.onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview("ex-bird-dog"))
        val newDraft = viewModel.state.value.previewingExerciseDraft
        assertFalse(viewModel.state.value.isPreviewingExerciseSelected)
        assertEquals("ex-bird-dog", newDraft?.exerciseId)
        assertEquals(8, newDraft?.targetRepetitions)
        assertEquals(2, newDraft?.sets)

        viewModel.onIntent(ExerciseLibraryPickerIntent.AdjustPreviewRepetitions(2))
        viewModel.onIntent(ExerciseLibraryPickerIntent.AdjustPreviewSets(1))
        viewModel.onIntent(ExerciseLibraryPickerIntent.AdjustPreviewHoldSeconds(1))
        viewModel.onIntent(ExerciseLibraryPickerIntent.AdjustPreviewRepetitionPaceSeconds(2))
        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdatePreviewPractitionerNote("  Keep hips level  "))
        viewModel.onIntent(ExerciseLibraryPickerIntent.SavePreviewDraft)

        assertNull(viewModel.state.value.previewingExerciseDraft)
        assertTrue("ex-bird-dog" in viewModel.state.value.selectedExerciseIds)
        val updatedRow = viewModel.state.value.exercises.first { it.id == "ex-bird-dog" }
        assertEquals(10, updatedRow.defaultRepetitions)
        assertEquals(3, updatedRow.defaultSets)
        assertEquals(4, updatedRow.defaultHoldSeconds)

        // Confirm emits both customized configurations
        viewModel.onIntent(ExerciseLibraryPickerIntent.ConfirmSelection)
        val returned = emittedEffects.single() as ExerciseLibraryPickerEffect.ReturnSelection
        assertEquals(listOf("ex-cat-cow", "ex-bird-dog"), returned.selectedExerciseIds)
        val birdDogConfig = returned.configurations.first { it.exerciseId == "ex-bird-dog" }
        assertEquals(10, birdDogConfig.targetRepetitions)
        assertEquals(3, birdDogConfig.sets)
        assertEquals(4, birdDogConfig.holdSeconds)
        assertEquals(7, birdDogConfig.repetitionPaceSeconds)
        assertEquals("Keep hips level", birdDogConfig.practitionerNote)

        // Removing from preview removes from selection and auto-dismisses
        viewModel.onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview("ex-bird-dog"))
        assertTrue(viewModel.state.value.isPreviewingExerciseSelected)
        viewModel.onIntent(ExerciseLibraryPickerIntent.RemovePreviewExercise)
        assertNull(viewModel.state.value.previewingExerciseDraft)
        assertFalse("ex-bird-dog" in viewModel.state.value.selectedExerciseIds)
        collector.cancel()
    }

    private fun sampleExercise(
        id: String,
        name: String,
        bodyArea: BodyArea,
        isBilateral: Boolean = false,
    ): Exercise = Exercise(
        id = id,
        name = name,
        bodyArea = bodyArea,
        mediaKey = "cat_cow",
        audioCueKey = "cue_cat_cow",
        isBilateral = isBilateral,
        defaultMode = ExerciseExecutionMode.REPETITIONS,
        defaultRepetitions = 8,
        defaultSets = 2,
        defaultHoldSeconds = 3,
        defaultRepetitionPaceSeconds = 5.0f,
        cues = emptyList(),
    )
}
