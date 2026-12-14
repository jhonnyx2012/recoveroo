package com.jhonnyb.recoveroo.ui.animation.copy

import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_bulgarian_split_squat_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_bulgarian_split_squat_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_bulgarian_split_squat_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_bulgarian_split_squat_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_bulgarian_split_squat_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_bulgarian_split_squat_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_bulgarian_split_squat_title
import com.jhonnyb.recoveroo.generated.resources.exercise_chair_sit_to_stand_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_chair_sit_to_stand_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_chair_sit_to_stand_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_chair_sit_to_stand_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_chair_sit_to_stand_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_chair_sit_to_stand_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_chair_sit_to_stand_title
import com.jhonnyb.recoveroo.generated.resources.exercise_heel_slides_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_heel_slides_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_heel_slides_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_heel_slides_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_heel_slides_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_heel_slides_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_heel_slides_title
import com.jhonnyb.recoveroo.generated.resources.exercise_lying_leg_curl_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_lying_leg_curl_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_lying_leg_curl_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_lying_leg_curl_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_lying_leg_curl_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_lying_leg_curl_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_lying_leg_curl_title
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_knee_extension_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_knee_extension_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_knee_extension_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_knee_extension_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_knee_extension_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_knee_extension_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_knee_extension_title
import com.jhonnyb.recoveroo.generated.resources.exercise_straight_leg_raise_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_straight_leg_raise_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_straight_leg_raise_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_straight_leg_raise_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_straight_leg_raise_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_straight_leg_raise_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_straight_leg_raise_title
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys

internal val kneesExerciseCopy: Map<String, ExerciseCopyResources> = mapOf(
    ExerciseMediaKeys.BULGARIAN_SPLIT_SQUAT to ExerciseCopyResources(
        title = Res.string.exercise_bulgarian_split_squat_title,
        steadyFormCue = Res.string.exercise_bulgarian_split_squat_steady_cue,
        setupInstruction = Res.string.exercise_bulgarian_split_squat_setup,
        breathingCue = Res.string.exercise_bulgarian_split_squat_breathing,
        phaseExtendLabel = Res.string.exercise_bulgarian_split_squat_phase_extend,
        phaseHoldLabel = Res.string.exercise_bulgarian_split_squat_phase_hold,
        phaseReturnLabel = Res.string.exercise_bulgarian_split_squat_phase_return,
    ),
    ExerciseMediaKeys.HEEL_SLIDES to ExerciseCopyResources(
        title = Res.string.exercise_heel_slides_title,
        steadyFormCue = Res.string.exercise_heel_slides_steady_cue,
        setupInstruction = Res.string.exercise_heel_slides_setup,
        breathingCue = Res.string.exercise_heel_slides_breathing,
        phaseExtendLabel = Res.string.exercise_heel_slides_phase_extend,
        phaseHoldLabel = Res.string.exercise_heel_slides_phase_hold,
        phaseReturnLabel = Res.string.exercise_heel_slides_phase_return,
    ),
    ExerciseMediaKeys.STRAIGHT_LEG_RAISE to ExerciseCopyResources(
        title = Res.string.exercise_straight_leg_raise_title,
        steadyFormCue = Res.string.exercise_straight_leg_raise_steady_cue,
        setupInstruction = Res.string.exercise_straight_leg_raise_setup,
        breathingCue = Res.string.exercise_straight_leg_raise_breathing,
        phaseExtendLabel = Res.string.exercise_straight_leg_raise_phase_extend,
        phaseHoldLabel = Res.string.exercise_straight_leg_raise_phase_hold,
        phaseReturnLabel = Res.string.exercise_straight_leg_raise_phase_return,
    ),
    ExerciseMediaKeys.CHAIR_SIT_TO_STAND to ExerciseCopyResources(
        title = Res.string.exercise_chair_sit_to_stand_title,
        steadyFormCue = Res.string.exercise_chair_sit_to_stand_steady_cue,
        setupInstruction = Res.string.exercise_chair_sit_to_stand_setup,
        breathingCue = Res.string.exercise_chair_sit_to_stand_breathing,
        phaseExtendLabel = Res.string.exercise_chair_sit_to_stand_phase_extend,
        phaseHoldLabel = Res.string.exercise_chair_sit_to_stand_phase_hold,
        phaseReturnLabel = Res.string.exercise_chair_sit_to_stand_phase_return,
    ),
    ExerciseMediaKeys.SEATED_KNEE_EXTENSION to ExerciseCopyResources(
        title = Res.string.exercise_seated_knee_extension_title,
        steadyFormCue = Res.string.exercise_seated_knee_extension_steady_cue,
        setupInstruction = Res.string.exercise_seated_knee_extension_setup,
        breathingCue = Res.string.exercise_seated_knee_extension_breathing,
        phaseExtendLabel = Res.string.exercise_seated_knee_extension_phase_extend,
        phaseHoldLabel = Res.string.exercise_seated_knee_extension_phase_hold,
        phaseReturnLabel = Res.string.exercise_seated_knee_extension_phase_return,
    ),
    ExerciseMediaKeys.LYING_LEG_CURL to ExerciseCopyResources(
        title = Res.string.exercise_lying_leg_curl_title,
        steadyFormCue = Res.string.exercise_lying_leg_curl_steady_cue,
        setupInstruction = Res.string.exercise_lying_leg_curl_setup,
        breathingCue = Res.string.exercise_lying_leg_curl_breathing,
        phaseExtendLabel = Res.string.exercise_lying_leg_curl_phase_extend,
        phaseHoldLabel = Res.string.exercise_lying_leg_curl_phase_hold,
        phaseReturnLabel = Res.string.exercise_lying_leg_curl_phase_return,
    ),
)
