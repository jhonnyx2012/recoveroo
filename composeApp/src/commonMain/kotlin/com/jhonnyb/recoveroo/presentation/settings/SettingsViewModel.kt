package com.jhonnyb.recoveroo.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import com.jhonnyb.recoveroo.domain.service.AudioCueService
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

    init {
        observePreferences()
        loadAvailableVoices()
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectTheme -> handleSelectTheme(intent.themePreference)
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
                mutableState.update { currentState ->
                    currentState.copy(
                        isLoaded = true,
                        themePreference = preferences.themePreference,
                        backgroundAudioMode = preferences.backgroundAudioMode,
                        selectedVoiceId = preferences.selectedVoiceId,
                    )
                }
            }
        }
    }

    private fun loadAvailableVoices() {
        viewModelScope.launch {
            val voices = runCatching { audioCueService.getAvailableVoices() }.getOrDefault(emptyList())
            mutableState.update { currentState ->
                currentState.copy(
                    availableVoices = voices,
                    isLoadingVoices = false,
                )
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
