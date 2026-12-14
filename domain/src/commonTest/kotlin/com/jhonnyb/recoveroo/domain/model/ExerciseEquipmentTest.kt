package com.jhonnyb.recoveroo.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseEquipmentTest {

    @Test
    fun resolvesAndDeduplicatesMultiItemEquipmentAcrossExercisesInDeterministicOrder() {
        val exercises = listOf(
            sampleExercise(
                id = "ex-1",
                requiredEquipment = listOf(
                    ExerciseEquipment.DOWEL_OR_CANE,
                    ExerciseEquipment.FLOOR_MAT,
                ),
            ),
            sampleExercise(
                id = "ex-2",
                requiredEquipment = listOf(
                    ExerciseEquipment.RESISTANCE_BAND,
                    ExerciseEquipment.CHAIR_OR_BENCH,
                    ExerciseEquipment.FLOOR_MAT,
                ),
            ),
            sampleExercise(
                id = "ex-3",
                requiredEquipment = listOf(
                    ExerciseEquipment.STEP_OR_STAIRS,
                    ExerciseEquipment.FOAM_ROLLER,
                    ExerciseEquipment.TOWEL_OR_STRAP,
                ),
            ),
            sampleExercise(
                id = "ex-4",
                requiredEquipment = emptyList(),
            ),
        )

        val resolved = resolveRequiredEquipment(exercises)

        assertEquals(
            listOf(
                ExerciseEquipment.FLOOR_MAT,
                ExerciseEquipment.CHAIR_OR_BENCH,
                ExerciseEquipment.RESISTANCE_BAND,
                ExerciseEquipment.FOAM_ROLLER,
                ExerciseEquipment.TOWEL_OR_STRAP,
                ExerciseEquipment.STEP_OR_STAIRS,
                ExerciseEquipment.DOWEL_OR_CANE,
            ),
            resolved,
        )
    }

    @Test
    fun exercisesWithNoEquipmentResolveToEmptyList() {
        val resolved = resolveRequiredEquipment(
            listOf(
                sampleExercise(id = "ex-bodyweight-1", requiredEquipment = emptyList()),
                sampleExercise(id = "ex-bodyweight-2", requiredEquipment = emptyList()),
            ),
        )
        assertTrue(resolved.isEmpty())
    }

    private fun sampleExercise(
        id: String,
        requiredEquipment: List<ExerciseEquipment>,
    ): Exercise = Exercise(
        id = id,
        name = id,
        bodyArea = BodyArea.LOWER_BACK,
        mediaKey = id,
        audioCueKey = "cue_$id",
        isBilateral = false,
        defaultMode = ExerciseExecutionMode.REPETITIONS,
        defaultRepetitions = 8,
        defaultSets = 1,
        defaultHoldSeconds = 2,
        defaultRepetitionPaceSeconds = 4.0f,
        cues = emptyList(),
        requiredEquipment = requiredEquipment,
    )
}
