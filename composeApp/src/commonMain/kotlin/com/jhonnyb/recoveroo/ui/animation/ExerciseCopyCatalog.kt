package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.ExercisePhase
import com.jhonnyb.recoveroo.ui.animation.copy.calvesAnklesExerciseCopy
import com.jhonnyb.recoveroo.ui.animation.copy.coreExerciseCopy
import com.jhonnyb.recoveroo.ui.animation.copy.elbowWristHandExerciseCopy
import com.jhonnyb.recoveroo.ui.animation.copy.hipsGlutesExerciseCopy
import com.jhonnyb.recoveroo.ui.animation.copy.kneesExerciseCopy
import com.jhonnyb.recoveroo.ui.animation.copy.lowerBackExerciseCopy
import com.jhonnyb.recoveroo.ui.animation.copy.neckExerciseCopy
import com.jhonnyb.recoveroo.ui.animation.copy.upperBackShouldersExerciseCopy
import org.jetbrains.compose.resources.StringResource

@Immutable
data class ExerciseCopyResources(
    val title: StringResource,
    val steadyFormCue: StringResource,
    val setupInstruction: StringResource,
    val breathingCue: StringResource,
    val phaseExtendLabel: StringResource,
    val phaseHoldLabel: StringResource,
    val phaseReturnLabel: StringResource,
) {
    fun phaseLabel(phase: ExercisePhase): StringResource = when (phase) {
        ExercisePhase.EXTEND -> phaseExtendLabel
        ExercisePhase.HOLD -> phaseHoldLabel
        ExercisePhase.RETURN -> phaseReturnLabel
    }
}

object ExerciseCopyCatalog {
    private val copyByMediaKey: Map<String, ExerciseCopyResources> = buildMap {
        putAll(lowerBackExerciseCopy)
        putAll(hipsGlutesExerciseCopy)
        putAll(kneesExerciseCopy)
        putAll(calvesAnklesExerciseCopy)
        putAll(coreExerciseCopy)
        putAll(upperBackShouldersExerciseCopy)
        putAll(neckExerciseCopy)
        putAll(elbowWristHandExerciseCopy)
    }

    fun resolveOrNull(mediaKey: String): ExerciseCopyResources? =
        copyByMediaKey[mediaKey]

    fun resolve(mediaKey: String): ExerciseCopyResources =
        copyByMediaKey[mediaKey] ?: copyByMediaKey.getValue(ExerciseMediaKeys.BIRD_DOG)
}
