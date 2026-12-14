package com.jhonnyb.recoveroo.ui.animation.copy

import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_thoracic_open_book_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_thoracic_open_book_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_thoracic_open_book_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_thoracic_open_book_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_thoracic_open_book_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_thoracic_open_book_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_thoracic_open_book_title
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_slide_breathing
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_slide_phase_extend
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_slide_phase_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_slide_phase_return
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_slide_setup
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_slide_steady_cue
import com.jhonnyb.recoveroo.generated.resources.exercise_wall_slide_title
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys

internal val upperBackShouldersExerciseCopy: Map<String, ExerciseCopyResources> = mapOf(
    ExerciseMediaKeys.WALL_SLIDE to ExerciseCopyResources(
        title = Res.string.exercise_wall_slide_title,
        steadyFormCue = Res.string.exercise_wall_slide_steady_cue,
        setupInstruction = Res.string.exercise_wall_slide_setup,
        breathingCue = Res.string.exercise_wall_slide_breathing,
        phaseExtendLabel = Res.string.exercise_wall_slide_phase_extend,
        phaseHoldLabel = Res.string.exercise_wall_slide_phase_hold,
        phaseReturnLabel = Res.string.exercise_wall_slide_phase_return,
    ),
    ExerciseMediaKeys.THORACIC_OPEN_BOOK to ExerciseCopyResources(
        title = Res.string.exercise_thoracic_open_book_title,
        steadyFormCue = Res.string.exercise_thoracic_open_book_steady_cue,
        setupInstruction = Res.string.exercise_thoracic_open_book_setup,
        breathingCue = Res.string.exercise_thoracic_open_book_breathing,
        phaseExtendLabel = Res.string.exercise_thoracic_open_book_phase_extend,
        phaseHoldLabel = Res.string.exercise_thoracic_open_book_phase_hold,
        phaseReturnLabel = Res.string.exercise_thoracic_open_book_phase_return,
    ),
)
