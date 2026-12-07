package com.jhonnyb.recoveroo.domain.service

import com.jhonnyb.recoveroo.domain.model.VoiceOption

interface AudioCueService {
    fun playCue(
        cueKey: String,
        spokenText: String? = null,
        voiceId: String? = null,
    )

    fun previewVoice(
        voiceId: String?,
        sampleText: String,
    )

    fun stopVoicePreview() = Unit

    suspend fun getAvailableVoices(): List<VoiceOption>

    fun setPreferredLanguageTag(languageTag: String?) = Unit

    fun setAmbientPlaybackEnabled(enabled: Boolean)

    fun release()
}
