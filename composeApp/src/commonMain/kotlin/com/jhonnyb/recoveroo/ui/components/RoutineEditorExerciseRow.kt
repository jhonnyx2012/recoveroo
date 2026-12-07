package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.generated.resources.Res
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
import com.jhonnyb.recoveroo.generated.resources.routines_edit_action
import com.jhonnyb.recoveroo.presentation.editor.EditableRoutineExerciseUiModel
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun RoutineEditorExerciseRow(
    exercise: EditableRoutineExerciseUiModel,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onEdit),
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
                    text = localizedExerciseTitle(
                        mediaKey = exercise.mediaKey,
                        fallbackName = exercise.name,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = exerciseTargetSummaryLabel(exercise),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (palette.isDark) palette.surfaceVariant else palette.surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.routines_edit_action),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = if (palette.isDark) palette.textPrimary else palette.primary,
                )
            }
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

@Preview
@Composable
private fun RoutineEditorExerciseRowPreview() {
    AppTheme {
        RoutineEditorExerciseRow(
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
                repetitionPaceSeconds = 4,
            ),
            onEdit = {},
        )
    }
}
