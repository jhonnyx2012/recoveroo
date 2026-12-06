package com.jhonnyb.recoveroo.fakes

import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.service.AudioCueSpeech
import com.jhonnyb.recoveroo.domain.service.SessionAudioCueScriptResolver

class FakeSessionAudioCueScriptResolver : SessionAudioCueScriptResolver {
    override suspend fun resolve(speech: AudioCueSpeech): String = when (speech) {
        is AudioCueSpeech.StartSession -> {
            val cleanedName = speech.routineName.trim()
            when {
                cleanedName.isEmpty() -> "Starting your session. Get into position."
                cleanedName.endsWith("routine", ignoreCase = true) ->
                    "Starting $cleanedName. Get into position."
                else ->
                    "Starting $cleanedName routine. Get into position."
            }
        }

        is AudioCueSpeech.UpNext -> {
            val exercise = speech.exercise
            val title = exercise.exerciseName.trim().ifEmpty { exercise.mediaKey }
            val prescription = when (exercise.mode) {
                ExerciseExecutionMode.TIMED_HOLD -> {
                    val seconds = exercise.holdSeconds.coerceAtLeast(1)
                    val unit = if (seconds == 1) "second" else "seconds"
                    if (exercise.isBilateral) "$seconds $unit hold per side" else "$seconds $unit hold"
                }

                ExerciseExecutionMode.REPETITIONS -> {
                    val reps = exercise.targetRepetitions.coerceAtLeast(1)
                    val unit = if (reps == 1) "rep" else "reps"
                    if (exercise.isBilateral) "$reps $unit per side" else "$reps $unit"
                }
            }
            "Up next: $title. $prescription."
        }

        is AudioCueSpeech.ExerciseInstruction -> {
            val title = speech.exercise.exerciseName.trim().ifEmpty { speech.exercise.mediaKey }
            "Perform $title with steady control."
        }

        AudioCueSpeech.ExerciseStartSkip -> "Let's go."

        AudioCueSpeech.SwitchSides -> "Switch sides."

        is AudioCueSpeech.BetweenSetsRest ->
            "Short rest before set ${speech.nextSetNumber.coerceAtLeast(1)}."

        AudioCueSpeech.SessionComplete ->
            "Session complete. Great job taking care of yourself."
    }
}
