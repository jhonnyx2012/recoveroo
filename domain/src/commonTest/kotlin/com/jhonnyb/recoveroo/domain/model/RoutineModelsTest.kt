package com.jhonnyb.recoveroo.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class RoutineModelsTest {

    @Test
    fun emptyRoutineHasZeroDurationAndNoPreviewExercises() {
        val routineWithExercises = RoutineWithExercises(
            routine = sampleRoutine(breakDurationSeconds = 5),
            exercises = emptyList(),
        )

        assertEquals(0, routineWithExercises.estimatedDurationSeconds)
        assertEquals(0, routineWithExercises.estimatedDurationMinutes)
        assertEquals(emptyList(), routineWithExercises.previewExerciseNames())
        assertEquals(0, routineWithExercises.hiddenPreviewExerciseCount())
        assertEquals(emptyList(), routineWithExercises.requiredEquipment)
    }

    @Test
    fun shortSingleExerciseRoutineRoundsUpToMinimumOneMinute() {
        val exercise = sampleExercise(
            id = "ex-chin-tuck",
            name = "Chin Tuck",
            isBilateral = false,
            defaultHoldSeconds = 2,
            defaultRepetitionPaceSeconds = 4.0f,
        )
        val detail = RoutineExerciseDetail(
            routineExercise = RoutineExercise(
                id = "re-1",
                routineId = "routine-1",
                exerciseId = exercise.id,
                orderIndex = 0,
                mode = ExerciseExecutionMode.REPETITIONS,
                targetRepetitions = 5,
                holdSeconds = 2,
                sets = 1,
            ),
            exercise = exercise,
        )
        val routineWithExercises = RoutineWithExercises(
            routine = sampleRoutine(breakDurationSeconds = 5),
            exercises = listOf(detail),
        )

        // 5 reps * 4.0s = 20s active + 10s initial intro break = 30s -> minimum 1 minute
        assertEquals(20, detail.singleSideDurationSeconds)
        assertEquals(30, routineWithExercises.estimatedDurationSeconds)
        assertEquals(1, routineWithExercises.estimatedDurationMinutes)
    }

    @Test
    fun bilateralExerciseDoublesSideDurationAndIncludesSwitchTransition() {
        val exercise = sampleExercise(
            id = "ex-bird-dog",
            name = "Bird Dog",
            isBilateral = true,
            defaultHoldSeconds = 3,
            defaultRepetitionPaceSeconds = 5.5f,
        )
        val detail = RoutineExerciseDetail(
            routineExercise = RoutineExercise(
                id = "re-1",
                routineId = "routine-1",
                exerciseId = exercise.id,
                orderIndex = 0,
                mode = ExerciseExecutionMode.REPETITIONS,
                targetRepetitions = 8,
                holdSeconds = 3,
                sets = 2,
            ),
            exercise = exercise,
        )

        // Single side: ceil(8 * 5.5) = 44s; single set: 44 * 2 + 5 = 93s; 2 sets + 5s rest = 191s
        assertEquals(44, detail.singleSideDurationSeconds)
        assertEquals(93, detail.singleSetDurationSeconds)
        assertEquals(191, detail.totalDurationSeconds(betweenSetBreakSeconds = 5))
    }

    @Test
    fun timedHoldExerciseUsesHoldSecondsDirectlyAcrossSets() {
        val exercise = sampleExercise(
            id = "ex-childs-pose",
            name = "Child's Pose",
            isBilateral = false,
            defaultMode = ExerciseExecutionMode.TIMED_HOLD,
            defaultHoldSeconds = 30,
            defaultRepetitionPaceSeconds = 34.0f,
        )
        val detail = RoutineExerciseDetail(
            routineExercise = RoutineExercise(
                id = "re-1",
                routineId = "routine-1",
                exerciseId = exercise.id,
                orderIndex = 0,
                mode = ExerciseExecutionMode.TIMED_HOLD,
                targetRepetitions = 1,
                holdSeconds = 45,
                sets = 2,
            ),
            exercise = exercise,
        )
        val routineWithExercises = RoutineWithExercises(
            routine = sampleRoutine(breakDurationSeconds = 10),
            exercises = listOf(detail),
        )

        // 2 sets of 45s + 10s between sets = 100s + 13s initial intro break = 113s -> ~2 min
        assertEquals(45, detail.singleSideDurationSeconds)
        assertEquals(113, routineWithExercises.estimatedDurationSeconds)
        assertEquals(2, routineWithExercises.estimatedDurationMinutes)
    }

    @Test
    fun routineAtExactFiveExerciseBoundaryShowsAllNamesWithZeroOverflow() {
        val details = (1..5).map { index ->
            sampleDetail(index = index, name = "Exercise $index")
        }
        val routineWithExercises = RoutineWithExercises(
            routine = sampleRoutine(),
            exercises = details,
        )

        assertEquals(
            listOf("Exercise 1", "Exercise 2", "Exercise 3", "Exercise 4", "Exercise 5"),
            routineWithExercises.previewExerciseNames(),
        )
        assertEquals(0, routineWithExercises.hiddenPreviewExerciseCount())
    }

    @Test
    fun routineExceedingFiveExercisesCapsPreviewNamesAndReportsOverflowCount() {
        val details = (1..7).map { index ->
            sampleDetail(index = index, name = "Exercise $index")
        }
        val routineWithExercises = RoutineWithExercises(
            routine = sampleRoutine(),
            exercises = details,
        )

        assertEquals(
            listOf("Exercise 1", "Exercise 2", "Exercise 3", "Exercise 4", "Exercise 5"),
            routineWithExercises.previewExerciseNames(),
        )
        assertEquals(2, routineWithExercises.hiddenPreviewExerciseCount())
    }

    @Test
    fun repetitionsRoutineExerciseMapsToGuidedItemWithEffectivePacePeakHoldAndTrimmedNote() {
        val exercise = sampleExercise(
            id = "ex-bird-dog",
            name = "Bird Dog",
            isBilateral = true,
            defaultHoldSeconds = 3,
            defaultRepetitionPaceSeconds = 6.0f,
        )
        val detail = RoutineExerciseDetail(
            routineExercise = RoutineExercise(
                id = "re-bird-dog-1",
                routineId = "routine-1",
                exerciseId = exercise.id,
                orderIndex = 0,
                mode = ExerciseExecutionMode.REPETITIONS,
                targetRepetitions = 8,
                holdSeconds = 5,
                sets = 3,
                repetitionPaceSeconds = 8.0f,
                practitionerNote = "  Keep ribs steady, stop if pinching  ",
            ),
            exercise = exercise,
        )

        val guidedItem = detail.toGuidedExerciseItem()

        assertEquals("re-bird-dog-1", guidedItem.identifier)
        assertEquals("ex-bird-dog", guidedItem.exerciseId)
        assertEquals("cat_cow", guidedItem.mediaKey)
        assertEquals(ExerciseExecutionMode.REPETITIONS, guidedItem.mode)
        assertEquals(8, guidedItem.targetRepetitions)
        assertEquals(3, guidedItem.sets)
        assertEquals(5, guidedItem.holdSeconds)
        assertEquals(8.0f, guidedItem.repetitionPaceSeconds)
        assertEquals(5f / (8.0f * 0.90f), guidedItem.peakHoldRatio, 0.001f)
        assertEquals(true, guidedItem.isBilateral)
        assertEquals("Keep ribs steady, stop if pinching", guidedItem.practitionerNote)
    }

    @Test
    fun repetitionsExerciseWithZeroHoldUsesMinimumTurnaroundRatioAndNormalizesBlankNoteToNull() {
        val exercise = sampleExercise(
            id = "ex-heel-slides",
            name = "Heel Slides",
            defaultHoldSeconds = 0,
            defaultRepetitionPaceSeconds = 4.0f,
        )
        val detail = RoutineExerciseDetail(
            routineExercise = RoutineExercise(
                id = "re-heel-slides-1",
                routineId = "routine-1",
                exerciseId = exercise.id,
                orderIndex = 0,
                mode = ExerciseExecutionMode.REPETITIONS,
                targetRepetitions = 10,
                holdSeconds = 0,
                sets = 2,
                practitionerNote = "   ",
            ),
            exercise = exercise,
        )

        val guidedItem = detail.toGuidedExerciseItem()

        assertEquals(0.15f, guidedItem.peakHoldRatio, 0.001f)
        assertEquals(null, guidedItem.practitionerNote)
    }

    @Test
    fun timedHoldExerciseMapsToSingleContinuousCycleMatchingHoldDuration() {
        val exercise = sampleExercise(
            id = "ex-childs-pose",
            name = "Child's Pose",
            defaultMode = ExerciseExecutionMode.TIMED_HOLD,
            defaultHoldSeconds = 30,
            defaultRepetitionPaceSeconds = 34.0f,
        )
        val detail = RoutineExerciseDetail(
            routineExercise = RoutineExercise(
                id = "re-childs-pose-1",
                routineId = "routine-1",
                exerciseId = exercise.id,
                orderIndex = 0,
                mode = ExerciseExecutionMode.TIMED_HOLD,
                targetRepetitions = 5,
                holdSeconds = 45,
                sets = 2,
            ),
            exercise = exercise,
        )

        val guidedItem = detail.toGuidedExerciseItem()

        assertEquals(ExerciseExecutionMode.TIMED_HOLD, guidedItem.mode)
        assertEquals(1, guidedItem.targetRepetitions)
        assertEquals(2, guidedItem.sets)
        assertEquals(45, guidedItem.holdSeconds)
        assertEquals(45.0f, guidedItem.repetitionPaceSeconds)
        assertEquals(0.95f, guidedItem.peakHoldRatio, 0.001f)
        assertEquals(45, guidedItem.singleSideDurationSeconds)
    }

    @Test
    fun routineAggregatesMultiItemEquipmentDeduplicatedInEnumOrder() {
        val rollerExercise = sampleExercise(
            id = "ex-t-ext",
            name = "Foam Roller Extension",
            requiredEquipment = listOf(ExerciseEquipment.FOAM_ROLLER, ExerciseEquipment.FLOOR_MAT),
        )
        val bandExercise = sampleExercise(
            id = "ex-band-er",
            name = "Banded External Rotation",
            requiredEquipment = listOf(
                ExerciseEquipment.RESISTANCE_BAND,
                ExerciseEquipment.CHAIR_OR_BENCH,
                ExerciseEquipment.FLOOR_MAT,
            ),
        )
        val routineWithExercises = RoutineWithExercises(
            routine = sampleRoutine(),
            exercises = listOf(
                RoutineExerciseDetail(
                    routineExercise = RoutineExercise(
                        id = "re-1",
                        routineId = "routine-1",
                        exerciseId = rollerExercise.id,
                        orderIndex = 0,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 8,
                        holdSeconds = 2,
                        sets = 1,
                    ),
                    exercise = rollerExercise,
                ),
                RoutineExerciseDetail(
                    routineExercise = RoutineExercise(
                        id = "re-2",
                        routineId = "routine-1",
                        exerciseId = bandExercise.id,
                        orderIndex = 1,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 8,
                        holdSeconds = 2,
                        sets = 1,
                    ),
                    exercise = bandExercise,
                ),
            ),
        )

        assertEquals(
            listOf(
                ExerciseEquipment.FLOOR_MAT,
                ExerciseEquipment.CHAIR_OR_BENCH,
                ExerciseEquipment.RESISTANCE_BAND,
                ExerciseEquipment.FOAM_ROLLER,
            ),
            routineWithExercises.requiredEquipment,
        )
    }

    @Test
    fun toRoutineOverviewMapsExercisesEquipmentAndThreeMovePreviewBoundary() {
        val routineWithExercises = RoutineWithExercises(
            routine = sampleRoutine(breakDurationSeconds = 8),
            exercises = listOf(
                sampleDetail(index = 1, name = "Cat-Cow"),
                sampleDetail(index = 2, name = "Bird Dog"),
                sampleDetail(index = 3, name = "Glute Bridge"),
                sampleDetail(index = 4, name = "Dead Bug"),
                sampleDetail(index = 5, name = "Child's Pose"),
            ),
        )

        val overview = routineWithExercises.toRoutineOverview(completedSessionsToday = 1)

        assertEquals("routine-1", overview.identifier)
        assertEquals("Lower Back Recovery", overview.name)
        assertEquals(routineWithExercises.estimatedDurationMinutes, overview.estimatedMinutes)
        assertEquals(8, overview.breakDurationSeconds)
        assertEquals(1, overview.completedSessionsToday)
        assertEquals(2, overview.dailyTargetSessions)
        assertEquals(5, overview.exercises.size)
        assertEquals(3, overview.visibleExercises.size)
        assertEquals(2, overview.hiddenExerciseCount)
        assertEquals(8, overview.exercises.first().targetValue)
        assertEquals(2, overview.exercises.first().sets)
    }

    private fun sampleRoutine(breakDurationSeconds: Int = 5): Routine = Routine(
        id = "routine-1",
        name = "Lower Back Recovery",
        dailyTargetCount = 2,
        breakDurationSeconds = breakDurationSeconds,
        createdAtEpochMilliseconds = 1_700_000_000_000L,
    )

    private fun sampleExercise(
        id: String,
        name: String,
        isBilateral: Boolean = false,
        defaultMode: ExerciseExecutionMode = ExerciseExecutionMode.REPETITIONS,
        defaultHoldSeconds: Int = 3,
        defaultRepetitionPaceSeconds: Float = 5.0f,
        requiredEquipment: List<ExerciseEquipment> = emptyList(),
    ): Exercise = Exercise(
        id = id,
        name = name,
        bodyArea = BodyArea.LOWER_BACK,
        mediaKey = "cat_cow",
        audioCueKey = "cue_cat_cow",
        isBilateral = isBilateral,
        defaultMode = defaultMode,
        defaultRepetitions = 8,
        defaultSets = 2,
        defaultHoldSeconds = defaultHoldSeconds,
        defaultRepetitionPaceSeconds = defaultRepetitionPaceSeconds,
        cues = emptyList(),
        requiredEquipment = requiredEquipment,
    )

    private fun sampleDetail(index: Int, name: String): RoutineExerciseDetail {
        val exercise = sampleExercise(id = "ex-$index", name = name)
        return RoutineExerciseDetail(
            routineExercise = RoutineExercise(
                id = "re-$index",
                routineId = "routine-1",
                exerciseId = exercise.id,
                orderIndex = index - 1,
                mode = ExerciseExecutionMode.REPETITIONS,
                targetRepetitions = 8,
                holdSeconds = 3,
                sets = 2,
            ),
            exercise = exercise,
        )
    }
}
