package com.jhonnyb.recoveroo.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseEquipmentTest {

    @Test
    fun mapsAllStagePropsToExpectedUserFacingEquipment() {
        assertEquals(ExerciseEquipment.FLOOR_MAT, ExerciseStageProp.FLOOR_MAT.toEquipment())
        assertEquals(ExerciseEquipment.FLOOR_MAT, ExerciseStageProp.PERSPECTIVE_MAT.toEquipment())
        assertEquals(ExerciseEquipment.FLOOR_MAT, ExerciseStageProp.ISOMETRIC_CORNER_MAT.toEquipment())
        assertEquals(ExerciseEquipment.CHAIR_OR_BENCH, ExerciseStageProp.BENCH_SEATED.toEquipment())
        assertEquals(ExerciseEquipment.CHAIR_OR_BENCH, ExerciseStageProp.BENCH_REAR.toEquipment())
        assertEquals(ExerciseEquipment.WALL, ExerciseStageProp.WALL_LEFT.toEquipment())
        assertEquals(ExerciseEquipment.MOBILITY_BALL, ExerciseStageProp.PERSPECTIVE_BALL.toEquipment())
        assertEquals(ExerciseEquipment.DUMBBELLS, ExerciseStageProp.DUMBBELLS.toEquipment())
    }

    @Test
    fun deduplicatesAndSortsRequiredEquipmentDeterministically() {
        val propsByMediaKey = mapOf(
            "deadlift_hip_hinge" to ExerciseStageProp.DUMBBELLS,
            "clamshell" to ExerciseStageProp.PERSPECTIVE_MAT,
            "cat_cow" to ExerciseStageProp.FLOOR_MAT,
            "wall_slide" to ExerciseStageProp.WALL_LEFT,
            "chin_tuck" to ExerciseStageProp.BENCH_SEATED,
            "bulgarian_split_squat" to ExerciseStageProp.BENCH_REAR,
        )

        val resolved = resolveRequiredEquipment(
            mediaKeys = listOf(
                "deadlift_hip_hinge",
                "clamshell",
                "wall_slide",
                "cat_cow",
                "chin_tuck",
                "bulgarian_split_squat",
                "unknown_key",
            ),
            stagePropForMediaKey = { propsByMediaKey[it] },
        )

        assertEquals(
            listOf(
                ExerciseEquipment.FLOOR_MAT,
                ExerciseEquipment.CHAIR_OR_BENCH,
                ExerciseEquipment.WALL,
                ExerciseEquipment.DUMBBELLS,
            ),
            resolved,
        )
    }

    @Test
    fun emptyMediaKeysReturnEmptyEquipmentList() {
        val resolved = resolveRequiredEquipment(
            mediaKeys = emptyList(),
            stagePropForMediaKey = { ExerciseStageProp.FLOOR_MAT },
        )
        assertTrue(resolved.isEmpty())
    }
}
