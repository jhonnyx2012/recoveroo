package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_pause_preview_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_play_preview_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_playing_badge
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.STATIC_EXERCISE_PREVIEW_PROGRESS
import com.jhonnyb.recoveroo.ui.animation.exercisePreviewTiming
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val StageWellShape = RoundedCornerShape(14.dp)
private val StagePillShape = RoundedCornerShape(999.dp)
private val DefaultPreviewStageHeight = 112.dp

@Composable
fun ExercisePreviewStageWell(
    mediaKey: String,
    exerciseTitle: String,
    mode: ExerciseExecutionMode,
    holdSeconds: Int,
    repetitionPaceSeconds: Int,
    isPlaying: Boolean,
    onTogglePreview: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = DefaultPreviewStageHeight,
    highlightedBorder: Boolean = isPlaying,
) {
    val palette = LocalAppPalette.current
    val timing = remember(mode, holdSeconds, repetitionPaceSeconds) {
        exercisePreviewTiming(
            mode = mode,
            holdSeconds = holdSeconds,
            repetitionPaceSeconds = repetitionPaceSeconds,
        )
    }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isInspection = LocalInspectionMode.current
    val shouldTick = isPlaying && !isInspection && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(StageWellShape)
            .background(palette.surface)
            .border(
                width = 1.dp,
                color = if (highlightedBorder) palette.cushionBorder else palette.border,
                shape = StageWellShape,
            ),
    ) {
        if (mediaKey.isNotBlank()) {
            if (shouldTick) {
                LiveLoopingExercisePreview(
                    mediaKey = mediaKey,
                    cycleDurationMs = timing.cycleDurationMs,
                    peakHoldRatio = timing.peakHoldRatio,
                )
            } else {
                ExerciseAnimationStage(
                    mediaKey = mediaKey,
                    peakHoldRatio = timing.peakHoldRatio,
                    activeSide = ExerciseSide.LEFT,
                    cycleProgressProvider = { STATIC_EXERCISE_PREVIEW_PROGRESS },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        if (isPlaying) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(StagePillShape)
                    .background(palette.primarySoft)
                    .border(1.dp, palette.cushionBorder, StagePillShape)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(palette.primary),
                )
                Text(
                    text = stringResource(Res.string.routine_editor_playing_badge),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.accentText,
                    maxLines = 1,
                )
            }
        }

        PreviewPlayPauseButton(
            isPlaying = isPlaying,
            exerciseTitle = exerciseTitle,
            onClick = onTogglePreview,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp),
        )
    }
}

@Composable
private fun LiveLoopingExercisePreview(
    mediaKey: String,
    cycleDurationMs: Int,
    peakHoldRatio: Float,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "exerciseCardPreview")
    val cycleProgress = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "exerciseCardPreviewProgress",
    )

    ExerciseAnimationStage(
        mediaKey = mediaKey,
        peakHoldRatio = peakHoldRatio,
        activeSide = ExerciseSide.LEFT,
        cycleProgressProvider = { cycleProgress.value },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun PreviewPlayPauseButton(
    isPlaying: Boolean,
    exerciseTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val actionDescription = stringResource(
        if (isPlaying) {
            Res.string.routine_editor_pause_preview_action
        } else {
            Res.string.routine_editor_play_preview_action
        },
        exerciseTitle,
    )
    val playPath = remember { Path() }
    val discBackground = if (isPlaying) palette.primary else palette.surface
    val discBorder = if (isPlaying) palette.primaryDeep else palette.secondaryPillBorder
    val iconTint = if (isPlaying) palette.onPrimary else palette.accentText

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics { contentDescription = actionDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(discBackground)
                .border(1.5.dp, discBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(15.dp)) {
                if (isPlaying) {
                    val barWidth = size.width * 0.28f
                    val barHeight = size.height * 0.72f
                    val topY = (size.height - barHeight) * 0.5f
                    val radius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    drawRoundRect(
                        color = iconTint,
                        topLeft = Offset(size.width * 0.16f, topY),
                        size = Size(barWidth, barHeight),
                        cornerRadius = radius,
                    )
                    drawRoundRect(
                        color = iconTint,
                        topLeft = Offset(size.width * 0.56f, topY),
                        size = Size(barWidth, barHeight),
                        cornerRadius = radius,
                    )
                } else {
                    playPath.reset()
                    playPath.moveTo(size.width * 0.26f, size.height * 0.14f)
                    playPath.lineTo(size.width * 0.84f, size.height * 0.5f)
                    playPath.lineTo(size.width * 0.26f, size.height * 0.86f)
                    playPath.close()
                    drawPath(path = playPath, color = iconTint, style = Fill)
                }
            }
        }
    }
}

@Preview(widthDp = 280, heightDp = 140)
@Composable
private fun ExercisePreviewStageWellPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.surfaceVariant) {
            ExercisePreviewStageWell(
                mediaKey = ExerciseMediaKeys.BIRD_DOG,
                exerciseTitle = "Bird Dog",
                mode = ExerciseExecutionMode.REPETITIONS,
                holdSeconds = 3,
                repetitionPaceSeconds = 5,
                isPlaying = true,
                onTogglePreview = {},
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}
