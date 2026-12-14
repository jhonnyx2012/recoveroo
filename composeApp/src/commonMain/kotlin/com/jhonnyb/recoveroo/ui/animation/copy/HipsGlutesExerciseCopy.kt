package com.jhonnyb.recoveroo.ui.animation.copy

import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_clamshell_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_clamshell_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_clamshell_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_clamshell_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_clamshell_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_clamshell_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_clamshell_title
import com.jhonnyb.recoveroo.generated.resources.exercise_deadlift_hip_hinge_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_deadlift_hip_hinge_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_deadlift_hip_hinge_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_deadlift_hip_hinge_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_deadlift_hip_hinge_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_deadlift_hip_hinge_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_deadlift_hip_hinge_title
import com.jhonnyb.recoveroo.generated.resources.exercise_glute_bridge_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_glute_bridge_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_glute_bridge_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_glute_bridge_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_glute_bridge_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_glute_bridge_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_glute_bridge_title
import com.jhonnyb.recoveroo.generated.resources.exercise_hamstring_bridge_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_hamstring_bridge_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_hamstring_bridge_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_hamstring_bridge_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_hamstring_bridge_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_hamstring_bridge_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_hamstring_bridge_title
import com.jhonnyb.recoveroo.generated.resources.exercise_hip_flexor_stretch_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_hip_flexor_stretch_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_hip_flexor_stretch_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_hip_flexor_stretch_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_hip_flexor_stretch_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_hip_flexor_stretch_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_hip_flexor_stretch_title
import com.jhonnyb.recoveroo.generated.resources.exercise_piriformis_stretch_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_piriformis_stretch_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_piriformis_stretch_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_piriformis_stretch_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_piriformis_stretch_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_piriformis_stretch_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_piriformis_stretch_title
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_glute_release_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_glute_release_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_glute_release_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_glute_release_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_glute_release_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_glute_release_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_seated_glute_release_title
import com.jhonnyb.recoveroo.generated.resources.exercise_single_leg_hip_hinge_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_single_leg_hip_hinge_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_single_leg_hip_hinge_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_single_leg_hip_hinge_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_single_leg_hip_hinge_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_single_leg_hip_hinge_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_single_leg_hip_hinge_title
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys

internal val hipsGlutesExerciseCopy: Map<String, ExerciseCopyResources> = mapOf(
    ExerciseMediaKeys.GLUTE_BRIDGE to ExerciseCopyResources(
        title = Res.string.exercise_glute_bridge_title,
        steadyFormCue = Res.string.exercise_glute_bridge_steady_cue,
        setupInstruction = Res.string.exercise_glute_bridge_setup,
        breathingCue = Res.string.exercise_glute_bridge_breathing,
        phaseExtendLabel = Res.string.exercise_glute_bridge_phase_extend,
        phaseHoldLabel = Res.string.exercise_glute_bridge_phase_hold,
        phaseReturnLabel = Res.string.exercise_glute_bridge_phase_return,
    ),
    ExerciseMediaKeys.CLAMSHELL to ExerciseCopyResources(
        title = Res.string.exercise_clamshell_title,
        steadyFormCue = Res.string.exercise_clamshell_steady_cue,
        setupInstruction = Res.string.exercise_clamshell_setup,
        breathingCue = Res.string.exercise_clamshell_breathing,
        phaseExtendLabel = Res.string.exercise_clamshell_phase_extend,
        phaseHoldLabel = Res.string.exercise_clamshell_phase_hold,
        phaseReturnLabel = Res.string.exercise_clamshell_phase_return,
    ),
    ExerciseMediaKeys.HALF_KNEELING_HIP_FLEXOR to ExerciseCopyResources(
        title = Res.string.exercise_hip_flexor_stretch_title,
        steadyFormCue = Res.string.exercise_hip_flexor_stretch_steady_cue,
        setupInstruction = Res.string.exercise_hip_flexor_stretch_setup,
        breathingCue = Res.string.exercise_hip_flexor_stretch_breathing,
        phaseExtendLabel = Res.string.exercise_hip_flexor_stretch_phase_extend,
        phaseHoldLabel = Res.string.exercise_hip_flexor_stretch_phase_hold,
        phaseReturnLabel = Res.string.exercise_hip_flexor_stretch_phase_return,
    ),
    ExerciseMediaKeys.HAMSTRING_BRIDGE to ExerciseCopyResources(
        title = Res.string.exercise_hamstring_bridge_title,
        steadyFormCue = Res.string.exercise_hamstring_bridge_steady_cue,
        setupInstruction = Res.string.exercise_hamstring_bridge_setup,
        breathingCue = Res.string.exercise_hamstring_bridge_breathing,
        phaseExtendLabel = Res.string.exercise_hamstring_bridge_phase_extend,
        phaseHoldLabel = Res.string.exercise_hamstring_bridge_phase_hold,
        phaseReturnLabel = Res.string.exercise_hamstring_bridge_phase_return,
    ),
    ExerciseMediaKeys.SINGLE_LEG_HIP_HINGE to ExerciseCopyResources(
        title = Res.string.exercise_single_leg_hip_hinge_title,
        steadyFormCue = Res.string.exercise_single_leg_hip_hinge_steady_cue,
        setupInstruction = Res.string.exercise_single_leg_hip_hinge_setup,
        breathingCue = Res.string.exercise_single_leg_hip_hinge_breathing,
        phaseExtendLabel = Res.string.exercise_single_leg_hip_hinge_phase_extend,
        phaseHoldLabel = Res.string.exercise_single_leg_hip_hinge_phase_hold,
        phaseReturnLabel = Res.string.exercise_single_leg_hip_hinge_phase_return,
    ),
    ExerciseMediaKeys.DEADLIFT_HIP_HINGE to ExerciseCopyResources(
        title = Res.string.exercise_deadlift_hip_hinge_title,
        steadyFormCue = Res.string.exercise_deadlift_hip_hinge_steady_cue,
        setupInstruction = Res.string.exercise_deadlift_hip_hinge_setup,
        breathingCue = Res.string.exercise_deadlift_hip_hinge_breathing,
        phaseExtendLabel = Res.string.exercise_deadlift_hip_hinge_phase_extend,
        phaseHoldLabel = Res.string.exercise_deadlift_hip_hinge_phase_hold,
        phaseReturnLabel = Res.string.exercise_deadlift_hip_hinge_phase_return,
    ),
    ExerciseMediaKeys.PIRIFORMIS_STRETCH to ExerciseCopyResources(
        title = Res.string.exercise_piriformis_stretch_title,
        steadyFormCue = Res.string.exercise_piriformis_stretch_steady_cue,
        setupInstruction = Res.string.exercise_piriformis_stretch_setup,
        breathingCue = Res.string.exercise_piriformis_stretch_breathing,
        phaseExtendLabel = Res.string.exercise_piriformis_stretch_phase_extend,
        phaseHoldLabel = Res.string.exercise_piriformis_stretch_phase_hold,
        phaseReturnLabel = Res.string.exercise_piriformis_stretch_phase_return,
    ),
    ExerciseMediaKeys.SEATED_GLUTE_RELEASE to ExerciseCopyResources(
        title = Res.string.exercise_seated_glute_release_title,
        steadyFormCue = Res.string.exercise_seated_glute_release_steady_cue,
        setupInstruction = Res.string.exercise_seated_glute_release_setup,
        breathingCue = Res.string.exercise_seated_glute_release_breathing,
        phaseExtendLabel = Res.string.exercise_seated_glute_release_phase_extend,
        phaseHoldLabel = Res.string.exercise_seated_glute_release_phase_hold,
        phaseReturnLabel = Res.string.exercise_seated_glute_release_phase_return,
    ),
)
