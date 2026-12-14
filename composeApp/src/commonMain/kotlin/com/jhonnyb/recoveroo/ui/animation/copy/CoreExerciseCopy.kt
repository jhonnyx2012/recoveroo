package com.jhonnyb.recoveroo.ui.animation.copy

import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_bird_dog_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_bird_dog_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_bird_dog_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_bird_dog_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_bird_dog_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_bird_dog_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_bird_dog_title
import com.jhonnyb.recoveroo.generated.resources.exercise_dead_bug_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_dead_bug_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_dead_bug_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_dead_bug_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_dead_bug_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_dead_bug_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_dead_bug_title
import com.jhonnyb.recoveroo.generated.resources.exercise_mcgill_curl_up_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_mcgill_curl_up_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_mcgill_curl_up_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_mcgill_curl_up_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_mcgill_curl_up_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_mcgill_curl_up_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_mcgill_curl_up_title
import com.jhonnyb.recoveroo.generated.resources.exercise_modified_side_plank_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_modified_side_plank_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_modified_side_plank_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_modified_side_plank_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_modified_side_plank_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_modified_side_plank_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_modified_side_plank_title
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys

internal val coreExerciseCopy: Map<String, ExerciseCopyResources> = mapOf(
    ExerciseMediaKeys.BIRD_DOG to ExerciseCopyResources(
        title = Res.string.exercise_bird_dog_title,
        steadyFormCue = Res.string.exercise_bird_dog_steady_cue,
        setupInstruction = Res.string.exercise_bird_dog_setup,
        breathingCue = Res.string.exercise_bird_dog_breathing,
        phaseExtendLabel = Res.string.exercise_bird_dog_phase_extend,
        phaseHoldLabel = Res.string.exercise_bird_dog_phase_hold,
        phaseReturnLabel = Res.string.exercise_bird_dog_phase_return,
    ),
    ExerciseMediaKeys.DEAD_BUG to ExerciseCopyResources(
        title = Res.string.exercise_dead_bug_title,
        steadyFormCue = Res.string.exercise_dead_bug_steady_cue,
        setupInstruction = Res.string.exercise_dead_bug_setup,
        breathingCue = Res.string.exercise_dead_bug_breathing,
        phaseExtendLabel = Res.string.exercise_dead_bug_phase_extend,
        phaseHoldLabel = Res.string.exercise_dead_bug_phase_hold,
        phaseReturnLabel = Res.string.exercise_dead_bug_phase_return,
    ),
    ExerciseMediaKeys.MODIFIED_SIDE_PLANK to ExerciseCopyResources(
        title = Res.string.exercise_modified_side_plank_title,
        steadyFormCue = Res.string.exercise_modified_side_plank_steady_cue,
        setupInstruction = Res.string.exercise_modified_side_plank_setup,
        breathingCue = Res.string.exercise_modified_side_plank_breathing,
        phaseExtendLabel = Res.string.exercise_modified_side_plank_phase_extend,
        phaseHoldLabel = Res.string.exercise_modified_side_plank_phase_hold,
        phaseReturnLabel = Res.string.exercise_modified_side_plank_phase_return,
    ),
    ExerciseMediaKeys.MCGILL_CURL_UP to ExerciseCopyResources(
        title = Res.string.exercise_mcgill_curl_up_title,
        steadyFormCue = Res.string.exercise_mcgill_curl_up_steady_cue,
        setupInstruction = Res.string.exercise_mcgill_curl_up_setup,
        breathingCue = Res.string.exercise_mcgill_curl_up_breathing,
        phaseExtendLabel = Res.string.exercise_mcgill_curl_up_phase_extend,
        phaseHoldLabel = Res.string.exercise_mcgill_curl_up_phase_hold,
        phaseReturnLabel = Res.string.exercise_mcgill_curl_up_phase_return,
    ),
)
