package com.jhonnyb.recoveroo.ui.screens.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.ExercisePhase
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_error_empty_body
import com.jhonnyb.recoveroo.generated.resources.player_error_empty_title
import com.jhonnyb.recoveroo.generated.resources.player_error_go_back_action
import com.jhonnyb.recoveroo.generated.resources.player_error_not_found_body
import com.jhonnyb.recoveroo.generated.resources.player_error_not_found_title
import com.jhonnyb.recoveroo.platform.LoopingExerciseVideo
import com.jhonnyb.recoveroo.presentation.player.GuidedPlayerMode
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionLoadError
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerIntent
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerState
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.components.ActiveDistanceModeHud
import com.jhonnyb.recoveroo.ui.components.AutoHidingTransportOverlay
import com.jhonnyb.recoveroo.ui.components.BetweenSetsRestBottomStrip
import com.jhonnyb.recoveroo.ui.components.ExerciseAnimationStage
import com.jhonnyb.recoveroo.ui.components.PlayerAdaptiveMetrics
import com.jhonnyb.recoveroo.ui.components.SessionProgressSegmentsRow
import com.jhonnyb.recoveroo.ui.components.SwitchSidesBottomStrip
import com.jhonnyb.recoveroo.ui.components.UpNextBreakPanel
import com.jhonnyb.recoveroo.ui.dialogs.EndSessionConfirmationDialog
import com.jhonnyb.recoveroo.ui.dialogs.ExerciseInfoSheetOverlay
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

private const val STAGE_MORPH_DURATION_MILLISECONDS = 560
private const val CONTROLS_AUTO_HIDE_MILLISECONDS = 3_000L

@Composable
fun GuidedSessionPlayerScreen(
    state: GuidedSessionPlayerState,
    onIntent: (GuidedSessionPlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    if (state.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.canvas)
                .safeDrawingPadding(),
        )
        return
    }
    if (state.loadError != null || state.exercises.isEmpty()) {
        SessionLoadErrorView(
            loadError = state.loadError ?: GuidedSessionLoadError.ROUTINE_NOT_FOUND,
            onGoBack = { onIntent(GuidedSessionPlayerIntent.ExitSession) },
            modifier = modifier,
        )
        return
    }

    val cycleProgressState = remember { mutableFloatStateOf(0f) }
    val activeSideRemainingSecondsState = remember { mutableFloatStateOf(0f) }
    val transitionRemainingSecondsState = remember { mutableFloatStateOf(0f) }
    val lastSyncedTransitionSecond = remember { mutableIntStateOf(0) }
    val latestState by rememberUpdatedState(state)
    val activeExercise = state.currentExercise
    val activeSpec = remember(activeExercise.mediaKey) {
        ExerciseChoreographyCatalog.resolveSpec(activeExercise.mediaKey)
    }
    val exerciseCopy = remember(activeExercise.mediaKey) {
        ExerciseCopyCatalog.resolve(activeExercise.mediaKey)
    }
    val stateTransitionRemainingSeconds = when (state.mode) {
        GuidedPlayerMode.BREAK -> state.remainingBreakSeconds
        GuidedPlayerMode.SWITCH_SIDES -> state.remainingSwitchSidesSeconds
        GuidedPlayerMode.ACTIVE -> 0
    }

    LaunchedEffect(state.currentExerciseIndex, state.currentSide, state.currentSet, state.mode) {
        cycleProgressState.floatValue = 0f
        activeSideRemainingSecondsState.floatValue = activeExercise.singleSideDurationSeconds.toFloat()
    }

    LaunchedEffect(
        state.currentExerciseIndex,
        state.currentSide,
        state.currentSet,
        state.mode,
        state.isPaused,
        state.isInfoSheetVisible,
        state.isExitConfirmationVisible,
    ) {
        val isModalOpen = state.isInfoSheetVisible || state.isExitConfirmationVisible
        val shouldAnimate = (state.mode == GuidedPlayerMode.ACTIVE || state.mode == GuidedPlayerMode.BREAK) &&
            !state.isPaused &&
            !isModalOpen
        if (!shouldAnimate) return@LaunchedEffect

        var previousFrameNanos = withFrameNanos { it }
        var elapsedActiveMilliseconds = 0L
        var lastDispatchedCountdownSecond = 0
        var completedRepsInLoop = (state.currentRepetition - 1).coerceAtLeast(0)
        val totalSideDurationSeconds = activeExercise.singleSideDurationSeconds.toFloat()

        while (true) {
            val currentFrameNanos = withFrameNanos { it }
            val deltaSeconds = ((currentFrameNanos - previousFrameNanos) / 1_000_000_000f)
                .coerceIn(0f, 0.05f)
            previousFrameNanos = currentFrameNanos
            elapsedActiveMilliseconds += (deltaSeconds * 1_000f).toLong()

            val nextProgress = cycleProgressState.floatValue + deltaSeconds / activeExercise.repetitionPaceSeconds
            if (nextProgress >= 1f) {
                if (state.mode == GuidedPlayerMode.ACTIVE) {
                    val nextCompletedReps = completedRepsInLoop + 1
                    if (nextCompletedReps >= activeExercise.targetRepetitions) {
                        cycleProgressState.floatValue = 1f
                        activeSideRemainingSecondsState.floatValue = 0f
                        onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
                        break
                    } else {
                        completedRepsInLoop = nextCompletedReps
                        cycleProgressState.floatValue = nextProgress % 1f
                        onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
                    }
                } else {
                    cycleProgressState.floatValue = nextProgress % 1f
                }
            } else {
                cycleProgressState.floatValue = nextProgress
            }

            if (state.mode == GuidedPlayerMode.ACTIVE) {
                val elapsedInSide = (completedRepsInLoop + cycleProgressState.floatValue) *
                    activeExercise.repetitionPaceSeconds
                val remainingActiveSeconds = (totalSideDurationSeconds - elapsedInSide).coerceAtLeast(0f)
                activeSideRemainingSecondsState.floatValue = remainingActiveSeconds
                if (remainingActiveSeconds in 0.01f..3.0f) {
                    val displayedSecond = ceil(remainingActiveSeconds).toInt().coerceIn(1, 3)
                    if (displayedSecond != lastDispatchedCountdownSecond) {
                        lastDispatchedCountdownSecond = displayedSecond
                        onIntent(GuidedSessionPlayerIntent.ActiveCountdownSecond(displayedSecond))
                    }
                } else {
                    lastDispatchedCountdownSecond = 0
                }

                val frame = ExercisePoseEvaluator.evaluateFrame(
                    spec = activeSpec,
                    cycleProgress = cycleProgressState.floatValue,
                    peakHoldRatio = activeExercise.peakHoldRatio,
                    activeSide = state.currentSide,
                )
                val remainingHoldSeconds = if (frame.phase == ExercisePhase.HOLD) {
                    ceil((1f - frame.holdProgress) * frame.holdSpanRatio * activeExercise.repetitionPaceSeconds)
                        .toInt()
                        .coerceAtLeast(1)
                } else {
                    0
                }
                onIntent(
                    GuidedSessionPlayerIntent.UpdatePlaybackPhase(
                        phase = frame.phase,
                        remainingHoldSeconds = remainingHoldSeconds,
                        elapsedMilliseconds = elapsedActiveMilliseconds,
                    ),
                )
            }
        }
    }

    LaunchedEffect(state.mode, state.currentExerciseIndex, state.currentSet, state.isBetweenSetsBreak) {
        if (state.mode == GuidedPlayerMode.BREAK || state.mode == GuidedPlayerMode.SWITCH_SIDES) {
            transitionRemainingSecondsState.floatValue = stateTransitionRemainingSeconds.toFloat()
            lastSyncedTransitionSecond.intValue = stateTransitionRemainingSeconds
        } else {
            transitionRemainingSecondsState.floatValue = 0f
            lastSyncedTransitionSecond.intValue = 0
        }
    }

    LaunchedEffect(state.mode, stateTransitionRemainingSeconds) {
        if ((state.mode == GuidedPlayerMode.BREAK || state.mode == GuidedPlayerMode.SWITCH_SIDES) &&
            stateTransitionRemainingSeconds > lastSyncedTransitionSecond.intValue
        ) {
            val addedSeconds = stateTransitionRemainingSeconds - lastSyncedTransitionSecond.intValue
            transitionRemainingSecondsState.floatValue += addedSeconds.toFloat()
            lastSyncedTransitionSecond.intValue = stateTransitionRemainingSeconds
        }
    }

    LaunchedEffect(
        state.mode,
        state.currentExerciseIndex,
        state.currentSet,
        state.isBetweenSetsBreak,
        state.isPaused,
        state.isInfoSheetVisible,
        state.isExitConfirmationVisible,
    ) {
        if ((state.mode == GuidedPlayerMode.BREAK || state.mode == GuidedPlayerMode.SWITCH_SIDES) &&
            !state.isPaused &&
            !state.isInfoSheetVisible &&
            !state.isExitConfirmationVisible
        ) {
            if (transitionRemainingSecondsState.floatValue <= 0f && stateTransitionRemainingSeconds <= 0) {
                onIntent(GuidedSessionPlayerIntent.TickTimerSecond)
                return@LaunchedEffect
            }
            var previousFrameNanos = withFrameNanos { it }
            while (true) {
                val currentFrameNanos = withFrameNanos { it }
                val deltaSeconds = ((currentFrameNanos - previousFrameNanos) / 1_000_000_000f)
                    .coerceIn(0f, 0.05f)
                previousFrameNanos = currentFrameNanos

                val nextRemaining = (transitionRemainingSecondsState.floatValue - deltaSeconds)
                    .coerceAtLeast(0f)
                transitionRemainingSecondsState.floatValue = nextRemaining

                val nextWholeSecond = ceil(nextRemaining).toInt()
                if (nextWholeSecond < lastSyncedTransitionSecond.intValue) {
                    val ticksToDispatch = lastSyncedTransitionSecond.intValue - nextWholeSecond
                    lastSyncedTransitionSecond.intValue = nextWholeSecond
                    repeat(ticksToDispatch) {
                        onIntent(GuidedSessionPlayerIntent.TickTimerSecond)
                    }
                    if (nextWholeSecond <= 0) break
                }
            }
        }
    }

    LaunchedEffect(state.isControlsVisible, state.isPaused, state.mode) {
        if (state.mode == GuidedPlayerMode.ACTIVE && state.isControlsVisible && !state.isPaused) {
            delay(CONTROLS_AUTO_HIDE_MILLISECONDS)
            onIntent(GuidedSessionPlayerIntent.HideControls)
        }
    }

    val stageTapInteraction = remember { MutableInteractionSource() }
    val isModalOverlayOpen = state.isInfoSheetVisible || state.isExitConfirmationVisible
    val isControlsOverlayVisible = state.mode == GuidedPlayerMode.ACTIVE &&
        state.isControlsVisible &&
        !isModalOverlayOpen

    val isVisualPlaying = (state.mode == GuidedPlayerMode.ACTIVE || state.mode == GuidedPlayerMode.BREAK) &&
        !state.isPaused &&
        !isModalOverlayOpen

    val outerBackdropColor by animateColorAsState(
        targetValue = if (state.isUpNextBreak) palette.canvas else palette.surfaceVariant,
        animationSpec = tween(STAGE_MORPH_DURATION_MILLISECONDS, easing = FastOutSlowInEasing),
        label = "PlayerEdgeToEdgeBackdrop",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(outerBackdropColor)
            .clickable(
                interactionSource = stageTapInteraction,
                indication = null,
                onClick = { onIntent(GuidedSessionPlayerIntent.ToggleControls) },
            ),
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
        ) {
            val layoutDirection = LocalLayoutDirection.current
            val rawSafeInsets = WindowInsets.safeDrawing.asPaddingValues()
            val playerEdgeInsets = PaddingValues(
                start = (rawSafeInsets.calculateStartPadding(layoutDirection) * 0.42f).coerceAtMost(24.dp),
                end = (rawSafeInsets.calculateEndPadding(layoutDirection) * 0.42f).coerceAtMost(24.dp),
                top = rawSafeInsets.calculateTopPadding(),
                bottom = (rawSafeInsets.calculateBottomPadding() * 0.65f).coerceAtMost(18.dp),
            )
            val adaptiveMetrics = remember(maxWidth, maxHeight) {
                PlayerAdaptiveMetrics.compute(viewportWidth = maxWidth, viewportHeight = maxHeight)
            }

            MorphingAnimationStageContainer(
                fullWidth = maxWidth,
                fullHeight = maxHeight,
                safeDrawingInsets = playerEdgeInsets,
                adaptiveMetrics = adaptiveMetrics,
                isBreakMode = state.isUpNextBreak,
                mediaKey = activeExercise.mediaKey,
                localVideoPath = state.currentExerciseVideoPath,
                isVisualPlaying = isVisualPlaying,
                peakHoldRatio = activeExercise.peakHoldRatio,
                activeSide = state.currentSide,
                cycleProgressProvider = { cycleProgressState.floatValue },
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(playerEdgeInsets),
            ) {
                SessionProgressSegmentsRow(
                    totalExercises = state.totalExercises,
                    currentExerciseIndex = state.currentExerciseIndex,
                    barHeight = adaptiveMetrics.progressBarHeight,
                    activeExerciseProgressProvider = {
                        latestState.currentExerciseProgressFraction(cycleProgressState.floatValue)
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(
                            horizontal = adaptiveMetrics.horizontalPadding,
                            vertical = adaptiveMetrics.progressTopPadding,
                        ),
                )

                val isBottomTransitionStripVisible = state.isBetweenSetsRest ||
                    state.mode == GuidedPlayerMode.SWITCH_SIDES

                AnimatedVisibility(
                    visible = (state.mode == GuidedPlayerMode.ACTIVE || isBottomTransitionStripVisible) &&
                        !state.isInfoSheetVisible,
                    enter = fadeIn(tween(380, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(320, easing = FastOutSlowInEasing)),
                ) {
                    ActiveDistanceModeHud(
                        state = state,
                        exerciseCopy = exerciseCopy,
                        remainingSessionSecondsProvider = {
                            latestState.remainingSessionSeconds(cycleProgressState.floatValue)
                        },
                        remainingActiveSideSecondsProvider = {
                            activeSideRemainingSecondsState.floatValue
                        },
                        isControlsOverlayVisible = isControlsOverlayVisible,
                        isBetweenSetsRest = isBottomTransitionStripVisible,
                        adaptiveMetrics = adaptiveMetrics,
                    )
                }

                AnimatedVisibility(
                    visible = state.isBetweenSetsRest,
                    enter = fadeIn(tween(520, easing = FastOutSlowInEasing)) +
                        slideInVertically(spring(dampingRatio = 0.84f, stiffness = 75f)) { it } +
                        scaleIn(spring(dampingRatio = 0.84f, stiffness = 75f), initialScale = 0.94f),
                    exit = fadeOut(tween(460, easing = FastOutSlowInEasing)) +
                        slideOutVertically(tween(520, easing = FastOutSlowInEasing)) { it } +
                        scaleOut(tween(460, easing = FastOutSlowInEasing), targetScale = 0.95f),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    BetweenSetsRestBottomStrip(
                        state = state,
                        remainingSecondsProvider = { transitionRemainingSecondsState.floatValue },
                        onIntent = onIntent,
                        adaptiveMetrics = adaptiveMetrics,
                    )
                }

                AnimatedVisibility(
                    visible = state.isUpNextBreak,
                    enter = fadeIn(tween(440, delayMillis = 80, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(spring(dampingRatio = 0.82f, stiffness = 110f)) { -it / 3 } +
                        scaleIn(spring(dampingRatio = 0.82f, stiffness = 110f), initialScale = 0.95f),
                    exit = fadeOut(tween(380, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(tween(440, easing = FastOutSlowInEasing)) { -it / 3 } +
                        scaleOut(tween(380, easing = FastOutSlowInEasing), targetScale = 0.96f),
                ) {
                    UpNextBreakPanel(
                        state = state,
                        exerciseCopy = exerciseCopy,
                        remainingSecondsProvider = { transitionRemainingSecondsState.floatValue },
                        onIntent = onIntent,
                        adaptiveMetrics = adaptiveMetrics,
                    )
                }

                AnimatedVisibility(
                    visible = state.mode == GuidedPlayerMode.SWITCH_SIDES,
                    enter = fadeIn(tween(520, easing = FastOutSlowInEasing)) +
                        slideInVertically(spring(dampingRatio = 0.84f, stiffness = 75f)) { it } +
                        scaleIn(spring(dampingRatio = 0.84f, stiffness = 75f), initialScale = 0.94f),
                    exit = fadeOut(tween(460, easing = FastOutSlowInEasing)) +
                        slideOutVertically(tween(520, easing = FastOutSlowInEasing)) { it } +
                        scaleOut(tween(460, easing = FastOutSlowInEasing), targetScale = 0.95f),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    SwitchSidesBottomStrip(
                        state = state,
                        remainingSecondsProvider = { transitionRemainingSecondsState.floatValue },
                        onStartNextSide = { onIntent(GuidedSessionPlayerIntent.StartNextSide) },
                        onTogglePause = { onIntent(GuidedSessionPlayerIntent.TogglePause) },
                        adaptiveMetrics = adaptiveMetrics,
                    )
                }
            }

            AutoHidingTransportOverlay(
                isVisible = isControlsOverlayVisible,
                isPaused = state.isPaused,
                isBuiltInAmbientEnabled = state.isBuiltInAmbientEnabled,
                onIntent = onIntent,
                adaptiveMetrics = adaptiveMetrics,
            )

            AnimatedVisibility(
                visible = state.isInfoSheetVisible,
                enter = fadeIn(tween(420, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(360, easing = FastOutSlowInEasing)),
            ) {
                ExerciseInfoSheetOverlay(
                    state = state,
                    exerciseCopy = exerciseCopy,
                    onDismiss = { onIntent(GuidedSessionPlayerIntent.DismissInfoSheet) },
                    adaptiveMetrics = adaptiveMetrics,
                    visibilityScope = this,
                )
            }

            AnimatedVisibility(
                visible = state.isExitConfirmationVisible,
                enter = fadeIn(tween(380, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(320, easing = FastOutSlowInEasing)),
            ) {
                EndSessionConfirmationDialog(
                    currentExerciseNumber = state.currentExerciseIndex + 1,
                    totalExercises = state.totalExercises,
                    exerciseTitle = stringResource(exerciseCopy.title),
                    onKeepGoing = { onIntent(GuidedSessionPlayerIntent.DismissExitConfirmation) },
                    onConfirmEndSession = { onIntent(GuidedSessionPlayerIntent.ExitSession) },
                    adaptiveMetrics = adaptiveMetrics,
                    visibilityScope = this,
                )
            }
        }
    }
}

@Composable
private fun MorphingAnimationStageContainer(
    fullWidth: Dp,
    fullHeight: Dp,
    safeDrawingInsets: PaddingValues,
    adaptiveMetrics: PlayerAdaptiveMetrics,
    isBreakMode: Boolean,
    mediaKey: String,
    localVideoPath: String?,
    isVisualPlaying: Boolean,
    peakHoldRatio: Float,
    activeSide: ExerciseSide,
    cycleProgressProvider: () -> Float,
) {
    val palette = LocalAppPalette.current
    val layoutDirection = LocalLayoutDirection.current
    val morphFraction by animateFloatAsState(
        targetValue = if (isBreakMode) 1f else 0f,
        animationSpec = tween(STAGE_MORPH_DURATION_MILLISECONDS, easing = FastOutSlowInEasing),
        label = "StageBreakMorph",
    )

    val safeStart = safeDrawingInsets.calculateStartPadding(layoutDirection)
    val safeEnd = safeDrawingInsets.calculateEndPadding(layoutDirection)
    val safeTop = safeDrawingInsets.calculateTopPadding()
    val safeBottom = safeDrawingInsets.calculateBottomPadding()
    val safeWidth = (fullWidth - safeStart - safeEnd).coerceAtLeast(160.dp)
    val safeHeight = (fullHeight - safeTop - safeBottom).coerceAtLeast(140.dp)

    val targetLeft = safeStart + safeWidth * 0.49f
    val targetTop = safeTop + adaptiveMetrics.headerTopPadding + 10.dp
    val targetWidth = (safeWidth * 0.48f).coerceAtLeast(160.dp)
    val targetHeight = (safeHeight - adaptiveMetrics.headerTopPadding - 30.dp).coerceAtLeast(140.dp)

    val currentLeft = targetLeft * morphFraction
    val currentTop = targetTop * morphFraction
    val currentWidth = fullWidth + (targetWidth - fullWidth) * morphFraction
    val currentHeight = fullHeight + (targetHeight - fullHeight) * morphFraction
    val currentCornerRadius = 16.dp * morphFraction
    val topFigurePadding = adaptiveMetrics.activeStageTopPadding * (1f - morphFraction) + 16.dp * morphFraction
    val bottomFigurePadding = adaptiveMetrics.activeStageBottomPadding * (1f - morphFraction) + 16.dp * morphFraction
    val horizontalFigurePadding =
        adaptiveMetrics.activeStageHorizontalPadding * (1f - morphFraction) + 16.dp * morphFraction
    val currentFigureScale = adaptiveMetrics.activeFigureScale + (1f - adaptiveMetrics.activeFigureScale) * morphFraction

    Box(
        modifier = Modifier
            .offset { IntOffset(currentLeft.roundToPx(), currentTop.roundToPx()) }
            .size(width = currentWidth, height = currentHeight)
            .clip(RoundedCornerShape(currentCornerRadius))
            .background(palette.surfaceVariant)
            .padding(
                start = horizontalFigurePadding,
                end = horizontalFigurePadding,
                top = topFigurePadding,
                bottom = bottomFigurePadding,
            ),
    ) {
        if (localVideoPath != null) {
            LoopingExerciseVideo(
                videoPath = localVideoPath,
                isPlaying = isVisualPlaying,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            ExerciseAnimationStage(
                mediaKey = mediaKey,
                peakHoldRatio = peakHoldRatio,
                activeSide = activeSide,
                cycleProgressProvider = cycleProgressProvider,
                figureScale = currentFigureScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun SessionLoadErrorView(
    loadError: GuidedSessionLoadError,
    onGoBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val titleResource = when (loadError) {
        GuidedSessionLoadError.ROUTINE_NOT_FOUND -> Res.string.player_error_not_found_title
        GuidedSessionLoadError.ROUTINE_EMPTY -> Res.string.player_error_empty_title
    }
    val bodyResource = when (loadError) {
        GuidedSessionLoadError.ROUTINE_NOT_FOUND -> Res.string.player_error_not_found_body
        GuidedSessionLoadError.ROUTINE_EMPTY -> Res.string.player_error_empty_body
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(titleResource),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
            )
            Text(
                text = stringResource(bodyResource),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
            Button(
                onClick = onGoBack,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Text(
                    text = stringResource(Res.string.player_error_go_back_action),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Preview(widthDp = 874, heightDp = 402)
@Composable
private fun GuidedSessionPlayerScreenPreview() {
    AppTheme {
        GuidedSessionPlayerScreen(
            state = GuidedSessionPlayerState(
                routineName = RoutineOverview.sampleLowerBackRecovery().name,
                exercises = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises(),
                currentExerciseIndex = 1,
                isControlsVisible = false,
            ),
            onIntent = {},
        )
    }
}
