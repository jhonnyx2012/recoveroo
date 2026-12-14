package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_decrement_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_duration_bilateral_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_duration_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_duration_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_peak_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_peak_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_increment_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_note_label
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_note_placeholder
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_remove_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_rep_pace_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_rep_pace_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_reps_bilateral_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_reps_bilateral_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_reps_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_reps_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_save_changes
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_seconds_value
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_sets_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_sets_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_subtitle_bilateral
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_subtitle_unilateral
import com.jhonnyb.recoveroo.generated.resources.exercise_preview_add_action
import com.jhonnyb.recoveroo.generated.resources.exercise_preview_breathing_label
import com.jhonnyb.recoveroo.generated.resources.exercise_preview_setup_label
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.ExerciseVariantOptionUiModel
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.components.CompactFormMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.ExerciseAnimationStage
import com.jhonnyb.recoveroo.ui.components.ExerciseVariationChipRow
import com.jhonnyb.recoveroo.ui.components.RecoverooDestructiveButton
import com.jhonnyb.recoveroo.ui.components.RecoverooModalBottomSheet
import com.jhonnyb.recoveroo.ui.components.RecoverooPrimaryButton
import com.jhonnyb.recoveroo.ui.components.RecoverooSheetHeader
import com.jhonnyb.recoveroo.ui.components.RoutineEquipmentRow
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.labelResource
import org.jetbrains.compose.resources.stringResource

private const val TIMED_HOLD_PREVIEW_CYCLE_MS = 4_800
private const val TIMED_HOLD_PREVIEW_PEAK_RATIO = 0.58f
private const val MIN_PREVIEW_CYCLE_MS = 3_200
private const val MAX_PREVIEW_CYCLE_MS = 6_500

@Composable
fun EditExerciseBottomSheet(
    draft: ExerciseEditDraft,
    isAlreadyInRoutine: Boolean,
    onSelectVariant: (String) -> Unit = {},
    onAdjustRepetitions: (Int) -> Unit,
    onAdjustSets: (Int) -> Unit,
    onAdjustHoldSeconds: (Int) -> Unit,
    onAdjustRepetitionPaceSeconds: (Int) -> Unit,
    onUpdatePractitionerNote: (String) -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    RecoverooModalBottomSheet(
        onDismissRequest = onDismiss,
    ) { dismissAnimated ->
        EditExerciseSheetContent(
            draft = draft,
            isAlreadyInRoutine = isAlreadyInRoutine,
            onSelectVariant = onSelectVariant,
            onAdjustRepetitions = onAdjustRepetitions,
            onAdjustSets = onAdjustSets,
            onAdjustHoldSeconds = onAdjustHoldSeconds,
            onAdjustRepetitionPaceSeconds = onAdjustRepetitionPaceSeconds,
            onUpdatePractitionerNote = onUpdatePractitionerNote,
            onDismiss = { dismissAnimated(onDismiss) },
            onSave = { dismissAnimated(onSave) },
            onRemove = { dismissAnimated(onRemove) },
        )
    }
}

@Composable
internal fun EditExerciseSheetContent(
    draft: ExerciseEditDraft,
    isAlreadyInRoutine: Boolean = true,
    onSelectVariant: (String) -> Unit = {},
    onAdjustRepetitions: (Int) -> Unit = {},
    onAdjustSets: (Int) -> Unit = {},
    onAdjustHoldSeconds: (Int) -> Unit = {},
    onAdjustRepetitionPaceSeconds: (Int) -> Unit = {},
    onUpdatePractitionerNote: (String) -> Unit = {},
    onDismiss: () -> Unit = {},
    onSave: () -> Unit = {},
    onRemove: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val copy = remember(draft.mediaKey) { ExerciseCopyCatalog.resolveOrNull(draft.mediaKey) }
    val requiredEquipment = draft.requiredEquipment

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = CompactFormMaxContentWidth)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EditExerciseSheetHeader(
                    draft = draft,
                    onDismiss = onDismiss,
                )
                if (draft.mediaKey.isNotBlank()) {
                    ExerciseAnimationPreviewCard(draft = draft)
                }
                if (draft.availableVariants.size > 1) {
                    ExerciseVariationChipRow(
                        selectedExerciseId = draft.exerciseId,
                        variants = draft.availableVariants,
                        onSelectVariant = onSelectVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (requiredEquipment.isNotEmpty()) {
                    RoutineEquipmentRow(
                        equipment = requiredEquipment,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                EditExerciseStepperList(
                    draft = draft,
                    onAdjustRepetitions = onAdjustRepetitions,
                    onAdjustSets = onAdjustSets,
                    onAdjustHoldSeconds = onAdjustHoldSeconds,
                    onAdjustRepetitionPaceSeconds = onAdjustRepetitionPaceSeconds,
                )
                PractitionerNoteCard(
                    note = draft.practitionerNote,
                    onNoteChange = onUpdatePractitionerNote,
                )
                if (copy != null) {
                    ExerciseSetupGuidanceCard(
                        setupText = stringResource(copy.setupInstruction),
                        breathingText = stringResource(copy.breathingCue),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (isAlreadyInRoutine) {
                    RecoverooDestructiveButton(
                        text = stringResource(Res.string.edit_exercise_remove_action),
                        onClick = onRemove,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                    )
                }
            }
            HorizontalDivider(color = palette.border, thickness = 1.dp)
            EditExerciseStickyPrimaryAction(
                isAlreadyInRoutine = isAlreadyInRoutine,
                onSave = onSave,
            )
        }
    }
}

@Composable
private fun ExerciseAnimationPreviewCard(
    draft: ExerciseEditDraft,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val cycleDurationMs = remember(draft.mode, draft.repetitionPaceSeconds) {
        if (draft.mode == ExerciseExecutionMode.TIMED_HOLD) {
            TIMED_HOLD_PREVIEW_CYCLE_MS
        } else {
            (draft.repetitionPaceSeconds * 1_000)
                .coerceIn(MIN_PREVIEW_CYCLE_MS, MAX_PREVIEW_CYCLE_MS)
        }
    }
    val peakHoldRatio = remember(draft.mode, draft.holdSeconds, draft.repetitionPaceSeconds) {
        if (draft.mode == ExerciseExecutionMode.TIMED_HOLD) {
            TIMED_HOLD_PREVIEW_PEAK_RATIO
        } else {
            val pace = draft.repetitionPaceSeconds.coerceAtLeast(1).toFloat()
            (draft.holdSeconds.toFloat() / pace).coerceIn(0f, 0.65f)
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

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceVariant,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .fillMaxWidth()
            .height(204.dp),
    ) {
        ExerciseAnimationStage(
            mediaKey = draft.mediaKey,
            peakHoldRatio = peakHoldRatio,
            activeSide = ExerciseSide.LEFT,
            cycleProgressProvider = { cycleProgress },
        )
    }
}

@Composable
private fun ExerciseSetupGuidanceCard(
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
private fun EditExerciseSheetHeader(
    draft: ExerciseEditDraft,
    onDismiss: () -> Unit,
) {
    val areaLabel = stringResource(draft.bodyArea.labelResource())
    val subtitleText = stringResource(
        if (draft.isBilateral) {
            Res.string.edit_exercise_subtitle_bilateral
        } else {
            Res.string.edit_exercise_subtitle_unilateral
        },
        areaLabel,
    )

    RecoverooSheetHeader(
        title = localizedExerciseTitle(
            mediaKey = draft.mediaKey,
            fallbackName = draft.name,
        ),
        subtitle = subtitleText,
        onDismiss = onDismiss,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}

@Composable
private fun EditExerciseStepperList(
    draft: ExerciseEditDraft,
    onAdjustRepetitions: (Int) -> Unit,
    onAdjustSets: (Int) -> Unit,
    onAdjustHoldSeconds: (Int) -> Unit,
    onAdjustRepetitionPaceSeconds: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (draft.mode == ExerciseExecutionMode.REPETITIONS) {
            NumericStepperRow(
                title = stringResource(
                    if (draft.isBilateral) {
                        Res.string.edit_exercise_reps_bilateral_title
                    } else {
                        Res.string.edit_exercise_reps_title
                    },
                ),
                subtitle = stringResource(
                    if (draft.isBilateral) {
                        Res.string.edit_exercise_reps_bilateral_subtitle
                    } else {
                        Res.string.edit_exercise_reps_subtitle
                    },
                ),
                valueLabel = draft.targetRepetitions.toString(),
                canDecrement = draft.targetRepetitions > RoutineEditorState.MIN_REPETITIONS,
                canIncrement = draft.targetRepetitions < RoutineEditorState.MAX_REPETITIONS,
                onDecrement = { onAdjustRepetitions(-1) },
                onIncrement = { onAdjustRepetitions(1) },
            )
            NumericStepperRow(
                title = stringResource(Res.string.edit_exercise_sets_title),
                subtitle = stringResource(Res.string.edit_exercise_sets_subtitle),
                valueLabel = draft.sets.toString(),
                canDecrement = draft.sets > RoutineEditorState.MIN_SETS,
                canIncrement = draft.sets < RoutineEditorState.MAX_SETS,
                onDecrement = { onAdjustSets(-1) },
                onIncrement = { onAdjustSets(1) },
            )
            NumericStepperRow(
                title = stringResource(Res.string.edit_exercise_hold_peak_title),
                subtitle = stringResource(Res.string.edit_exercise_hold_peak_subtitle),
                valueLabel = stringResource(Res.string.edit_exercise_seconds_value, draft.holdSeconds),
                canDecrement = draft.holdSeconds > RoutineEditorState.MIN_PEAK_HOLD_SECONDS,
                canIncrement = draft.holdSeconds < RoutineEditorState.MAX_PEAK_HOLD_SECONDS,
                onDecrement = { onAdjustHoldSeconds(-1) },
                onIncrement = { onAdjustHoldSeconds(1) },
            )
            NumericStepperRow(
                title = stringResource(Res.string.edit_exercise_rep_pace_title),
                subtitle = stringResource(Res.string.edit_exercise_rep_pace_subtitle),
                valueLabel = stringResource(
                    Res.string.edit_exercise_seconds_value,
                    draft.repetitionPaceSeconds,
                ),
                canDecrement = draft.repetitionPaceSeconds > RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                canIncrement = draft.repetitionPaceSeconds < RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
                onDecrement = { onAdjustRepetitionPaceSeconds(-1) },
                onIncrement = { onAdjustRepetitionPaceSeconds(1) },
            )
        } else {
            NumericStepperRow(
                title = stringResource(Res.string.edit_exercise_hold_duration_title),
                subtitle = stringResource(
                    if (draft.isBilateral) {
                        Res.string.edit_exercise_hold_duration_bilateral_subtitle
                    } else {
                        Res.string.edit_exercise_hold_duration_subtitle
                    },
                ),
                valueLabel = stringResource(Res.string.edit_exercise_seconds_value, draft.holdSeconds),
                canDecrement = draft.holdSeconds > RoutineEditorState.MIN_TIMED_HOLD_SECONDS,
                canIncrement = draft.holdSeconds < RoutineEditorState.MAX_TIMED_HOLD_SECONDS,
                onDecrement = { onAdjustHoldSeconds(-RoutineEditorState.TIMED_HOLD_STEP_SECONDS) },
                onIncrement = { onAdjustHoldSeconds(RoutineEditorState.TIMED_HOLD_STEP_SECONDS) },
            )
            NumericStepperRow(
                title = stringResource(Res.string.edit_exercise_sets_title),
                subtitle = stringResource(Res.string.edit_exercise_sets_subtitle),
                valueLabel = draft.sets.toString(),
                canDecrement = draft.sets > RoutineEditorState.MIN_SETS,
                canIncrement = draft.sets < RoutineEditorState.MAX_SETS,
                onDecrement = { onAdjustSets(-1) },
                onIncrement = { onAdjustSets(1) },
            )
        }
    }
}

@Composable
private fun NumericStepperRow(
    title: String,
    subtitle: String,
    valueLabel: String,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    color = palette.textPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = palette.textMuted,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StepperCircleButton(
                    symbol = stringResource(Res.string.edit_exercise_decrement_action),
                    enabled = canDecrement,
                    onClick = onDecrement,
                )
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 36.dp),
                )
                StepperCircleButton(
                    symbol = stringResource(Res.string.edit_exercise_increment_action),
                    enabled = canIncrement,
                    onClick = onIncrement,
                )
            }
        }
    }
}

@Composable
private fun StepperCircleButton(
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .size(36.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(CircleShape)
            .background(palette.surfaceVariant)
            .border(1.dp, palette.border, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
        )
    }
}

@Composable
private fun PractitionerNoteCard(
    note: String,
    onNoteChange: (String) -> Unit,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(Res.string.edit_exercise_note_label),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.primary,
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                if (note.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.edit_exercise_note_placeholder),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = palette.textHint,
                    )
                }
                BasicTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    minLines = 2,
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        color = palette.textPrimary,
                    ),
                    cursorBrush = SolidColor(palette.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun EditExerciseStickyPrimaryAction(
    isAlreadyInRoutine: Boolean,
    onSave: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        RecoverooPrimaryButton(
            text = stringResource(
                if (isAlreadyInRoutine) {
                    Res.string.edit_exercise_save_changes
                } else {
                    Res.string.exercise_preview_add_action
                },
            ),
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(widthDp = 402, heightDp = 820)
@Composable
private fun EditExerciseBottomSheetPreview() {
    AppTheme {
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            color = LocalAppPalette.current.canvas,
        ) {
            EditExerciseSheetContent(
                draft = ExerciseEditDraft(
                    itemId = "preview-1",
                    exerciseId = "ex-glute-bridge",
                    name = "Glute Bridge",
                    bodyArea = BodyArea.HIPS_GLUTES,
                    isBilateral = false,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 6,
                    sets = 1,
                    holdSeconds = 3,
                    repetitionPaceSeconds = 6,
                    practitionerNote = "Press gently through heels.",
                    mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                    familyId = "fam-glute-bridge",
                    requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
                    availableVariants = listOf(
                        ExerciseVariantOptionUiModel(
                            exerciseId = "ex-glute-bridge",
                            mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                            fallbackName = "Glute Bridge",
                            variantLabel = "Standard",
                        ),
                        ExerciseVariantOptionUiModel(
                            exerciseId = "ex-hamstring-bridge",
                            mediaKey = ExerciseMediaKeys.HAMSTRING_BRIDGE,
                            fallbackName = "Hamstring Bridge",
                            variantLabel = "Hamstring",
                        ),
                    ),
                ),
                isAlreadyInRoutine = true,
            )
        }
    }
}
