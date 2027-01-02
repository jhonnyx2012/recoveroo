package com.jhonnyb.recoveroo.presentation.picker

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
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

    @Test
    fun movementFamilyGroupsIntoSingleCardSearchPreFocusesMatchingVariationAndFiltersEighthBodyArea() = runTest {
        val gluteBridge = sampleExercise(
            id = "ex-glute-bridge",
            name = "Glute Bridge",
            bodyArea = BodyArea.HIPS_GLUTES,
            mediaKey = "glute_bridge",
            familyId = "fam-glute-bridge",
            variantLabel = "Standard",
            isDefaultFamilyVariant = true,
            requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
        )
        val hamstringBridge = sampleExercise(
            id = "ex-hamstring-bridge",
            name = "Hamstring Bridge",
            bodyArea = BodyArea.HIPS_GLUTES,
            mediaKey = "hamstring_bridge",
            familyId = "fam-glute-bridge",
            variantLabel = "Hamstring",
            isDefaultFamilyVariant = false,
            requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT, ExerciseEquipment.FOAM_ROLLER),
        )
        val wristCurl = sampleExercise(
            id = "ex-wrist-curl",
            name = "Wrist Flexor Curl",
            bodyArea = BodyArea.ELBOW_WRIST_HAND,
            mediaKey = "wrist_flexor_curl",
            requiredEquipment = listOf(ExerciseEquipment.DUMBBELLS),
        )
        val spanishVariantLabels = mapOf(
            "Standard" to "Estándar",
            "Hamstring" to "Isquiotibiales",
        )
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(
                listOf(hamstringBridge, gluteBridge, wristCurl),
            ),
            localizedVariantLabelResolver = { raw -> spanishVariantLabels[raw] ?: raw },
        )

        // 2 exercises in fam-glute-bridge collapse to 1 calm card defaulting to Glute Bridge
        val initialCards = viewModel.state.value.exercises
        assertEquals(listOf("fam-glute-bridge", "ex-wrist-curl"), initialCards.map { it.familyId })
        val bridgeCard = initialCards.first()
        assertEquals("ex-glute-bridge", bridgeCard.id)
        assertEquals(2, bridgeCard.variantCount)
        assertEquals(0, bridgeCard.selectedVariantCount)

        // Searching a non-default variant (EN or ES localized variant label) pre-focuses that variant
        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("isquiotibiales"))
        val searchedCard = viewModel.state.value.exercises.single()
        assertEquals("fam-glute-bridge", searchedCard.familyId)
        assertEquals("ex-hamstring-bridge", searchedCard.id)

        // Filtering by the 8th body area (ELBOW_WRIST_HAND) works cleanly
        viewModel.onIntent(ExerciseLibraryPickerIntent.ClearFilters)
        viewModel.onIntent(ExerciseLibraryPickerIntent.SelectBodyArea(BodyArea.ELBOW_WRIST_HAND))
        assertEquals(listOf("ex-wrist-curl"), viewModel.state.value.exercises.map { it.id })
    }

    @Test
    fun previewVariationSwitchUpdatesMediaEquipmentAndTracksMultiVariantSelection() = runTest {
        val twoLegHinge = sampleExercise(
            id = "ex-deadlift-hip-hinge",
            name = "Hip Hinge (Deadlift)",
            bodyArea = BodyArea.HIPS_GLUTES,
            mediaKey = "deadlift_hip_hinge",
            isBilateral = false,
            defaultRepetitions = 6,
            familyId = "fam-hip-hinge",
            variantLabel = "Two-Leg",
            isDefaultFamilyVariant = true,
            requiredEquipment = listOf(ExerciseEquipment.DUMBBELLS),
        )
        val singleLegHinge = sampleExercise(
            id = "ex-single-leg-hip-hinge",
            name = "Single-Leg Hip Hinge",
            bodyArea = BodyArea.HIPS_GLUTES,
            mediaKey = "single_leg_hip_hinge",
            isBilateral = true,
            defaultRepetitions = 5,
            familyId = "fam-hip-hinge",
            variantLabel = "Single-Leg",
            isDefaultFamilyVariant = false,
            requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
        )
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(listOf(twoLegHinge, singleLegHinge)),
        )

        viewModel.onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview("ex-deadlift-hip-hinge"))
        val initialDraft = viewModel.state.value.previewingExerciseDraft
        assertEquals("deadlift_hip_hinge", initialDraft?.mediaKey)
        assertEquals(listOf(ExerciseEquipment.DUMBBELLS), initialDraft?.requiredEquipment)
        assertEquals(
            listOf("ex-deadlift-hip-hinge", "ex-single-leg-hip-hinge"),
            initialDraft?.availableVariants?.map { it.exerciseId },
        )

        // Type a note then switch variation -> preview live-updates media, equipment, bilateral, and defaults
        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdatePreviewPractitionerNote("Keep pelvis level"))
        viewModel.onIntent(ExerciseLibraryPickerIntent.SelectPreviewVariation("ex-single-leg-hip-hinge"))
        val switchedDraft = viewModel.state.value.previewingExerciseDraft
        assertEquals("ex-single-leg-hip-hinge", switchedDraft?.exerciseId)
        assertEquals("single_leg_hip_hinge", switchedDraft?.mediaKey)
        assertEquals(true, switchedDraft?.isBilateral)
        assertEquals(5, switchedDraft?.targetRepetitions)
        assertEquals(listOf(ExerciseEquipment.FLOOR_MAT), switchedDraft?.requiredEquipment)
        assertEquals("Keep pelvis level", switchedDraft?.practitionerNote)

        // Unknown / cross-family variation ID is ignored safely
        viewModel.onIntent(ExerciseLibraryPickerIntent.SelectPreviewVariation("ex-unknown"))
        assertEquals("ex-single-leg-hip-hinge", viewModel.state.value.previewingExerciseDraft?.exerciseId)

        // Save Single-Leg -> card shows 1 selected and focuses selected variant
        viewModel.onIntent(ExerciseLibraryPickerIntent.SavePreviewDraft)
        assertEquals(listOf("ex-single-leg-hip-hinge"), viewModel.state.value.selectedExerciseIds)
        val afterFirstSave = viewModel.state.value.exercises.single()
        assertEquals("ex-single-leg-hip-hinge", afterFirstSave.id)
        assertEquals(1, afterFirstSave.selectedVariantCount)

        // Open preview again, switch to Two-Leg, and save -> both variants tracked on the same family card
        viewModel.onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview("ex-single-leg-hip-hinge"))
        assertTrue(viewModel.state.value.isPreviewingExerciseSelected)
        viewModel.onIntent(ExerciseLibraryPickerIntent.SelectPreviewVariation("ex-deadlift-hip-hinge"))
        assertFalse(viewModel.state.value.isPreviewingExerciseSelected)
        viewModel.onIntent(ExerciseLibraryPickerIntent.SavePreviewDraft)

        assertEquals(
            listOf("ex-single-leg-hip-hinge", "ex-deadlift-hip-hinge"),
            viewModel.state.value.selectedExerciseIds,
        )
        assertEquals(2, viewModel.state.value.exercises.single().selectedVariantCount)
    }

    @Test
    fun closeWithoutChangesDismissesImmediatelyAndDirtyStateGuardsWithDiscardDialog() = runTest {
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            initialSelectedExerciseIds = listOf("ex-cat-cow"),
        )
        val emittedEffects = mutableListOf<ExerciseLibraryPickerEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        // Clean baseline closes immediately without showing confirmation dialog
        assertFalse(viewModel.state.value.hasUnsavedChanges)
        viewModel.onIntent(ExerciseLibraryPickerIntent.RequestClose)
        assertFalse(viewModel.state.value.isDiscardConfirmationVisible)
        assertEquals<List<ExerciseLibraryPickerEffect>>(
            listOf(ExerciseLibraryPickerEffect.DismissWithoutSaving),
            emittedEffects,
        )
        emittedEffects.clear()

        // Selecting an exercise marks state dirty -> RequestClose opens confirmation dialog
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection("ex-bird-dog"))
        assertTrue(viewModel.state.value.hasUnsavedChanges)
        viewModel.onIntent(ExerciseLibraryPickerIntent.RequestClose)
        assertTrue(viewModel.state.value.isDiscardConfirmationVisible)
        assertTrue(emittedEffects.isEmpty())

        // Dismissing confirmation keeps picker open
        viewModel.onIntent(ExerciseLibraryPickerIntent.DismissDiscardConfirmation)
        assertFalse(viewModel.state.value.isDiscardConfirmationVisible)

        // Reverting back to baseline auto-clears hasUnsavedChanges
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection("ex-bird-dog"))
        assertFalse(viewModel.state.value.hasUnsavedChanges)

        // Making dirty again and confirming discard emits DismissWithoutSaving
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection("ex-glute-bridge"))
        viewModel.onIntent(ExerciseLibraryPickerIntent.RequestClose)
        assertTrue(viewModel.state.value.isDiscardConfirmationVisible)
        viewModel.onIntent(ExerciseLibraryPickerIntent.ConfirmDiscardChanges)
        assertFalse(viewModel.state.value.isDiscardConfirmationVisible)
        assertEquals<List<ExerciseLibraryPickerEffect>>(
            listOf(ExerciseLibraryPickerEffect.DismissWithoutSaving),
            emittedEffects,
        )
        collector.cancel()
    }

    @Test
    fun inlinePreviewIsSingleActivePausesOnDetailOpenAndSelectedOnlyFilterAutoClearsWhenEmpty() = runTest {
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            initialSelectedExerciseIds = listOf("ex-cat-cow"),
        )

        // Single-active inline preview toggle
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleInlinePreview("ex-cat-cow"))
        assertEquals("ex-cat-cow", viewModel.state.value.playingPreviewExerciseId)
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleInlinePreview("ex-bird-dog"))
        assertEquals("ex-bird-dog", viewModel.state.value.playingPreviewExerciseId)
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleInlinePreview("ex-bird-dog"))
        assertNull(viewModel.state.value.playingPreviewExerciseId)

        // Opening detail sheet pauses inline grid preview
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleInlinePreview("ex-cat-cow"))
        viewModel.onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview("ex-cat-cow"))
        assertNull(viewModel.state.value.playingPreviewExerciseId)
        viewModel.onIntent(ExerciseLibraryPickerIntent.DismissExercisePreview)

        // Selected-only filter narrows list and auto-clears when last item is deselected
        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleSelectedOnlyFilter)
        assertTrue(viewModel.state.value.showSelectedOnly)
        assertEquals(listOf("ex-cat-cow"), viewModel.state.value.exercises.map { it.id })

        viewModel.onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection("ex-cat-cow"))
        assertFalse(viewModel.state.value.showSelectedOnly)
        assertEquals(4, viewModel.state.value.exercises.size)
    }

    @Test
    fun searchSupportsMultiWordPunctuationEquipmentSynonymsRelevanceRankingAndTypoTolerance() = runTest {
        val richCatalog = listOf(
            sampleExercise(
                id = "ex-cat-cow",
                name = "Cat-Cow",
                bodyArea = BodyArea.LOWER_BACK,
                mediaKey = "cat_cow",
                requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
            ),
            sampleExercise(
                id = "ex-childs-pose",
                name = "Child's Pose",
                bodyArea = BodyArea.LOWER_BACK,
                mediaKey = "childs_pose",
                requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
            ),
            sampleExercise(
                id = "ex-piriformis",
                name = "Piriformis Cross-Body Stretch",
                bodyArea = BodyArea.HIPS_GLUTES,
                mediaKey = "piriformis",
                requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
            ),
            sampleExercise(
                id = "ex-banded-hip",
                name = "Standing Banded Hip Abduction",
                bodyArea = BodyArea.HIPS_GLUTES,
                mediaKey = "banded_hip",
                requiredEquipment = listOf(ExerciseEquipment.RESISTANCE_BAND),
            ),
            sampleExercise(
                id = "ex-heel-raise",
                name = "Single-Leg Heel Raise",
                bodyArea = BodyArea.CALVES_ANKLES,
                mediaKey = "heel_raise",
                requiredEquipment = listOf(ExerciseEquipment.STEP_OR_STAIRS),
            ),
            sampleExercise(
                id = "ex-wall-slide",
                name = "Wall Slide",
                bodyArea = BodyArea.UPPER_BACK_SHOULDERS,
                mediaKey = "wall_slide",
                requiredEquipment = listOf(ExerciseEquipment.WALL),
            ),
        )
        val spanishTitles = mapOf(
            "cat_cow" to "Gato-Vaca",
            "childs_pose" to "Postura del niño",
            "piriformis" to "Estiramiento de glúteo",
            "banded_hip" to "Abducción con banda",
            "heel_raise" to "Talón a una pierna",
            "wall_slide" to "Deslizamiento en pared",
        )
        val viewModel = ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = FakeExerciseCatalogRepository(richCatalog),
            localizedTitleResolver = { spanishTitles[it] },
        )

        // Default order sorts alphabetically by localized Spanish title
        assertEquals(
            listOf(
                "ex-banded-hip",
                "ex-wall-slide",
                "ex-piriformis",
                "ex-cat-cow",
                "ex-childs-pose",
                "ex-heel-raise",
            ),
            viewModel.state.value.exercises.map { it.id },
        )

        // Punctuation-normalized & multi-word queries
        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("cat cow"))
        assertEquals(listOf("ex-cat-cow"), viewModel.state.value.exercises.map { it.id })

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("childs pose"))
        assertEquals(listOf("ex-childs-pose"), viewModel.state.value.exercises.map { it.id })

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("band hip"))
        assertEquals(listOf("ex-banded-hip"), viewModel.state.value.exercises.map { it.id })

        // Bilingual equipment & clinical synonyms
        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("pared"))
        assertEquals(listOf("ex-wall-slide"), viewModel.state.value.exercises.map { it.id })

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("achilles"))
        assertEquals(listOf("ex-heel-raise"), viewModel.state.value.exercises.map { it.id })

        // Typo tolerance: missing letter & adjacent transposition (title match ranks #1)
        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("pirformis"))
        assertEquals("ex-piriformis", viewModel.state.value.exercises.first().id)

        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("gluet"))
        assertTrue(viewModel.state.value.exercises.any { it.id == "ex-piriformis" })

        // Relevance ranking: title match ranks ahead of body-area-only match
        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("hip"))
        assertEquals("ex-banded-hip", viewModel.state.value.exercises.first().id)

        // Short nonsense query does not produce fuzzy false positives
        viewModel.onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery("xyz"))
        assertTrue(viewModel.state.value.exercises.isEmpty())
    }

    private fun sampleExercise(
        id: String,
        name: String,
        bodyArea: BodyArea,
        mediaKey: String = "cat_cow",
        isBilateral: Boolean = false,
        defaultRepetitions: Int = 8,
        familyId: String = id,
        variantLabel: String? = null,
        isDefaultFamilyVariant: Boolean = true,
        requiredEquipment: List<ExerciseEquipment> = emptyList(),
    ): Exercise = Exercise(
        id = id,
        name = name,
        bodyArea = bodyArea,
        mediaKey = mediaKey,
        audioCueKey = "cue_$mediaKey",
        isBilateral = isBilateral,
        defaultMode = ExerciseExecutionMode.REPETITIONS,
        defaultRepetitions = defaultRepetitions,
        defaultSets = 2,
        defaultHoldSeconds = 3,
        defaultRepetitionPaceSeconds = 5.0f,
        cues = emptyList(),
        familyId = familyId,
        variantLabel = variantLabel,
        isDefaultFamilyVariant = isDefaultFamilyVariant,
        requiredEquipment = requiredEquipment,
    )
}
