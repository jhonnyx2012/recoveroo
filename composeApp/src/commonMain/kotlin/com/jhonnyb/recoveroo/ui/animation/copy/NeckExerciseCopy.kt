package com.jhonnyb.recoveroo.ui.animation.copy

import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_chin_tuck_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_chin_tuck_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_chin_tuck_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_chin_tuck_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_chin_tuck_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_chin_tuck_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_chin_tuck_title
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys

internal val neckExerciseCopy: Map<String, ExerciseCopyResources> = mapOf(
    ExerciseMediaKeys.CHIN_TUCK to ExerciseCopyResources(
        title = Res.string.exercise_chin_tuck_title,
        steadyFormCue = Res.string.exercise_chin_tuck_steady_cue,
        setupInstruction = Res.string.exercise_chin_tuck_setup,
        breathingCue = Res.string.exercise_chin_tuck_breathing,
        phaseExtendLabel = Res.string.exercise_chin_tuck_phase_extend,
        phaseHoldLabel = Res.string.exercise_chin_tuck_phase_hold,
        phaseReturnLabel = Res.string.exercise_chin_tuck_phase_return,
    ),
)
