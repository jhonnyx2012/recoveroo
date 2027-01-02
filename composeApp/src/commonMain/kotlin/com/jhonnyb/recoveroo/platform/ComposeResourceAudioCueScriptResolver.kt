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
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_hold
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_hold_bilateral
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_hold_bilateral_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_hold_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_rep_bilateral_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_rep_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_reps
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_reps_bilateral
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_sets_hold
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_sets_hold_bilateral
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_sets_hold_bilateral_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_sets_hold_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_sets_rep_bilateral_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_sets_rep_singular
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_sets_reps
import com.jhonnyb.recoveroo.generated.resources.audio_cue_dosage_sets_reps_bilateral
import com.jhonnyb.recoveroo.generated.resources.audio_cue_up_next_intro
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
        val intro = getString(Res.string.audio_cue_up_next_intro, localizedTitle)
        val sets = exercise.sets.coerceAtLeast(1)
        val dosage = when (exercise.mode) {
            ExerciseExecutionMode.TIMED_HOLD -> {
                val seconds = exercise.holdSeconds.coerceAtLeast(1)
                if (sets > 1) {
                    when {
                        exercise.isBilateral && seconds == 1 ->
                            getString(Res.string.audio_cue_dosage_sets_hold_bilateral_singular, sets)
                        exercise.isBilateral ->
                            getString(Res.string.audio_cue_dosage_sets_hold_bilateral, sets, seconds)
                        seconds == 1 ->
                            getString(Res.string.audio_cue_dosage_sets_hold_singular, sets)
                        else ->
                            getString(Res.string.audio_cue_dosage_sets_hold, sets, seconds)
                    }
                } else {
                    when {
                        exercise.isBilateral && seconds == 1 ->
                            getString(Res.string.audio_cue_dosage_hold_bilateral_singular)
                        exercise.isBilateral ->
                            getString(Res.string.audio_cue_dosage_hold_bilateral, seconds)
                        seconds == 1 ->
                            getString(Res.string.audio_cue_dosage_hold_singular)
                        else ->
                            getString(Res.string.audio_cue_dosage_hold, seconds)
                    }
                }
            }

            ExerciseExecutionMode.REPETITIONS -> {
                val reps = exercise.targetRepetitions.coerceAtLeast(1)
                if (sets > 1) {
                    when {
                        exercise.isBilateral && reps == 1 ->
                            getString(Res.string.audio_cue_dosage_sets_rep_bilateral_singular, sets)
                        exercise.isBilateral ->
                            getString(Res.string.audio_cue_dosage_sets_reps_bilateral, sets, reps)
                        reps == 1 ->
                            getString(Res.string.audio_cue_dosage_sets_rep_singular, sets)
                        else ->
                            getString(Res.string.audio_cue_dosage_sets_reps, sets, reps)
                    }
                } else {
                    when {
                        exercise.isBilateral && reps == 1 ->
                            getString(Res.string.audio_cue_dosage_rep_bilateral_singular)
                        exercise.isBilateral ->
                            getString(Res.string.audio_cue_dosage_reps_bilateral, reps)
                        reps == 1 ->
                            getString(Res.string.audio_cue_dosage_rep_singular)
                        else ->
                            getString(Res.string.audio_cue_dosage_reps, reps)
                    }
                }
            }
        }
        val setup = resolveExerciseSetup(exercise)
        return if (setup != null) {
            "$intro\n$dosage\n$setup"
        } else {
            "$intro\n$dosage"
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

    private suspend fun resolveExerciseSetup(exercise: GuidedExerciseItem): String? {
        val copy = ExerciseCopyCatalog.resolve(exercise.mediaKey)
        return runCatching { getString(copy.setupInstruction) }
            .getOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private suspend fun resolveExerciseInstruction(exercise: GuidedExerciseItem): String {
        val copy = ExerciseCopyCatalog.resolve(exercise.mediaKey)
        val formCue = runCatching { getString(copy.steadyFormCue) }
            .getOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
        if (formCue != null) return formCue

        return resolveExerciseSetup(exercise).orEmpty()
    }
}
