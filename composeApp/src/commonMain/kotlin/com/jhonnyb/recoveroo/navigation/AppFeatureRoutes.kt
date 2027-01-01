package com.jhonnyb.recoveroo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jhonnyb.recoveroo.presentation.progress.ProgressEffect
import com.jhonnyb.recoveroo.presentation.progress.ProgressIntent
import com.jhonnyb.recoveroo.presentation.progress.ProgressViewModel
import com.jhonnyb.recoveroo.presentation.settings.SettingsEffect
import com.jhonnyb.recoveroo.presentation.settings.SettingsViewModel
import com.jhonnyb.recoveroo.presentation.today.TimeOfDayGreeting
import com.jhonnyb.recoveroo.ui.components.toSkyTimeOfDay
import com.jhonnyb.recoveroo.ui.screens.progress.ProgressScreen
import com.jhonnyb.recoveroo.ui.screens.settings.SettingsScreen
import com.jhonnyb.recoveroo.ui.screens.welcome.WelcomeDisclaimerScreen
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
internal fun WelcomeRoute(
    onAccept: () -> Unit,
) {
    val settingsViewModel: SettingsViewModel = koinViewModel()
    val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()
    val timeOfDay = remember {
        val currentHour = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
        TimeOfDayGreeting.fromLocalHour(currentHour).toSkyTimeOfDay()
    }
    WelcomeDisclaimerScreen(
        settingsState = settingsState,
        onSettingsIntent = settingsViewModel::onIntent,
        onAccept = onAccept,
        timeOfDay = timeOfDay,
    )
}

@Composable
internal fun SettingsRoute(
    scrollToTopTrigger: Int,
    onOpenSafetyNotice: () -> Unit,
) {
    val viewModel: SettingsViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SettingsEffect.OpenSafetyNotice -> onOpenSafetyNotice()
            }
        }
    }
    SettingsScreen(
        state = state,
        onIntent = viewModel::onIntent,
        scrollToTopTrigger = scrollToTopTrigger,
    )
}

@Composable
internal fun ProgressRoute(
    scrollToTopTrigger: Int,
    onGoToToday: () -> Unit,
) {
    val viewModel: ProgressViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(ProgressIntent.Refresh) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProgressEffect.NavigateToToday -> onGoToToday()
            }
        }
    }
    ProgressScreen(
        state = state,
        onIntent = viewModel::onIntent,
        scrollToTopTrigger = scrollToTopTrigger,
    )
}
