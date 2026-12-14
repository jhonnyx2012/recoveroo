package com.jhonnyb.recoveroo.domain.model

enum class BodyArea {
    LOWER_BACK,
    HIPS_GLUTES,
    KNEES,
    CALVES_ANKLES,
    CORE,
    UPPER_BACK_SHOULDERS,
    NECK,
    ELBOW_WRIST_HAND,
}

enum class ExerciseExecutionMode {
    REPETITIONS,
    TIMED_HOLD,
}

data class Exercise(
    val id: String,
    val name: String,
    val bodyArea: BodyArea,
    val mediaKey: String,
    val audioCueKey: String,
    val isBilateral: Boolean,
    val defaultMode: ExerciseExecutionMode,
    val defaultRepetitions: Int,
    val defaultSets: Int,
    val defaultHoldSeconds: Int,
    val defaultRepetitionPaceSeconds: Float,
    val cues: List<String>,
    val familyId: String = id,
    val variantLabel: String? = null,
    val isDefaultFamilyVariant: Boolean = true,
    val requiredEquipment: List<ExerciseEquipment> = emptyList(),
)

data class ExerciseFamily(
    val familyId: String,
    val defaultVariant: Exercise,
    val variants: List<Exercise>,
) {
    val hasMultipleVariants: Boolean
        get() = variants.size > 1
}

fun groupIntoExerciseFamilies(exercises: List<Exercise>): List<ExerciseFamily> {
    if (exercises.isEmpty()) return emptyList()
    return exercises
        .groupBy { exercise -> exercise.familyId.trim().ifEmpty { exercise.id } }
        .entries
        .map { (familyId, members) ->
            val sortedVariants = members.sortedWith(
                compareByDescending<Exercise> { it.isDefaultFamilyVariant }
                    .thenBy { it.name.lowercase() }
                    .thenBy { it.id },
            )
            val defaultVariant = sortedVariants.firstOrNull { it.isDefaultFamilyVariant }
                ?: sortedVariants.first()
            ExerciseFamily(
                familyId = familyId,
                defaultVariant = defaultVariant,
                variants = sortedVariants,
            )
        }
        .sortedWith(
            compareBy<ExerciseFamily> { it.defaultVariant.name.lowercase() }
                .thenBy { it.familyId },
        )
}
