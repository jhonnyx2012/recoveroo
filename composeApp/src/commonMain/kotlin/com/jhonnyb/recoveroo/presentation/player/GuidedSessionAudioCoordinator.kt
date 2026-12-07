package com.jhonnyb.recoveroo.presentation.player

import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.GuidedExerciseItem
import com.jhonnyb.recoveroo.domain.service.AudioCueKeys
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.domain.service.AudioCueSpeech
import com.jhonnyb.recoveroo.domain.service.SessionAudioCueScriptResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class GuidedSessionAudioCoordinator(
    private val audioCueService: AudioCueService,
    private val audioCueScriptResolver: SessionAudioCueScriptResolver,
    private val scope: CoroutineScope,
) {
    private val spokenInstructionExerciseIndices: MutableSet<Int> = mutableSetOf()
    var selectedVoiceId: String? = null

    fun playStartSessionIntroCue(
        routineName: String,
        firstExercise: GuidedExerciseItem,
    ) {
        val activeVoiceId = selectedVoiceId
        scope.launch {
            val startLine = audioCueScriptResolver.resolve(AudioCueSpeech.StartSession(routineName))
            val firstUpNextLine = audioCueScriptResolver.resolve(AudioCueSpeech.UpNext(firstExercise))
            audioCueService.playCue(
                cueKey = "",
                spokenText = "$startLine\n$firstUpNextLine",
                voiceId = activeVoiceId,
            )
        }
    }

    fun playExerciseStartCue(
        exercise: GuidedExerciseItem?,
        exerciseIndex: Int,
        currentSet: Int,
        currentSide: ExerciseSide,
        playSkipVoiceCue: Boolean,
        playGoChime: Boolean,
    ) {
        val shouldSpeakInstruction = exercise != null &&
            currentSet == 1 &&
            currentSide == ExerciseSide.LEFT &&
            spokenInstructionExerciseIndices.add(exerciseIndex)

        val cueKey = if (playGoChime) AudioCueKeys.COUNTDOWN_GO else ""
        when {
            shouldSpeakInstruction -> {
                val activeVoiceId = selectedVoiceId
                scope.launch {
                    val instruction = audioCueScriptResolver
                        .resolve(AudioCueSpeech.ExerciseInstruction(exercise))
                        .trim()
                    val spokenText = when {
                        playSkipVoiceCue && instruction.isNotEmpty() -> {
                            val skipPrefix = audioCueScriptResolver
                                .resolve(AudioCueSpeech.ExerciseStartSkip)
                                .trim()
                            "$skipPrefix $instruction"
                        }

                        playSkipVoiceCue -> audioCueScriptResolver.resolve(AudioCueSpeech.ExerciseStartSkip)

                        else -> instruction.ifEmpty { null }
                    }
                    audioCueService.playCue(
                        cueKey = cueKey,
                        spokenText = spokenText,
                        voiceId = activeVoiceId,
                    )
                }
            }

            playSkipVoiceCue -> playSpokenCue(AudioCueSpeech.ExerciseStartSkip, cueKey = cueKey)

            playGoChime -> audioCueService.playCue(cueKey = AudioCueKeys.COUNTDOWN_GO)
        }
    }

    fun playSpokenCue(
        speech: AudioCueSpeech,
        cueKey: String = "",
    ) {
        val activeVoiceId = selectedVoiceId
        scope.launch {
            val spokenText = audioCueScriptResolver.resolve(speech)
            audioCueService.playCue(
                cueKey = cueKey,
                spokenText = spokenText,
                voiceId = activeVoiceId,
            )
        }
    }

    fun playChime(cueKey: String) {
        audioCueService.playCue(cueKey = cueKey)
    }

    fun setAmbientPlaybackEnabled(enabled: Boolean) {
        audioCueService.setAmbientPlaybackEnabled(enabled)
    }

    fun release() {
        audioCueService.release()
    }
}
