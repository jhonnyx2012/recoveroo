package com.jhonnyb.recoveroo.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val audioCueService: AudioCueService,
) : ViewModel() {

    private val mutableState = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = mutableState.asStateFlow()

    private val effectChannel = Channel<SettingsEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = effectChannel.receiveAsFlow()

    private var lastLoadedVoicesLanguage: AppLanguage? = null
    private var voiceLoadJob: Job? = null

    init {
        observePreferences()
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectTheme -> handleSelectTheme(intent.themePreference)
            is SettingsIntent.SelectAppLanguage -> handleSelectAppLanguage(intent.appLanguage)
            is SettingsIntent.SelectBackgroundAudioMode -> handleSelectBackgroundAudioMode(intent.backgroundAudioMode)
            SettingsIntent.OpenVoicePicker -> {
                mutableState.update { it.copy(isVoicePickerVisible = true) }
            }

            SettingsIntent.DismissVoicePicker -> {
                mutableState.update { it.copy(isVoicePickerVisible = false) }
            }

            is SettingsIntent.SelectVoice -> handleSelectVoice(intent.voiceId)
            is SettingsIntent.PreviewVoice -> handlePreviewVoice(intent.voiceId, intent.sampleText)
            SettingsIntent.OpenSafetyNotice -> {
                effectChannel.trySend(SettingsEffect.OpenSafetyNotice)
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            userPreferencesRepository.preferences.collect { preferences ->
                val languageChanged = lastLoadedVoicesLanguage != preferences.appLanguage
                mutableState.update { currentState ->
                    currentState.copy(
                        isLoaded = true,
                        themePreference = preferences.themePreference,
                        appLanguage = preferences.appLanguage,
                        backgroundAudioMode = preferences.backgroundAudioMode,
                        selectedVoiceId = preferences.selectedVoiceId,
                    )
                }
                if (languageChanged) {
                    lastLoadedVoicesLanguage = preferences.appLanguage
                    audioCueService.setPreferredLanguageTag(preferences.appLanguage.languageTag)
                    loadAvailableVoices(resetIncompatibleSelection = false)
                }
            }
        }
    }

    private fun loadAvailableVoices(resetIncompatibleSelection: Boolean) {
        voiceLoadJob?.cancel()
        mutableState.update { it.copy(isLoadingVoices = true) }
        voiceLoadJob = viewModelScope.launch {
            val voices = runCatching { audioCueService.getAvailableVoices() }.getOrDefault(emptyList())
            val currentVoiceId = mutableState.value.selectedVoiceId
            val shouldResetVoice = resetIncompatibleSelection &&
                currentVoiceId != null &&
                voices.none { it.id == currentVoiceId }
            mutableState.update { currentState ->
                currentState.copy(
                    availableVoices = voices,
                    isLoadingVoices = false,
                    selectedVoiceId = if (shouldResetVoice) null else currentState.selectedVoiceId,
                )
            }
            if (shouldResetVoice) {
                userPreferencesRepository.updateSelectedVoiceId(null)
            }
        }
    }

    private fun handleSelectTheme(themePreference: ThemePreference) {
        if (mutableState.value.themePreference == themePreference) return
        mutableState.update { it.copy(themePreference = themePreference) }
        viewModelScope.launch {
            userPreferencesRepository.updateThemePreference(themePreference)
        }
    }

    private fun handleSelectAppLanguage(appLanguage: AppLanguage) {
        if (mutableState.value.appLanguage == appLanguage) return
        lastLoadedVoicesLanguage = appLanguage
        audioCueService.setPreferredLanguageTag(appLanguage.languageTag)
        mutableState.update { it.copy(appLanguage = appLanguage) }
        viewModelScope.launch {
            userPreferencesRepository.updateAppLanguage(appLanguage)
        }
        loadAvailableVoices(resetIncompatibleSelection = true)
    }

    private fun handleSelectBackgroundAudioMode(backgroundAudioMode: BackgroundAudioMode) {
        if (mutableState.value.backgroundAudioMode == backgroundAudioMode) return
        mutableState.update { it.copy(backgroundAudioMode = backgroundAudioMode) }
        viewModelScope.launch {
            userPreferencesRepository.updateBackgroundAudioMode(backgroundAudioMode)
        }
    }

    private fun handleSelectVoice(voiceId: String?) {
        val normalizedVoiceId = UserPreferences.normalizeVoiceId(voiceId)
        val hasChanged = mutableState.value.selectedVoiceId != normalizedVoiceId
        mutableState.update {
            it.copy(
                selectedVoiceId = normalizedVoiceId,
                isVoicePickerVisible = false,
            )
        }
        if (hasChanged) {
            viewModelScope.launch {
                userPreferencesRepository.updateSelectedVoiceId(normalizedVoiceId)
            }
        }
    }

    private fun handlePreviewVoice(
        voiceId: String?,
        sampleText: String,
    ) {
        val trimmedSample = sampleText.trim()
        if (trimmedSample.isEmpty()) return
        audioCueService.previewVoice(
            voiceId = UserPreferences.normalizeVoiceId(voiceId),
            sampleText = trimmedSample,
        )
    }
}
