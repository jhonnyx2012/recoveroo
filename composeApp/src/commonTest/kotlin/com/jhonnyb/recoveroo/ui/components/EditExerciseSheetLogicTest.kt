package com.jhonnyb.recoveroo.ui.components

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EditExerciseSheetLogicTest {

    @Test
    fun resolvePreviewPhaseIndexSplitsSymmetricCycleIntoExtendHoldAndReturn() {
        // peakHoldRatio = 0.30 -> ramp = 0.35 -> [0..0.35) Extend, [0.35..0.65) Hold, [0.65..1.0] Return
        assertEquals(0, resolvePreviewPhaseIndex(cycleProgress = 0.0f, peakHoldRatio = 0.30f))
        assertEquals(0, resolvePreviewPhaseIndex(cycleProgress = 0.34f, peakHoldRatio = 0.30f))
        assertEquals(1, resolvePreviewPhaseIndex(cycleProgress = 0.35f, peakHoldRatio = 0.30f))
        assertEquals(1, resolvePreviewPhaseIndex(cycleProgress = 0.64f, peakHoldRatio = 0.30f))
        assertEquals(2, resolvePreviewPhaseIndex(cycleProgress = 0.65f, peakHoldRatio = 0.30f))
        assertEquals(2, resolvePreviewPhaseIndex(cycleProgress = 0.99f, peakHoldRatio = 0.30f))
    }

    @Test
    fun draftEstimatedDurationMatchesRepsAndTimedHoldRules() {
        val unilateralReps = ExerciseEditDraft(
            itemId = "1",
            exerciseId = "ex-1",
            name = "Cat-Cow",
            bodyArea = BodyArea.LOWER_BACK,
            isBilateral = false,
            mode = ExerciseExecutionMode.REPETITIONS,
            targetRepetitions = 8,
            sets = 2,
            holdSeconds = 2,
            repetitionPaceSeconds = 5,
            practitionerNote = "",
        )
        // 8 * 5 = 40s per set * 2 sets + 8s between-set break = 88s
        assertEquals(88, unilateralReps.estimatedDurationSeconds(betweenSetBreakSeconds = 8))

        val bilateralHold = unilateralReps.copy(
            isBilateral = true,
            mode = ExerciseExecutionMode.TIMED_HOLD,
            holdSeconds = 30,
            sets = 1,
        )
        // 30 * 2 + 5s switch sides = 65s
        assertEquals(65, bilateralHold.estimatedDurationSeconds(betweenSetBreakSeconds = 8))
    }

    @Test
    fun breakDurationPresetsEnforceEightSecondMinimumForSpokenSetupCues() {
        assertEquals(listOf(8, 10, 15), RoutineEditorState.BREAK_DURATION_OPTIONS)
        assertTrue(RoutineEditorState.BREAK_DURATION_OPTIONS.all { it >= 8 })
    }
}
