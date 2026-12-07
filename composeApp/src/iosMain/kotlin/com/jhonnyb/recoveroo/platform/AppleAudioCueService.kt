package com.jhonnyb.recoveroo.platform

import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.domain.service.AudioCueKeys
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.domain.service.AudioCueSpeech
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionDuckOthers
import platform.AVFAudio.AVAudioSessionCategoryOptionMixWithOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesisVoiceQualityEnhanced
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechSynthesizerDelegateProtocol
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechUtteranceDefaultSpeechRate
import platform.AVFAudio.setActive
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSLocale
import platform.Foundation.NSThread
import platform.Foundation.NSURL
import platform.Foundation.currentLocale
import platform.Foundation.dataWithBytes
import platform.Foundation.languageCode
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.NSObject
import platform.darwin.dispatch_after
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time

@OptIn(ExperimentalForeignApi::class)
class AppleAudioCueService : AudioCueService {

    private var activePlayer: AVAudioPlayer? = null
    private var activeDelegate: PlaybackCompletionDelegate? = null
    private var ambientPlayer: AVAudioPlayer? = null
    private var isAmbientRequested: Boolean = false
    private var chimeGeneration: Long = 0L
    private var speechGeneration: Long = 0L
    private var isChimeActive: Boolean = false
    private var isSpeechActive: Boolean = false
    private var pendingSpeech: PendingSpeech? = null

    private val speechSynthesizer: AVSpeechSynthesizer = AVSpeechSynthesizer()
    private var speechDelegate: SpeechCompletionDelegate? = null
    private val backgroundScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var ambientSynthesisJob: Job? = null
    private var cachedAmbientWavData: NSData? = null
    private var preferredLanguageTag: String? = null

    override fun setPreferredLanguageTag(languageTag: String?) {
        preferredLanguageTag = languageTag?.trim()?.takeIf { it.isNotEmpty() }
    }

    override fun playCue(
        cueKey: String,
        spokenText: String?,
        voiceId: String?,
    ) {
        val normalizedKey = cueKey.trim()
        val normalizedSpeech = spokenText?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedKey.isEmpty() && normalizedSpeech == null) return

        runOnMainQueue {
            playCueOnMainQueue(
                normalizedKey = normalizedKey,
                normalizedSpeech = normalizedSpeech,
                voiceId = voiceId,
            )
        }
    }

    private fun playCueOnMainQueue(
        normalizedKey: String,
        normalizedSpeech: String?,
        voiceId: String?,
    ) {
        val chimeToken = if (normalizedKey.isNotEmpty()) ++chimeGeneration else -1L
        val speechToken = if (normalizedSpeech != null) ++speechGeneration else -1L

        if (normalizedKey.isNotEmpty()) {
            stopActiveChimeOnly()
            isChimeActive = true
        }
        if (normalizedSpeech != null) {
            pendingSpeech = PendingSpeech(
                text = normalizedSpeech,
                voiceId = voiceId,
                token = speechToken,
            )
            stopActiveSpeechOnly()
            isSpeechActive = true
            setAmbientDucked(ducked = true)
            configureAndActivateDuckingSession()
        } else {
            flushPendingSpeechIfCurrent()
            if (!isSpeechActive) {
                configureAmbientSession()
            }
        }

        var hasCompletedChime = false
        val completeChimeOnce: () -> Unit = {
            if (!hasCompletedChime) {
                hasCompletedChime = true
                if (chimeToken != -1L && chimeGeneration == chimeToken) {
                    activePlayer?.delegate = null
                    activePlayer = null
                    activeDelegate = null
                    isChimeActive = false
                }
                if (normalizedSpeech != null && speechGeneration == speechToken) {
                    flushPendingSpeechIfCurrent()
                } else {
                    restoreAudioSessionIfIdle()
                }
            }
        }

        if (normalizedKey.isEmpty()) {
            completeChimeOnce()
            return
        }

        val player = createPlayerForBundledAsset(normalizedKey)
            ?: createPlayerForSynthesizedCue(normalizedKey)
        if (player == null) {
            completeChimeOnce()
            return
        }

        val delegate = PlaybackCompletionDelegate(
            onFinished = {
                runOnMainQueue {
                    if (chimeGeneration == chimeToken) {
                        completeChimeOnce()
                    }
                }
            },
        )
        activePlayer = player
        activeDelegate = delegate
        player.delegate = delegate
        player.prepareToPlay()
        val expectedDurationSeconds = player.duration.takeIf { it > 0.0 } ?: DEFAULT_CHIME_DURATION_SECONDS
        if (!player.play()) {
            activePlayer = null
            activeDelegate = null
            completeChimeOnce()
            return
        }

        // Fallback timer ensures chime-to-speech handoff always fires even if
        // AVAudioPlayer's delegate callback is delayed or skipped for in-memory WAV data.
        val fallbackDelayNanos = ((expectedDurationSeconds + CHIME_COMPLETION_BUFFER_SECONDS) * NANOSECONDS_PER_SECOND)
            .toLong()
            .coerceAtLeast(MIN_CHIME_FALLBACK_NANOSECONDS)
        dispatch_after(
            dispatch_time(DISPATCH_TIME_NOW, fallbackDelayNanos),
            dispatch_get_main_queue(),
        ) {
            if (chimeGeneration == chimeToken) {
                completeChimeOnce()
            }
        }
    }

    override fun previewVoice(
        voiceId: String?,
        sampleText: String,
    ) {
        val normalizedSpeech = sampleText.trim()
        if (normalizedSpeech.isEmpty()) return

        runOnMainQueue {
            val token = ++speechGeneration
            pendingSpeech = null
            stopActiveSpeechOnly()
            isSpeechActive = true
            setAmbientDucked(ducked = true)
            configureAndActivateDuckingSession()
            speakUtterance(
                text = normalizedSpeech,
                voiceId = voiceId,
                token = token,
            )
        }
    }

    override fun stopVoicePreview() {
        runOnMainQueue {
            ++speechGeneration
            pendingSpeech = null
            stopActiveSpeechOnly()
            restoreAudioSessionIfIdle()
        }
    }

    override suspend fun getAvailableVoices(): List<VoiceOption> {
        val (systemLanguageTag, allVoices) = withContext(Dispatchers.Main) {
            AVSpeechSynthesisVoice.currentLanguageCode() to AVSpeechSynthesisVoice.speechVoices()
                .filterIsInstance<AVSpeechSynthesisVoice>()
        }

        return withContext(Dispatchers.Default) {
            val activeTag = preferredLanguageTag ?: systemLanguageTag
            val defaultLanguage = activeTag
                .substringBefore('-')
                .substringBefore('_')
                .ifBlank { NSLocale.currentLocale.languageCode }

            val languageVoices = allVoices
                .filterNot { isNoveltyOrRoboticVoice(it) }
                .filter { voice ->
                    voice.language
                        .substringBefore('-')
                        .substringBefore('_')
                        .equals(defaultLanguage, ignoreCase = true)
                }

            if (languageVoices.isEmpty()) return@withContext emptyList()

            val highQualityVoices = languageVoices.filter { voice ->
                voice.quality >= AVSpeechSynthesisVoiceQualityEnhanced || isSiriVoice(voice)
            }
            val qualityFiltered = if (highQualityVoices.isNotEmpty()) highQualityVoices else languageVoices

            // Keep only the single highest-quality tier (Premium > Enhanced) per voice name + locale.
            val bestPerVoice = qualityFiltered
                .groupBy { voice -> "${voice.name.trim().lowercase()}|${voice.language.lowercase()}" }
                .values
                .mapNotNull { group -> group.maxByOrNull { it.quality } }

            bestPerVoice
                .sortedWith(
                    compareByDescending<AVSpeechSynthesisVoice> { it.quality }
                        .thenByDescending { it.language.equals(activeTag, ignoreCase = true) }
                        .thenByDescending { isSiriVoice(it) }
                        .thenBy { it.name }
                        .thenBy { it.language },
                )
                .map { voice ->
                    VoiceOption(
                        id = voice.identifier,
                        displayName = voice.name,
                        localeTag = voice.language,
                        isEnhancedQuality = voice.quality >= AVSpeechSynthesisVoiceQualityEnhanced || isSiriVoice(voice),
                    )
                }
        }
    }

    override fun setAmbientPlaybackEnabled(enabled: Boolean) {
        runOnMainQueue {
            setAmbientPlaybackEnabledOnMainQueue(enabled)
        }
    }

    private fun setAmbientPlaybackEnabledOnMainQueue(enabled: Boolean) {
        if (isAmbientRequested == enabled && (ambientPlayer != null || !enabled)) {
            return
        }
        isAmbientRequested = enabled
        if (!enabled) {
            stopAmbientPlayer()
            if (activePlayer == null && !speechSynthesizer.speaking) {
                deactivateAudioSession()
            }
            return
        }

        configureAmbientSession()
        val bundledPlayer = createPlayerForBundledAsset(AudioCueKeys.AMBIENT_CALM)
        if (bundledPlayer != null) {
            startAmbientPlayerOnMainQueue(bundledPlayer)
            return
        }

        val cachedData = cachedAmbientWavData
        if (cachedData != null) {
            val synthesizedPlayer = AVAudioPlayer(data = cachedData, error = null) ?: return
            startAmbientPlayerOnMainQueue(synthesizedPlayer)
            return
        }

        if (ambientSynthesisJob?.isActive == true) return
        ambientSynthesisJob = backgroundScope.launch {
            val wavBytes = AudioCueSynthesizer.synthesizeAmbientLoopWavBytes()
            if (wavBytes.isEmpty()) return@launch
            val data = wavBytes.usePinned { pinned ->
                NSData.dataWithBytes(
                    bytes = pinned.addressOf(0),
                    length = wavBytes.size.toULong(),
                )
            }
            runOnMainQueue {
                cachedAmbientWavData = data
                if (!isAmbientRequested) return@runOnMainQueue
                configureAmbientSession()
                val synthesizedPlayer = AVAudioPlayer(data = data, error = null) ?: return@runOnMainQueue
                startAmbientPlayerOnMainQueue(synthesizedPlayer)
            }
        }
    }

    private fun startAmbientPlayerOnMainQueue(player: AVAudioPlayer) {
        stopAmbientPlayer()
        player.numberOfLoops = -1
        player.volume = if (activePlayer != null || speechSynthesizer.speaking) {
            AMBIENT_DUCKED_GAIN
        } else {
            AMBIENT_NORMAL_GAIN
        }
        player.prepareToPlay()
        if (player.play()) {
            ambientPlayer = player
        }
    }

    override fun release() {
        runOnMainQueue {
            ++chimeGeneration
            ++speechGeneration
            pendingSpeech = null
            isAmbientRequested = false
            ambientSynthesisJob?.cancel()
            ambientSynthesisJob = null
            stopActiveChimeOnly()
            stopActiveSpeechOnly()
            stopAmbientPlayer()
            deactivateAudioSession()
        }
    }

    private fun flushPendingSpeechIfCurrent() {
        val queued = pendingSpeech ?: return
        pendingSpeech = null
        if (speechGeneration != queued.token) return
        speakUtterance(
            text = queued.text,
            voiceId = queued.voiceId,
            token = queued.token,
        )
    }

    private fun runOnMainQueue(block: () -> Unit) {
        if (NSThread.isMainThread) {
            block()
        } else {
            dispatch_async(dispatch_get_main_queue(), block)
        }
    }

    private fun speakUtterance(
        text: String,
        voiceId: String?,
        token: Long,
    ) {
        val segments = text
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (segments.isEmpty()) {
            finishSpeechIfCurrent(token)
            return
        }

        val resolvedVoice = resolvePreferredVoice(voiceId)
        val totalSegments = segments.size
        var completedSegments = 0
        val delegate = SpeechCompletionDelegate(
            onFinished = {
                runOnMainQueue {
                    completedSegments += 1
                    if (completedSegments >= totalSegments) {
                        finishSpeechIfCurrent(token)
                    }
                }
            },
            onCancelled = {
                runOnMainQueue {
                    finishSpeechIfCurrent(token)
                }
            },
        )
        speechDelegate = delegate
        speechSynthesizer.delegate = delegate
        segments.forEachIndexed { index, segment ->
            val utterance = AVSpeechUtterance.speechUtteranceWithString(segment).apply {
                rate = AVSpeechUtteranceDefaultSpeechRate * AudioCueSpeech.VOICE_SPEECH_RATE
                voice = resolvedVoice
                if (index < segments.lastIndex) {
                    postUtteranceDelay = TTS_SEGMENT_PAUSE_SECONDS
                }
            }
            speechSynthesizer.speakUtterance(utterance)
        }
    }

    private fun resolvePreferredVoice(voiceId: String?): AVSpeechSynthesisVoice? {
        val normalizedVoiceId = voiceId?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedVoiceId != null) {
            AVSpeechSynthesisVoice.voiceWithIdentifier(normalizedVoiceId)?.let { return it }
        }

        val activeLanguageTag = preferredLanguageTag ?: AVSpeechSynthesisVoice.currentLanguageCode()
        val primaryLanguage = activeLanguageTag
            .substringBefore('-')
            .substringBefore('_')
            .ifBlank { NSLocale.currentLocale.languageCode }

        val naturalVoices = AVSpeechSynthesisVoice.speechVoices()
            .filterIsInstance<AVSpeechSynthesisVoice>()
            .filterNot { isNoveltyOrRoboticVoice(it) }

        if (primaryLanguage.equals("en", ignoreCase = true)) {
            val evanPreferred = naturalVoices
                .filter {
                    it.language.startsWith(primaryLanguage, ignoreCase = true) &&
                        it.name.equals(PREFERRED_DEFAULT_VOICE_NAME, ignoreCase = true) &&
                        it.quality >= AVSpeechSynthesisVoiceQualityEnhanced
                }
                .maxByOrNull { it.quality }
            if (evanPreferred != null) return evanPreferred
        }

        val voiceQualityComparator = compareBy<AVSpeechSynthesisVoice> { it.quality }
            .thenBy { it.identifier.contains("siri", ignoreCase = true) }

        val exactLocalePreferred = naturalVoices
            .filter {
                it.language.equals(activeLanguageTag, ignoreCase = true) &&
                    (it.quality >= AVSpeechSynthesisVoiceQualityEnhanced ||
                        it.identifier.contains("siri", ignoreCase = true))
            }
            .maxWithOrNull(voiceQualityComparator)
        if (exactLocalePreferred != null) return exactLocalePreferred

        val sameLanguagePreferred = naturalVoices
            .filter {
                it.language.startsWith(primaryLanguage, ignoreCase = true) &&
                    (it.quality >= AVSpeechSynthesisVoiceQualityEnhanced ||
                        it.identifier.contains("siri", ignoreCase = true))
            }
            .maxWithOrNull(voiceQualityComparator)
        if (sameLanguagePreferred != null) return sameLanguagePreferred

        val preferredRegions = preferredRegionTagsFor(primaryLanguage)
        val sameLanguageFallback = naturalVoices
            .filter { it.language.startsWith(primaryLanguage, ignoreCase = true) }
            .sortedWith(
                compareByDescending<AVSpeechSynthesisVoice> { voice ->
                    voice.language.equals(activeLanguageTag, ignoreCase = true)
                }.thenBy { voice ->
                    val index = preferredRegions.indexOfFirst { it.equals(voice.language, ignoreCase = true) }
                    if (index >= 0) index else Int.MAX_VALUE
                }.thenByDescending { it.quality },
            )
            .firstOrNull()
        if (sameLanguageFallback != null) return sameLanguageFallback

        for (regionTag in preferredRegions) {
            AVSpeechSynthesisVoice.voiceWithLanguage(regionTag)?.let { return it }
        }

        return AVSpeechSynthesisVoice.voiceWithLanguage(activeLanguageTag)
            ?: AVSpeechSynthesisVoice.voiceWithLanguage(primaryLanguage)
    }

    private fun preferredRegionTagsFor(primaryLanguage: String): List<String> =
        when (primaryLanguage.lowercase()) {
            "es" -> listOf("es-MX", "es-419", "es-US", "es-ES")
            "en" -> listOf("en-US", "en-GB")
            else -> emptyList()
        }

    private fun isSiriVoice(voice: AVSpeechSynthesisVoice): Boolean =
        voice.identifier.contains("siri", ignoreCase = true) ||
            voice.name.contains("siri", ignoreCase = true)

    private fun isNoveltyOrRoboticVoice(voice: AVSpeechSynthesisVoice): Boolean {
        val normalizedId = voice.identifier.lowercase()
        return normalizedId.contains("eloquence") ||
            normalizedId.contains("novelty") ||
            normalizedId.startsWith("com.apple.speech.synthesis.voice.")
    }

    private fun finishSpeechIfCurrent(token: Long) {
        if (speechGeneration != token) return
        isSpeechActive = false
        speechSynthesizer.delegate = null
        speechDelegate = null
        restoreAudioSessionIfIdle()
    }

    private fun restoreAudioSessionIfIdle() {
        if (!isSpeechActive) {
            setAmbientDucked(ducked = false)
        }
        if (isChimeActive || isSpeechActive) return
        if (isAmbientRequested && ambientPlayer != null) {
            configureAmbientSession()
        } else {
            deactivateAudioSession()
        }
    }

    private fun setAmbientDucked(ducked: Boolean) {
        val player = ambientPlayer ?: return
        val targetVolume = if (ducked) AMBIENT_DUCKED_GAIN else AMBIENT_NORMAL_GAIN
        val fadeSeconds = if (ducked) AMBIENT_DUCK_FADE_SECONDS else AMBIENT_RESTORE_FADE_SECONDS
        player.setVolume(targetVolume, fadeDuration = fadeSeconds)
    }

    private fun stopAmbientPlayer() {
        ambientPlayer?.let { player ->
            if (player.playing) {
                player.stop()
            }
        }
        ambientPlayer = null
    }

    private fun createPlayerForBundledAsset(normalizedKey: String): AVAudioPlayer? {
        val assetUrl = resolveBundledAudioUrl(normalizedKey) ?: return null
        return AVAudioPlayer(contentsOfURL = assetUrl, error = null)
    }

    private fun resolveBundledAudioUrl(normalizedKey: String): NSURL? {
        val bundle = NSBundle.mainBundle
        for (extension in SUPPORTED_AUDIO_EXTENSIONS) {
            val subDirectoryUrl = bundle.URLForResource(
                name = normalizedKey,
                withExtension = extension,
                subdirectory = AUDIO_BUNDLE_DIRECTORY,
            )
            if (subDirectoryUrl != null) return subDirectoryUrl

            val rootUrl = bundle.URLForResource(
                name = normalizedKey,
                withExtension = extension,
            )
            if (rootUrl != null) return rootUrl
        }
        return null
    }

    private fun createPlayerForSynthesizedCue(normalizedKey: String): AVAudioPlayer? {
        val wavBytes = AudioCueSynthesizer.synthesizeWavBytes(normalizedKey)
        if (wavBytes.isEmpty()) return null

        val wavData = wavBytes.usePinned { pinned ->
            NSData.dataWithBytes(
                bytes = pinned.addressOf(0),
                length = wavBytes.size.toULong(),
            )
        }
        return AVAudioPlayer(data = wavData, error = null)
    }

    private fun configureAmbientSession() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(
            category = AVAudioSessionCategoryPlayback,
            withOptions = AVAudioSessionCategoryOptionMixWithOthers,
            error = null,
        )
        session.setActive(active = true, error = null)
    }

    private fun configureAndActivateDuckingSession() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(
            category = AVAudioSessionCategoryPlayback,
            withOptions = AVAudioSessionCategoryOptionMixWithOthers or AVAudioSessionCategoryOptionDuckOthers,
            error = null,
        )
        session.setActive(active = true, error = null)
    }

    private fun deactivateAudioSession() {
        AVAudioSession.sharedInstance().setActive(
            active = false,
            withOptions = AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation,
            error = null,
        )
    }

    private fun stopActiveChimeOnly() {
        activePlayer?.let { player ->
            player.delegate = null
            if (player.playing) {
                player.stop()
            }
        }
        activePlayer = null
        activeDelegate = null
        isChimeActive = false
    }

    private fun stopActiveSpeechOnly() {
        speechSynthesizer.delegate = null
        speechDelegate = null
        if (speechSynthesizer.speaking) {
            speechSynthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        }
        isSpeechActive = false
    }

    private class PlaybackCompletionDelegate(
        private val onFinished: () -> Unit,
    ) : NSObject(), AVAudioPlayerDelegateProtocol {
        override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
            onFinished()
        }

        override fun audioPlayerDecodeErrorDidOccur(player: AVAudioPlayer, error: NSError?) {
            onFinished()
        }
    }

    private class SpeechCompletionDelegate(
        private val onFinished: () -> Unit,
        private val onCancelled: () -> Unit = onFinished,
    ) : NSObject(), AVSpeechSynthesizerDelegateProtocol {
        @ObjCSignatureOverride
        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didFinishSpeechUtterance: AVSpeechUtterance,
        ) {
            onFinished()
        }

        @ObjCSignatureOverride
        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didCancelSpeechUtterance: AVSpeechUtterance,
        ) {
            onCancelled()
        }
    }

    private data class PendingSpeech(
        val text: String,
        val voiceId: String?,
        val token: Long,
    )

    private companion object {
        const val AUDIO_BUNDLE_DIRECTORY = "audio"
        const val PREFERRED_DEFAULT_VOICE_NAME = "Evan"
        const val DEFAULT_CHIME_DURATION_SECONDS = 0.48
        const val CHIME_COMPLETION_BUFFER_SECONDS = 0.06
        const val NANOSECONDS_PER_SECOND = 1_000_000_000L
        const val MIN_CHIME_FALLBACK_NANOSECONDS = 120_000_000L
        const val TTS_SEGMENT_PAUSE_SECONDS = 0.38
        const val AMBIENT_NORMAL_GAIN = 0.58f
        const val AMBIENT_DUCKED_GAIN = 0.16f
        const val AMBIENT_DUCK_FADE_SECONDS = 0.08
        const val AMBIENT_RESTORE_FADE_SECONDS = 0.30
        val SUPPORTED_AUDIO_EXTENSIONS = listOf("m4a", "wav", "mp3")
    }
}
