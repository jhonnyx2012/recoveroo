package com.jhonnyb.recoveroo.ui.animation.copy

import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_soleus_heel_raise_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_soleus_heel_raise_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_soleus_heel_raise_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_soleus_heel_raise_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_soleus_heel_raise_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_soleus_heel_raise_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_soleus_heel_raise_title
import com.jhonnyb.recoveroo.generated.resources.exercise_standing_calf_raise_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_standing_calf_raise_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_standing_calf_raise_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_standing_calf_raise_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_standing_calf_raise_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_standing_calf_raise_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_standing_calf_raise_title
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_calf_stretch_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_calf_stretch_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_calf_stretch_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_calf_stretch_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_calf_stretch_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_calf_stretch_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_calf_stretch_title
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys

internal val calvesAnklesExerciseCopy: Map<String, ExerciseCopyResources> = mapOf(
    ExerciseMediaKeys.STANDING_CALF_RAISE to ExerciseCopyResources(
        title = Res.string.exercise_standing_calf_raise_title,
        steadyFormCue = Res.string.exercise_standing_calf_raise_steady_cue,
        setupInstruction = Res.string.exercise_standing_calf_raise_setup,
        breathingCue = Res.string.exercise_standing_calf_raise_breathing,
        phaseExtendLabel = Res.string.exercise_standing_calf_raise_phase_extend,
        phaseHoldLabel = Res.string.exercise_standing_calf_raise_phase_hold,
        phaseReturnLabel = Res.string.exercise_standing_calf_raise_phase_return,
    ),
    ExerciseMediaKeys.SOLEUS_HEEL_RAISE to ExerciseCopyResources(
        title = Res.string.exercise_soleus_heel_raise_title,
        steadyFormCue = Res.string.exercise_soleus_heel_raise_steady_cue,
        setupInstruction = Res.string.exercise_soleus_heel_raise_setup,
        breathingCue = Res.string.exercise_soleus_heel_raise_breathing,
        phaseExtendLabel = Res.string.exercise_soleus_heel_raise_phase_extend,
        phaseHoldLabel = Res.string.exercise_soleus_heel_raise_phase_hold,
        phaseReturnLabel = Res.string.exercise_soleus_heel_raise_phase_return,
    ),
    ExerciseMediaKeys.WALL_CALF_STRETCH to ExerciseCopyResources(
        title = Res.string.exercise_wall_calf_stretch_title,
        steadyFormCue = Res.string.exercise_wall_calf_stretch_steady_cue,
        setupInstruction = Res.string.exercise_wall_calf_stretch_setup,
        breathingCue = Res.string.exercise_wall_calf_stretch_breathing,
        phaseExtendLabel = Res.string.exercise_wall_calf_stretch_phase_extend,
        phaseHoldLabel = Res.string.exercise_wall_calf_stretch_phase_hold,
        phaseReturnLabel = Res.string.exercise_wall_calf_stretch_phase_return,
    ),
)
