package com.jhonnyb.recoveroo.ui.dialogs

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_close_action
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
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorIntent
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.components.CompactFormMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.RecoverooModalBottomSheet
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.labelResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun EditExerciseBottomSheet(
    draft: ExerciseEditDraft,
    onIntent: (RoutineEditorIntent) -> Unit,
) {
    RecoverooModalBottomSheet(
        onDismissRequest = { onIntent(RoutineEditorIntent.DismissExerciseEditor) },
    ) { dismissAnimated ->
        EditExerciseSheetContent(
            draft = draft,
            onIntent = onIntent,
            onDismiss = { dismissAnimated { onIntent(RoutineEditorIntent.DismissExerciseEditor) } },
            onSave = { dismissAnimated { onIntent(RoutineEditorIntent.SaveExerciseDraft) } },
            onRemove = { dismissAnimated { onIntent(RoutineEditorIntent.RemoveEditingExercise) } },
        )
    }
}

@Composable
internal fun EditExerciseSheetContent(
    draft: ExerciseEditDraft,
    onIntent: (RoutineEditorIntent) -> Unit,
    onDismiss: () -> Unit = { onIntent(RoutineEditorIntent.DismissExerciseEditor) },
    onSave: () -> Unit = { onIntent(RoutineEditorIntent.SaveExerciseDraft) },
    onRemove: () -> Unit = { onIntent(RoutineEditorIntent.RemoveEditingExercise) },
    modifier: Modifier = Modifier,
) {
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
            EditExerciseSheetHeader(
                draft = draft,
                onDismiss = onDismiss,
            )
            EditExerciseStepperList(
                draft = draft,
                onIntent = onIntent,
            )
            PractitionerNoteCard(
                note = draft.practitionerNote,
                onNoteChange = { note ->
                    onIntent(RoutineEditorIntent.UpdateDraftPractitionerNote(note))
                },
            )
            EditExerciseSheetActions(
                onSave = onSave,
                onRemove = onRemove,
            )
        }
    }
}

@Composable
private fun EditExerciseSheetHeader(
    draft: ExerciseEditDraft,
    onDismiss: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val areaLabel = stringResource(draft.bodyArea.labelResource())
    val subtitleText = stringResource(
        if (draft.isBilateral) {
            Res.string.edit_exercise_subtitle_bilateral
        } else {
            Res.string.edit_exercise_subtitle_unilateral
        },
        areaLabel,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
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
                text = draft.name,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
            )
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
        Box(
            modifier = Modifier
                .size(36.dp)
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
private fun EditExerciseStepperList(
    draft: ExerciseEditDraft,
    onIntent: (RoutineEditorIntent) -> Unit,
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
                onDecrement = { onIntent(RoutineEditorIntent.AdjustDraftRepetitions(-1)) },
                onIncrement = { onIntent(RoutineEditorIntent.AdjustDraftRepetitions(1)) },
            )
            NumericStepperRow(
                title = stringResource(Res.string.edit_exercise_sets_title),
                subtitle = stringResource(Res.string.edit_exercise_sets_subtitle),
                valueLabel = draft.sets.toString(),
                canDecrement = draft.sets > RoutineEditorState.MIN_SETS,
                canIncrement = draft.sets < RoutineEditorState.MAX_SETS,
                onDecrement = { onIntent(RoutineEditorIntent.AdjustDraftSets(-1)) },
                onIncrement = { onIntent(RoutineEditorIntent.AdjustDraftSets(1)) },
            )
            NumericStepperRow(
                title = stringResource(Res.string.edit_exercise_hold_peak_title),
                subtitle = stringResource(Res.string.edit_exercise_hold_peak_subtitle),
                valueLabel = stringResource(Res.string.edit_exercise_seconds_value, draft.holdSeconds),
                canDecrement = draft.holdSeconds > RoutineEditorState.MIN_PEAK_HOLD_SECONDS,
                canIncrement = draft.holdSeconds < RoutineEditorState.MAX_PEAK_HOLD_SECONDS,
                onDecrement = { onIntent(RoutineEditorIntent.AdjustDraftHoldSeconds(-1)) },
                onIncrement = { onIntent(RoutineEditorIntent.AdjustDraftHoldSeconds(1)) },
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
                onDecrement = { onIntent(RoutineEditorIntent.AdjustDraftRepetitionPaceSeconds(-1)) },
                onIncrement = { onIntent(RoutineEditorIntent.AdjustDraftRepetitionPaceSeconds(1)) },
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
                onDecrement = {
                    onIntent(
                        RoutineEditorIntent.AdjustDraftHoldSeconds(
                            -RoutineEditorState.TIMED_HOLD_STEP_SECONDS,
                        ),
                    )
                },
                onIncrement = {
                    onIntent(
                        RoutineEditorIntent.AdjustDraftHoldSeconds(
                            RoutineEditorState.TIMED_HOLD_STEP_SECONDS,
                        ),
                    )
                },
            )
            NumericStepperRow(
                title = stringResource(Res.string.edit_exercise_sets_title),
                subtitle = stringResource(Res.string.edit_exercise_sets_subtitle),
                valueLabel = draft.sets.toString(),
                canDecrement = draft.sets > RoutineEditorState.MIN_SETS,
                canIncrement = draft.sets < RoutineEditorState.MAX_SETS,
                onDecrement = { onIntent(RoutineEditorIntent.AdjustDraftSets(-1)) },
                onIncrement = { onIntent(RoutineEditorIntent.AdjustDraftSets(1)) },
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
                        color = palette.textMuted,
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
private fun EditExerciseSheetActions(
    onSave: () -> Unit,
    onRemove: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Button(
            onClick = onSave,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(
                text = stringResource(Res.string.edit_exercise_save_changes),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        TextButton(onClick = onRemove) {
            Text(
                text = stringResource(Res.string.edit_exercise_remove_action),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                color = palette.secondary,
            )
        }
    }
}

@Preview(widthDp = 402, heightDp = 700)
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
                    exerciseId = "ex-bird-dog",
                    name = "Bird Dog",
                    bodyArea = BodyArea.CORE,
                    isBilateral = true,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 8,
                    sets = 1,
                    holdSeconds = 3,
                    repetitionPaceSeconds = 4,
                    practitionerNote = "Keep hips level. Stop if lower back pinches.",
                ),
                onIntent = {},
            )
        }
    }
}
