package com.jhonnyb.recoveroo.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.domain.service.AudioCueKeys
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.domain.service.AudioCueSpeech
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

class AndroidAudioCueService(
    private val context: Context,
) : AudioCueService {

    private val audioManager: AudioManager? =
        runCatching { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()

    private val mainHandler: Handler = Handler(Looper.getMainLooper())

    private val cueAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val speechAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val ambientAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private val playbackExecutor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "AppAudioCue").apply { isDaemon = true }
    }

    private val ambientExecutor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "AppAmbientControl").apply { isDaemon = true }
    }

    private val availableAudioAssetNames: Set<String> by lazy {
        runCatching {
            context.assets.list(AUDIO_ASSET_DIRECTORY)?.toSet().orEmpty()
        }.getOrDefault(emptySet())
    }

    private val playbackLock = Any()
    private val chimeGeneration = AtomicLong(0L)
    private val speechGeneration = AtomicLong(0L)
    private var activeAudioTrack: AudioTrack? = null
    private var activeMediaPlayer: MediaPlayer? = null
    private var activeFocusRequest: AudioFocusRequest? = null
    private var pendingChimeCleanupFuture: ScheduledFuture<*>? = null
    private var pendingSpeechTimeoutFuture: ScheduledFuture<*>? = null
    private var isChimeActive: Boolean = false
    private var isSpeechActive: Boolean = false

    private var ambientMediaPlayer: MediaPlayer? = null
    private var ambientStreamTrack: AudioTrack? = null
    private var ambientStreamThread: Thread? = null
    private val isAmbientStreamRunning = AtomicBoolean(false)
    private var isAmbientRequested: Boolean = false
    private val synthesizedAmbientPcm: ShortArray by lazy {
        AudioCueSynthesizer.synthesizeAmbientLoopPcm16()
    }

    private val ttsLock = Any()
    private var textToSpeech: TextToSpeech? = null
    private var ttsReadyDeferred: CompletableDeferred<Boolean>? = null
    private var isTtsInitialized: Boolean = false
    private var lastAppliedVoiceId: String? = VOICE_ID_UNSET
    @Volatile
    private var preferredLanguageTag: String? = null
    private val pendingSpeechCallbacks = mutableListOf<(Boolean) -> Unit>()

    init {
        // Pre-warm TTS on main looper and ambient PCM on its own low-priority thread so
        // playbackExecutor is never blocked when Session 1's opening voice cue fires.
        prewarmTextToSpeech()
        Thread(
            { synthesizedAmbientPcm },
            "AppAmbientPrewarm",
        ).apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY
            start()
        }
    }

    override fun playCue(
        cueKey: String,
        spokenText: String?,
        voiceId: String?,
    ) {
        val normalizedKey = cueKey.trim()
        val normalizedSpeech = spokenText?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedKey.isEmpty() && normalizedSpeech == null) return

        val chimeToken = if (normalizedKey.isNotEmpty()) chimeGeneration.incrementAndGet() else -1L
        val speechToken = if (normalizedSpeech != null) speechGeneration.incrementAndGet() else -1L

        playbackExecutor.execute {
            if (chimeToken != -1L && chimeGeneration.get() != chimeToken) return@execute
            if (speechToken != -1L && speechGeneration.get() != speechToken) return@execute

            if (normalizedKey.isNotEmpty()) {
                stopActiveChimeLocked()
            }
            if (normalizedSpeech != null) {
                stopActiveSpeechLocked()
            }

            synchronized(playbackLock) {
                if (normalizedKey.isNotEmpty()) isChimeActive = true
                if (normalizedSpeech != null) {
                    isSpeechActive = true
                    ensureTransientFocusLocked()
                }
                updateAmbientDuckingLocked()
            }

            val onChimeFinished: () -> Unit = {
                playbackExecutor.execute {
                    if (chimeToken != -1L && chimeGeneration.get() == chimeToken) {
                        releaseActiveChimePlayersLocked()
                        synchronized(playbackLock) {
                            isChimeActive = false
                        }
                    }
                    if (normalizedSpeech != null && speechGeneration.get() == speechToken) {
                        speakText(
                            text = normalizedSpeech,
                            voiceId = voiceId,
                            token = speechToken,
                        )
                    } else {
                        restoreAudioIfIdleLocked()
                    }
                }
            }

            if (normalizedKey.isEmpty()) {
                onChimeFinished()
                return@execute
            }

            val assetPath = resolveBundledAudioAssetPath(normalizedKey)
            val startedAsset = if (assetPath != null) {
                playBundledAsset(
                    assetPath = assetPath,
                    token = chimeToken,
                    onFinished = onChimeFinished,
                )
            } else {
                false
            }

            if (!startedAsset) {
                playSynthesizedChime(
                    cueKey = normalizedKey,
                    token = chimeToken,
                    onFinished = onChimeFinished,
                )
            }
        }
    }

    override fun previewVoice(
        voiceId: String?,
        sampleText: String,
    ) {
        val normalizedSpeech = sampleText.trim()
        if (normalizedSpeech.isEmpty()) return

        val speechToken = speechGeneration.incrementAndGet()
        playbackExecutor.execute {
            if (speechGeneration.get() != speechToken) return@execute
            stopActiveSpeechLocked()
            synchronized(playbackLock) {
                isSpeechActive = true
                ensureTransientFocusLocked()
                updateAmbientDuckingLocked()
            }
            speakText(
                text = normalizedSpeech,
                voiceId = voiceId,
                token = speechToken,
                forceApplyVoice = true,
            )
        }
    }

    override fun stopVoicePreview() {
        speechGeneration.incrementAndGet()
        playbackExecutor.execute {
            stopActiveSpeechLocked()
            restoreAudioIfIdleLocked()
        }
    }

    override fun setPreferredLanguageTag(languageTag: String?) {
        val normalized = languageTag?.trim()?.takeIf { it.isNotEmpty() }
        if (preferredLanguageTag == normalized) return
        preferredLanguageTag = normalized
        synchronized(ttsLock) {
            lastAppliedVoiceId = VOICE_ID_UNSET
        }
    }

    override suspend fun getAvailableVoices(): List<VoiceOption> {
        val ready = ensureTextToSpeechInitialized()
        if (!ready) return emptyList()

        return withContext(Dispatchers.Default) {
            val tts = synchronized(ttsLock) { textToSpeech } ?: return@withContext emptyList()
            val rawVoices = runCatching { tts.voices?.toList().orEmpty() }.getOrDefault(emptyList())
            if (rawVoices.isEmpty()) return@withContext emptyList()

            val currentLocale = resolveActiveLocale()
            val currentLanguage = currentLocale.language
            val currentLanguageTag = currentLocale.toLanguageTag()

            val languageVoices = rawVoices.filter { voice ->
                voice.locale?.language.equals(currentLanguage, ignoreCase = true)
            }
            if (languageVoices.isEmpty()) return@withContext emptyList()

            val offlineVoices = languageVoices.filter { !it.isNetworkConnectionRequired }
            val localCandidates = if (offlineVoices.isNotEmpty()) offlineVoices else languageVoices
            val highQualityVoices = localCandidates.filter { it.quality >= Voice.QUALITY_HIGH }
            val qualityFiltered = if (highQualityVoices.isNotEmpty()) highQualityVoices else localCandidates

            // Keep only the single highest-quality variant per logical voice.
            val bestPerVoice = qualityFiltered
                .groupBy { voiceDeduplicationKey(it) }
                .values
                .mapNotNull { group -> group.maxByOrNull { it.quality } }

            val sortedVoices = bestPerVoice
                .sortedWith(
                    compareByDescending<Voice> { it.quality }
                        .thenByDescending {
                            it.locale?.toLanguageTag().equals(currentLanguageTag, ignoreCase = true)
                        }
                        .thenBy { it.locale?.toLanguageTag().orEmpty() }
                        .thenBy { it.name },
                )

            val localeVoiceCounters = mutableMapOf<String, Int>()
            sortedVoices.map { voice ->
                val localeTag = voice.locale?.toLanguageTag().orEmpty()
                val voiceNumber = (localeVoiceCounters[localeTag] ?: 0) + 1
                localeVoiceCounters[localeTag] = voiceNumber
                VoiceOption(
                    id = voice.name,
                    displayName = formatVoiceDisplayName(voice, voiceNumber),
                    localeTag = localeTag,
                    isEnhancedQuality = voice.quality >= Voice.QUALITY_HIGH,
                )
            }
        }
    }

    private fun voiceDeduplicationKey(voice: Voice): String {
        val normalizedLocale = voice.locale?.toLanguageTag().orEmpty().lowercase(Locale.ROOT)
        val normalizedBaseName = voice.name
            .lowercase(Locale.ROOT)
            .replace(Regex("-(local|network)$"), "")
        return "$normalizedLocale|$normalizedBaseName"
    }

    override fun setAmbientPlaybackEnabled(enabled: Boolean) {
        ambientExecutor.execute {
            synchronized(playbackLock) {
                val isCurrentlyPlaying = ambientMediaPlayer != null || isAmbientStreamRunning.get()
                if (isAmbientRequested == enabled && (isCurrentlyPlaying || !enabled)) {
                    return@execute
                }
                isAmbientRequested = enabled
                if (!enabled) {
                    stopAmbientPlaybackLocked()
                    return@execute
                }
            }
            startAmbientPlayback()
        }
    }

    override fun release() {
        chimeGeneration.incrementAndGet()
        speechGeneration.incrementAndGet()
        playbackExecutor.execute {
            synchronized(playbackLock) {
                isAmbientRequested = false
                stopActiveChimeLocked()
                stopActiveSpeechLocked()
                stopAmbientPlaybackLocked()
                abandonFocusLocked()
            }
        }
    }

    private fun startAmbientPlayback() {
        val assetPath = resolveBundledAudioAssetPath(AudioCueKeys.AMBIENT_CALM)
        if (assetPath != null && startBundledAmbientLoop(assetPath)) {
            return
        }
        startSynthesizedAmbientLoop()
    }

    private fun startBundledAmbientLoop(assetPath: String): Boolean = runCatching {
        val gain = currentAmbientGainLocked()
        val player = MediaPlayer().apply {
            setAudioAttributes(ambientAudioAttributes)
            context.assets.openFd(assetPath).use { descriptor ->
                setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
            }
            isLooping = true
            setVolume(gain, gain)
            prepare()
        }

        synchronized(playbackLock) {
            if (!isAmbientRequested) {
                player.release()
                return true
            }
            stopAmbientPlaybackLocked()
            ambientMediaPlayer = player
        }
        player.start()
        true
    }.onFailure { error ->
        Log.w(LOG_TAG, "Failed to start bundled ambient asset $assetPath; falling back to Soft Stone", error)
    }.getOrDefault(false)

    private fun startSynthesizedAmbientLoop() {
        val pcmSamples = synthesizedAmbientPcm
        if (pcmSamples.isEmpty()) return

        runCatching {
            val minBufferBytes = AudioTrack.getMinBufferSize(
                AudioCueSynthesizer.SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(DEFAULT_MIN_BUFFER_BYTES)
            val streamBufferBytes = maxOf(minBufferBytes * 2, AMBIENT_STREAM_CHUNK_SAMPLES * Short.SIZE_BYTES * 2)

            val track = AudioTrack.Builder()
                .setAudioAttributes(ambientAudioAttributes)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(AudioCueSynthesizer.SAMPLE_RATE_HZ)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(streamBufferBytes)
                .build()

            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                Log.w(LOG_TAG, "Streaming ambient AudioTrack failed to initialize")
                return
            }

            synchronized(playbackLock) {
                if (!isAmbientRequested) {
                    track.release()
                    return
                }
                stopAmbientPlaybackLocked()
                ambientStreamTrack = track
                track.setVolume(currentAmbientGainLocked())
                isAmbientStreamRunning.set(true)
            }

            track.play()
            val worker = Thread(
                {
                    var offset = 0
                    while (isAmbientStreamRunning.get()) {
                        val remaining = pcmSamples.size - offset
                        val chunkSize = minOf(AMBIENT_STREAM_CHUNK_SAMPLES, remaining)
                        val written = runCatching {
                            track.write(pcmSamples, offset, chunkSize, AudioTrack.WRITE_BLOCKING)
                        }.getOrDefault(-1)
                        if (written <= 0) break
                        offset += written
                        if (offset >= pcmSamples.size) {
                            offset = 0
                        }
                    }
                },
                "AppAmbientStream",
            ).apply {
                isDaemon = true
                start()
            }

            synchronized(playbackLock) {
                ambientStreamThread = worker
            }
        }.onFailure { error ->
            Log.w(LOG_TAG, "Failed to start gapless Soft Stone ambient loop", error)
        }
    }

    private fun stopAmbientPlaybackLocked() {
        ambientMediaPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
        ambientMediaPlayer = null

        isAmbientStreamRunning.set(false)
        ambientStreamTrack?.let { track ->
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                    track.stop()
                }
                track.release()
            }
        }
        ambientStreamTrack = null
        ambientStreamThread?.interrupt()
        ambientStreamThread = null
    }

    private fun updateAmbientDuckingLocked() {
        val gain = currentAmbientGainLocked()
        ambientMediaPlayer?.let { player ->
            runCatching { player.setVolume(gain, gain) }
        }
        ambientStreamTrack?.let { track ->
            runCatching { track.setVolume(gain) }
        }
    }

    private fun currentAmbientGainLocked(): Float =
        if (isSpeechActive) AMBIENT_DUCKED_GAIN else AMBIENT_NORMAL_GAIN

    private fun speakText(
        text: String,
        voiceId: String?,
        token: Long,
        forceApplyVoice: Boolean = false,
    ) {
        val isReadyNow = synchronized(ttsLock) { isTtsInitialized && textToSpeech != null }
        if (isReadyNow) {
            performSpeak(text = text, voiceId = voiceId, token = token, forceApplyVoice = forceApplyVoice)
            return
        }

        enqueueWhenTtsReady { succeeded ->
            playbackExecutor.execute {
                if (speechGeneration.get() != token) return@execute
                if (!succeeded) {
                    finishSpeechIfCurrent(token)
                    return@execute
                }
                performSpeak(text = text, voiceId = voiceId, token = token, forceApplyVoice = forceApplyVoice)
            }
        }
    }

    private fun performSpeak(
        text: String,
        voiceId: String?,
        token: Long,
        forceApplyVoice: Boolean = false,
    ) {
        val tts = synchronized(ttsLock) { textToSpeech }
        if (tts == null || !isTtsInitialized) {
            finishSpeechIfCurrent(token)
            return
        }

        runCatching {
            tts.setAudioAttributes(speechAudioAttributes)
            tts.setSpeechRate(AudioCueSpeech.VOICE_SPEECH_RATE)
            synchronized(ttsLock) {
                applyVoice(tts, voiceId, forceApply = forceApplyVoice)
            }

            val segments = text
                .split('\n')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            if (segments.isEmpty()) {
                finishSpeechIfCurrent(token)
                return
            }

            val finalUtteranceId = "$UTTERANCE_PREFIX$token"
            synchronized(playbackLock) {
                if (speechGeneration.get() != token) return
                pendingSpeechTimeoutFuture?.cancel(false)
                pendingSpeechTimeoutFuture = playbackExecutor.schedule(
                    { finishSpeechIfCurrent(token) },
                    TTS_SAFETY_TIMEOUT_MILLISECONDS,
                    TimeUnit.MILLISECONDS,
                )
            }

            var speakStatus = TextToSpeech.SUCCESS
            segments.forEachIndexed { index, segment ->
                val isFirst = index == 0
                val isLast = index == segments.lastIndex
                val queueMode = if (isFirst) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val segmentUtteranceId = if (isLast) finalUtteranceId else "${UTTERANCE_SEGMENT_PREFIX}${token}_$index"
                speakStatus = tts.speak(segment, queueMode, null, segmentUtteranceId)
                if (speakStatus != TextToSpeech.SUCCESS) return@forEachIndexed
                if (!isLast) {
                    tts.playSilentUtterance(
                        TTS_SEGMENT_PAUSE_MILLISECONDS,
                        TextToSpeech.QUEUE_ADD,
                        "${UTTERANCE_PAUSE_PREFIX}${token}_$index",
                    )
                }
            }
            if (speakStatus != TextToSpeech.SUCCESS) {
                Log.w(LOG_TAG, "TextToSpeech.speak returned status=$speakStatus")
                finishSpeechIfCurrent(token)
            }
        }.onFailure { error ->
            Log.w(LOG_TAG, "Failed to speak TTS cue", error)
            finishSpeechIfCurrent(token)
        }
    }

    private fun applyVoice(
        tts: TextToSpeech,
        voiceId: String?,
        forceApply: Boolean = false,
    ) {
        val normalizedId = voiceId?.trim()?.takeIf { it.isNotEmpty() }
        if (!forceApply && normalizedId == lastAppliedVoiceId) return

        if (normalizedId != null) {
            val matchedVoice = runCatching {
                tts.voices?.firstOrNull { it.name == normalizedId }
            }.getOrNull()
            if (matchedVoice != null) {
                val status = runCatching { tts.setVoice(matchedVoice) }.getOrDefault(TextToSpeech.ERROR)
                if (status == TextToSpeech.SUCCESS) {
                    lastAppliedVoiceId = normalizedId
                    return
                }
            }
        }
        runCatching {
            val activeLocale = resolveActiveLocale()
            val defaultVoice = tts.defaultVoice
            if (defaultVoice != null &&
                defaultVoice.locale?.language.equals(activeLocale.language, ignoreCase = true) &&
                tts.setVoice(defaultVoice) == TextToSpeech.SUCCESS
            ) {
                lastAppliedVoiceId = null
                return
            }
            val candidateLocales = buildList {
                add(activeLocale)
                if (activeLocale.language.equals("es", ignoreCase = true)) {
                    add(Locale.forLanguageTag("es-MX"))
                    add(Locale.forLanguageTag("es-ES"))
                }
                add(Locale.US)
            }
            for (candidate in candidateLocales) {
                val result = tts.setLanguage(candidate)
                if (result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    val matchingDefault = tts.voices?.firstOrNull { voice ->
                        !voice.isNetworkConnectionRequired &&
                            voice.locale?.language.equals(candidate.language, ignoreCase = true)
                    }
                    if (matchingDefault != null) {
                        tts.setVoice(matchingDefault)
                    }
                    break
                }
            }
            lastAppliedVoiceId = null
        }
    }

    private fun prewarmTextToSpeech() {
        synchronized(ttsLock) {
            if (ttsReadyDeferred != null) return
            ttsReadyDeferred = CompletableDeferred()
        }
        mainHandler.post {
            initTextToSpeechOnMainThread()
        }
    }

    private suspend fun ensureTextToSpeechInitialized(): Boolean {
        val deferred = synchronized(ttsLock) {
            if (isTtsInitialized && textToSpeech != null) {
                return true
            }
            ttsReadyDeferred ?: CompletableDeferred<Boolean>().also { created ->
                ttsReadyDeferred = created
                mainHandler.post { initTextToSpeechOnMainThread() }
            }
        }
        return withTimeoutOrNull(TTS_INIT_TIMEOUT_MILLISECONDS) { deferred.await() } ?: false
    }

    private fun enqueueWhenTtsReady(callback: (Boolean) -> Unit) {
        val immediateResult: Boolean? = synchronized(ttsLock) {
            if (isTtsInitialized && textToSpeech != null) {
                true
            } else {
                pendingSpeechCallbacks += callback
                if (ttsReadyDeferred == null) {
                    ttsReadyDeferred = CompletableDeferred()
                    mainHandler.post { initTextToSpeechOnMainThread() }
                }
                null
            }
        }
        if (immediateResult != null) {
            callback(immediateResult)
        }
    }

    private fun initTextToSpeechOnMainThread() {
        runCatching {
            val engine = TextToSpeech(context.applicationContext) { status ->
                val succeeded = status == TextToSpeech.SUCCESS
                if (!succeeded) {
                    Log.w(LOG_TAG, "Android TextToSpeech init failed with status=$status")
                }
                val callbacksToRun: List<(Boolean) -> Unit>
                val deferredToComplete: CompletableDeferred<Boolean>?
                synchronized(ttsLock) {
                    isTtsInitialized = succeeded
                    if (succeeded) {
                        textToSpeech?.setOnUtteranceProgressListener(
                            object : UtteranceProgressListener() {
                                override fun onStart(utteranceId: String?) = Unit

                                override fun onDone(utteranceId: String?) {
                                    handleUtteranceEnded(utteranceId)
                                }

                                @Deprecated("Deprecated in Android API")
                                override fun onError(utteranceId: String?) {
                                    Log.w(LOG_TAG, "TTS utterance error id=$utteranceId")
                                    handleUtteranceEnded(utteranceId)
                                }

                                override fun onError(utteranceId: String?, errorCode: Int) {
                                    Log.w(LOG_TAG, "TTS utterance error id=$utteranceId code=$errorCode")
                                    handleUtteranceEnded(utteranceId)
                                }

                                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                                    handleUtteranceEnded(utteranceId)
                                }
                            },
                        )
                        // Configure default language & warm up the neural TTS model silently at startup.
                        textToSpeech?.let { readyEngine ->
                            runCatching {
                                readyEngine.setAudioAttributes(speechAudioAttributes)
                                readyEngine.setSpeechRate(AudioCueSpeech.VOICE_SPEECH_RATE)
                                applyVoice(readyEngine, voiceId = null)
                                readyEngine.playSilentUtterance(1L, TextToSpeech.QUEUE_ADD, WARMUP_UTTERANCE_ID)
                            }
                        }
                    }
                    callbacksToRun = pendingSpeechCallbacks.toList()
                    pendingSpeechCallbacks.clear()
                    deferredToComplete = ttsReadyDeferred
                }
                deferredToComplete?.complete(succeeded)
                callbacksToRun.forEach { it(succeeded) }
            }
            synchronized(ttsLock) {
                textToSpeech = engine
            }
        }.onFailure { error ->
            Log.w(LOG_TAG, "Failed to construct Android TextToSpeech", error)
            val callbacksToRun: List<(Boolean) -> Unit>
            val deferredToComplete: CompletableDeferred<Boolean>?
            synchronized(ttsLock) {
                isTtsInitialized = false
                callbacksToRun = pendingSpeechCallbacks.toList()
                pendingSpeechCallbacks.clear()
                deferredToComplete = ttsReadyDeferred
            }
            deferredToComplete?.complete(false)
            callbacksToRun.forEach { it(false) }
        }
    }

    private fun handleUtteranceEnded(utteranceId: String?) {
        val token = utteranceId
            ?.removePrefix(UTTERANCE_PREFIX)
            ?.toLongOrNull()
            ?: return
        finishSpeechIfCurrent(token)
    }

    private fun finishSpeechIfCurrent(token: Long) {
        playbackExecutor.execute {
            if (speechGeneration.get() != token) return@execute
            synchronized(playbackLock) {
                pendingSpeechTimeoutFuture?.cancel(false)
                pendingSpeechTimeoutFuture = null
                isSpeechActive = false
            }
            restoreAudioIfIdleLocked()
        }
    }

    private fun formatVoiceDisplayName(
        voice: Voice,
        localeVoiceNumber: Int,
    ): String {
        val locale = voice.locale
        val displayLocale = resolveActiveLocale()
        val languageName = locale?.getDisplayLanguage(displayLocale).orEmpty()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(displayLocale) else it.toString() }
        val countryName = locale?.getDisplayCountry(displayLocale).orEmpty()
        val extractedNickname = extractHumanVoiceNickname(voice.name)
        val voiceWord = if (displayLocale.language.equals("es", ignoreCase = true)) "Voz" else "Voice"
        val voiceLabel = extractedNickname ?: "$voiceWord $localeVoiceNumber"
        return when {
            extractedNickname != null && countryName.isNotEmpty() -> "$extractedNickname · $countryName"
            languageName.isNotEmpty() && countryName.isNotEmpty() -> "$languageName ($countryName) · $voiceLabel"
            languageName.isNotEmpty() -> "$languageName · $voiceLabel"
            else -> voiceLabel
        }
    }

    private fun extractHumanVoiceNickname(rawVoiceName: String): String? {
        val stripped = rawVoiceName
            .replace(Regex("-(local|network)$", RegexOption.IGNORE_CASE), "")
            .substringBefore('#')
        val candidate = stripped.substringAfterLast('-').trim()
        // Google TTS uses 3-letter opaque codes (e.g. tpf, sfg, iob) or numeric codes (SMTl01).
        val looksLikeHumanName = candidate.length >= 4 &&
            candidate.all { it.isLetter() } &&
            candidate.any { it.lowercaseChar() in "aeiouy" }
        if (!looksLikeHumanName) return null
        val displayLocale = resolveActiveLocale()
        return candidate.lowercase(displayLocale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(displayLocale) else it.toString() }
    }

    private fun resolveActiveLocale(): Locale =
        preferredLanguageTag?.let { Locale.forLanguageTag(it) } ?: Locale.getDefault()

    private fun resolveBundledAudioAssetPath(normalizedKey: String): String? {
        for (extension in SUPPORTED_AUDIO_EXTENSIONS) {
            val fileName = "$normalizedKey.$extension"
            if (fileName in availableAudioAssetNames) {
                return "$AUDIO_ASSET_DIRECTORY/$fileName"
            }
        }
        return null
    }

    private fun playBundledAsset(
        assetPath: String,
        token: Long,
        onFinished: () -> Unit,
    ): Boolean = runCatching {
        val mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(cueAudioAttributes)
            context.assets.openFd(assetPath).use { descriptor ->
                setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
            }
            setOnCompletionListener { onFinished() }
            setOnErrorListener { _, _, _ ->
                onFinished()
                true
            }
            prepare()
        }

        synchronized(playbackLock) {
            if (chimeGeneration.get() != token) {
                mediaPlayer.release()
                return true
            }
            activeMediaPlayer = mediaPlayer
        }
        mediaPlayer.start()
        true
    }.onFailure { error ->
        Log.w(LOG_TAG, "Failed to play bundled audio asset $assetPath; falling back to chime", error)
    }.getOrDefault(false)

    private fun playSynthesizedChime(
        cueKey: String,
        token: Long,
        onFinished: () -> Unit,
    ) {
        val pcmSamples = AudioCueSynthesizer.synthesizePcm16(cueKey)
        if (pcmSamples.isEmpty()) {
            onFinished()
            return
        }

        val minBufferSize = AudioTrack.getMinBufferSize(
            AudioCueSynthesizer.SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(DEFAULT_MIN_BUFFER_BYTES)
        val pcmByteLength = pcmSamples.size * Short.SIZE_BYTES
        val bufferSizeBytes = maxOf(minBufferSize, pcmByteLength)
        val durationMilliseconds = ((pcmSamples.size * 1_000L) / AudioCueSynthesizer.SAMPLE_RATE_HZ)
            .coerceAtLeast(100L)

        runCatching {
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(cueAudioAttributes)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(AudioCueSynthesizer.SAMPLE_RATE_HZ)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(bufferSizeBytes)
                .build()

            if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
                audioTrack.release()
                Log.w(LOG_TAG, "AudioTrack failed to initialize for cue=$cueKey")
                onFinished()
                return
            }

            synchronized(playbackLock) {
                if (chimeGeneration.get() != token) {
                    audioTrack.release()
                    return
                }
                activeAudioTrack = audioTrack
            }

            audioTrack.play()
            audioTrack.write(pcmSamples, 0, pcmSamples.size, AudioTrack.WRITE_BLOCKING)

            synchronized(playbackLock) {
                if (chimeGeneration.get() != token) {
                    return
                }
                pendingChimeCleanupFuture = playbackExecutor.schedule(
                    { onFinished() },
                    durationMilliseconds + CHIME_CLEANUP_BUFFER_MILLISECONDS,
                    TimeUnit.MILLISECONDS,
                )
            }
        }.onFailure { error ->
            Log.w(LOG_TAG, "Failed to play synthesized chime for cue=$cueKey", error)
            onFinished()
        }
    }

    private fun releaseActiveChimePlayersLocked() {
        synchronized(playbackLock) {
            activeMediaPlayer?.let { player ->
                runCatching {
                    if (player.isPlaying) player.stop()
                    player.release()
                }
            }
            activeMediaPlayer = null

            activeAudioTrack?.let { track ->
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                    track.release()
                }
            }
            activeAudioTrack = null
        }
    }

    private fun stopActiveChimeLocked() {
        synchronized(playbackLock) {
            pendingChimeCleanupFuture?.cancel(false)
            pendingChimeCleanupFuture = null
            isChimeActive = false
            releaseActiveChimePlayersLocked()
        }
    }

    private fun stopActiveSpeechLocked() {
        synchronized(playbackLock) {
            pendingSpeechTimeoutFuture?.cancel(false)
            pendingSpeechTimeoutFuture = null
            isSpeechActive = false
        }
        synchronized(ttsLock) {
            if (isTtsInitialized) {
                runCatching { textToSpeech?.stop() }
            }
        }
    }

    private fun restoreAudioIfIdleLocked() {
        synchronized(playbackLock) {
            updateAmbientDuckingLocked()
            if (!isSpeechActive) {
                abandonFocusLocked()
            }
        }
    }

    private fun ensureTransientFocusLocked() {
        if (activeFocusRequest != null) return
        val manager = audioManager ?: return
        activeFocusRequest = runCatching {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(cueAudioAttributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { }
                .build()
            manager.requestAudioFocus(request)
            request
        }.getOrNull()
    }

    private fun abandonFocusLocked() {
        val manager = audioManager ?: return
        val request = activeFocusRequest ?: return
        activeFocusRequest = null
        runCatching {
            manager.abandonAudioFocusRequest(request)
        }
    }

    private companion object {
        const val LOG_TAG = "AppAudioCue"
        const val AUDIO_ASSET_DIRECTORY = "audio"
        const val UTTERANCE_PREFIX = "app-cue-"
        const val UTTERANCE_SEGMENT_PREFIX = "app-cue-seg-"
        const val UTTERANCE_PAUSE_PREFIX = "app-cue-pause-"
        const val WARMUP_UTTERANCE_ID = "app-tts-warmup"
        const val VOICE_ID_UNSET = "__unset__"
        const val DEFAULT_MIN_BUFFER_BYTES = 4_096
        const val AMBIENT_STREAM_CHUNK_SAMPLES = 4_096
        const val CHIME_CLEANUP_BUFFER_MILLISECONDS = 280L
        const val TTS_SEGMENT_PAUSE_MILLISECONDS = 380L
        const val TTS_INIT_TIMEOUT_MILLISECONDS = 3_000L
        const val TTS_SAFETY_TIMEOUT_MILLISECONDS = 12_000L
        const val AMBIENT_NORMAL_GAIN = 0.58f
        const val AMBIENT_DUCKED_GAIN = 0.16f
        val SUPPORTED_AUDIO_EXTENSIONS = listOf("m4a", "wav", "mp3")
    }
}
