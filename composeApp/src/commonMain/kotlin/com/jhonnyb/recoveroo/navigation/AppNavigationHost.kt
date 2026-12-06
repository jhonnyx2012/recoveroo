package com.jhonnyb.recoveroo.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.get
import androidx.navigation.toRoute
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.jhonnyb.recoveroo.platform.KeepScreenAwakeEffect
import com.jhonnyb.recoveroo.platform.PreferLandscapeOrientationEffect
import com.jhonnyb.recoveroo.platform.SystemBackHandlerEffect
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInEffect
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInIntent
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInViewModel
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorEffect
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorIntent
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorViewModel
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerEffect
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerViewModel
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerEffect
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerIntent
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerViewModel
import com.jhonnyb.recoveroo.presentation.progress.ProgressEffect
import com.jhonnyb.recoveroo.presentation.progress.ProgressIntent
import com.jhonnyb.recoveroo.presentation.progress.ProgressViewModel
import com.jhonnyb.recoveroo.presentation.routines.RoutinesEffect
import com.jhonnyb.recoveroo.presentation.routines.RoutinesViewModel
import com.jhonnyb.recoveroo.presentation.settings.SettingsEffect
import com.jhonnyb.recoveroo.presentation.settings.SettingsViewModel
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellIntent
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellState
import com.jhonnyb.recoveroo.presentation.today.TodayEffect
import com.jhonnyb.recoveroo.presentation.today.TodayIntent
import com.jhonnyb.recoveroo.presentation.today.TodayViewModel
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.screens.checkin.PostSessionCheckInScreen
import com.jhonnyb.recoveroo.ui.screens.editor.RoutineEditorScreen
import com.jhonnyb.recoveroo.ui.screens.picker.ExerciseLibraryPickerScreen
import com.jhonnyb.recoveroo.ui.screens.player.GuidedSessionPlayerScreen
import com.jhonnyb.recoveroo.ui.screens.progress.ProgressScreen
import com.jhonnyb.recoveroo.ui.screens.routines.RoutinesScreen
import com.jhonnyb.recoveroo.ui.screens.settings.SettingsScreen
import com.jhonnyb.recoveroo.ui.screens.today.TodayHomeScreen
import com.jhonnyb.recoveroo.ui.screens.welcome.WelcomeDisclaimerScreen
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

const val SELECTED_EXERCISE_IDS_RESULT_KEY: String = "selected_exercise_ids_result"
private const val TAB_SLIDE_DURATION_MS = 280
private const val TAB_FADE_IN_DURATION_MS = 200
private const val TAB_FADE_OUT_DURATION_MS = 160
private const val MODAL_SLIDE_IN_DURATION_MS = 360
private const val MODAL_SLIDE_OUT_DURATION_MS = 300
private const val FADE_TRANSITION_DURATION_MS = 280
private val EmphasizedDecelerateEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val DarkTransitionBackdrop = Color(0xFF0A0F10)
private val LightTransitionBackdrop = Color(0xFFD5DDD8)

@Composable
fun AppNavigationHost(
    navigationController: NavHostController,
    shellState: ApplicationShellState,
    onShellIntent: (ApplicationShellIntent) -> Unit,
) {
    val palette = LocalAppPalette.current
    val transitionBackdrop = if (palette.isDark) DarkTransitionBackdrop else LightTransitionBackdrop
    val initialDestination = remember {
        if (shellState.hasAcceptedDisclaimer) {
            AppDestination.MainTabs
        } else {
            AppDestination.Welcome
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(transitionBackdrop),
    ) {
        NavHost(
            navController = navigationController,
            startDestination = initialDestination,
            enterTransition = { fadeIn(tween(FADE_TRANSITION_DURATION_MS)) },
            exitTransition = { fadeOut(tween(FADE_TRANSITION_DURATION_MS)) },
            popEnterTransition = { fadeIn(tween(FADE_TRANSITION_DURATION_MS)) },
            popExitTransition = { fadeOut(tween(FADE_TRANSITION_DURATION_MS)) },
            predictivePopEnterTransition = {
                scaleIn(
                    initialScale = 0.95f,
                    animationSpec = tween(
                        durationMillis = MODAL_SLIDE_OUT_DURATION_MS,
                        easing = EmphasizedDecelerateEasing,
                    ),
                ) + fadeIn(
                    initialAlpha = 0.5f,
                    animationSpec = tween(durationMillis = MODAL_SLIDE_OUT_DURATION_MS),
                )
            },
            predictivePopExitTransition = {
                slideOutVertically(
                    animationSpec = tween(
                        durationMillis = MODAL_SLIDE_OUT_DURATION_MS,
                        easing = EmphasizedDecelerateEasing,
                    ),
                ) { fullHeight -> fullHeight }
            },
        ) {
            composable<AppDestination.Welcome>(
                exitTransition = {
                    slideOutVertically(
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_IN_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) { fullHeight -> fullHeight }
                },
            ) {
                ElevatedModalLayer {
                    WelcomeDisclaimerScreen(
                        onAccept = { onShellIntent(ApplicationShellIntent.AcceptDisclaimer) },
                    )
                }
            }

            composable<AppDestination.MainTabs>(
                enterTransition = {
                    fadeIn(
                        animationSpec = tween(
                            durationMillis = 240,
                            delayMillis = 120,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    )
                },
                exitTransition = {
                    scaleOut(
                        targetScale = 0.95f,
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_IN_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) + fadeOut(
                        targetAlpha = 0.5f,
                        animationSpec = tween(durationMillis = MODAL_SLIDE_IN_DURATION_MS),
                    )
                },
                popEnterTransition = {
                    scaleIn(
                        initialScale = 0.95f,
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_OUT_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) + fadeIn(
                        initialAlpha = 0.5f,
                        animationSpec = tween(durationMillis = MODAL_SLIDE_OUT_DURATION_MS),
                    )
                },
            ) {
                MainTabsRoute(
                    selectedDestination = shellState.selectedDestination,
                    navigationController = navigationController,
                    onShellIntent = onShellIntent,
                )
            }

            composable<AppDestination.RoutineEditor>(
                enterTransition = {
                    slideInVertically(
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_IN_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) { fullHeight -> fullHeight }
                },
                exitTransition = {
                    scaleOut(
                        targetScale = 0.95f,
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_IN_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) + fadeOut(
                        targetAlpha = 0.5f,
                        animationSpec = tween(durationMillis = MODAL_SLIDE_IN_DURATION_MS),
                    )
                },
                popEnterTransition = {
                    scaleIn(
                        initialScale = 0.95f,
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_OUT_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) + fadeIn(
                        initialAlpha = 0.5f,
                        animationSpec = tween(durationMillis = MODAL_SLIDE_OUT_DURATION_MS),
                    )
                },
                popExitTransition = {
                    slideOutVertically(
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_OUT_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) { fullHeight -> fullHeight }
                },
            ) { backStackEntry ->
                val destination = backStackEntry.toRoute<AppDestination.RoutineEditor>()
                val editorViewModel: RoutineEditorViewModel = koinViewModel(
                    parameters = { parametersOf(destination.routineIdentifier) },
                )
                val editorState by editorViewModel.state.collectAsStateWithLifecycle()
                val pickedExerciseIds by backStackEntry.savedStateHandle
                    .getStateFlow<List<String>?>(SELECTED_EXERCISE_IDS_RESULT_KEY, null)
                    .collectAsStateWithLifecycle()

                LaunchedEffect(pickedExerciseIds) {
                    val selectedIds = pickedExerciseIds ?: return@LaunchedEffect
                    editorViewModel.onIntent(RoutineEditorIntent.ApplyPickedExerciseIds(selectedIds))
                    backStackEntry.savedStateHandle.remove<List<String>>(SELECTED_EXERCISE_IDS_RESULT_KEY)
                }

                LaunchedEffect(editorViewModel) {
                    editorViewModel.effects.collect { effect ->
                        when (effect) {
                            is RoutineEditorEffect.OpenExerciseLibraryPicker -> {
                                navigationController.navigate(
                                    AppDestination.ExerciseLibraryPicker(
                                        selectedExerciseIds = effect.selectedExerciseIds,
                                    ),
                                )
                            }

                            RoutineEditorEffect.NavigateBack -> {
                                navigationController.popBackStackAnimated()
                            }
                        }
                    }
                }

                ElevatedModalLayer {
                    RoutineEditorScreen(
                        state = editorState,
                        onIntent = editorViewModel::onIntent,
                    )
                }
            }

            composable<AppDestination.ExerciseLibraryPicker>(
                enterTransition = {
                    slideInVertically(
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_IN_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) { fullHeight -> fullHeight }
                },
                popExitTransition = {
                    slideOutVertically(
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_OUT_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) { fullHeight -> fullHeight }
                },
            ) { backStackEntry ->
                val destination = backStackEntry.toRoute<AppDestination.ExerciseLibraryPicker>()
                val pickerViewModel: ExerciseLibraryPickerViewModel = koinViewModel(
                    parameters = { parametersOf(destination.selectedExerciseIds) },
                )
                val pickerState by pickerViewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(pickerViewModel) {
                    pickerViewModel.effects.collect { effect ->
                        when (effect) {
                            is ExerciseLibraryPickerEffect.ReturnSelection -> {
                                navigationController.previousBackStackEntry
                                    ?.savedStateHandle
                                    ?.set(SELECTED_EXERCISE_IDS_RESULT_KEY, effect.selectedExerciseIds)
                                navigationController.popBackStackAnimated()
                            }
                        }
                    }
                }

                ElevatedModalLayer {
                    ExerciseLibraryPickerScreen(
                        state = pickerState,
                        onIntent = pickerViewModel::onIntent,
                    )
                }
            }

            composable<AppDestination.GuidedSessionPlayer>(
                enterTransition = {
                    slideInVertically(
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_IN_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) { fullHeight -> fullHeight }
                },
                exitTransition = { fadeOut(tween(260)) },
                popExitTransition = {
                    slideOutVertically(
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_OUT_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) { fullHeight -> fullHeight }
                },
            ) { backStackEntry ->
                val destination = backStackEntry.toRoute<AppDestination.GuidedSessionPlayer>()
                PreferLandscapeOrientationEffect()
                val playerViewModel: GuidedSessionPlayerViewModel = koinViewModel(
                    parameters = { parametersOf(destination.routineIdentifier) },
                )
                val playerState by playerViewModel.state.collectAsStateWithLifecycle()
                KeepScreenAwakeEffect(enabled = playerState.loadError == null)

                LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
                    playerViewModel.onIntent(GuidedSessionPlayerIntent.PauseForBackground)
                }

                NavigationBackHandler(
                    state = rememberNavigationEventState(NavigationEventInfo.None),
                    isBackEnabled = true,
                    onBackCompleted = {
                        when {
                            playerState.isInfoSheetVisible -> {
                                playerViewModel.onIntent(GuidedSessionPlayerIntent.DismissInfoSheet)
                            }

                            playerState.isExitConfirmationVisible -> {
                                playerViewModel.onIntent(GuidedSessionPlayerIntent.DismissExitConfirmation)
                            }

                            else -> {
                                playerViewModel.onIntent(GuidedSessionPlayerIntent.RequestExitSession)
                            }
                        }
                    },
                )

                LaunchedEffect(playerViewModel) {
                    playerViewModel.effects.collect { effect ->
                        when (effect) {
                            is GuidedSessionPlayerEffect.NavigateToPostSessionCheckIn -> {
                                navigationController.navigate(
                                    AppDestination.PostSessionCheckIn(
                                        sessionIdentifier = effect.sessionLogId,
                                        routineName = effect.routineName,
                                    ),
                                ) {
                                    popUpTo(AppDestination.MainTabs)
                                }
                            }

                            GuidedSessionPlayerEffect.NavigateBack -> {
                                navigationController.popBackStackAnimated()
                            }
                        }
                    }
                }

                ElevatedModalLayer {
                    GuidedSessionPlayerScreen(
                        state = playerState,
                        onIntent = playerViewModel::onIntent,
                    )
                }
            }

            composable<AppDestination.PostSessionCheckIn>(
                enterTransition = { fadeIn(tween(320)) },
                popExitTransition = {
                    slideOutVertically(
                        animationSpec = tween(
                            durationMillis = MODAL_SLIDE_OUT_DURATION_MS,
                            easing = EmphasizedDecelerateEasing,
                        ),
                    ) { fullHeight -> fullHeight }
                },
            ) { backStackEntry ->
                val destination = backStackEntry.toRoute<AppDestination.PostSessionCheckIn>()
                PostSessionCheckInRoute(destination = destination) {
                    onShellIntent(ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.TODAY))
                    navigationController.popBackStackAnimated()
                }
            }
        }
    }
}

@Composable
private fun PostSessionCheckInRoute(
    destination: AppDestination.PostSessionCheckIn,
    onDone: () -> Unit,
) {
    val viewModel: PostSessionCheckInViewModel = koinViewModel(
        parameters = { parametersOf(destination.sessionIdentifier) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PostSessionCheckInEffect.NavigateToToday -> onDone()
            }
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        onBackCompleted = { viewModel.onIntent(PostSessionCheckInIntent.Dismiss) },
    )
    ElevatedModalLayer {
        PostSessionCheckInScreen(
            routineName = destination.routineName,
            state = state,
            onIntent = viewModel::onIntent,
        )
    }
}

@Composable
private fun ElevatedModalLayer(
    content: @Composable () -> Unit,
) {
    val palette = LocalAppPalette.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.canvas,
        shadowElevation = 18.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.border.copy(alpha = 0.65f))
                    .align(Alignment.TopCenter),
            )
        }
    }
}

private const val COMPOSE_NAVIGATOR_NAME = "composable"

private fun NavHostController.popBackStackAnimated(): Boolean {
    val poppedAnimated = runCatching {
        val composeNavigator = navigatorProvider.get<ComposeNavigator>(COMPOSE_NAVIGATOR_NAME)
        val backStack = composeNavigator.backStack.value
        if (backStack.size >= 2) {
            val currentEntry = backStack.last()
            val previousEntry = backStack[backStack.lastIndex - 1]
            composeNavigator.prepareForTransition(currentEntry)
            composeNavigator.prepareForTransition(previousEntry)
            composeNavigator.popBackStack(currentEntry, savedState = false)
            true
        } else {
            false
        }
    }.getOrDefault(false)
    return if (poppedAnimated) true else popBackStack()
}

@Composable
private fun MainTabsRoute(
    selectedDestination: TopLevelDestination,
    navigationController: NavHostController,
    onShellIntent: (ApplicationShellIntent) -> Unit,
) {
    val todayViewModel: TodayViewModel = koinViewModel()
    val todayState by todayViewModel.state.collectAsStateWithLifecycle()
    val routinesViewModel: RoutinesViewModel = koinViewModel()
    val routinesState by routinesViewModel.state.collectAsStateWithLifecycle()

    SystemBackHandlerEffect(enabled = selectedDestination != TopLevelDestination.TODAY) {
        onShellIntent(ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.TODAY))
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        todayViewModel.onIntent(TodayIntent.RefreshTimeOfDay)
    }

    LaunchedEffect(todayViewModel) {
        todayViewModel.effects.collect { effect ->
            when (effect) {
                is TodayEffect.NavigateToGuidedSession -> {
                    onShellIntent(
                        ApplicationShellIntent.StartSession(routineIdentifier = effect.routineId),
                    )
                }

                TodayEffect.NavigateToCreateRoutine -> {
                    navigationController.navigate(
                        AppDestination.RoutineEditor(routineIdentifier = null),
                    )
                }

                TodayEffect.OpenSafetyNotice -> {
                    onShellIntent(ApplicationShellIntent.OpenSafetyDialog)
                }

                TodayEffect.NavigateToProgress -> {
                    onShellIntent(
                        ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.PROGRESS),
                    )
                }
            }
        }
    }

    LaunchedEffect(routinesViewModel) {
        routinesViewModel.effects.collect { effect ->
            when (effect) {
                RoutinesEffect.NavigateToCreateRoutine -> {
                    navigationController.navigate(
                        AppDestination.RoutineEditor(routineIdentifier = null),
                    )
                }

                is RoutinesEffect.NavigateToEditRoutine -> {
                    navigationController.navigate(
                        AppDestination.RoutineEditor(routineIdentifier = effect.routineId),
                    )
                }

                is RoutinesEffect.NavigateToGuidedSession -> {
                    onShellIntent(
                        ApplicationShellIntent.StartSession(routineIdentifier = effect.routineId),
                    )
                }
            }
        }
    }

    val useVerticalTabTransition = LocalAdaptiveWindowLayout.current.useNavigationRail

    MainNavigationScaffold(
        selectedDestination = selectedDestination,
        onSelectDestination = { destination ->
            onShellIntent(ApplicationShellIntent.SelectTopLevelDestination(destination))
        },
    ) {
        AnimatedContent(
            targetState = selectedDestination,
            transitionSpec = {
                val isMovingForward = targetState.ordinal > initialState.ordinal
                val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                    durationMillis = TAB_SLIDE_DURATION_MS,
                    easing = FastOutSlowInEasing,
                )
                val enterTransition = if (useVerticalTabTransition) {
                    slideInVertically(animationSpec = slideSpec) { fullHeight ->
                        if (isMovingForward) fullHeight else -fullHeight
                    } + fadeIn(animationSpec = tween(durationMillis = TAB_FADE_IN_DURATION_MS))
                } else {
                    slideInHorizontally(animationSpec = slideSpec) { fullWidth ->
                        if (isMovingForward) fullWidth else -fullWidth
                    } + fadeIn(animationSpec = tween(durationMillis = TAB_FADE_IN_DURATION_MS))
                }
                val exitTransition = if (useVerticalTabTransition) {
                    slideOutVertically(animationSpec = slideSpec) { fullHeight ->
                        if (isMovingForward) -fullHeight else fullHeight
                    } + fadeOut(animationSpec = tween(durationMillis = TAB_FADE_OUT_DURATION_MS))
                } else {
                    slideOutHorizontally(animationSpec = slideSpec) { fullWidth ->
                        if (isMovingForward) -fullWidth else fullWidth
                    } + fadeOut(animationSpec = tween(durationMillis = TAB_FADE_OUT_DURATION_MS))
                }
                (enterTransition togetherWith exitTransition) using SizeTransform(clip = true)
            },
            label = "MainTabsTransition",
        ) { destination ->
            when (destination) {
                TopLevelDestination.TODAY -> TodayHomeScreen(
                    state = todayState,
                    onIntent = todayViewModel::onIntent,
                )

                TopLevelDestination.ROUTINES -> RoutinesScreen(
                    state = routinesState,
                    onIntent = routinesViewModel::onIntent,
                )

                TopLevelDestination.PROGRESS -> ProgressRoute(
                    onGoToToday = {
                        onShellIntent(ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.TODAY))
                    },
                )

                TopLevelDestination.SETTINGS -> SettingsRoute(
                    onOpenSafetyNotice = {
                        onShellIntent(ApplicationShellIntent.OpenSafetyDialog)
                    },
                )
            }
        }
    }
}

@Composable
private fun SettingsRoute(onOpenSafetyNotice: () -> Unit) {
    val viewModel: SettingsViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SettingsEffect.OpenSafetyNotice -> onOpenSafetyNotice()
            }
        }
    }
    SettingsScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
private fun ProgressRoute(onGoToToday: () -> Unit) {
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
    ProgressScreen(state = state, onIntent = viewModel::onIntent)
}
