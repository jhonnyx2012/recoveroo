package com.jhonnyb.recoveroo.ui.animation.copy

import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_cat_cow_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_cat_cow_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_cat_cow_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_cat_cow_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_cat_cow_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_cat_cow_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_cat_cow_title
import com.jhonnyb.recoveroo.generated.resources.exercise_childs_pose_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_childs_pose_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_childs_pose_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_childs_pose_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_childs_pose_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_childs_pose_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_childs_pose_title
import com.jhonnyb.recoveroo.generated.resources.exercise_knee_to_chest_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_knee_to_chest_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_knee_to_chest_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_knee_to_chest_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_knee_to_chest_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_knee_to_chest_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_knee_to_chest_title
import com.jhonnyb.recoveroo.generated.resources.exercise_pelvic_tilt_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_pelvic_tilt_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_pelvic_tilt_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_pelvic_tilt_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_pelvic_tilt_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_pelvic_tilt_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_pelvic_tilt_title
import com.jhonnyb.recoveroo.generated.resources.exercise_prone_press_up_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_prone_press_up_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_prone_press_up_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_prone_press_up_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_prone_press_up_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_prone_press_up_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_prone_press_up_title
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys

internal val lowerBackExerciseCopy: Map<String, ExerciseCopyResources> = mapOf(
    ExerciseMediaKeys.CAT_COW to ExerciseCopyResources(
        title = Res.string.exercise_cat_cow_title,
        steadyFormCue = Res.string.exercise_cat_cow_steady_cue,
        setupInstruction = Res.string.exercise_cat_cow_setup,
        breathingCue = Res.string.exercise_cat_cow_breathing,
        phaseExtendLabel = Res.string.exercise_cat_cow_phase_extend,
        phaseHoldLabel = Res.string.exercise_cat_cow_phase_hold,
        phaseReturnLabel = Res.string.exercise_cat_cow_phase_return,
    ),
    ExerciseMediaKeys.CHILDS_POSE to ExerciseCopyResources(
        title = Res.string.exercise_childs_pose_title,
        steadyFormCue = Res.string.exercise_childs_pose_steady_cue,
        setupInstruction = Res.string.exercise_childs_pose_setup,
        breathingCue = Res.string.exercise_childs_pose_breathing,
        phaseExtendLabel = Res.string.exercise_childs_pose_phase_extend,
        phaseHoldLabel = Res.string.exercise_childs_pose_phase_hold,
        phaseReturnLabel = Res.string.exercise_childs_pose_phase_return,
    ),
    ExerciseMediaKeys.KNEE_TO_CHEST to ExerciseCopyResources(
        title = Res.string.exercise_knee_to_chest_title,
        steadyFormCue = Res.string.exercise_knee_to_chest_steady_cue,
        setupInstruction = Res.string.exercise_knee_to_chest_setup,
        breathingCue = Res.string.exercise_knee_to_chest_breathing,
        phaseExtendLabel = Res.string.exercise_knee_to_chest_phase_extend,
        phaseHoldLabel = Res.string.exercise_knee_to_chest_phase_hold,
        phaseReturnLabel = Res.string.exercise_knee_to_chest_phase_return,
    ),
    ExerciseMediaKeys.PRONE_PRESS_UP to ExerciseCopyResources(
        title = Res.string.exercise_prone_press_up_title,
        steadyFormCue = Res.string.exercise_prone_press_up_steady_cue,
        setupInstruction = Res.string.exercise_prone_press_up_setup,
        breathingCue = Res.string.exercise_prone_press_up_breathing,
        phaseExtendLabel = Res.string.exercise_prone_press_up_phase_extend,
        phaseHoldLabel = Res.string.exercise_prone_press_up_phase_hold,
        phaseReturnLabel = Res.string.exercise_prone_press_up_phase_return,
    ),
    ExerciseMediaKeys.PELVIC_TILT to ExerciseCopyResources(
        title = Res.string.exercise_pelvic_tilt_title,
        steadyFormCue = Res.string.exercise_pelvic_tilt_steady_cue,
        setupInstruction = Res.string.exercise_pelvic_tilt_setup,
        breathingCue = Res.string.exercise_pelvic_tilt_breathing,
        phaseExtendLabel = Res.string.exercise_pelvic_tilt_phase_extend,
        phaseHoldLabel = Res.string.exercise_pelvic_tilt_phase_hold,
        phaseReturnLabel = Res.string.exercise_pelvic_tilt_phase_return,
    ),
)
