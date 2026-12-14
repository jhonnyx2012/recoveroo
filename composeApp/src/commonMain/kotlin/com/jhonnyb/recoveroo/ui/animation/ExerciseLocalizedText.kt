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
import com.jhonnyb.recoveroo.generated.resources.variant_label_alternating
import com.jhonnyb.recoveroo.generated.resources.variant_label_arch_ball_roll
import com.jhonnyb.recoveroo.generated.resources.variant_label_ball_squeeze
import com.jhonnyb.recoveroo.generated.resources.variant_label_band_step
import com.jhonnyb.recoveroo.generated.resources.variant_label_banded_tke
import com.jhonnyb.recoveroo.generated.resources.variant_label_bear_hover
import com.jhonnyb.recoveroo.generated.resources.variant_label_bench_edge
import com.jhonnyb.recoveroo.generated.resources.variant_label_bent_knee
import com.jhonnyb.recoveroo.generated.resources.variant_label_bodyweight
import com.jhonnyb.recoveroo.generated.resources.variant_label_both_legs
import com.jhonnyb.recoveroo.generated.resources.variant_label_bulgarian
import com.jhonnyb.recoveroo.generated.resources.variant_label_calf_roll
import com.jhonnyb.recoveroo.generated.resources.variant_label_chair
import com.jhonnyb.recoveroo.generated.resources.variant_label_clamshell
import com.jhonnyb.recoveroo.generated.resources.variant_label_clock_reach
import com.jhonnyb.recoveroo.generated.resources.variant_label_core_brace
import com.jhonnyb.recoveroo.generated.resources.variant_label_dart_hold
import com.jhonnyb.recoveroo.generated.resources.variant_label_donkey_kick
import com.jhonnyb.recoveroo.generated.resources.variant_label_feet_together
import com.jhonnyb.recoveroo.generated.resources.variant_label_fire_hydrant
import com.jhonnyb.recoveroo.generated.resources.variant_label_floor
import com.jhonnyb.recoveroo.generated.resources.variant_label_foot_elevated
import com.jhonnyb.recoveroo.generated.resources.variant_label_forward_up
import com.jhonnyb.recoveroo.generated.resources.variant_label_frog_rocks
import com.jhonnyb.recoveroo.generated.resources.variant_label_full
import com.jhonnyb.recoveroo.generated.resources.variant_label_goblet
import com.jhonnyb.recoveroo.generated.resources.variant_label_half_kneeling
import com.jhonnyb.recoveroo.generated.resources.variant_label_hamstring
import com.jhonnyb.recoveroo.generated.resources.variant_label_head_turns
import com.jhonnyb.recoveroo.generated.resources.variant_label_heel_slide
import com.jhonnyb.recoveroo.generated.resources.variant_label_heel_tap
import com.jhonnyb.recoveroo.generated.resources.variant_label_heel_taps
import com.jhonnyb.recoveroo.generated.resources.variant_label_heel_to_toe
import com.jhonnyb.recoveroo.generated.resources.variant_label_high_march
import com.jhonnyb.recoveroo.generated.resources.variant_label_hip_switches
import com.jhonnyb.recoveroo.generated.resources.variant_label_incline
import com.jhonnyb.recoveroo.generated.resources.variant_label_isometric
import com.jhonnyb.recoveroo.generated.resources.variant_label_kickstand
import com.jhonnyb.recoveroo.generated.resources.variant_label_knee_fallout
import com.jhonnyb.recoveroo.generated.resources.variant_label_knee_rocks
import com.jhonnyb.recoveroo.generated.resources.variant_label_knee_to_wall
import com.jhonnyb.recoveroo.generated.resources.variant_label_lateral_stick
import com.jhonnyb.recoveroo.generated.resources.variant_label_lateral_up
import com.jhonnyb.recoveroo.generated.resources.variant_label_leg_only
import com.jhonnyb.recoveroo.generated.resources.variant_label_legs_on_chair
import com.jhonnyb.recoveroo.generated.resources.variant_label_long_lever
import com.jhonnyb.recoveroo.generated.resources.variant_label_marching
import com.jhonnyb.recoveroo.generated.resources.variant_label_modified
import com.jhonnyb.recoveroo.generated.resources.variant_label_nordic_lower
import com.jhonnyb.recoveroo.generated.resources.variant_label_on_elbows
import com.jhonnyb.recoveroo.generated.resources.variant_label_on_step
import com.jhonnyb.recoveroo.generated.resources.variant_label_on_wall
import com.jhonnyb.recoveroo.generated.resources.variant_label_outer_thigh
import com.jhonnyb.recoveroo.generated.resources.variant_label_overhead
import com.jhonnyb.recoveroo.generated.resources.variant_label_press_down
import com.jhonnyb.recoveroo.generated.resources.variant_label_press_up
import com.jhonnyb.recoveroo.generated.resources.variant_label_prone
import com.jhonnyb.recoveroo.generated.resources.variant_label_prone_strap
import com.jhonnyb.recoveroo.generated.resources.variant_label_pull_up
import com.jhonnyb.recoveroo.generated.resources.variant_label_quad_set
import com.jhonnyb.recoveroo.generated.resources.variant_label_quads
import com.jhonnyb.recoveroo.generated.resources.variant_label_reverse_lunge
import com.jhonnyb.recoveroo.generated.resources.variant_label_seated
import com.jhonnyb.recoveroo.generated.resources.variant_label_seated_fold
import com.jhonnyb.recoveroo.generated.resources.variant_label_shin_raises
import com.jhonnyb.recoveroo.generated.resources.variant_label_short_arc
import com.jhonnyb.recoveroo.generated.resources.variant_label_short_lever
import com.jhonnyb.recoveroo.generated.resources.variant_label_side_lying
import com.jhonnyb.recoveroo.generated.resources.variant_label_side_press
import com.jhonnyb.recoveroo.generated.resources.variant_label_side_reach
import com.jhonnyb.recoveroo.generated.resources.variant_label_single_arm
import com.jhonnyb.recoveroo.generated.resources.variant_label_single_leg
import com.jhonnyb.recoveroo.generated.resources.variant_label_single_leg_lift
import com.jhonnyb.recoveroo.generated.resources.variant_label_soft_landing
import com.jhonnyb.recoveroo.generated.resources.variant_label_spanish_band
import com.jhonnyb.recoveroo.generated.resources.variant_label_spinal_twist
import com.jhonnyb.recoveroo.generated.resources.variant_label_standard
import com.jhonnyb.recoveroo.generated.resources.variant_label_standing
import com.jhonnyb.recoveroo.generated.resources.variant_label_standing_band
import com.jhonnyb.recoveroo.generated.resources.variant_label_standing_bench
import com.jhonnyb.recoveroo.generated.resources.variant_label_static_split
import com.jhonnyb.recoveroo.generated.resources.variant_label_step_down
import com.jhonnyb.recoveroo.generated.resources.variant_label_straight_knee
import com.jhonnyb.recoveroo.generated.resources.variant_label_supine
import com.jhonnyb.recoveroo.generated.resources.variant_label_supine_strap
import com.jhonnyb.recoveroo.generated.resources.variant_label_supported_lean
import com.jhonnyb.recoveroo.generated.resources.variant_label_towel_slide
import com.jhonnyb.recoveroo.generated.resources.variant_label_towel_toes
import com.jhonnyb.recoveroo.generated.resources.variant_label_two_hand
import com.jhonnyb.recoveroo.generated.resources.variant_label_two_leg
import com.jhonnyb.recoveroo.generated.resources.variant_label_wall
import com.jhonnyb.recoveroo.generated.resources.variant_label_wall_hold
import com.jhonnyb.recoveroo.generated.resources.variant_label_with_band
import com.jhonnyb.recoveroo.generated.resources.variant_label_with_strap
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
        "both legs" -> Res.string.variant_label_both_legs
        "press-up" -> Res.string.variant_label_press_up
        "on elbows" -> Res.string.variant_label_on_elbows
        "side reach" -> Res.string.variant_label_side_reach
        "supine" -> Res.string.variant_label_supine
        "seated" -> Res.string.variant_label_seated
        "knee rocks" -> Res.string.variant_label_knee_rocks
        "spinal twist" -> Res.string.variant_label_spinal_twist
        "legs on chair" -> Res.string.variant_label_legs_on_chair
        "seated fold" -> Res.string.variant_label_seated_fold
        "supported lean" -> Res.string.variant_label_supported_lean
        "alternating" -> Res.string.variant_label_alternating
        "dart hold" -> Res.string.variant_label_dart_hold
        "single-leg lift" -> Res.string.variant_label_single_leg_lift
        "full" -> Res.string.variant_label_full
        "clamshell" -> Res.string.variant_label_clamshell
        "wall" -> Res.string.variant_label_wall
        "incline" -> Res.string.variant_label_incline
        "floor" -> Res.string.variant_label_floor
        "bear hover" -> Res.string.variant_label_bear_hover
        "heel taps" -> Res.string.variant_label_heel_taps
        "with band" -> Res.string.variant_label_with_band
        "leg only" -> Res.string.variant_label_leg_only
        "core brace" -> Res.string.variant_label_core_brace
        "heel slide" -> Res.string.variant_label_heel_slide
        "knee fallout" -> Res.string.variant_label_knee_fallout
        "overhead" -> Res.string.variant_label_overhead
        "single-arm" -> Res.string.variant_label_single_arm
        "two-hand" -> Res.string.variant_label_two_hand
        "marching" -> Res.string.variant_label_marching
        "side-lying" -> Res.string.variant_label_side_lying
        "standing band" -> Res.string.variant_label_standing_band
        "band step" -> Res.string.variant_label_band_step
        "wall hold" -> Res.string.variant_label_wall_hold
        "short lever" -> Res.string.variant_label_short_lever
        "long lever" -> Res.string.variant_label_long_lever
        "ball squeeze" -> Res.string.variant_label_ball_squeeze
        "donkey kick" -> Res.string.variant_label_donkey_kick
        "fire hydrant" -> Res.string.variant_label_fire_hydrant
        "half-kneeling" -> Res.string.variant_label_half_kneeling
        "foot elevated" -> Res.string.variant_label_foot_elevated
        "bench edge" -> Res.string.variant_label_bench_edge
        "supine strap" -> Res.string.variant_label_supine_strap
        "standing bench" -> Res.string.variant_label_standing_bench
        "kickstand" -> Res.string.variant_label_kickstand
        "hip switches" -> Res.string.variant_label_hip_switches
        "frog rocks" -> Res.string.variant_label_frog_rocks
        "quad set" -> Res.string.variant_label_quad_set
        "short arc" -> Res.string.variant_label_short_arc
        "banded tke" -> Res.string.variant_label_banded_tke
        "with strap" -> Res.string.variant_label_with_strap
        "on wall" -> Res.string.variant_label_on_wall
        "chair" -> Res.string.variant_label_chair
        "bodyweight" -> Res.string.variant_label_bodyweight
        "goblet" -> Res.string.variant_label_goblet
        "spanish band" -> Res.string.variant_label_spanish_band
        "bulgarian" -> Res.string.variant_label_bulgarian
        "static split" -> Res.string.variant_label_static_split
        "reverse lunge" -> Res.string.variant_label_reverse_lunge
        "forward up" -> Res.string.variant_label_forward_up
        "lateral up" -> Res.string.variant_label_lateral_up
        "step-down" -> Res.string.variant_label_step_down
        "heel tap" -> Res.string.variant_label_heel_tap
        "prone" -> Res.string.variant_label_prone
        "towel slide" -> Res.string.variant_label_towel_slide
        "nordic lower" -> Res.string.variant_label_nordic_lower
        "prone strap" -> Res.string.variant_label_prone_strap
        "quads" -> Res.string.variant_label_quads
        "outer thigh" -> Res.string.variant_label_outer_thigh
        "isometric" -> Res.string.variant_label_isometric
        "straight knee" -> Res.string.variant_label_straight_knee
        "towel toes" -> Res.string.variant_label_towel_toes
        "on step" -> Res.string.variant_label_on_step
        "knee to wall" -> Res.string.variant_label_knee_to_wall
        "pull up" -> Res.string.variant_label_pull_up
        "press down" -> Res.string.variant_label_press_down
        "side press" -> Res.string.variant_label_side_press
        "shin raises" -> Res.string.variant_label_shin_raises
        "calf roll" -> Res.string.variant_label_calf_roll
        "arch ball roll" -> Res.string.variant_label_arch_ball_roll
        "feet together" -> Res.string.variant_label_feet_together
        "heel-to-toe" -> Res.string.variant_label_heel_to_toe
        "head turns" -> Res.string.variant_label_head_turns
        "clock reach" -> Res.string.variant_label_clock_reach
        "high march" -> Res.string.variant_label_high_march
        "soft landing" -> Res.string.variant_label_soft_landing
        "lateral stick" -> Res.string.variant_label_lateral_stick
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
