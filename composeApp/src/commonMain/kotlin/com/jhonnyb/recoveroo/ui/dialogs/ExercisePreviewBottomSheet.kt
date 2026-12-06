package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_close_action
import com.jhonnyb.recoveroo.generated.resources.exercise_preview_add_action
import com.jhonnyb.recoveroo.generated.resources.exercise_preview_breathing_label
import com.jhonnyb.recoveroo.generated.resources.exercise_preview_remove_action
import com.jhonnyb.recoveroo.generated.resources.exercise_preview_setup_label
import com.jhonnyb.recoveroo.presentation.picker.ExercisePickerItemUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.components.CompactFormMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.ExerciseAnimationStage
import com.jhonnyb.recoveroo.ui.components.RecoverooModalBottomSheet
import com.jhonnyb.recoveroo.ui.components.RoutineEquipmentRow
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private const val TIMED_HOLD_PREVIEW_CYCLE_MS = 4_800
private const val TIMED_HOLD_PREVIEW_PEAK_RATIO = 0.58f
private const val MIN_PREVIEW_CYCLE_MS = 3_200
private const val MAX_PREVIEW_CYCLE_MS = 6_500

@Composable
fun ExercisePreviewBottomSheet(
    exercise: ExercisePickerItemUiModel,
    metadataLabel: String,
    onToggleSelection: () -> Unit,
    onDismiss: () -> Unit,
) {
    RecoverooModalBottomSheet(
        onDismissRequest = onDismiss,
    ) { dismissAnimated ->
        ExercisePreviewSheetContent(
            exercise = exercise,
            metadataLabel = metadataLabel,
            onToggleSelection = onToggleSelection,
            onDismiss = { dismissAnimated(onDismiss) },
        )
    }
}

@Composable
internal fun ExercisePreviewSheetContent(
    exercise: ExercisePickerItemUiModel,
    metadataLabel: String,
    onToggleSelection: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val copy = remember(exercise.mediaKey) { ExerciseCopyCatalog.resolve(exercise.mediaKey) }
    val cycleDurationMs = remember(
        exercise.defaultMode,
        exercise.defaultRepetitionPaceSeconds,
    ) {
        if (exercise.defaultMode == ExerciseExecutionMode.TIMED_HOLD) {
            TIMED_HOLD_PREVIEW_CYCLE_MS
        } else {
            (exercise.defaultRepetitionPaceSeconds * 1_000f)
                .roundToInt()
                .coerceIn(MIN_PREVIEW_CYCLE_MS, MAX_PREVIEW_CYCLE_MS)
        }
    }
    val peakHoldRatio = remember(
        exercise.defaultMode,
        exercise.defaultHoldSeconds,
        exercise.defaultRepetitionPaceSeconds,
    ) {
        if (exercise.defaultMode == ExerciseExecutionMode.TIMED_HOLD) {
            TIMED_HOLD_PREVIEW_PEAK_RATIO
        } else {
            val pace = exercise.defaultRepetitionPaceSeconds.coerceAtLeast(1f)
            (exercise.defaultHoldSeconds.toFloat() / pace).coerceIn(0f, 0.65f)
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "exercisePreviewCycle")
    val cycleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "exercisePreviewProgress",
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = CompactFormMaxContentWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExercisePreviewHeader(
                title = exercise.name,
                subtitle = metadataLabel,
                onDismiss = onDismiss,
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceVariant,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(204.dp),
            ) {
                ExerciseAnimationStage(
                    mediaKey = exercise.mediaKey,
                    peakHoldRatio = peakHoldRatio,
                    activeSide = ExerciseSide.LEFT,
                    cycleProgressProvider = { cycleProgress },
                )
            }

            RoutineEquipmentRow(
                equipment = exercise.requiredEquipment,
                modifier = Modifier.fillMaxWidth(),
            )

            ExercisePreviewGuidanceCard(
                setupText = stringResource(copy.setupInstruction),
                breathingText = stringResource(copy.breathingCue),
                modifier = Modifier.fillMaxWidth(),
            )

            ExercisePreviewActionButton(
                isSelected = exercise.isSelected,
                onClick = onToggleSelection,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ExercisePreviewHeader(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(palette.surfaceVariant)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.edit_exercise_close_action),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
            )
        }
    }
}

@Composable
private fun ExercisePreviewGuidanceCard(
    setupText: String,
    breathingText: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceVariant,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(Res.string.exercise_preview_setup_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                )
                Text(
                    text = setupText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(Res.string.exercise_preview_breathing_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textMuted,
                )
                Text(
                    text = breathingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                )
            }
        }
    }
}

@Composable
private fun ExercisePreviewActionButton(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    if (isSelected) {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.surfaceVariant,
                contentColor = palette.textPrimary,
            ),
            modifier = modifier.height(48.dp),
        ) {
            Text(
                text = stringResource(Res.string.exercise_preview_remove_action),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    } else {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            modifier = modifier.height(48.dp),
        ) {
            Text(
                text = stringResource(Res.string.exercise_preview_add_action),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Preview(widthDp = 412, heightDp = 620)
@Composable
private fun ExercisePreviewBottomSheetPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.surface) {
            ExercisePreviewSheetContent(
                exercise = ExercisePickerItemUiModel(
                    id = "ex-bird-dog",
                    name = "Bird Dog",
                    bodyArea = BodyArea.CORE,
                    mediaKey = ExerciseMediaKeys.BIRD_DOG,
                    isBilateral = true,
                    defaultMode = ExerciseExecutionMode.REPETITIONS,
                    defaultRepetitions = 6,
                    defaultSets = 1,
                    defaultHoldSeconds = 2,
                    defaultRepetitionPaceSeconds = 4.5f,
                    requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
                    isSelected = false,
                ),
                metadataLabel = "Core · 6 / side · 1 set · 2s hold",
                onToggleSelection = {},
                onDismiss = {},
            )
        }
    }
}
