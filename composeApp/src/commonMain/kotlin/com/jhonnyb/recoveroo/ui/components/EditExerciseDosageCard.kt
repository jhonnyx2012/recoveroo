package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_decrease_content_description
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_decrement_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_dosage_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_duration_minutes
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_duration_minutes_seconds
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_duration_seconds
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_duration_bilateral_short_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_duration_short_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_duration_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_peak_short_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_hold_peak_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_increase_content_description
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_increment_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_pacing_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_rep_pace_short_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_rep_pace_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_reps_bilateral_short_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_reps_bilateral_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_reps_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_reps_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_seconds_value
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_sets_short_subtitle
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_sets_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_summary_with_duration
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_timed_hold_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_bilateral_timed_hold_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_reps_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_reps_single_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_timed_hold_multi_set
import com.jhonnyb.recoveroo.generated.resources.routine_editor_meta_timed_hold_single_set
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val DosagePillShape = RoundedCornerShape(999.dp)
private val StepperTileShape = RoundedCornerShape(18.dp)
private val TwoColumnStepperThreshold = 316.dp
private val StepperCircleLipOffset = 2.5.dp
private const val SECONDS_PER_MINUTE = 60
private const val MINIMUM_VISIBLE_REMAINDER_SECONDS = 10

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditExerciseDosageCard(
    draft: ExerciseEditDraft,
    isCompactHeight: Boolean,
    onAdjustRepetitions: (Int) -> Unit,
    onAdjustSets: (Int) -> Unit,
    onAdjustHoldSeconds: (Int) -> Unit,
    onAdjustRepetitionPaceSeconds: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val summaryText = formattedDraftDosageSummary(draft)

    RecoverooSurfaceCard(
        cornerRadius = if (isCompactHeight) 20.dp else 24.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompactHeight) 12.dp else 15.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 13.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.edit_exercise_dosage_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.textPrimary,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.accentText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(DosagePillShape)
                        .background(palette.primarySoft)
                        .border(1.dp, palette.cushionBorder, DosagePillShape)
                        .padding(horizontal = 11.dp, vertical = 3.dp),
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useTwoColumns = maxWidth >= TwoColumnStepperThreshold

                if (draft.mode == ExerciseExecutionMode.REPETITIONS) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StepperPairLayout(
                            useTwoColumns = useTwoColumns,
                            first = { tileModifier ->
                                StepperTile(
                                    title = stringResource(
                                        if (draft.isBilateral) {
                                            Res.string.edit_exercise_reps_bilateral_title
                                        } else {
                                            Res.string.edit_exercise_reps_title
                                        },
                                    ),
                                    subtitle = stringResource(
                                        if (draft.isBilateral) {
                                            Res.string.edit_exercise_reps_bilateral_short_subtitle
                                        } else {
                                            Res.string.edit_exercise_reps_subtitle
                                        },
                                    ),
                                    valueLabel = draft.targetRepetitions.toString(),
                                    canDecrement = draft.targetRepetitions > RoutineEditorState.MIN_REPETITIONS,
                                    canIncrement = draft.targetRepetitions < RoutineEditorState.MAX_REPETITIONS,
                                    onDecrement = { onAdjustRepetitions(-1) },
                                    onIncrement = { onAdjustRepetitions(1) },
                                    modifier = tileModifier,
                                )
                            },
                            second = { tileModifier ->
                                StepperTile(
                                    title = stringResource(Res.string.edit_exercise_sets_title),
                                    subtitle = stringResource(Res.string.edit_exercise_sets_short_subtitle),
                                    valueLabel = draft.sets.toString(),
                                    canDecrement = draft.sets > RoutineEditorState.MIN_SETS,
                                    canIncrement = draft.sets < RoutineEditorState.MAX_SETS,
                                    onDecrement = { onAdjustSets(-1) },
                                    onIncrement = { onAdjustSets(1) },
                                    modifier = tileModifier,
                                )
                            },
                        )

                        PacingSectionDivider()

                        StepperPairLayout(
                            useTwoColumns = useTwoColumns,
                            first = { tileModifier ->
                                StepperTile(
                                    title = stringResource(Res.string.edit_exercise_hold_peak_title),
                                    subtitle = stringResource(Res.string.edit_exercise_hold_peak_short_subtitle),
                                    valueLabel = stringResource(
                                        Res.string.edit_exercise_seconds_value,
                                        draft.holdSeconds,
                                    ),
                                    canDecrement = draft.holdSeconds > RoutineEditorState.MIN_PEAK_HOLD_SECONDS,
                                    canIncrement = draft.holdSeconds < RoutineEditorState.MAX_PEAK_HOLD_SECONDS,
                                    onDecrement = { onAdjustHoldSeconds(-1) },
                                    onIncrement = { onAdjustHoldSeconds(1) },
                                    modifier = tileModifier,
                                )
                            },
                            second = { tileModifier ->
                                StepperTile(
                                    title = stringResource(Res.string.edit_exercise_rep_pace_title),
                                    subtitle = stringResource(Res.string.edit_exercise_rep_pace_short_subtitle),
                                    valueLabel = stringResource(
                                        Res.string.edit_exercise_seconds_value,
                                        draft.repetitionPaceSeconds,
                                    ),
                                    canDecrement = draft.repetitionPaceSeconds > RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                                    canIncrement = draft.repetitionPaceSeconds < RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
                                    onDecrement = { onAdjustRepetitionPaceSeconds(-1) },
                                    onIncrement = { onAdjustRepetitionPaceSeconds(1) },
                                    modifier = tileModifier,
                                )
                            },
                        )
                    }
                } else {
                    StepperPairLayout(
                        useTwoColumns = useTwoColumns,
                        first = { tileModifier ->
                            StepperTile(
                                title = stringResource(Res.string.edit_exercise_hold_duration_title),
                                subtitle = stringResource(
                                    if (draft.isBilateral) {
                                        Res.string.edit_exercise_hold_duration_bilateral_short_subtitle
                                    } else {
                                        Res.string.edit_exercise_hold_duration_short_subtitle
                                    },
                                ),
                                valueLabel = stringResource(
                                    Res.string.edit_exercise_seconds_value,
                                    draft.holdSeconds,
                                ),
                                canDecrement = draft.holdSeconds > RoutineEditorState.MIN_TIMED_HOLD_SECONDS,
                                canIncrement = draft.holdSeconds < RoutineEditorState.MAX_TIMED_HOLD_SECONDS,
                                onDecrement = {
                                    onAdjustHoldSeconds(-RoutineEditorState.TIMED_HOLD_STEP_SECONDS)
                                },
                                onIncrement = {
                                    onAdjustHoldSeconds(RoutineEditorState.TIMED_HOLD_STEP_SECONDS)
                                },
                                modifier = tileModifier,
                            )
                        },
                        second = { tileModifier ->
                            StepperTile(
                                title = stringResource(Res.string.edit_exercise_sets_title),
                                subtitle = stringResource(Res.string.edit_exercise_sets_short_subtitle),
                                valueLabel = draft.sets.toString(),
                                canDecrement = draft.sets > RoutineEditorState.MIN_SETS,
                                canIncrement = draft.sets < RoutineEditorState.MAX_SETS,
                                onDecrement = { onAdjustSets(-1) },
                                onIncrement = { onAdjustSets(1) },
                                modifier = tileModifier,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperPairLayout(
    useTwoColumns: Boolean,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
) {
    if (useTwoColumns) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            first(Modifier.weight(1f))
            second(Modifier.weight(1f))
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            first(Modifier.fillMaxWidth())
            second(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun PacingSectionDivider() {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.edit_exercise_pacing_title),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.textMuted,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = palette.border,
        )
    }
}

@Composable
private fun StepperTile(
    title: String,
    subtitle: String,
    valueLabel: String,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val decreaseDesc = stringResource(Res.string.edit_exercise_decrease_content_description, title)
    val increaseDesc = stringResource(Res.string.edit_exercise_increase_content_description, title)

    Column(
        modifier = modifier
            .clip(StepperTileShape)
            .background(palette.surfaceVariant)
            .border(1.5.dp, palette.border, StepperTileShape)
            .padding(horizontal = 11.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TactileStepperButton(
                symbol = stringResource(Res.string.edit_exercise_decrement_action),
                description = decreaseDesc,
                enabled = canDecrement,
                onClick = onDecrement,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.widthIn(min = 36.dp),
            )
            TactileStepperButton(
                symbol = stringResource(Res.string.edit_exercise_increment_action),
                description = increaseDesc,
                enabled = canIncrement,
                onClick = onIncrement,
            )
        }
    }
}

@Composable
private fun TactileStepperButton(
    symbol: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val lipColor = palette.secondaryPillLip

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics { contentDescription = description }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .alpha(if (enabled) 1f else 0.36f)
                .then(
                    if (enabled) {
                        Modifier.drawBehind {
                            val lipPx = StepperCircleLipOffset.toPx()
                            drawCircle(
                                color = lipColor,
                                radius = size.minDimension * 0.5f,
                                center = Offset(size.width * 0.5f, size.height * 0.5f + lipPx),
                            )
                        }
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape)
                .background(palette.surface)
                .border(1.5.dp, palette.secondaryPillBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.accentText,
            )
        }
    }
}

@Composable
private fun formattedDraftDosageSummary(draft: ExerciseEditDraft): String {
    val dosagePart = when (draft.mode) {
        ExerciseExecutionMode.TIMED_HOLD -> when {
            draft.isBilateral && draft.sets > 1 -> stringResource(
                Res.string.routine_editor_meta_bilateral_timed_hold_multi_set,
                draft.holdSeconds,
                draft.sets,
            )
            draft.isBilateral -> stringResource(
                Res.string.routine_editor_meta_bilateral_timed_hold_single_set,
                draft.holdSeconds,
            )
            draft.sets > 1 -> stringResource(
                Res.string.routine_editor_meta_timed_hold_multi_set,
                draft.holdSeconds,
                draft.sets,
            )
            else -> stringResource(
                Res.string.routine_editor_meta_timed_hold_single_set,
                draft.holdSeconds,
            )
        }

        ExerciseExecutionMode.REPETITIONS -> when {
            draft.isBilateral && draft.sets > 1 -> stringResource(
                Res.string.routine_editor_meta_bilateral_multi_set,
                draft.targetRepetitions,
                draft.sets,
            )
            draft.isBilateral -> stringResource(
                Res.string.routine_editor_meta_bilateral_single_set,
                draft.targetRepetitions,
            )
            draft.sets > 1 -> stringResource(
                Res.string.routine_editor_meta_reps_multi_set,
                draft.targetRepetitions,
                draft.sets,
            )
            else -> stringResource(
                Res.string.routine_editor_meta_reps_single_set,
                draft.targetRepetitions,
            )
        }
    }

    val totalSeconds = draft.estimatedDurationSeconds()
    val durationLabel = if (totalSeconds < SECONDS_PER_MINUTE) {
        stringResource(Res.string.edit_exercise_duration_seconds, totalSeconds)
    } else {
        val minutes = totalSeconds / SECONDS_PER_MINUTE
        val remainderSeconds = totalSeconds % SECONDS_PER_MINUTE
        if (remainderSeconds >= MINIMUM_VISIBLE_REMAINDER_SECONDS) {
            stringResource(Res.string.edit_exercise_duration_minutes_seconds, minutes, remainderSeconds)
        } else {
            stringResource(Res.string.edit_exercise_duration_minutes, minutes)
        }
    }

    return stringResource(
        Res.string.edit_exercise_summary_with_duration,
        dosagePart,
        durationLabel,
    )
}

@Preview(widthDp = 390, heightDp = 340)
@Composable
private fun EditExerciseDosageCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            EditExerciseDosageCard(
                draft = ExerciseEditDraft(
                    itemId = "preview-1",
                    exerciseId = "ex-hip-abd",
                    name = "Standing Banded Hip Abduction",
                    bodyArea = BodyArea.HIPS_GLUTES,
                    isBilateral = true,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 10,
                    sets = 2,
                    holdSeconds = 3,
                    repetitionPaceSeconds = 5,
                    practitionerNote = "",
                ),
                isCompactHeight = false,
                onAdjustRepetitions = {},
                onAdjustSets = {},
                onAdjustHoldSeconds = {},
                onAdjustRepetitionPaceSeconds = {},
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
