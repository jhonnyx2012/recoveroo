package com.jhonnyb.recoveroo.domain.service

import com.jhonnyb.recoveroo.domain.model.GuidedExerciseItem

sealed interface AudioCueSpeech {
    data class StartSession(val routineName: String) : AudioCueSpeech
    data class UpNext(val exercise: GuidedExerciseItem) : AudioCueSpeech
    data class ExerciseInstruction(val exercise: GuidedExerciseItem) : AudioCueSpeech
    data object ExerciseStartSkip : AudioCueSpeech
    data object SwitchSides : AudioCueSpeech
    data class BetweenSetsRest(val nextSetNumber: Int) : AudioCueSpeech
    data object SessionComplete : AudioCueSpeech

    companion object {
        const val VOICE_SPEECH_RATE: Float = 0.95f
    }
}

interface SessionAudioCueScriptResolver {
    suspend fun resolve(speech: AudioCueSpeech): String
}
