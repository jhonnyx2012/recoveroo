package com.jhonnyb.recoveroo.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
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
            is SettingsIntent.SelectColorTheme -> handleSelectColorTheme(intent.colorThemePreference)
            is SettingsIntent.SelectAppLanguage -> handleSelectAppLanguage(intent.appLanguage)
            is SettingsIntent.SelectBackgroundAudioMode -> handleSelectBackgroundAudioMode(intent.backgroundAudioMode)
            SettingsIntent.OpenVoicePicker -> {
                mutableState.update { it.copy(isVoicePickerVisible = true) }
                loadAvailableVoices(showLoading = mutableState.value.availableVoices.isEmpty())
            }

            SettingsIntent.DismissVoicePicker -> {
                audioCueService.stopVoicePreview()
                mutableState.update { it.copy(isVoicePickerVisible = false) }
            }

            SettingsIntent.RefreshVoices -> {
                loadAvailableVoices(showLoading = false)
            }

            SettingsIntent.StopVoicePreview -> {
                audioCueService.stopVoicePreview()
            }

            is SettingsIntent.SelectVoice -> handleSelectVoice(intent.voiceId)
            is SettingsIntent.PreviewVoice -> handlePreviewVoice(intent.voiceId, intent.sampleText)
            is SettingsIntent.SelectAndPreviewVoice -> handleSelectAndPreviewVoice(
                voiceId = intent.voiceId,
                sampleText = intent.sampleText,
            )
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
                        colorThemePreference = preferences.colorThemePreference,
                        appLanguage = preferences.appLanguage,
                        backgroundAudioMode = preferences.backgroundAudioMode,
                        selectedVoiceId = preferences.selectedVoiceId,
                    )
                }
                if (languageChanged) {
                    lastLoadedVoicesLanguage = preferences.appLanguage
                    audioCueService.setPreferredLanguageTag(preferences.appLanguage.languageTag)
                    loadAvailableVoices()
                }
            }
        }
    }

    private fun loadAvailableVoices(showLoading: Boolean = true) {
        voiceLoadJob?.cancel()
        if (showLoading) {
            mutableState.update { it.copy(isLoadingVoices = true) }
        }
        voiceLoadJob = viewModelScope.launch {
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

    private fun handleSelectColorTheme(colorThemePreference: ColorThemePreference) {
        if (mutableState.value.colorThemePreference == colorThemePreference) return
        mutableState.update { it.copy(colorThemePreference = colorThemePreference) }
        viewModelScope.launch {
            userPreferencesRepository.updateColorThemePreference(colorThemePreference)
        }
    }

    private fun handleSelectAppLanguage(appLanguage: AppLanguage) {
        if (mutableState.value.appLanguage == appLanguage) return
        audioCueService.stopVoicePreview()
        lastLoadedVoicesLanguage = appLanguage
        audioCueService.setPreferredLanguageTag(appLanguage.languageTag)
        mutableState.update { it.copy(appLanguage = appLanguage) }
        viewModelScope.launch {
            userPreferencesRepository.updateAppLanguage(appLanguage)
        }
        loadAvailableVoices()
    }

    private fun handleSelectBackgroundAudioMode(backgroundAudioMode: BackgroundAudioMode) {
        if (mutableState.value.backgroundAudioMode == backgroundAudioMode) return
        mutableState.update { it.copy(backgroundAudioMode = backgroundAudioMode) }
        viewModelScope.launch {
            userPreferencesRepository.updateBackgroundAudioMode(backgroundAudioMode)
        }
    }

    private fun handleSelectVoice(voiceId: String?) {
        audioCueService.stopVoicePreview()
        val normalizedVoiceId = UserPreferences.normalizeVoiceId(voiceId)
        val activeLanguage = mutableState.value.appLanguage
        val hasChanged = mutableState.value.selectedVoiceId != normalizedVoiceId
        mutableState.update {
            it.copy(
                selectedVoiceId = normalizedVoiceId,
                isVoicePickerVisible = false,
            )
        }
        if (hasChanged) {
            viewModelScope.launch {
                userPreferencesRepository.updateSelectedVoiceId(
                    voiceId = normalizedVoiceId,
                    appLanguage = activeLanguage,
                )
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

    private fun handleSelectAndPreviewVoice(
        voiceId: String?,
        sampleText: String,
    ) {
        val normalizedVoiceId = UserPreferences.normalizeVoiceId(voiceId)
        val activeLanguage = mutableState.value.appLanguage
        val hasChanged = mutableState.value.selectedVoiceId != normalizedVoiceId
        mutableState.update { it.copy(selectedVoiceId = normalizedVoiceId) }
        if (hasChanged) {
            viewModelScope.launch {
                userPreferencesRepository.updateSelectedVoiceId(
                    voiceId = normalizedVoiceId,
                    appLanguage = activeLanguage,
                )
            }
        }
        handlePreviewVoice(voiceId = normalizedVoiceId, sampleText = sampleText)
    }

    override fun onCleared() {
        audioCueService.stopVoicePreview()
        super.onCleared()
    }
}
