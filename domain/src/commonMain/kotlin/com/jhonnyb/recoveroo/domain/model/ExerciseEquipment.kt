package com.jhonnyb.recoveroo.domain.model

enum class ExerciseEquipment {
    FLOOR_MAT,
    CHAIR_OR_BENCH,
    WALL,
    MOBILITY_BALL,
    DUMBBELLS,
}

fun ExerciseStageProp.toEquipment(): ExerciseEquipment = when (this) {
    ExerciseStageProp.FLOOR_MAT,
    ExerciseStageProp.PERSPECTIVE_MAT,
    ExerciseStageProp.ISOMETRIC_CORNER_MAT,
    -> ExerciseEquipment.FLOOR_MAT

    ExerciseStageProp.BENCH_SEATED,
    ExerciseStageProp.BENCH_REAR,
    -> ExerciseEquipment.CHAIR_OR_BENCH

    ExerciseStageProp.WALL_LEFT -> ExerciseEquipment.WALL
    ExerciseStageProp.PERSPECTIVE_BALL -> ExerciseEquipment.MOBILITY_BALL
    ExerciseStageProp.DUMBBELLS -> ExerciseEquipment.DUMBBELLS
}

fun resolveRequiredEquipment(
    mediaKeys: Iterable<String>,
    stagePropForMediaKey: (String) -> ExerciseStageProp?,
): List<ExerciseEquipment> = mediaKeys
    .mapNotNull { mediaKey -> stagePropForMediaKey(mediaKey)?.toEquipment() }
    .distinct()
    .sortedBy { it.ordinal }
