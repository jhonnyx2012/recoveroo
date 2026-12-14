package com.jhonnyb.recoveroo.domain.model

enum class ExerciseEquipment {
    FLOOR_MAT,
    CHAIR_OR_BENCH,
    WALL,
    MOBILITY_BALL,
    DUMBBELLS,
    RESISTANCE_BAND,
    FOAM_ROLLER,
    TOWEL_OR_STRAP,
    STEP_OR_STAIRS,
    DOWEL_OR_CANE,
}

fun aggregateRequiredEquipment(
    equipmentLists: Iterable<Iterable<ExerciseEquipment>>,
): List<ExerciseEquipment> = equipmentLists
    .asSequence()
    .flatMap { it.asSequence() }
    .distinct()
    .sortedBy { it.ordinal }
    .toList()

fun resolveRequiredEquipment(
    exercises: Iterable<Exercise>,
): List<ExerciseEquipment> = aggregateRequiredEquipment(
    exercises.map { it.requiredEquipment },
)
