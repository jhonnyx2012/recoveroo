package com.jhonnyb.recoveroo.presentation.editor

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.fakes.FakeExerciseCatalogRepository
import com.jhonnyb.recoveroo.fakes.FakeRoutineRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineEditorViewModelTest {

    private val catCow = sampleExercise(
        id = "ex-cat-cow",
        name = "Cat-Cow",
        bodyArea = BodyArea.LOWER_BACK,
        defaultRepetitions = 5,
        defaultSets = 2,
        defaultHoldSeconds = 5,
        defaultRepetitionPaceSeconds = 8.0f,
    )
    private val birdDog = sampleExercise(
        id = "ex-bird-dog",
        name = "Bird Dog",
        bodyArea = BodyArea.CORE,
        isBilateral = true,
        defaultRepetitions = 8,
        defaultSets = 2,
        defaultHoldSeconds = 3,
        defaultRepetitionPaceSeconds = 5.5f,
    )
    private val childsPose = sampleExercise(
        id = "ex-childs-pose",
        name = "Child's Pose",
        bodyArea = BodyArea.LOWER_BACK,
        defaultMode = ExerciseExecutionMode.TIMED_HOLD,
        defaultRepetitions = 1,
        defaultSets = 2,
        defaultHoldSeconds = 30,
        defaultRepetitionPaceSeconds = 34.0f,
    )
    private val catalog = listOf(catCow, birdDog, childsPose)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun newRoutineStartsWithSensibleDefaultsAndSavesNamedRoutine() = runTest {
        val routineRepository = FakeRoutineRepository(exercisesById = catalog.associateBy { it.id })
        val viewModel = RoutineEditorViewModel(
            routineRepository = routineRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            routineId = null,
            currentTimeMillisProvider = { 1_700_000_000_000L },
        )
        val emittedEffects = mutableListOf<RoutineEditorEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        val initialState = viewModel.state.value
        assertFalse(initialState.isLoading)
        assertTrue(initialState.isNewRoutine)
        assertEquals(2, initialState.dailyTargetCount)
        assertEquals(8, initialState.breakDurationSeconds)
        assertFalse(initialState.canSave)

        // Saving without exercises is blocked
        viewModel.onIntent(RoutineEditorIntent.SaveRoutine())
        assertNull(routineRepository.getRoutineById("routine-1700000000000"))

        viewModel.onIntent(RoutineEditorIntent.UpdateName("  lower back recovery  "))
        viewModel.onIntent(RoutineEditorIntent.SelectDailyGoal(3))
        viewModel.onIntent(RoutineEditorIntent.SelectBreakDuration(10))
        viewModel.onIntent(RoutineEditorIntent.ApplyPickedExercises(listOf("ex-bird-dog")))
        assertTrue(viewModel.state.value.canSave)
        viewModel.onIntent(RoutineEditorIntent.SaveRoutine())

        val saved = routineRepository.getRoutineById("routine-1700000000000")
        assertNotNull(saved)
        assertEquals("Lower Back Recovery", saved.routine.name)
        assertEquals(3, saved.routine.dailyTargetCount)
        assertEquals(10, saved.routine.breakDurationSeconds)
        assertEquals(listOf("ex-bird-dog"), saved.exercises.map { it.exercise.id })
        assertEquals(6.0f, saved.exercises.first().routineExercise.repetitionPaceSeconds)
        assertEquals<List<RoutineEditorEffect>>(listOf(RoutineEditorEffect.NavigateBack), emittedEffects)
        collector.cancel()
    }

    @Test
    fun applyingPickedExercisesPreservesExistingCustomizationsAndAppendsNewDefaults() = runTest {
        val existingRoutine = RoutineWithExercises(
            routine = Routine(
                id = "routine-back",
                name = "Back Plan",
                dailyTargetCount = 2,
                breakDurationSeconds = 5,
                createdAtEpochMilliseconds = 1_000L,
            ),
            exercises = listOf(
                RoutineExerciseDetail(
                    routineExercise = RoutineExercise(
                        id = "re-custom-bird-dog",
                        routineId = "routine-back",
                        exerciseId = "ex-bird-dog",
                        orderIndex = 0,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 12,
                        holdSeconds = 5,
                        sets = 3,
                        repetitionPaceSeconds = 7.0f,
                        practitionerNote = "Keep hips level",
                    ),
                    exercise = birdDog,
                ),
            ),
        )
        val viewModel = RoutineEditorViewModel(
            routineRepository = FakeRoutineRepository(
                initialRoutines = listOf(existingRoutine),
                exercisesById = catalog.associateBy { it.id },
            ),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            routineId = "routine-back",
            currentTimeMillisProvider = { 2_000L },
        )

        viewModel.onIntent(
            RoutineEditorIntent.ApplyPickedExercises(
                selectedExerciseIds = listOf("ex-bird-dog", "ex-childs-pose"),
                configurations = listOf(
                    PickedExerciseConfiguration(
                        exerciseId = "ex-childs-pose",
                        targetRepetitions = 1,
                        sets = 3,
                        holdSeconds = 45,
                        repetitionPaceSeconds = 30,
                        practitionerNote = "Breathe deep",
                    ),
                ),
            ),
        )

        val exercises = viewModel.state.value.exercises
        assertEquals(listOf("ex-bird-dog", "ex-childs-pose"), exercises.map { it.exerciseId })
        assertEquals(12, exercises[0].targetRepetitions)
        assertEquals(3, exercises[0].sets)
        assertEquals(7, exercises[0].repetitionPaceSeconds)
        assertEquals("Keep hips level", exercises[0].practitionerNote)
        assertEquals(45, exercises[1].holdSeconds)
        assertEquals(3, exercises[1].sets)
        assertEquals("Breathe deep", exercises[1].practitionerNote)
        assertEquals(ExerciseExecutionMode.TIMED_HOLD, exercises[1].mode)
    }

    @Test
    fun editingExerciseSheetEnforcesBoundsSavesChangesAndSupportsRemoval() = runTest {
        val viewModel = RoutineEditorViewModel(
            routineRepository = FakeRoutineRepository(exercisesById = catalog.associateBy { it.id }),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            routineId = null,
            currentTimeMillisProvider = { 5_000L },
        )
        viewModel.onIntent(RoutineEditorIntent.ApplyPickedExercises(listOf("ex-cat-cow", "ex-bird-dog")))
        val firstItemId = viewModel.state.value.exercises.first().id

        viewModel.onIntent(RoutineEditorIntent.OpenExerciseEditor(firstItemId))
        viewModel.onIntent(RoutineEditorIntent.AdjustDraftRepetitions(-100))
        viewModel.onIntent(RoutineEditorIntent.AdjustDraftSets(50))
        viewModel.onIntent(RoutineEditorIntent.AdjustDraftHoldSeconds(-100))
        viewModel.onIntent(RoutineEditorIntent.AdjustDraftRepetitionPaceSeconds(-100))
        viewModel.onIntent(RoutineEditorIntent.UpdateDraftPractitionerNote("  Move gently  "))
        viewModel.onIntent(RoutineEditorIntent.SaveExerciseDraft)

        val updated = viewModel.state.value.exercises.first()
        assertNull(viewModel.state.value.editingExerciseDraft)
        assertEquals(RoutineEditorState.MIN_REPETITIONS, updated.targetRepetitions)
        assertEquals(RoutineEditorState.MAX_SETS, updated.sets)
        assertEquals(RoutineEditorState.MIN_PEAK_HOLD_SECONDS, updated.holdSeconds)
        assertEquals(RoutineEditorState.MIN_REPETITION_PACE_SECONDS, updated.repetitionPaceSeconds)
        assertEquals("Move gently", updated.practitionerNote)

        viewModel.onIntent(RoutineEditorIntent.OpenExerciseEditor(firstItemId))
        viewModel.onIntent(RoutineEditorIntent.RemoveEditingExercise)
        assertNull(viewModel.state.value.editingExerciseDraft)
        assertEquals(listOf("ex-bird-dog"), viewModel.state.value.exercises.map { it.exerciseId })
    }

    @Test
    fun deletingExistingRoutineRequiresConfirmationAndNavigatesBack() = runTest {
        val existingRoutine = RoutineWithExercises(
            routine = Routine(
                id = "routine-delete",
                name = "Delete Me",
                dailyTargetCount = 1,
                breakDurationSeconds = 5,
                createdAtEpochMilliseconds = 1_000L,
            ),
            exercises = emptyList(),
        )
        val routineRepository = FakeRoutineRepository(initialRoutines = listOf(existingRoutine))
        val viewModel = RoutineEditorViewModel(
            routineRepository = routineRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            routineId = "routine-delete",
        )
        val emittedEffects = mutableListOf<RoutineEditorEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(RoutineEditorIntent.RequestDeleteRoutine)
        assertTrue(viewModel.state.value.isDeleteConfirmationVisible)

        viewModel.onIntent(RoutineEditorIntent.ConfirmDeleteRoutine)
        assertFalse(viewModel.state.value.isDeleteConfirmationVisible)
        assertTrue(routineRepository.getRoutineById("routine-delete")?.routine?.isArchived == true)
        assertTrue(routineRepository.getActiveRoutines().first().none { it.routine.id == "routine-delete" })
        assertEquals<List<RoutineEditorEffect>>(listOf(RoutineEditorEffect.NavigateBack), emittedEffects)
        collector.cancel()
    }

    @Test
    fun saveAndDeleteWriteFailureResetsIsSavingWithoutNavigatingOrCrashing() = runTest {
        val exercise = sampleExercise(id = "ex-1", name = "Cat-Cow", bodyArea = BodyArea.LOWER_BACK)
        val existingRoutine = RoutineWithExercises(
            routine = Routine(
                id = "routine-fail",
                name = "Morning Flow",
                dailyTargetCount = 2,
                breakDurationSeconds = 8,
                createdAtEpochMilliseconds = 1_000L,
            ),
            exercises = listOf(
                RoutineExerciseDetail(
                    routineExercise = RoutineExercise(
                        id = "re-1",
                        routineId = "routine-fail",
                        exerciseId = exercise.id,
                        orderIndex = 0,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 6,
                        holdSeconds = 2,
                        sets = 2,
                    ),
                    exercise = exercise,
                ),
            ),
        )
        val failingRepository = FakeRoutineRepository(
            initialRoutines = listOf(existingRoutine),
            exercisesById = mapOf(exercise.id to exercise),
            shouldFailOnWrite = true,
        )
        val viewModel = RoutineEditorViewModel(
            routineRepository = failingRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(listOf(exercise)),
            routineId = "routine-fail",
        )
        val emittedEffects = mutableListOf<RoutineEditorEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(RoutineEditorIntent.SaveRoutine())
        assertFalse(viewModel.state.value.isSaving)
        assertTrue(emittedEffects.isEmpty())

        viewModel.onIntent(RoutineEditorIntent.RequestDeleteRoutine)
        viewModel.onIntent(RoutineEditorIntent.ConfirmDeleteRoutine)
        assertFalse(viewModel.state.value.isSaving)
        assertFalse(viewModel.state.value.isDeleteConfirmationVisible)
        assertTrue(emittedEffects.isEmpty())
        collector.cancel()
    }

    @Test
    fun routineNameClampsWhileTypingFormatsTitleCaseOnSaveAndAutoNumbersBlankDefault() = runTest {
        val repository = FakeRoutineRepository(
            initialRoutines = listOf(
                RoutineWithExercises(
                    routine = Routine(
                        id = "existing-default",
                        name = "Daily Recovery",
                        dailyTargetCount = 2,
                        breakDurationSeconds = 8,
                        createdAtEpochMilliseconds = 100L,
                    ),
                    exercises = emptyList(),
                ),
            ),
        )
        val viewModel = RoutineEditorViewModel(
            routineRepository = repository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            routineId = null,
            currentTimeMillisProvider = { 5_000L },
        )

        // Blank name is valid once at least one exercise is added, and auto-numbers to "Daily Recovery 2" on save
        assertFalse(viewModel.state.value.canSave)
        viewModel.onIntent(RoutineEditorIntent.ApplyPickedExercises(listOf("ex-cat-cow")))
        assertTrue(viewModel.state.value.canSave)
        viewModel.onIntent(RoutineEditorIntent.SaveRoutine())
        assertEquals("Daily Recovery 2", repository.getRoutineById("routine-5000")?.routine?.name)

        // Typing preserves raw casing (no cursor-jump rewrite) while clamping to max length
        viewModel.onIntent(RoutineEditorIntent.UpdateName("morning lower-back/hip recovery"))
        assertEquals("morning lower-back/hip recovery", viewModel.state.value.routineName)
        viewModel.onIntent(RoutineEditorIntent.SaveRoutine())
        assertEquals("Morning Lower-Back/Hip Recovery", repository.getRoutineById("routine-5000")?.routine?.name)

        val overlyLongInput = "this routine name is intentionally way longer than forty characters total"
        viewModel.onIntent(RoutineEditorIntent.UpdateName(overlyLongInput))
        assertEquals(RoutineEditorState.MAX_ROUTINE_NAME_LENGTH, viewModel.state.value.routineName.length)
    }

    @Test
    fun switchingVariationInEditorLiveUpdatesPreviewEquipmentAndPersistsNewExerciseId() = runTest {
        val twoLegHinge = sampleExercise(
            id = "ex-deadlift-hip-hinge",
            name = "Hip Hinge (Deadlift)",
            bodyArea = BodyArea.HIPS_GLUTES,
            mediaKey = "deadlift_hip_hinge",
            isBilateral = false,
            defaultRepetitions = 6,
            defaultSets = 1,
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
            defaultSets = 1,
            familyId = "fam-hip-hinge",
            variantLabel = "Single-Leg",
            isDefaultFamilyVariant = false,
            requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
        )
        val familyCatalog = listOf(twoLegHinge, singleLegHinge)
        val routineRepository = FakeRoutineRepository(exercisesById = familyCatalog.associateBy { it.id })
        val viewModel = RoutineEditorViewModel(
            routineRepository = routineRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(familyCatalog),
            routineId = null,
            currentTimeMillisProvider = { 9_000L },
        )

        viewModel.onIntent(
            RoutineEditorIntent.ApplyPickedExercises(
                selectedExerciseIds = listOf("ex-deadlift-hip-hinge"),
                configurations = listOf(
                    PickedExerciseConfiguration(
                        exerciseId = "ex-deadlift-hip-hinge",
                        targetRepetitions = 10,
                        sets = 3,
                        holdSeconds = 2,
                        repetitionPaceSeconds = 5,
                        practitionerNote = "Keep spine neutral",
                    ),
                ),
            ),
        )
        assertEquals(listOf(ExerciseEquipment.DUMBBELLS), viewModel.state.value.requiredEquipment)

        val itemId = viewModel.state.value.exercises.single().id
        viewModel.onIntent(RoutineEditorIntent.OpenExerciseEditor(itemId))
        val openedDraft = viewModel.state.value.editingExerciseDraft
        assertNotNull(openedDraft)
        assertEquals(
            listOf("ex-deadlift-hip-hinge", "ex-single-leg-hip-hinge"),
            openedDraft.availableVariants.map { it.exerciseId },
        )

        // Switching within same mode (REPETITIONS) updates exercise, animation & equipment while keeping dosage + note
        viewModel.onIntent(RoutineEditorIntent.SelectDraftVariation("ex-single-leg-hip-hinge"))
        val switchedDraft = viewModel.state.value.editingExerciseDraft
        assertNotNull(switchedDraft)
        assertEquals("ex-single-leg-hip-hinge", switchedDraft.exerciseId)
        assertEquals("single_leg_hip_hinge", switchedDraft.mediaKey)
        assertTrue(switchedDraft.isBilateral)
        assertEquals(listOf(ExerciseEquipment.FLOOR_MAT), switchedDraft.requiredEquipment)
        assertEquals(10, switchedDraft.targetRepetitions)
        assertEquals(3, switchedDraft.sets)
        assertEquals("Keep spine neutral", switchedDraft.practitionerNote)

        viewModel.onIntent(RoutineEditorIntent.SaveExerciseDraft)
        assertEquals("ex-single-leg-hip-hinge", viewModel.state.value.exercises.single().exerciseId)
        assertEquals(listOf(ExerciseEquipment.FLOOR_MAT), viewModel.state.value.requiredEquipment)

        viewModel.onIntent(RoutineEditorIntent.SaveRoutine())
        val persisted = routineRepository.getRoutineById("routine-9000")
        assertNotNull(persisted)
        assertEquals(listOf("ex-single-leg-hip-hinge"), persisted.exercises.map { it.exercise.id })
        assertEquals(10, persisted.exercises.single().routineExercise.targetRepetitions)
        assertEquals("Keep spine neutral", persisted.exercises.single().routineExercise.practitionerNote)
    }

    @Test
    fun switchingVariationAcrossExecutionModesAdoptsTargetModeDefaultsAndPreservesNote() = runTest {
        val dynamicPlank = sampleExercise(
            id = "ex-plank-reps",
            name = "Plank Shoulder Taps",
            bodyArea = BodyArea.CORE,
            mediaKey = "plank_taps",
            defaultMode = ExerciseExecutionMode.REPETITIONS,
            defaultRepetitions = 10,
            defaultSets = 2,
            defaultHoldSeconds = 1,
            familyId = "fam-plank",
            variantLabel = "Dynamic",
            isDefaultFamilyVariant = true,
            requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
        )
        val holdPlank = sampleExercise(
            id = "ex-plank-hold",
            name = "Forearm Plank",
            bodyArea = BodyArea.CORE,
            mediaKey = "forearm_plank",
            defaultMode = ExerciseExecutionMode.TIMED_HOLD,
            defaultRepetitions = 1,
            defaultSets = 1,
            defaultHoldSeconds = 30,
            defaultRepetitionPaceSeconds = 34.0f,
            familyId = "fam-plank",
            variantLabel = "Hold",
            isDefaultFamilyVariant = false,
            requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
        )
        val familyCatalog = listOf(dynamicPlank, holdPlank)
        val viewModel = RoutineEditorViewModel(
            routineRepository = FakeRoutineRepository(exercisesById = familyCatalog.associateBy { it.id }),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(familyCatalog),
            routineId = null,
        )

        viewModel.onIntent(RoutineEditorIntent.ApplyPickedExercises(listOf("ex-plank-reps")))
        val itemId = viewModel.state.value.exercises.single().id
        viewModel.onIntent(RoutineEditorIntent.OpenExerciseEditor(itemId))
        viewModel.onIntent(RoutineEditorIntent.UpdateDraftPractitionerNote("Stop on pinch"))
        viewModel.onIntent(RoutineEditorIntent.SelectDraftVariation("ex-plank-hold"))

        val draft = viewModel.state.value.editingExerciseDraft
        assertNotNull(draft)
        assertEquals(ExerciseExecutionMode.TIMED_HOLD, draft.mode)
        assertEquals(1, draft.targetRepetitions)
        assertEquals(1, draft.sets)
        assertEquals(30, draft.holdSeconds)
        assertEquals("Stop on pinch", draft.practitionerNote)
    }

    @Test
    fun reorderingExercisesUpdatesEstimatedDurationMarksUnsavedAndPersistsNewOrder() = runTest {
        val routineRepository = FakeRoutineRepository(exercisesById = catalog.associateBy { it.id })
        val viewModel = RoutineEditorViewModel(
            routineRepository = routineRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            routineId = null,
            currentTimeMillisProvider = { 12_000L },
        )

        viewModel.onIntent(
            RoutineEditorIntent.ApplyPickedExercises(
                selectedExerciseIds = listOf("ex-cat-cow", "ex-bird-dog", "ex-childs-pose"),
            ),
        )
        assertTrue(viewModel.state.value.hasUnsavedChanges)
        assertTrue(viewModel.state.value.estimatedDurationMinutes >= 1)

        // Move Child's Pose (index 2) to the front (index 0)
        viewModel.onIntent(RoutineEditorIntent.ReorderExercise(fromIndex = 2, toIndex = 0))
        assertEquals(
            listOf("ex-childs-pose", "ex-cat-cow", "ex-bird-dog"),
            viewModel.state.value.exercises.map { it.exerciseId },
        )

        // Out-of-bounds reorder is safely ignored
        viewModel.onIntent(RoutineEditorIntent.ReorderExercise(fromIndex = -1, toIndex = 5))
        assertEquals(
            listOf("ex-childs-pose", "ex-cat-cow", "ex-bird-dog"),
            viewModel.state.value.exercises.map { it.exerciseId },
        )

        viewModel.onIntent(RoutineEditorIntent.SaveRoutine())
        val saved = routineRepository.getRoutineById("routine-12000")
        assertNotNull(saved)
        assertEquals(
            listOf("ex-childs-pose", "ex-cat-cow", "ex-bird-dog"),
            saved.exercises.map { it.exercise.id },
        )
        assertEquals(listOf(0, 1, 2), saved.exercises.map { it.routineExercise.orderIndex })
        assertEquals(saved.estimatedDurationMinutes, viewModel.state.value.estimatedDurationMinutes)
        assertFalse(viewModel.state.value.hasUnsavedChanges)
    }

    @Test
    fun toggleExercisePreviewEnforcesSingleActivePlaybackAndClearsWhenEditedOrRemoved() = runTest {
        val viewModel = RoutineEditorViewModel(
            routineRepository = FakeRoutineRepository(exercisesById = catalog.associateBy { it.id }),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            routineId = null,
        )
        viewModel.onIntent(RoutineEditorIntent.ApplyPickedExercises(listOf("ex-cat-cow", "ex-bird-dog")))
        val firstId = viewModel.state.value.exercises[0].id
        val secondId = viewModel.state.value.exercises[1].id

        assertNull(viewModel.state.value.playingPreviewItemId)

        viewModel.onIntent(RoutineEditorIntent.ToggleExercisePreview(firstId))
        assertEquals(firstId, viewModel.state.value.playingPreviewItemId)

        // Tapping another exercise switches active playback to it
        viewModel.onIntent(RoutineEditorIntent.ToggleExercisePreview(secondId))
        assertEquals(secondId, viewModel.state.value.playingPreviewItemId)

        // Tapping the same exercise again pauses it
        viewModel.onIntent(RoutineEditorIntent.ToggleExercisePreview(secondId))
        assertNull(viewModel.state.value.playingPreviewItemId)

        // Opening the full exercise editor pauses any active preview
        viewModel.onIntent(RoutineEditorIntent.ToggleExercisePreview(firstId))
        viewModel.onIntent(RoutineEditorIntent.OpenExerciseEditor(firstId))
        assertNull(viewModel.state.value.playingPreviewItemId)

        // Requesting exercise removal requires confirmation, clears preview, and marks unsaved
        viewModel.onIntent(RoutineEditorIntent.DismissExerciseEditor)
        viewModel.onIntent(RoutineEditorIntent.ToggleExercisePreview(secondId))
        assertEquals(secondId, viewModel.state.value.playingPreviewItemId)
        viewModel.onIntent(RoutineEditorIntent.RequestRemoveExercise(secondId))
        assertNull(viewModel.state.value.playingPreviewItemId)
        assertEquals(secondId, viewModel.state.value.pendingRemoveExerciseId)
        assertEquals(2, viewModel.state.value.exercises.size)

        viewModel.onIntent(RoutineEditorIntent.DismissRemoveExerciseConfirmation)
        assertNull(viewModel.state.value.pendingRemoveExerciseId)
        assertEquals(2, viewModel.state.value.exercises.size)

        viewModel.onIntent(RoutineEditorIntent.RequestRemoveExercise(secondId))
        viewModel.onIntent(RoutineEditorIntent.ConfirmRemoveExercise)
        assertNull(viewModel.state.value.pendingRemoveExerciseId)
        assertEquals(listOf("ex-cat-cow"), viewModel.state.value.exercises.map { it.exerciseId })
        assertTrue(viewModel.state.value.hasUnsavedChanges)
    }

    @Test
    fun unsavedChangesBlocksNavigateBackUntilConfirmedAndResetsWhenRevertedToBaseline() = runTest {
        val existingRoutine = RoutineWithExercises(
            routine = Routine(
                id = "routine-guard",
                name = "Evening Mobility",
                dailyTargetCount = 2,
                breakDurationSeconds = 8,
                createdAtEpochMilliseconds = 1_000L,
            ),
            exercises = listOf(
                RoutineExerciseDetail(
                    routineExercise = RoutineExercise(
                        id = "re-cat",
                        routineId = "routine-guard",
                        exerciseId = "ex-cat-cow",
                        orderIndex = 0,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 5,
                        holdSeconds = 5,
                        sets = 2,
                        repetitionPaceSeconds = 8.0f,
                    ),
                    exercise = catCow,
                ),
                RoutineExerciseDetail(
                    routineExercise = RoutineExercise(
                        id = "re-bird",
                        routineId = "routine-guard",
                        exerciseId = "ex-bird-dog",
                        orderIndex = 1,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 8,
                        holdSeconds = 3,
                        sets = 2,
                        repetitionPaceSeconds = 6.0f,
                    ),
                    exercise = birdDog,
                ),
            ),
        )
        val viewModel = RoutineEditorViewModel(
            routineRepository = FakeRoutineRepository(
                initialRoutines = listOf(existingRoutine),
                exercisesById = catalog.associateBy { it.id },
            ),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(catalog),
            routineId = "routine-guard",
        )
        val emittedEffects = mutableListOf<RoutineEditorEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        // Clean state allows immediate back navigation
        assertFalse(viewModel.state.value.hasUnsavedChanges)
        viewModel.onIntent(RoutineEditorIntent.NavigateBack)
        assertEquals<List<RoutineEditorEffect>>(listOf(RoutineEditorEffect.NavigateBack), emittedEffects)
        emittedEffects.clear()

        // Reordering marks dirty and blocks NavigateBack with discard confirmation
        viewModel.onIntent(RoutineEditorIntent.ReorderExercise(fromIndex = 1, toIndex = 0))
        assertTrue(viewModel.state.value.hasUnsavedChanges)
        viewModel.onIntent(RoutineEditorIntent.NavigateBack)
        assertTrue(viewModel.state.value.isDiscardConfirmationVisible)
        assertTrue(emittedEffects.isEmpty())

        // Dismissing confirmation keeps user on screen
        viewModel.onIntent(RoutineEditorIntent.DismissDiscardConfirmation)
        assertFalse(viewModel.state.value.isDiscardConfirmationVisible)
        assertTrue(emittedEffects.isEmpty())

        // Reverting back to original order clears hasUnsavedChanges automatically
        viewModel.onIntent(RoutineEditorIntent.ReorderExercise(fromIndex = 1, toIndex = 0))
        assertFalse(viewModel.state.value.hasUnsavedChanges)

        // Making another edit and confirming discard emits NavigateBack
        viewModel.onIntent(RoutineEditorIntent.SelectBreakDuration(10))
        assertTrue(viewModel.state.value.hasUnsavedChanges)
        viewModel.onIntent(RoutineEditorIntent.NavigateBack)
        assertTrue(viewModel.state.value.isDiscardConfirmationVisible)
        viewModel.onIntent(RoutineEditorIntent.ConfirmDiscardChanges)
        assertFalse(viewModel.state.value.isDiscardConfirmationVisible)
        assertEquals<List<RoutineEditorEffect>>(listOf(RoutineEditorEffect.NavigateBack), emittedEffects)
        collector.cancel()
    }

    private fun sampleExercise(
        id: String,
        name: String,
        bodyArea: BodyArea,
        mediaKey: String = "cat_cow",
        isBilateral: Boolean = false,
        defaultMode: ExerciseExecutionMode = ExerciseExecutionMode.REPETITIONS,
        defaultRepetitions: Int = 8,
        defaultSets: Int = 2,
        defaultHoldSeconds: Int = 3,
        defaultRepetitionPaceSeconds: Float = 5.0f,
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
        defaultMode = defaultMode,
        defaultRepetitions = defaultRepetitions,
        defaultSets = defaultSets,
        defaultHoldSeconds = defaultHoldSeconds,
        defaultRepetitionPaceSeconds = defaultRepetitionPaceSeconds,
        cues = emptyList(),
        familyId = familyId,
        variantLabel = variantLabel,
        isDefaultFamilyVariant = isDefaultFamilyVariant,
        requiredEquipment = requiredEquipment,
    )
}
