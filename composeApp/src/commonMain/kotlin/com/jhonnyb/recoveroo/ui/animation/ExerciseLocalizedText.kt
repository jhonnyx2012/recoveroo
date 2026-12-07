package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.runtime.Composable
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseSummary
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_target_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_target_hold_bilateral
import com.jhonnyb.recoveroo.generated.resources.exercise_target_reps
import com.jhonnyb.recoveroo.generated.resources.exercise_target_reps_bilateral
import com.jhonnyb.recoveroo.generated.resources.exercise_target_with_sets
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun localizedExerciseTitle(
    mediaKey: String,
    fallbackName: String,
): String {
    val copy = ExerciseCopyCatalog.resolveOrNull(mediaKey)
    return if (copy != null) stringResource(copy.title) else fallbackName
}

@Composable
internal fun localizedExerciseTargetDescription(summary: ExerciseSummary): String {
    if (summary.targetValue <= 0) return summary.targetDescription
    val baseLabel = when (summary.mode) {
        ExerciseExecutionMode.TIMED_HOLD -> if (summary.isBilateral) {
            stringResource(Res.string.exercise_target_hold_bilateral, summary.targetValue)
        } else {
            stringResource(Res.string.exercise_target_hold, summary.targetValue)
        }

        ExerciseExecutionMode.REPETITIONS -> if (summary.isBilateral) {
            stringResource(Res.string.exercise_target_reps_bilateral, summary.targetValue)
        } else {
            stringResource(Res.string.exercise_target_reps, summary.targetValue)
        }
    }
    return if (summary.sets > 1) {
        stringResource(Res.string.exercise_target_with_sets, baseLabel, summary.sets)
    } else {
        baseLabel
    }
}
