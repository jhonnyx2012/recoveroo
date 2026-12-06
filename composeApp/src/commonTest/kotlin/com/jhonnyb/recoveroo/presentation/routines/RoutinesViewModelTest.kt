package com.jhonnyb.recoveroo.presentation.routines

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.fakes.FakeRoutineRepository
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
class RoutinesViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun emptyRepositoryTransitionsFromLoadingToEmptyList() = runTest {
        val viewModel = RoutinesViewModel(routineRepository = FakeRoutineRepository())

        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.routines.isEmpty())
    }

    @Test
    fun activeRoutinesAreMappedWithDurationAndExercisePreviewCaps() = runTest {
        val activeRoutine = sampleRoutineWithExercises(
            id = "routine-back",
            name = "Lower Back Recovery",
            dailyTargetCount = 2,
            breakDurationSeconds = 5,
            exerciseNames = listOf("Cat-Cow", "Bird Dog", "Glute Bridge", "Dead Bug", "Child's Pose", "Pelvic Tilt"),
        )
        val archivedRoutine = sampleRoutineWithExercises(
            id = "routine-old",
            name = "Old Plan",
            dailyTargetCount = 1,
            breakDurationSeconds = 10,
            exerciseNames = listOf("Chin Tuck"),
            isArchived = true,
        )
        val viewModel = RoutinesViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(activeRoutine, archivedRoutine)),
        )

        val routines = viewModel.state.value.routines
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(1, routines.size)
        val item = routines.first()
        assertEquals("routine-back", item.id)
        assertEquals("Lower Back Recovery", item.name)
        assertEquals(2, item.dailyTargetCount)
        assertEquals(6, item.exerciseCount)
        assertEquals(5, item.breakDurationSeconds)
        assertEquals(activeRoutine.estimatedDurationMinutes, item.estimatedDurationMinutes)
        assertEquals(
            listOf("Cat-Cow", "Bird Dog", "Glute Bridge", "Dead Bug", "Child's Pose"),
            item.previewExerciseNames,
        )
        assertEquals(1, item.hiddenExerciseCount)
        assertTrue(item.canStartSession)
    }

    @Test
    fun createEditAndStartIntentsEmitMatchingNavigationEffects() = runTest {
        val routine = sampleRoutineWithExercises(
            id = "routine-back",
            name = "Lower Back Recovery",
            dailyTargetCount = 2,
            breakDurationSeconds = 5,
            exerciseNames = listOf("Cat-Cow"),
        )
        val viewModel = RoutinesViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(routine)),
        )
        val emittedEffects = mutableListOf<RoutinesEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(RoutinesIntent.CreateNewRoutine)
        viewModel.onIntent(RoutinesIntent.EditRoutine("routine-back"))
        viewModel.onIntent(RoutinesIntent.StartSession("routine-back"))

        assertEquals(
            listOf(
                RoutinesEffect.NavigateToCreateRoutine,
                RoutinesEffect.NavigateToEditRoutine("routine-back"),
                RoutinesEffect.NavigateToGuidedSession("routine-back"),
            ),
            emittedEffects,
        )
        collector.cancel()
    }

    @Test
    fun startingEmptyRoutineOrEditingUnknownRoutineEmitsNoNavigationEffect() = runTest {
        val emptyRoutine = sampleRoutineWithExercises(
            id = "routine-empty",
            name = "Draft Plan",
            dailyTargetCount = 1,
            breakDurationSeconds = 5,
            exerciseNames = emptyList(),
        )
        val viewModel = RoutinesViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(emptyRoutine)),
        )
        val emittedEffects = mutableListOf<RoutinesEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        assertFalse(viewModel.state.value.routines.first().canStartSession)
        viewModel.onIntent(RoutinesIntent.StartSession("routine-empty"))
        viewModel.onIntent(RoutinesIntent.StartSession("missing-routine"))
        viewModel.onIntent(RoutinesIntent.EditRoutine("missing-routine"))

        assertTrue(emittedEffects.isEmpty())
        collector.cancel()
    }

    @Test
    fun richCardPresentationEnablesForOneOrTwoRoutinesAndDisablesForZeroOrThreePlus() {
        val repository = FakeRoutineRepository(initialRoutines = emptyList())
        val viewModel = RoutinesViewModel(routineRepository = repository)

        assertFalse(viewModel.state.value.useRichCardPresentation)

        val r1 = sampleRoutineWithExercises("r1", "Lower Back", 2, 8, listOf("Cat-Cow", "Bird Dog"))
        val r2 = sampleRoutineWithExercises("r2", "Hip Mobility", 1, 5, listOf("Clamshell"))
        val r3 = sampleRoutineWithExercises("r3", "Calf Strength", 1, 5, listOf("Wall Slide"))

        repository.setRoutines(listOf(r1))
        assertTrue(viewModel.state.value.useRichCardPresentation)
        assertEquals(2, viewModel.state.value.routines.single().exerciseSummaries.size)

        repository.setRoutines(listOf(r1, r2))
        assertTrue(viewModel.state.value.useRichCardPresentation)

        repository.setRoutines(listOf(r1, r2, r3))
        assertFalse(viewModel.state.value.useRichCardPresentation)
    }

    private fun sampleRoutineWithExercises(
        id: String,
        name: String,
        dailyTargetCount: Int,
        breakDurationSeconds: Int,
        exerciseNames: List<String>,
        isArchived: Boolean = false,
    ): RoutineWithExercises {
        val routine = Routine(
            id = id,
            name = name,
            dailyTargetCount = dailyTargetCount,
            breakDurationSeconds = breakDurationSeconds,
            createdAtEpochMilliseconds = 1_700_000_000_000L,
            isArchived = isArchived,
        )
        val details = exerciseNames.mapIndexed { index, exerciseName ->
            val exercise = Exercise(
                id = "ex-$id-$index",
                name = exerciseName,
                bodyArea = BodyArea.LOWER_BACK,
                mediaKey = "cat_cow",
                audioCueKey = "cue_cat_cow",
                isBilateral = false,
                defaultMode = ExerciseExecutionMode.REPETITIONS,
                defaultRepetitions = 8,
                defaultSets = 2,
                defaultHoldSeconds = 3,
                defaultRepetitionPaceSeconds = 5.0f,
                cues = emptyList(),
            )
            RoutineExerciseDetail(
                routineExercise = RoutineExercise(
                    id = "re-$id-$index",
                    routineId = id,
                    exerciseId = exercise.id,
                    orderIndex = index,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 8,
                    holdSeconds = 3,
                    sets = 2,
                ),
                exercise = exercise,
            )
        }
        return RoutineWithExercises(routine = routine, exercises = details)
    }
}
