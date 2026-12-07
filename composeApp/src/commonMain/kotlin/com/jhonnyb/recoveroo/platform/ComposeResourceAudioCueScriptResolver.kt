package com.jhonnyb.recoveroo.platform

import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.GuidedExerciseItem
import com.jhonnyb.recoveroo.domain.service.AudioCueSpeech
import com.jhonnyb.recoveroo.domain.service.SessionAudioCueScriptResolver
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.audio_cue_between_sets_rest
import com.jhonnyb.recoveroo.generated.resources.audio_cue_exercise_start_skip
import com.jhonnyb.recoveroo.generated.resources.audio_cue_session_complete
import com.jhonnyb.recoveroo.generated.resources.audio_cue_start_session
import com.jhonnyb.recoveroo.generated.resources.audio_cue_start_session_fallback
import com.jhonnyb.recoveroo.generated.resources.audio_cue_start_session_routine
import com.jhonnyb.recoveroo.generated.resources.audio_cue_switch_sides
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_hold
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_hold_bilateral
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_hold_bilateral_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_hold_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_rep_bilateral_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_rep_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_reps
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_reps_bilateral
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_placeholder
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.resolveLocalizedDefaultRoutineName
import org.jetbrains.compose.resources.getString

class ComposeResourceAudioCueScriptResolver : SessionAudioCueScriptResolver {

    override suspend fun resolve(speech: AudioCueSpeech): String = when (speech) {
        is AudioCueSpeech.StartSession -> {
            val rawName = speech.routineName.trim()
            val localizedDefault = runCatching {
                getString(Res.string.routine_editor_name_placeholder)
            }.getOrNull().orEmpty()
            val cleanedName = if (rawName.isNotEmpty() && localizedDefault.isNotEmpty()) {
                resolveLocalizedDefaultRoutineName(rawName, localizedDefault)
            } else {
                rawName
            }
            when {
                cleanedName.isEmpty() ->
                    getString(Res.string.audio_cue_start_session_fallback)
                cleanedName.endsWith("routine", ignoreCase = true) ||
                    cleanedName.startsWith("rutina", ignoreCase = true) ||
                    cleanedName.endsWith("rutina", ignoreCase = true) ->
                    getString(Res.string.audio_cue_start_session, cleanedName)
                else ->
                    getString(Res.string.audio_cue_start_session_routine, cleanedName)
            }
        }

        is AudioCueSpeech.UpNext -> resolveUpNext(speech.exercise)

        is AudioCueSpeech.ExerciseInstruction -> resolveExerciseInstruction(speech.exercise)

        AudioCueSpeech.ExerciseStartSkip -> getString(Res.string.audio_cue_exercise_start_skip)

        AudioCueSpeech.SwitchSides -> getString(Res.string.audio_cue_switch_sides)

        is AudioCueSpeech.BetweenSetsRest -> getString(
            Res.string.audio_cue_between_sets_rest,
            speech.nextSetNumber.coerceAtLeast(1),
        )

        AudioCueSpeech.SessionComplete -> getString(Res.string.audio_cue_session_complete)
    }

    private suspend fun resolveUpNext(exercise: GuidedExerciseItem): String {
        val localizedTitle = resolveExerciseTitle(exercise)
        return when (exercise.mode) {
            ExerciseExecutionMode.TIMED_HOLD -> {
                val seconds = exercise.holdSeconds.coerceAtLeast(1)
                when {
                    exercise.isBilateral && seconds == 1 ->
                        getString(Res.string.audio_cue_up_next_hold_bilateral_singular, localizedTitle)
                    exercise.isBilateral ->
                        getString(Res.string.audio_cue_up_next_hold_bilateral, localizedTitle, seconds)
                    seconds == 1 ->
                        getString(Res.string.audio_cue_up_next_hold_singular, localizedTitle)
                    else ->
                        getString(Res.string.audio_cue_up_next_hold, localizedTitle, seconds)
                }
            }

            ExerciseExecutionMode.REPETITIONS -> {
                val reps = exercise.targetRepetitions.coerceAtLeast(1)
                when {
                    exercise.isBilateral && reps == 1 ->
                        getString(Res.string.audio_cue_up_next_rep_bilateral_singular, localizedTitle)
                    exercise.isBilateral ->
                        getString(Res.string.audio_cue_up_next_reps_bilateral, localizedTitle, reps)
                    reps == 1 ->
                        getString(Res.string.audio_cue_up_next_rep_singular, localizedTitle)
                    else ->
                        getString(Res.string.audio_cue_up_next_reps, localizedTitle, reps)
                }
            }
        }
    }

    private suspend fun resolveExerciseTitle(exercise: GuidedExerciseItem): String {
        val localizedFromCatalog = runCatching {
            getString(ExerciseCopyCatalog.resolve(exercise.mediaKey).title)
        }.getOrNull()?.takeIf { it.isNotBlank() }

        return localizedFromCatalog
            ?: exercise.exerciseName.trim().takeIf { it.isNotEmpty() }
            ?: exercise.mediaKey
    }

    private suspend fun resolveExerciseInstruction(exercise: GuidedExerciseItem): String {
        val copy = ExerciseCopyCatalog.resolve(exercise.mediaKey)
        val setup = runCatching { getString(copy.setupInstruction) }
            .getOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
        if (setup != null) return setup

        return runCatching { getString(copy.steadyFormCue) }
            .getOrNull()
            ?.trim()
            .orEmpty()
    }
}
