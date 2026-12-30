package com.jhonnyb.recoveroo.domain.model

import kotlin.math.ceil

data class Routine(
    val id: String,
    val name: String,
    val dailyTargetCount: Int,
    val breakDurationSeconds: Int,
    val createdAtEpochMilliseconds: Long,
    val isArchived: Boolean = false,
)

data class RoutineExercise(
    val id: String,
    val routineId: String,
    val exerciseId: String,
    val orderIndex: Int,
    val mode: ExerciseExecutionMode,
    val targetRepetitions: Int,
    val holdSeconds: Int,
    val sets: Int,
    val repetitionPaceSeconds: Float? = null,
    val practitionerNote: String? = null,
)

data class RoutineExerciseDetail(
    val routineExercise: RoutineExercise,
    val exercise: Exercise,
) {
    val effectiveRepetitionPaceSeconds: Float
        get() = routineExercise.repetitionPaceSeconds?.takeIf { it > 0f }
            ?: run {
                val baseMovementSeconds =
                    (exercise.defaultRepetitionPaceSeconds - exercise.defaultHoldSeconds)
                        .coerceAtLeast(MINIMUM_MOVEMENT_SECONDS)
                (baseMovementSeconds + routineExercise.holdSeconds.coerceAtLeast(0))
                    .coerceAtLeast(MINIMUM_MOVEMENT_SECONDS)
            }

    val singleSideDurationSeconds: Int
        get() = when (routineExercise.mode) {
            ExerciseExecutionMode.TIMED_HOLD -> routineExercise.holdSeconds.coerceAtLeast(1)
            ExerciseExecutionMode.REPETITIONS -> {
                val safeRepetitions = routineExercise.targetRepetitions.coerceAtLeast(1)
                ceil(safeRepetitions * effectiveRepetitionPaceSeconds).toInt().coerceAtLeast(1)
            }
        }

    val singleSetDurationSeconds: Int
        get() = if (exercise.isBilateral) {
            singleSideDurationSeconds * 2 + GuidedExerciseItem.SWITCH_SIDES_TRANSITION_SECONDS
        } else {
            singleSideDurationSeconds
        }

    fun totalDurationSeconds(betweenSetBreakSeconds: Int = 0): Int {
        val safeSets = routineExercise.sets.coerceAtLeast(1)
        val safeBreakSeconds = betweenSetBreakSeconds.coerceAtLeast(0)
        return singleSetDurationSeconds * safeSets + (safeSets - 1) * safeBreakSeconds
    }

    fun toGuidedExerciseItem(): GuidedExerciseItem {
        val safeHoldSeconds = routineExercise.holdSeconds.coerceAtLeast(0)
        val normalizedNote = routineExercise.practitionerNote?.trim()?.takeIf { it.isNotEmpty() }
        return when (routineExercise.mode) {
            ExerciseExecutionMode.TIMED_HOLD -> {
                val holdDurationSeconds = safeHoldSeconds.coerceAtLeast(1)
                GuidedExerciseItem(
                    identifier = routineExercise.id,
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    mediaKey = exercise.mediaKey,
                    targetRepetitions = 1,
                    sets = routineExercise.sets.coerceAtLeast(1),
                    repetitionPaceSeconds = holdDurationSeconds.toFloat(),
                    peakHoldRatio = TIMED_HOLD_PEAK_HOLD_RATIO,
                    isBilateral = exercise.isBilateral,
                    mode = ExerciseExecutionMode.TIMED_HOLD,
                    holdSeconds = holdDurationSeconds,
                    practitionerNote = normalizedNote,
                )
            }

            ExerciseExecutionMode.REPETITIONS -> {
                val paceSeconds = effectiveRepetitionPaceSeconds
                val peakHoldRatio = if (safeHoldSeconds > 0) {
                    (safeHoldSeconds / (paceSeconds * HOLD_SPAN_MULTIPLIER))
                        .coerceIn(MINIMUM_PEAK_HOLD_RATIO, MAXIMUM_PEAK_HOLD_RATIO)
                } else {
                    MINIMUM_PEAK_HOLD_RATIO
                }
                GuidedExerciseItem(
                    identifier = routineExercise.id,
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    mediaKey = exercise.mediaKey,
                    targetRepetitions = routineExercise.targetRepetitions.coerceAtLeast(1),
                    sets = routineExercise.sets.coerceAtLeast(1),
                    repetitionPaceSeconds = paceSeconds,
                    peakHoldRatio = peakHoldRatio,
                    isBilateral = exercise.isBilateral,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    holdSeconds = safeHoldSeconds,
                    practitionerNote = normalizedNote,
                )
            }
        }
    }

    companion object {
        private const val MINIMUM_MOVEMENT_SECONDS: Float = 1.0f
        private const val HOLD_SPAN_MULTIPLIER: Float = 0.90f
        private const val MINIMUM_PEAK_HOLD_RATIO: Float = 0.15f
        private const val MAXIMUM_PEAK_HOLD_RATIO: Float = 0.95f
        private const val TIMED_HOLD_PEAK_HOLD_RATIO: Float = 0.95f
    }
}

data class RoutineWithExercises(
    val routine: Routine,
    val exercises: List<RoutineExerciseDetail>,
) {
    val estimatedDurationSeconds: Int
        get() {
            if (exercises.isEmpty()) return 0
            val safeBreakSeconds = routine.breakDurationSeconds.coerceAtLeast(0)
            val initialBreakSeconds = initialBreakDurationSeconds(safeBreakSeconds)
            val subsequentBreaksSeconds = (exercises.size - 1).coerceAtLeast(0) * safeBreakSeconds
            return exercises.sumOf { it.totalDurationSeconds(safeBreakSeconds) } +
                initialBreakSeconds +
                subsequentBreaksSeconds
        }

    val estimatedDurationMinutes: Int
        get() {
            if (exercises.isEmpty()) return 0
            return ((estimatedDurationSeconds + SECONDS_PER_HALF_MINUTE) / SECONDS_PER_MINUTE)
                .coerceAtLeast(1)
        }

    val requiredEquipment: List<ExerciseEquipment>
        get() = resolveRequiredEquipment(exercises.map { it.exercise })

    fun previewExerciseNames(maxVisible: Int = DEFAULT_MAX_PREVIEW_EXERCISES): List<String> =
        exercises.take(maxVisible.coerceAtLeast(0)).map { it.exercise.name }

    fun hiddenPreviewExerciseCount(maxVisible: Int = DEFAULT_MAX_PREVIEW_EXERCISES): Int =
        (exercises.size - maxVisible.coerceAtLeast(0)).coerceAtLeast(0)

    fun toRoutineOverview(completedSessionsToday: Int = 0): RoutineOverview = RoutineOverview(
        identifier = routine.id,
        name = routine.name,
        estimatedMinutes = estimatedDurationMinutes,
        breakDurationSeconds = routine.breakDurationSeconds,
        completedSessionsToday = completedSessionsToday,
        dailyTargetSessions = routine.dailyTargetCount,
        exercises = exercises.mapIndexed { index, detail ->
            detail.toExerciseSummary(orderNumber = index + 1)
        },
        requiredEquipment = requiredEquipment,
    )

    companion object {
        const val DEFAULT_MAX_PREVIEW_EXERCISES: Int = 5
        const val INITIAL_SESSION_BREAK_EXTRA_SECONDS: Int = 3
        const val MINIMUM_INITIAL_SESSION_BREAK_SECONDS: Int = 10
        private const val SECONDS_PER_MINUTE: Int = 60
        private const val SECONDS_PER_HALF_MINUTE: Int = 30

        fun initialBreakDurationSeconds(breakDurationSeconds: Int): Int {
            val safeBreakSeconds = breakDurationSeconds.coerceAtLeast(0)
            return maxOf(
                safeBreakSeconds + INITIAL_SESSION_BREAK_EXTRA_SECONDS,
                MINIMUM_INITIAL_SESSION_BREAK_SECONDS,
            )
        }
    }
}

private fun RoutineExerciseDetail.toExerciseSummary(orderNumber: Int): ExerciseSummary {
    val targetValue = when (routineExercise.mode) {
        ExerciseExecutionMode.TIMED_HOLD -> routineExercise.holdSeconds
        ExerciseExecutionMode.REPETITIONS -> routineExercise.targetRepetitions
    }
    val baseLabel = when (routineExercise.mode) {
        ExerciseExecutionMode.TIMED_HOLD -> if (exercise.isBilateral) {
            "${routineExercise.holdSeconds}s / side"
        } else {
            "${routineExercise.holdSeconds} sec"
        }

        ExerciseExecutionMode.REPETITIONS -> if (exercise.isBilateral) {
            "${routineExercise.targetRepetitions} / side"
        } else {
            "${routineExercise.targetRepetitions} reps"
        }
    }
    val fallbackTargetDescription = if (routineExercise.sets > 1) {
        "$baseLabel · ${routineExercise.sets} sets"
    } else {
        baseLabel
    }
    return ExerciseSummary(
        orderNumber = orderNumber,
        title = exercise.name,
        targetDescription = fallbackTargetDescription,
        mediaKey = exercise.mediaKey,
        mode = routineExercise.mode,
        isBilateral = exercise.isBilateral,
        targetValue = targetValue,
        sets = routineExercise.sets,
    )
}
