package com.jhonnyb.recoveroo.presentation.player

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.ExercisePhase
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.GuidedExerciseItem

enum class GuidedPlayerMode {
    ACTIVE,
    SWITCH_SIDES,
    BREAK,
}

enum class GuidedSessionLoadError {
    ROUTINE_NOT_FOUND,
    ROUTINE_EMPTY,
}

@Immutable
data class GuidedSessionPlayerState(
    val routineName: String = "",
    val exercises: List<GuidedExerciseItem> = emptyList(),
    val localVideoPathByMediaKey: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val loadError: GuidedSessionLoadError? = null,
    val currentExerciseIndex: Int = 0,
    val mode: GuidedPlayerMode = GuidedPlayerMode.ACTIVE,
    val currentSide: ExerciseSide = ExerciseSide.LEFT,
    val currentSet: Int = 1,
    val currentRepetition: Int = 1,
    val isBetweenSetsBreak: Boolean = false,
    val isPaused: Boolean = false,
    val isInfoSheetVisible: Boolean = false,
    val isExitConfirmationVisible: Boolean = false,
    val isControlsVisible: Boolean = true,
    val isBuiltInAmbientEnabled: Boolean = false,
    val breakDurationSeconds: Int = DEFAULT_BREAK_SECONDS,
    val totalBreakSeconds: Int = DEFAULT_BREAK_SECONDS,
    val remainingBreakSeconds: Int = DEFAULT_BREAK_SECONDS,
    val remainingSwitchSidesSeconds: Int = SWITCH_SIDES_DURATION_SECONDS,
    val currentPhase: ExercisePhase = ExercisePhase.EXTEND,
    val remainingHoldSeconds: Int = 0,
) {
    val currentExerciseOrNull: GuidedExerciseItem?
        get() = if (exercises.isEmpty()) {
            null
        } else {
            exercises[currentExerciseIndex.coerceIn(0, exercises.lastIndex)]
        }

    val currentExercise: GuidedExerciseItem
        get() = exercises[currentExerciseIndex.coerceIn(0, exercises.lastIndex)]

    val currentExerciseVideoPath: String?
        get() = currentExerciseOrNull?.let { localVideoPathByMediaKey[it.mediaKey] }

    val totalExercises: Int
        get() = exercises.size

    val isBetweenSetsRest: Boolean
        get() = mode == GuidedPlayerMode.BREAK && isBetweenSetsBreak

    val isUpNextBreak: Boolean
        get() = mode == GuidedPlayerMode.BREAK && !isBetweenSetsBreak

    val totalSessionDurationSeconds: Int
        get() = if (exercises.isEmpty()) {
            0
        } else {
            val initialBreakSeconds = com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
                .initialBreakDurationSeconds(breakDurationSeconds)
            val subsequentBreaksSeconds = (exercises.size - 1).coerceAtLeast(0) * breakDurationSeconds
            exercises.sumOf { it.totalDurationSeconds(breakDurationSeconds) } +
                initialBreakSeconds +
                subsequentBreaksSeconds
        }

    fun remainingSessionSeconds(currentCycleProgress: Float): Int {
        val activeExercise = currentExerciseOrNull ?: return 0
        val futureExercisesSeconds = exercises
            .drop(currentExerciseIndex + 1)
            .sumOf { it.totalDurationSeconds(breakDurationSeconds) }
        val futureExerciseBreaksCount = (exercises.size - 1 - currentExerciseIndex).coerceAtLeast(0)
        val futureExerciseBreaksSeconds = futureExerciseBreaksCount * breakDurationSeconds

        val safeTotalSets = activeExercise.sets.coerceAtLeast(1)
        val remainingSetsAfterCurrent = (safeTotalSets - currentSet).coerceAtLeast(0)
        val futureSetsInCurrentExerciseSeconds = remainingSetsAfterCurrent *
            (activeExercise.singleSetDurationSeconds + breakDurationSeconds)

        val currentExerciseRemainingSeconds = when (mode) {
            GuidedPlayerMode.BREAK -> {
                if (isBetweenSetsBreak) {
                    remainingBreakSeconds +
                        activeExercise.singleSetDurationSeconds +
                        futureSetsInCurrentExerciseSeconds
                } else {
                    remainingBreakSeconds + activeExercise.totalDurationSeconds(breakDurationSeconds)
                }
            }

            GuidedPlayerMode.SWITCH_SIDES -> {
                remainingSwitchSidesSeconds +
                    activeExercise.singleSideDurationSeconds +
                    futureSetsInCurrentExerciseSeconds
            }

            GuidedPlayerMode.ACTIVE -> {
                val activeSideDuration = activeExercise.singleSideDurationSeconds
                val completedRepsInSide = (currentRepetition - 1).coerceAtLeast(0)
                val elapsedInCurrentSide = (completedRepsInSide + currentCycleProgress.coerceIn(0f, 1f)) *
                    activeExercise.repetitionPaceSeconds
                val remainingInCurrentSide = (activeSideDuration - elapsedInCurrentSide)
                    .coerceAtLeast(0f)
                val secondSideAndSwitch = if (activeExercise.isBilateral && currentSide == ExerciseSide.LEFT) {
                    SWITCH_SIDES_DURATION_SECONDS + activeSideDuration
                } else {
                    0
                }
                kotlin.math.ceil(remainingInCurrentSide).toInt() +
                    secondSideAndSwitch +
                    futureSetsInCurrentExerciseSeconds
            }
        }
        return (currentExerciseRemainingSeconds + futureExercisesSeconds + futureExerciseBreaksSeconds)
            .coerceAtLeast(0)
    }

    fun remainingActiveSideSeconds(currentCycleProgress: Float): Float {
        if (mode != GuidedPlayerMode.ACTIVE) return 0f
        val activeExercise = currentExerciseOrNull ?: return 0f
        val activeSideDuration = activeExercise.singleSideDurationSeconds.toFloat()
        val completedRepsInSide = (currentRepetition - 1).coerceAtLeast(0)
        val elapsedInCurrentSide = (completedRepsInSide + currentCycleProgress.coerceIn(0f, 1f)) *
            activeExercise.repetitionPaceSeconds
        return (activeSideDuration - elapsedInCurrentSide).coerceAtLeast(0f)
    }

    fun currentExerciseProgressFraction(currentCycleProgress: Float): Float {
        val activeExercise = currentExerciseOrNull ?: return 0f
        val total = activeExercise.totalDurationSeconds(breakDurationSeconds).coerceAtLeast(1).toFloat()
        val singleSetDuration = activeExercise.singleSetDurationSeconds.toFloat()
        val activeSideDuration = activeExercise.singleSideDurationSeconds.toFloat()
        val completedSetsCount = (currentSet - 1).coerceAtLeast(0)

        val elapsed = when (mode) {
            GuidedPlayerMode.BREAK -> {
                if (isBetweenSetsBreak) {
                    val elapsedBreak = (totalBreakSeconds - remainingBreakSeconds).coerceAtLeast(0)
                    completedSetsCount * singleSetDuration +
                        (completedSetsCount - 1).coerceAtLeast(0) * breakDurationSeconds +
                        elapsedBreak
                } else {
                    0f
                }
            }

            GuidedPlayerMode.SWITCH_SIDES -> {
                val priorSetsElapsed = completedSetsCount * (singleSetDuration + breakDurationSeconds)
                priorSetsElapsed + activeSideDuration +
                    (SWITCH_SIDES_DURATION_SECONDS - remainingSwitchSidesSeconds)
            }

            GuidedPlayerMode.ACTIVE -> {
                val priorSetsElapsed = completedSetsCount * (singleSetDuration + breakDurationSeconds)
                val priorSideOffset = if (activeExercise.isBilateral && currentSide == ExerciseSide.RIGHT) {
                    activeSideDuration + SWITCH_SIDES_DURATION_SECONDS
                } else {
                    0f
                }
                val completedReps = (currentRepetition - 1).coerceAtLeast(0)
                priorSetsElapsed + priorSideOffset +
                    (completedReps + currentCycleProgress.coerceIn(0f, 1f)) *
                    activeExercise.repetitionPaceSeconds
            }
        }
        return (elapsed / total).coerceIn(0f, 1f)
    }

    companion object {
        const val DEFAULT_BREAK_SECONDS: Int = 8
        const val SWITCH_SIDES_DURATION_SECONDS: Int = 5
        const val BREAK_EXTENSION_SECONDS: Int = 5
        const val MINIMUM_PHASE_CHANGE_INTERVAL_MILLISECONDS: Long = 1_000L
    }
}

sealed interface GuidedSessionPlayerIntent {
    data object TogglePause : GuidedSessionPlayerIntent
    data object PauseForBackground : GuidedSessionPlayerIntent
    data object PreviousExercise : GuidedSessionPlayerIntent
    data object NextExercise : GuidedSessionPlayerIntent
    data object ToggleControls : GuidedSessionPlayerIntent
    data object HideControls : GuidedSessionPlayerIntent
    data object ToggleBackgroundAmbient : GuidedSessionPlayerIntent
    data object OpenInfoSheet : GuidedSessionPlayerIntent
    data object DismissInfoSheet : GuidedSessionPlayerIntent
    data object AddBreakTime : GuidedSessionPlayerIntent
    data object SkipBreak : GuidedSessionPlayerIntent
    data object StartNextSide : GuidedSessionPlayerIntent
    data object CompleteRepetitionCycle : GuidedSessionPlayerIntent
    data class UpdatePlaybackPhase(
        val phase: ExercisePhase,
        val remainingHoldSeconds: Int,
        val elapsedMilliseconds: Long,
    ) : GuidedSessionPlayerIntent

    data object TickTimerSecond : GuidedSessionPlayerIntent
    data class ActiveCountdownSecond(val remainingSeconds: Int) : GuidedSessionPlayerIntent
    data object RequestExitSession : GuidedSessionPlayerIntent
    data object DismissExitConfirmation : GuidedSessionPlayerIntent
    data object ExitSession : GuidedSessionPlayerIntent
}

sealed interface GuidedSessionPlayerEffect {
    data class NavigateToPostSessionCheckIn(
        val sessionLogId: String,
        val routineName: String,
    ) : GuidedSessionPlayerEffect

    data object NavigateBack : GuidedSessionPlayerEffect
}
