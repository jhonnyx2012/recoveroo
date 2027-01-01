package com.jhonnyb.recoveroo.presentation.shell

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.navigation.TopLevelDestination

@Immutable
data class ApplicationShellState(
    val isPreferencesLoaded: Boolean = false,
    val hasAcceptedDisclaimer: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val colorThemePreference: ColorThemePreference = ColorThemePreference.MEADOW,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val selectedDestination: TopLevelDestination = TopLevelDestination.TODAY,
    val isSafetyDialogVisible: Boolean = false,
)

sealed interface ApplicationShellIntent {
    data object AcceptDisclaimer : ApplicationShellIntent
    data class SelectTopLevelDestination(val destination: TopLevelDestination) : ApplicationShellIntent
    data object OpenSafetyDialog : ApplicationShellIntent
    data object DismissSafetyDialog : ApplicationShellIntent
    data class StartSession(val routineIdentifier: String) : ApplicationShellIntent
}

sealed interface ApplicationShellEffect {
    data object NavigateToTodayAfterOnboarding : ApplicationShellEffect
    data class NavigateToGuidedSession(val routineIdentifier: String) : ApplicationShellEffect
}
