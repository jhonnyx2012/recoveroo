package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode

private const val TIMED_HOLD_PREVIEW_CYCLE_MS = 4_800
private const val TIMED_HOLD_PREVIEW_PEAK_RATIO = 0.58f
private const val MIN_PREVIEW_CYCLE_MS = 3_200
private const val MAX_PREVIEW_CYCLE_MS = 6_500
private const val MAX_REPETITION_PEAK_RATIO = 0.65f

/** Representative resting key-pose used when an exercise preview is paused (zero frames ticked). */
const val STATIC_EXERCISE_PREVIEW_PROGRESS: Float = 0.5f

/**
 * Shared timing for looping exercise previews so the routine editor grid and the
 * exercise editor sheet animate every movement at the exact same tempo.
 */
@Immutable
data class ExercisePreviewTiming(
    val cycleDurationMs: Int,
    val peakHoldRatio: Float,
)

fun exercisePreviewTiming(
    mode: ExerciseExecutionMode,
    holdSeconds: Int,
    repetitionPaceSeconds: Int,
): ExercisePreviewTiming = if (mode == ExerciseExecutionMode.TIMED_HOLD) {
    ExercisePreviewTiming(
        cycleDurationMs = TIMED_HOLD_PREVIEW_CYCLE_MS,
        peakHoldRatio = TIMED_HOLD_PREVIEW_PEAK_RATIO,
    )
} else {
    val safePace = repetitionPaceSeconds.coerceAtLeast(1)
    ExercisePreviewTiming(
        cycleDurationMs = (safePace * 1_000).coerceIn(MIN_PREVIEW_CYCLE_MS, MAX_PREVIEW_CYCLE_MS),
        peakHoldRatio = (holdSeconds.toFloat() / safePace.toFloat()).coerceIn(0f, MAX_REPETITION_PEAK_RATIO),
    )
}
