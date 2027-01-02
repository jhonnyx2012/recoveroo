package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_add_action
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_added_action
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_added_count
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_customize_action
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_variations_count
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
import com.jhonnyb.recoveroo.presentation.picker.ExercisePickerItemUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.labelResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val PickerCardShape = RoundedCornerShape(22.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val PickerStageHeight = 116.dp

@Composable
fun ExercisePickerCard(
    exercise: ExercisePickerItemUiModel,
    isPlaying: Boolean,
    onTogglePreview: () -> Unit,
    onCustomize: () -> Unit,
    onToggleSelection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val exerciseTitle = localizedExerciseTitle(
        mediaKey = exercise.mediaKey,
        fallbackName = exercise.name,
    )
    val cardBorderColor = if (exercise.isSelected || isPlaying) palette.primary else palette.border

    Surface(
        shape = PickerCardShape,
        color = palette.surface,
        border = BorderStroke(1.5.dp, cardBorderColor),
        shadowElevation = 0.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PickerCardBadgeRow(
                bodyArea = exercise.bodyArea,
                variantCount = exercise.variantCount,
            )
            ExercisePreviewStageWell(
                mediaKey = exercise.mediaKey,
                exerciseTitle = exerciseTitle,
                mode = exercise.defaultMode,
                holdSeconds = exercise.defaultHoldSeconds,
                repetitionPaceSeconds = exercise.defaultRepetitionPaceSeconds.roundToInt(),
                isPlaying = isPlaying,
                onTogglePreview = onTogglePreview,
                height = PickerStageHeight,
                highlightedBorder = exercise.isSelected || isPlaying,
            )
            PickerCardDetailsBlock(
                exerciseTitle = exerciseTitle,
                exercise = exercise,
                onCustomize = onCustomize,
            )
            PickerCardFooterRow(
                isSelected = exercise.isSelected,
                selectedVariantCount = exercise.selectedVariantCount,
                onCustomize = onCustomize,
                onToggleSelection = onToggleSelection,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerCardBadgeRow(
    bodyArea: BodyArea,
    variantCount: Int,
) {
    val palette = LocalAppPalette.current

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(bodyArea.labelResource()),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .clip(PillShape)
                .background(palette.surfaceVariant)
                .border(1.dp, palette.border, PillShape)
                .padding(horizontal = 10.dp, vertical = 3.dp),
        )
        if (variantCount > 1) {
            Text(
                text = pluralStringResource(
                    Res.plurals.exercise_picker_variations_count,
                    variantCount,
                    variantCount,
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.accentText,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .clip(PillShape)
                    .background(palette.primarySoft)
                    .border(1.dp, palette.cushionBorder, PillShape)
                    .padding(horizontal = 10.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun PickerCardDetailsBlock(
    exerciseTitle: String,
    exercise: ExercisePickerItemUiModel,
    onCustomize: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onCustomize)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = exerciseTitle,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 21.sp,
            ),
            color = palette.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = pickerExerciseTargetSummary(exercise),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PickerCardFooterRow(
    isSelected: Boolean,
    selectedVariantCount: Int,
    onCustomize: () -> Unit,
    onToggleSelection: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button, onClick = onCustomize)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.exercise_picker_customize_action),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.accentText,
                maxLines = 1,
            )
            CustomizeChevronIcon(color = palette.accentText)
        }

        SelectionTogglePill(
            isSelected = isSelected,
            selectedVariantCount = selectedVariantCount,
            onClick = onToggleSelection,
        )
    }
}

@Composable
private fun SelectionTogglePill(
    isSelected: Boolean,
    selectedVariantCount: Int,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val backgroundColor = if (isSelected) palette.primary else palette.primarySoft
    val borderColor = if (isSelected) palette.primaryDeep else palette.secondaryPillBorder
    val contentColor = if (isSelected) palette.onPrimary else palette.accentText

    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(PillShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(PillShape)
                .background(backgroundColor)
                .border(1.5.dp, borderColor, PillShape)
                .padding(horizontal = 15.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = when {
                    selectedVariantCount > 1 -> stringResource(
                        Res.string.exercise_picker_added_count,
                        selectedVariantCount,
                    )

                    isSelected -> stringResource(Res.string.exercise_picker_added_action)
                    else -> stringResource(Res.string.exercise_picker_add_action)
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CustomizeChevronIcon(color: Color) {
    val chevronPath = remember { Path() }
    Canvas(modifier = Modifier.size(12.dp)) {
        chevronPath.reset()
        chevronPath.moveTo(size.width * 0.34f, size.height * 0.2f)
        chevronPath.lineTo(size.width * 0.68f, size.height * 0.5f)
        chevronPath.lineTo(size.width * 0.34f, size.height * 0.8f)
        drawPath(
            path = chevronPath,
            color = color,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
private fun pickerExerciseTargetSummary(exercise: ExercisePickerItemUiModel): String {
    val singleSet = exercise.defaultSets <= 1
    return when (exercise.defaultMode) {
        ExerciseExecutionMode.TIMED_HOLD -> when {
            exercise.isBilateral && singleSet -> stringResource(
                Res.string.routine_editor_meta_bilateral_timed_hold_single_set,
                exercise.defaultHoldSeconds,
            )

            exercise.isBilateral -> stringResource(
                Res.string.routine_editor_meta_bilateral_timed_hold_multi_set,
                exercise.defaultHoldSeconds,
                exercise.defaultSets,
            )

            singleSet -> stringResource(
                Res.string.routine_editor_meta_timed_hold_single_set,
                exercise.defaultHoldSeconds,
            )

            else -> stringResource(
                Res.string.routine_editor_meta_timed_hold_multi_set,
                exercise.defaultHoldSeconds,
                exercise.defaultSets,
            )
        }

        ExerciseExecutionMode.REPETITIONS -> when {
            exercise.isBilateral && exercise.defaultHoldSeconds > 0 && singleSet -> stringResource(
                Res.string.routine_editor_meta_bilateral_hold_single_set,
                exercise.defaultRepetitions,
                exercise.defaultHoldSeconds,
            )

            exercise.isBilateral && exercise.defaultHoldSeconds > 0 -> stringResource(
                Res.string.routine_editor_meta_bilateral_hold_multi_set,
                exercise.defaultRepetitions,
                exercise.defaultSets,
                exercise.defaultHoldSeconds,
            )

            exercise.isBilateral && singleSet -> stringResource(
                Res.string.routine_editor_meta_bilateral_single_set,
                exercise.defaultRepetitions,
            )

            exercise.isBilateral -> stringResource(
                Res.string.routine_editor_meta_bilateral_multi_set,
                exercise.defaultRepetitions,
                exercise.defaultSets,
            )

            exercise.defaultHoldSeconds > 0 && singleSet -> stringResource(
                Res.string.routine_editor_meta_reps_hold_single_set,
                exercise.defaultRepetitions,
                exercise.defaultHoldSeconds,
            )

            exercise.defaultHoldSeconds > 0 -> stringResource(
                Res.string.routine_editor_meta_reps_hold_multi_set,
                exercise.defaultRepetitions,
                exercise.defaultSets,
                exercise.defaultHoldSeconds,
            )

            singleSet -> stringResource(
                Res.string.routine_editor_meta_reps_single_set,
                exercise.defaultRepetitions,
            )

            else -> stringResource(
                Res.string.routine_editor_meta_reps_multi_set,
                exercise.defaultRepetitions,
                exercise.defaultSets,
            )
        }
    }
}

@Preview(widthDp = 300, heightDp = 320)
@Composable
private fun ExercisePickerCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ExercisePickerCard(
                exercise = ExercisePickerItemUiModel(
                    id = "ex-standing-banded-hip-abd",
                    name = "Standing Banded Hip Abduction",
                    bodyArea = BodyArea.ELBOW_WRIST_HAND,
                    mediaKey = ExerciseMediaKeys.BIRD_DOG,
                    isBilateral = true,
                    defaultMode = ExerciseExecutionMode.REPETITIONS,
                    defaultRepetitions = 10,
                    defaultSets = 2,
                    defaultHoldSeconds = 3,
                    isSelected = true,
                    variantCount = 3,
                    selectedVariantCount = 1,
                ),
                isPlaying = true,
                onTogglePreview = {},
                onCustomize = {},
                onToggleSelection = {},
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}
