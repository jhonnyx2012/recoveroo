package com.jhonnyb.recoveroo.presentation.routines

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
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
    fun activeRoutinesMapToRoutineOverviewWithThreeMovePreviewCapAndEquipment() = runTest {
        val activeRoutine = sampleRoutineWithExercises(
            id = "routine-back",
            name = "Lower Back Recovery",
            exerciseNames = listOf(
                "Cat-Cow",
                "Bird Dog",
                "Glute Bridge",
                "Dead Bug",
                "Child's Pose",
                "Pelvic Tilt",
            ),
            requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
        )
        val archivedRoutine = sampleRoutineWithExercises(
            id = "routine-old",
            name = "Old Routine",
            exerciseNames = listOf("Chin Tuck"),
            isArchived = true,
        )
        val viewModel = RoutinesViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(activeRoutine, archivedRoutine)),
        )

        val routines = viewModel.state.value.routines
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(1, routines.size)
        val overview = routines.first()
        assertEquals("routine-back", overview.identifier)
        assertEquals("Lower Back Recovery", overview.name)
        assertEquals(2, overview.dailyTargetSessions)
        assertEquals(6, overview.exercises.size)
        assertEquals(8, overview.breakDurationSeconds)
        assertEquals(activeRoutine.estimatedDurationMinutes, overview.estimatedMinutes)
        assertEquals(
            listOf("Cat-Cow", "Bird Dog", "Glute Bridge"),
            overview.visibleExercises.map { it.title },
        )
        assertEquals(3, overview.hiddenExerciseCount)
        assertEquals(listOf(ExerciseEquipment.FLOOR_MAT), overview.requiredEquipment)
        assertTrue(overview.canStartSession)
    }

    @Test
    fun createEditAndStartIntentsEmitMatchingNavigationEffects() = runTest {
        val routine = sampleRoutineWithExercises(
            id = "routine-back",
            name = "Lower Back Recovery",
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
    fun draftRoutineWithoutMovesAllowsEditingButBlocksStartingSession() = runTest {
        val emptyRoutine = sampleRoutineWithExercises(
            id = "routine-empty",
            name = "Draft Routine",
            exerciseNames = emptyList(),
        )
        val viewModel = RoutinesViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(emptyRoutine)),
        )
        val emittedEffects = mutableListOf<RoutinesEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        val overview = viewModel.state.value.routines.single()
        assertFalse(overview.canStartSession)
        assertTrue(overview.visibleExercises.isEmpty())
        assertEquals(0, overview.hiddenExerciseCount)

        viewModel.onIntent(RoutinesIntent.StartSession("routine-empty"))
        viewModel.onIntent(RoutinesIntent.StartSession("missing-routine"))
        viewModel.onIntent(RoutinesIntent.EditRoutine("missing-routine"))
        assertTrue(emittedEffects.isEmpty())

        viewModel.onIntent(RoutinesIntent.EditRoutine("routine-empty"))
        assertEquals<List<RoutinesEffect>>(
            listOf(RoutinesEffect.NavigateToEditRoutine("routine-empty")),
            emittedEffects,
        )
        collector.cancel()
    }

    private fun sampleRoutineWithExercises(
        id: String,
        name: String,
        exerciseNames: List<String>,
        requiredEquipment: List<ExerciseEquipment> = emptyList(),
        isArchived: Boolean = false,
    ): RoutineWithExercises {
        val routine = Routine(
            id = id,
            name = name,
            dailyTargetCount = 2,
            breakDurationSeconds = 8,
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
                requiredEquipment = requiredEquipment,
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
