package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.ExerciseSummary
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_show_less_exercises
import com.jhonnyb.recoveroo.generated.resources.routine_show_more_exercises
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTargetDescription
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val CHEVRON_LEFT_X = 0.18f
private const val CHEVRON_MID_X = 0.50f
private const val CHEVRON_RIGHT_X = 0.82f
private const val CHEVRON_LOW_Y = 0.68f
private const val CHEVRON_HIGH_Y = 0.34f
private const val CHEVRON_EXPANDED_DEGREES = 180f
private const val REVEAL_FADE_IN_MS = 220
private const val REVEAL_FADE_IN_DELAY_MS = 70
private const val HIDE_FADE_OUT_MS = 140
private const val LABEL_FADE_IN_MS = 180
private const val LABEL_FADE_OUT_MS = 120
private val MinimumToggleTouchHeight = 48.dp
private val ExerciseRowSpacing = 8.dp
private val CompactToggleClearanceAbove = 60.dp
private val StandardToggleClearanceAbove = 84.dp
private val ToggleClearanceBottomMargin = 12.dp
private val ExpansionSizeSpec = spring<IntSize>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)
private val ChevronRotationSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

/**
 * Recessed exercise list shared by Today and Routines cards: shows the first
 * [RoutineOverview.MAXIMUM_VISIBLE_EXERCISES] moves and smoothly reveals / hides the rest.
 */
@Composable
internal fun RoutineExercisePreviewWell(
    routine: RoutineOverview,
    isExpanded: Boolean,
    isCompactWidth: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val hiddenExerciseCount = routine.hiddenExerciseCount
    val hasToggle = hiddenExerciseCount > 0
    val horizontalPad = if (isCompactWidth) 12.dp else 14.dp
    val expansionState = remember(routine.identifier) { MutableTransitionState(isExpanded) }
    expansionState.targetState = isExpanded

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceVariant)
            .padding(
                start = horizontalPad,
                end = horizontalPad,
                top = 12.dp,
                bottom = if (hasToggle) 2.dp else 12.dp,
            ),
    ) {
        RoutineExerciseRows(exercises = routine.visibleExercises, isCompactWidth = isCompactWidth)
        if (hasToggle) {
            AnimatedVisibility(
                visibleState = expansionState,
                enter = expandVertically(animationSpec = ExpansionSizeSpec, expandFrom = Alignment.Top) +
                    fadeIn(animationSpec = tween(REVEAL_FADE_IN_MS, delayMillis = REVEAL_FADE_IN_DELAY_MS)),
                exit = shrinkVertically(animationSpec = ExpansionSizeSpec, shrinkTowards = Alignment.Top) +
                    fadeOut(animationSpec = tween(HIDE_FADE_OUT_MS)),
            ) {
                RoutineExerciseRows(
                    exercises = remember(routine) { routine.exercises.drop(routine.visibleExercises.size) },
                    isCompactWidth = isCompactWidth,
                    modifier = Modifier.padding(top = ExerciseRowSpacing),
                )
            }
            RoutineExerciseExpandToggle(
                hiddenExerciseCount = hiddenExerciseCount,
                expansionState = expansionState,
                isCompactWidth = isCompactWidth,
                onClick = onToggleExpanded,
            )
        }
    }
}

@Composable
private fun RoutineExerciseRows(
    exercises: List<ExerciseSummary>,
    isCompactWidth: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ExerciseRowSpacing),
    ) {
        exercises.forEach { exercise ->
            RoutineExercisePreviewRow(exercise = exercise, isCompactWidth = isCompactWidth)
        }
    }
}

@Composable
private fun RoutineExerciseExpandToggle(
    hiddenExerciseCount: Int,
    expansionState: MutableTransitionState<Boolean>,
    isCompactWidth: Boolean,
    onClick: () -> Unit,
) {
    val density = LocalDensity.current
    val isCompactHeight = LocalAdaptiveWindowLayout.current.isCompactHeight
    val bottomDockPadding = LocalBottomBarContentPadding.current
    val isExpanded = expansionState.targetState
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var hasToggledOnce by remember { mutableStateOf(false) }
    val startOffset = if (isCompactWidth) 14.5.dp else 16.5.dp
    val clearanceAbove = if (isCompactHeight) CompactToggleClearanceAbove else StandardToggleClearanceAbove
    val clearanceBelow = bottomDockPadding + ToggleClearanceBottomMargin

    // After "Show less" settles, keep the toggle on screen (clear of the collapsed header and the
    // floating dock) so the reader never loses their place when a long list folds away above them.
    LaunchedEffect(isExpanded) {
        if (!hasToggledOnce || isExpanded) return@LaunchedEffect
        snapshotFlow { expansionState.isIdle }.first { it }
        bringIntoViewRequester.bringIntoView(
            with(density) {
                Rect(
                    left = 0f,
                    top = -clearanceAbove.toPx(),
                    right = 1f,
                    bottom = (MinimumToggleTouchHeight + clearanceBelow).toPx(),
                )
            },
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = MinimumToggleTouchHeight)
            .bringIntoViewRequester(bringIntoViewRequester)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button) {
                hasToggledOnce = true
                onClick()
            }
            .padding(start = startOffset, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        RoutineExpandToggleLabel(isExpanded = isExpanded, hiddenExerciseCount = hiddenExerciseCount)
        RoutineExpandChevron(isExpanded = isExpanded)
    }
}

@Composable
private fun RoutineExpandToggleLabel(
    isExpanded: Boolean,
    hiddenExerciseCount: Int,
) {
    val palette = LocalAppPalette.current
    AnimatedContent(
        targetState = isExpanded,
        transitionSpec = { fadeIn(tween(LABEL_FADE_IN_MS)) togetherWith fadeOut(tween(LABEL_FADE_OUT_MS)) },
        label = "routineExpandLabel",
    ) { showLessLabel ->
        Text(
            text = if (showLessLabel) {
                stringResource(Res.string.routine_show_less_exercises)
            } else {
                pluralStringResource(
                    Res.plurals.routine_show_more_exercises,
                    hiddenExerciseCount,
                    hiddenExerciseCount,
                )
            },
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.accentText,
            maxLines = 1,
        )
    }
}

@Composable
private fun RoutineExpandChevron(isExpanded: Boolean) {
    val palette = LocalAppPalette.current
    val chevronPath = remember { Path() }
    val chevronRotation = animateFloatAsState(
        targetValue = if (isExpanded) CHEVRON_EXPANDED_DEGREES else 0f,
        animationSpec = ChevronRotationSpec,
    )
    Canvas(
        modifier = Modifier
            .size(12.dp)
            .graphicsLayer { rotationZ = chevronRotation.value },
    ) {
        chevronPath.reset()
        chevronPath.moveTo(size.width * CHEVRON_LEFT_X, size.height * CHEVRON_HIGH_Y)
        chevronPath.lineTo(size.width * CHEVRON_MID_X, size.height * CHEVRON_LOW_Y)
        chevronPath.lineTo(size.width * CHEVRON_RIGHT_X, size.height * CHEVRON_HIGH_Y)
        drawPath(
            path = chevronPath,
            color = palette.accentText,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun RoutineExercisePreviewRow(
    exercise: ExerciseSummary,
    isCompactWidth: Boolean,
) {
    val palette = LocalAppPalette.current
    val resolvedTitle = localizedExerciseTitle(
        mediaKey = exercise.mediaKey,
        fallbackName = exercise.title,
    )
    val resolvedTarget = localizedExerciseTargetDescription(exercise)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.5.dp)
                .clip(CircleShape)
                .background(palette.primary),
        )
        Spacer(modifier = Modifier.width(if (isCompactWidth) 8.dp else 10.dp))
        Text(
            text = resolvedTitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = if (isCompactWidth) 15.sp else 16.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Text(
            text = resolvedTarget,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = palette.textMuted,
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 380)
@Composable
private fun RoutineExercisePreviewWellPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.surface) {
            RoutineExercisePreviewWell(
                routine = RoutineOverview.sampleLowerBackRecovery(),
                isExpanded = true,
                isCompactWidth = true,
                onToggleExpanded = {},
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
