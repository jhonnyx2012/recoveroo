package com.jhonnyb.recoveroo.fakes

import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.domain.service.AudioCueService

data class RecordedAudioCue(
    val cueKey: String,
    val spokenText: String?,
    val voiceId: String?,
)

class FakeAudioCueService(
    private val availableVoices: List<VoiceOption> = emptyList(),
) : AudioCueService {
    private val recordedCuesInternal = mutableListOf<RecordedAudioCue>()
    private val recordedPreviewsInternal = mutableListOf<Pair<String?, String>>()
    private val ambientTransitionsInternal = mutableListOf<Boolean>()
    private val preferredLanguageTagsInternal = mutableListOf<String?>()

    var voicesProvider: ((String?) -> List<VoiceOption>)? = null

    val playedCues: List<RecordedAudioCue>
        get() = recordedCuesInternal.toList()

    val playedCueKeys: List<String>
        get() = recordedCuesInternal.map { it.cueKey }

    val previewedVoices: List<Pair<String?, String>>
        get() = recordedPreviewsInternal.toList()

    val ambientTransitions: List<Boolean>
        get() = ambientTransitionsInternal.toList()

    val preferredLanguageTags: List<String?>
        get() = preferredLanguageTagsInternal.toList()

    var currentPreferredLanguageTag: String? = null
        private set

    var isAmbientEnabled: Boolean = false
        private set

    var stopVoicePreviewCallCount: Int = 0
        private set

    var getAvailableVoicesCallCount: Int = 0
        private set

    var isReleased: Boolean = false
        private set

    override fun playCue(
        cueKey: String,
        spokenText: String?,
        voiceId: String?,
    ) {
        recordedCuesInternal += RecordedAudioCue(
            cueKey = cueKey,
            spokenText = spokenText,
            voiceId = voiceId,
        )
    }

    override fun previewVoice(
        voiceId: String?,
        sampleText: String,
    ) {
        recordedPreviewsInternal += (voiceId to sampleText)
    }

    override fun stopVoicePreview() {
        stopVoicePreviewCallCount += 1
    }

    override suspend fun getAvailableVoices(): List<VoiceOption> {
        getAvailableVoicesCallCount += 1
        return voicesProvider?.invoke(currentPreferredLanguageTag) ?: availableVoices
    }

    override fun setPreferredLanguageTag(languageTag: String?) {
        currentPreferredLanguageTag = languageTag
        preferredLanguageTagsInternal += languageTag
    }

    override fun setAmbientPlaybackEnabled(enabled: Boolean) {
        isAmbientEnabled = enabled
        ambientTransitionsInternal += enabled
    }

    override fun release() {
        isAmbientEnabled = false
        isReleased = true
    }
}
