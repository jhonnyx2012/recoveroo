package com.jhonnyb.recoveroo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.navigation.AppDestination
import com.jhonnyb.recoveroo.navigation.AppNavigationHost
import com.jhonnyb.recoveroo.platform.ProvideAppLocale
import com.jhonnyb.recoveroo.platform.SyncAppIconEffect
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellEffect
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellIntent
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellViewModel
import com.jhonnyb.recoveroo.ui.components.ColdBootSplashOverlay
import com.jhonnyb.recoveroo.ui.components.ColdBootSplashTracker
import com.jhonnyb.recoveroo.ui.dialogs.SafetyNoticeDialog
import com.jhonnyb.recoveroo.ui.theme.AppColorTheme
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

private const val COLD_BOOT_SPLASH_MINIMUM_DURATION_MS = 1_450L
private const val COLD_BOOT_SPLASH_FADE_OUT_MS = 300

@Composable
fun AppRoot() {
    val shellViewModel: ApplicationShellViewModel = koinViewModel()
    val shellState by shellViewModel.state.collectAsStateWithLifecycle()
    val isDarkTheme = when (shellState.themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val colorTheme = when (shellState.colorThemePreference) {
        ColorThemePreference.MEADOW -> AppColorTheme.MEADOW
        ColorThemePreference.TERRACOTTA -> AppColorTheme.TERRACOTTA
        ColorThemePreference.COASTAL -> AppColorTheme.COASTAL
        ColorThemePreference.LAVENDER -> AppColorTheme.LAVENDER
    }

    SyncAppIconEffect(
        colorThemePreference = shellState.colorThemePreference,
        isPreferencesLoaded = shellState.isPreferencesLoaded,
    )

    ProvideAppLocale(appLanguage = shellState.appLanguage) {
        AppTheme(
            darkTheme = isDarkTheme,
            colorTheme = colorTheme,
        ) {
            val navigationController = rememberNavController()
            val palette = LocalAppPalette.current

            ObserveShellEffects(
                shellViewModel = shellViewModel,
                navigationController = navigationController,
            )

            if (shellState.isSafetyDialogVisible) {
                SafetyNoticeDialog(
                    onDismiss = {
                        shellViewModel.onIntent(ApplicationShellIntent.DismissSafetyDialog)
                    },
                )
            }

            var isColdBootSplashVisible by remember {
                mutableStateOf(ColdBootSplashTracker.shouldShowColdBootSplash())
            }
            var hasMinimumSplashElapsed by remember {
                mutableStateOf(!isColdBootSplashVisible)
            }

            LaunchedEffect(isColdBootSplashVisible, shellState.isPreferencesLoaded) {
                if (isColdBootSplashVisible && shellState.isPreferencesLoaded && !hasMinimumSplashElapsed) {
                    delay(COLD_BOOT_SPLASH_MINIMUM_DURATION_MS)
                    hasMinimumSplashElapsed = true
                }
            }

            LaunchedEffect(shellState.isPreferencesLoaded, hasMinimumSplashElapsed) {
                if (isColdBootSplashVisible && shellState.isPreferencesLoaded && hasMinimumSplashElapsed) {
                    ColdBootSplashTracker.markCompleted()
                    isColdBootSplashVisible = false
                }
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = if (shellState.isPreferencesLoaded) palette.canvas else Color.Transparent,
            ) {
                ProvideAdaptiveWindowLayout {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (shellState.isPreferencesLoaded) {
                            AppNavigationHost(
                                navigationController = navigationController,
                                shellState = shellState,
                                onShellIntent = shellViewModel::onIntent,
                            )
                        }

                        AnimatedVisibility(
                            visible = isColdBootSplashVisible && shellState.isPreferencesLoaded,
                            enter = EnterTransition.None,
                            exit = fadeOut(animationSpec = tween(durationMillis = COLD_BOOT_SPLASH_FADE_OUT_MS)),
                        ) {
                            ColdBootSplashOverlay()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ObserveShellEffects(
    shellViewModel: ApplicationShellViewModel,
    navigationController: NavHostController,
) {
    LaunchedEffect(shellViewModel, navigationController) {
        shellViewModel.effects.collect { effect ->
            when (effect) {
                ApplicationShellEffect.NavigateToTodayAfterOnboarding -> {
                    navigationController.navigate(AppDestination.MainTabs) {
                        popUpTo(AppDestination.Welcome) { inclusive = true }
                    }
                }

                is ApplicationShellEffect.NavigateToGuidedSession -> {
                    navigationController.navigate(
                        AppDestination.GuidedSessionPlayer(
                            routineIdentifier = effect.routineIdentifier,
                        ),
                    )
                }
            }
        }
    }
}
