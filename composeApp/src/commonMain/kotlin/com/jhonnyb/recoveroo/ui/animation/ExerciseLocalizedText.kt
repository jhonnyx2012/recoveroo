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
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_placeholder
import com.jhonnyb.recoveroo.generated.resources.variant_label_bent_knee
import com.jhonnyb.recoveroo.generated.resources.variant_label_hamstring
import com.jhonnyb.recoveroo.generated.resources.variant_label_modified
import com.jhonnyb.recoveroo.generated.resources.variant_label_single_leg
import com.jhonnyb.recoveroo.generated.resources.variant_label_standard
import com.jhonnyb.recoveroo.generated.resources.variant_label_standing
import com.jhonnyb.recoveroo.generated.resources.variant_label_two_leg
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val DEFAULT_ROUTINE_NAME_PATTERN =
    Regex("""^(?:Daily Recovery|Recuperación Diaria|Rutina Diaria)(?: (\d+))?$""", RegexOption.IGNORE_CASE)

internal fun resolveLocalizedDefaultRoutineName(
    storedName: String,
    localizedDefaultName: String,
): String {
    val trimmed = storedName.trim()
    if (trimmed.isEmpty()) return localizedDefaultName
    val match = DEFAULT_ROUTINE_NAME_PATTERN.matchEntire(trimmed) ?: return storedName
    val suffix = match.groupValues[1]
    return if (suffix.isEmpty()) localizedDefaultName else "$localizedDefaultName $suffix"
}

@Composable
internal fun localizedRoutineName(storedName: String): String {
    val localizedDefault = stringResource(Res.string.routine_editor_name_placeholder)
    return resolveLocalizedDefaultRoutineName(
        storedName = storedName,
        localizedDefaultName = localizedDefault,
    )
}

@Composable
internal fun localizedExerciseTitle(
    mediaKey: String,
    fallbackName: String,
): String {
    val copy = ExerciseCopyCatalog.resolveOrNull(mediaKey)
    return if (copy != null) stringResource(copy.title) else fallbackName
}

internal fun resolveVariantLabelResource(rawLabel: String?): StringResource? =
    when (rawLabel?.trim()?.lowercase()) {
        "standard" -> Res.string.variant_label_standard
        "hamstring" -> Res.string.variant_label_hamstring
        "standing" -> Res.string.variant_label_standing
        "bent-knee" -> Res.string.variant_label_bent_knee
        "two-leg" -> Res.string.variant_label_two_leg
        "single-leg" -> Res.string.variant_label_single_leg
        "modified" -> Res.string.variant_label_modified
        else -> null
    }

@Composable
internal fun localizedVariantLabel(
    variantLabel: String?,
    mediaKey: String,
    fallbackName: String,
): String {
    val resource = resolveVariantLabelResource(variantLabel)
    if (resource != null) return stringResource(resource)
    val trimmed = variantLabel?.trim().orEmpty()
    if (trimmed.isNotEmpty()) return trimmed
    return localizedExerciseTitle(mediaKey = mediaKey, fallbackName = fallbackName)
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
