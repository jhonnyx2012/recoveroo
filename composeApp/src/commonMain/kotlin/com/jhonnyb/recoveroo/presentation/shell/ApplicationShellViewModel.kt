package com.jhonnyb.recoveroo.presentation.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ApplicationShellViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val exerciseCatalogRepository: ExerciseCatalogRepository,
    private val audioCueService: AudioCueService? = null,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val mutableState = MutableStateFlow(ApplicationShellState())
    val state: StateFlow<ApplicationShellState> = mutableState.asStateFlow()

    private val effectChannel = Channel<ApplicationShellEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<ApplicationShellEffect> = effectChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            exerciseCatalogRepository.seedCatalogIfNeeded()
        }
        viewModelScope.launch(backgroundDispatcher) {
            ExerciseChoreographyCatalog.warmUp()
        }
        viewModelScope.launch {
            userPreferencesRepository.preferences.collect { preferences ->
                audioCueService?.setPreferredLanguageTag(preferences.appLanguage.languageTag)
                mutableState.update { currentState ->
                    currentState.copy(
                        isPreferencesLoaded = true,
                        hasAcceptedDisclaimer = preferences.hasAcceptedDisclaimer,
                        themePreference = preferences.themePreference,
                        colorThemePreference = preferences.colorThemePreference,
                        appLanguage = preferences.appLanguage,
                    )
                }
            }
        }
    }

    fun onIntent(intent: ApplicationShellIntent) {
        when (intent) {
            ApplicationShellIntent.AcceptDisclaimer -> handleAcceptDisclaimer()
            is ApplicationShellIntent.SelectTopLevelDestination -> handleSelectDestination(intent)
            ApplicationShellIntent.OpenSafetyDialog -> setSafetyDialogVisible(visible = true)
            ApplicationShellIntent.DismissSafetyDialog -> setSafetyDialogVisible(visible = false)
            is ApplicationShellIntent.StartSession -> handleStartSession(intent.routineIdentifier)
        }
    }

    private fun handleAcceptDisclaimer() {
        mutableState.update { currentState ->
            currentState.copy(
                isPreferencesLoaded = true,
                hasAcceptedDisclaimer = true,
            )
        }
        viewModelScope.launch {
            userPreferencesRepository.recordDisclaimerAcceptance()
        }
        effectChannel.trySend(ApplicationShellEffect.NavigateToTodayAfterOnboarding)
    }

    private fun handleSelectDestination(intent: ApplicationShellIntent.SelectTopLevelDestination) {
        if (mutableState.value.selectedDestination == intent.destination) {
            return
        }
        mutableState.update { currentState ->
            currentState.copy(selectedDestination = intent.destination)
        }
    }

    private fun setSafetyDialogVisible(visible: Boolean) {
        mutableState.update { currentState ->
            currentState.copy(isSafetyDialogVisible = visible)
        }
    }

    private fun handleStartSession(routineIdentifier: String) {
        effectChannel.trySend(
            ApplicationShellEffect.NavigateToGuidedSession(routineIdentifier = routineIdentifier),
        )
    }
}
