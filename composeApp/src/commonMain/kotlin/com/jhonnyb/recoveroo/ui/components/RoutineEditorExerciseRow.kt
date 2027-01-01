package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_drag_handle_content_description
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_hold_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_hold_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_timed_hold_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_timed_hold_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_reps_hold_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_reps_hold_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_reps_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_reps_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_timed_hold_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_timed_hold_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_pause_preview_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_play_preview_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_playing_badge
import com.jhonnyb.recoveroo.generated.resources.routine_editor_remove_exercise_content_description
import com.jhonnyb.recoveroo.generated.resources.routines_edit_action
import com.jhonnyb.recoveroo.presentation.editor.EditableRoutineExerciseUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.STATIC_EXERCISE_PREVIEW_PROGRESS
import com.jhonnyb.recoveroo.ui.animation.exercisePreviewTiming
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val ExerciseCardShape = RoundedCornerShape(20.dp)
private val StageWellShape = RoundedCornerShape(14.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val NoteBadgeShape = RoundedCornerShape(8.dp)
private val PreviewStageHeight = 112.dp
private const val PLAYING_TINT_ALPHA = 0.24f
private const val REMOVE_BORDER_ALPHA = 0.35f

@Composable
fun RecoverooTrashIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val stroke = 1.8.dp.toPx()
        drawLine(
            color = color,
            start = Offset(size.width * 0.14f, size.height * 0.28f),
            end = Offset(size.width * 0.86f, size.height * 0.28f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.36f, size.height * 0.12f),
            size = Size(size.width * 0.28f, size.height * 0.16f),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            style = Stroke(width = stroke),
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.24f, size.height * 0.28f),
            size = Size(size.width * 0.52f, size.height * 0.58f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke),
        )
    }
}

@Composable
fun RoutineEditorExerciseCard(
    orderNumber: Int,
    exercise: EditableRoutineExerciseUiModel,
    isPlaying: Boolean,
    onTogglePreview: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier = Modifier,
    isDragging: Boolean = false,
    isDropTarget: Boolean = false,
) {
    val palette = LocalAppPalette.current
    val exerciseTitle = localizedExerciseTitle(
        mediaKey = exercise.mediaKey,
        fallbackName = exercise.name,
    )
    val cardBorderColor = when {
        isDragging || isDropTarget || isPlaying -> palette.primary
        else -> palette.border
    }
    val cardBorderWidth = if (isDragging || isDropTarget) 2.dp else 1.5.dp
    val cardContainerColor = if (isPlaying) {
        palette.primarySoft.copy(alpha = PLAYING_TINT_ALPHA)
    } else {
        palette.surfaceVariant
    }

    Surface(
        shape = ExerciseCardShape,
        color = palette.surfaceVariant,
        border = BorderStroke(cardBorderWidth, cardBorderColor),
        shadowElevation = 0.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardContainerColor)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            ExerciseCardTopBar(
                orderNumber = orderNumber,
                exerciseTitle = exerciseTitle,
                dragHandleModifier = dragHandleModifier,
                onEdit = onEdit,
                onRemove = onRemove,
            )
            ExercisePreviewStageBox(
                exercise = exercise,
                exerciseTitle = exerciseTitle,
                isPlaying = isPlaying,
                onTogglePreview = onTogglePreview,
            )
            ExerciseCardDetailsBlock(
                exerciseTitle = exerciseTitle,
                exercise = exercise,
                onEdit = onEdit,
            )
        }
    }
}

@Composable
private fun ExerciseCardTopBar(
    orderNumber: Int,
    exerciseTitle: String,
    dragHandleModifier: Modifier,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val dragContentDescription = stringResource(
        Res.string.routine_editor_drag_handle_content_description,
        exerciseTitle,
    )
    val removeContentDescription = stringResource(
        Res.string.routine_editor_remove_exercise_content_description,
        exerciseTitle,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = dragHandleModifier
                .clip(PillShape)
                .background(palette.surface)
                .border(1.dp, palette.border, PillShape)
                .semantics { contentDescription = dragContentDescription }
                .padding(start = 5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(palette.primarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = orderNumber.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.accentText,
                )
            }
            DragGripDotsIcon(color = palette.textHint)
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(palette.primarySoft)
                    .border(1.5.dp, palette.secondaryPillBorder, PillShape)
                    .clickable(role = Role.Button, onClick = onEdit)
                    .padding(horizontal = 11.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.routines_edit_action),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.accentText,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.secondarySoft)
                    .border(1.5.dp, palette.secondary.copy(alpha = REMOVE_BORDER_ALPHA), CircleShape)
                    .semantics { contentDescription = removeContentDescription }
                    .clickable(role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                RecoverooTrashIcon(color = palette.secondary)
            }
        }
    }
}

@Composable
private fun ExercisePreviewStageBox(
    exercise: EditableRoutineExerciseUiModel,
    exerciseTitle: String,
    isPlaying: Boolean,
    onTogglePreview: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val timing = remember(exercise.mode, exercise.holdSeconds, exercise.repetitionPaceSeconds) {
        exercisePreviewTiming(
            mode = exercise.mode,
            holdSeconds = exercise.holdSeconds,
            repetitionPaceSeconds = exercise.repetitionPaceSeconds,
        )
    }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isInspection = LocalInspectionMode.current
    val shouldTick = isPlaying && !isInspection && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(PreviewStageHeight)
            .clip(StageWellShape)
            .background(palette.surface)
            .border(
                width = 1.dp,
                color = if (isPlaying) palette.cushionBorder else palette.border,
                shape = StageWellShape,
            ),
    ) {
        if (exercise.mediaKey.isNotBlank()) {
            if (shouldTick) {
                LiveLoopingExercisePreview(
                    mediaKey = exercise.mediaKey,
                    cycleDurationMs = timing.cycleDurationMs,
                    peakHoldRatio = timing.peakHoldRatio,
                )
            } else {
                ExerciseAnimationStage(
                    mediaKey = exercise.mediaKey,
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
                    .clip(PillShape)
                    .background(palette.primarySoft)
                    .border(1.dp, palette.cushionBorder, PillShape)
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
    val infiniteTransition = rememberInfiniteTransition(label = "routineEditorCardPreview")
    val cycleProgress = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "routineEditorCardPreviewProgress",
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

@Composable
private fun ExerciseCardDetailsBlock(
    exerciseTitle: String,
    exercise: EditableRoutineExerciseUiModel,
    onEdit: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onEdit)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = exerciseTitle,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = exerciseTargetSummaryLabel(exercise),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (exercise.practitionerNote.isNotBlank()) {
            Text(
                text = exercise.practitionerNote,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(NoteBadgeShape)
                    .background(palette.primarySoft)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun DragGripDotsIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 12.dp, height = 16.dp)) {
        val radius = 1.4.dp.toPx()
        val leftX = size.width * 0.28f
        val rightX = size.width * 0.72f
        val yPositions = floatArrayOf(size.height * 0.2f, size.height * 0.5f, size.height * 0.8f)
        for (y in yPositions) {
            drawCircle(color = color, radius = radius, center = Offset(leftX, y))
            drawCircle(color = color, radius = radius, center = Offset(rightX, y))
        }
    }
}

@Composable
private fun exerciseTargetSummaryLabel(exercise: EditableRoutineExerciseUiModel): String {
    val singleSet = exercise.sets <= 1
    return when (exercise.mode) {
        ExerciseExecutionMode.TIMED_HOLD -> when {
            exercise.isBilateral && singleSet -> stringResource(
                Res.string.routine_editor_meta_bilateral_timed_hold_single_set,
                exercise.holdSeconds,
            )

            exercise.isBilateral -> stringResource(
                Res.string.routine_editor_meta_bilateral_timed_hold_multi_set,
                exercise.holdSeconds,
                exercise.sets,
            )

            singleSet -> stringResource(
                Res.string.routine_editor_meta_timed_hold_single_set,
                exercise.holdSeconds,
            )

            else -> stringResource(
                Res.string.routine_editor_meta_timed_hold_multi_set,
                exercise.holdSeconds,
                exercise.sets,
            )
        }

        ExerciseExecutionMode.REPETITIONS -> when {
            exercise.isBilateral && exercise.holdSeconds > 0 && singleSet -> stringResource(
                Res.string.routine_editor_meta_bilateral_hold_single_set,
                exercise.targetRepetitions,
                exercise.holdSeconds,
            )

            exercise.isBilateral && exercise.holdSeconds > 0 -> stringResource(
                Res.string.routine_editor_meta_bilateral_hold_multi_set,
                exercise.targetRepetitions,
                exercise.sets,
                exercise.holdSeconds,
            )

            exercise.isBilateral && singleSet -> stringResource(
                Res.string.routine_editor_meta_bilateral_single_set,
                exercise.targetRepetitions,
            )

            exercise.isBilateral -> stringResource(
                Res.string.routine_editor_meta_bilateral_multi_set,
                exercise.targetRepetitions,
                exercise.sets,
            )

            exercise.holdSeconds > 0 && singleSet -> stringResource(
                Res.string.routine_editor_meta_reps_hold_single_set,
                exercise.targetRepetitions,
                exercise.holdSeconds,
            )

            exercise.holdSeconds > 0 -> stringResource(
                Res.string.routine_editor_meta_reps_hold_multi_set,
                exercise.targetRepetitions,
                exercise.sets,
                exercise.holdSeconds,
            )

            singleSet -> stringResource(
                Res.string.routine_editor_meta_reps_single_set,
                exercise.targetRepetitions,
            )

            else -> stringResource(
                Res.string.routine_editor_meta_reps_multi_set,
                exercise.targetRepetitions,
                exercise.sets,
            )
        }
    }
}

@Preview(widthDp = 280, heightDp = 260)
@Composable
private fun RoutineEditorExerciseCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.surface) {
            RoutineEditorExerciseCard(
                orderNumber = 1,
                exercise = EditableRoutineExerciseUiModel(
                    id = "preview-1",
                    exerciseId = "ex-bird-dog",
                    name = "Bird Dog",
                    bodyArea = BodyArea.CORE,
                    isBilateral = true,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 8,
                    sets = 2,
                    holdSeconds = 3,
                    repetitionPaceSeconds = 5,
                    practitionerNote = "Keep hips level",
                    mediaKey = ExerciseMediaKeys.BIRD_DOG,
                ),
                isPlaying = true,
                onTogglePreview = {},
                onEdit = {},
                onRemove = {},
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}
