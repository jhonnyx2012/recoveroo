package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.ExerciseSummary
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_exercise_numbered_format
import com.jhonnyb.recoveroo.generated.resources.routine_metadata_summary
import com.jhonnyb.recoveroo.generated.resources.routine_metadata_summary_empty
import com.jhonnyb.recoveroo.generated.resources.routine_metadata_summary_single
import com.jhonnyb.recoveroo.generated.resources.today_completed_badge
import com.jhonnyb.recoveroo.generated.resources.today_completed_repeat_action
import com.jhonnyb.recoveroo.generated.resources.today_hidden_exercises_more
import com.jhonnyb.recoveroo.generated.resources.today_start_session
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTargetDescription
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.animation.localizedRoutineName
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RoutineSummaryCard(
    routine: RoutineOverview,
    onStartSession: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RoutineCardHeader(routine = routine)
            RoutineEquipmentRow(
                equipment = routine.requiredEquipment,
                modifier = Modifier.fillMaxWidth(),
            )
            RoutineExercisePreviewList(
                visibleExercises = routine.visibleExercises,
                hiddenExerciseCount = routine.hiddenExerciseCount,
            )
            RoutineStartActionButton(
                isGoalMetToday = routine.isGoalMetToday,
                enabled = routine.canStartSession,
                onClick = { onStartSession(routine.identifier) },
            )
        }
    }
}

@Composable
private fun RoutineCardHeader(routine: RoutineOverview) {
    val palette = LocalAppPalette.current
    val metadataText = when (routine.exercises.size) {
        0 -> stringResource(
            Res.string.routine_metadata_summary_empty,
            routine.breakDurationSeconds,
        )

        1 -> stringResource(
            Res.string.routine_metadata_summary_single,
            routine.estimatedMinutes,
            routine.breakDurationSeconds,
        )

        else -> stringResource(
            Res.string.routine_metadata_summary,
            routine.exercises.size,
            routine.estimatedMinutes,
            routine.breakDurationSeconds,
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = localizedRoutineName(routine.name),
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metadataText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
        DailyProgressBadge(routine = routine)
    }
}

@Composable
private fun DailyProgressBadge(routine: RoutineOverview) {
    val palette = LocalAppPalette.current
    val isPartialProgress = routine.completedSessionsToday > 0 && !routine.isGoalMetToday
    val backgroundColor = if (isPartialProgress) palette.secondarySoft else palette.primarySoft
    val contentColor = if (isPartialProgress) palette.secondary else palette.primary
    val badgeText = if (routine.isGoalMetToday) {
        stringResource(Res.string.today_completed_badge, routine.dailyProgressBadge)
    } else {
        routine.dailyProgressBadge
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}

@Composable
private fun RoutineExercisePreviewList(
    visibleExercises: List<ExerciseSummary>,
    hiddenExerciseCount: Int,
) {
    val palette = LocalAppPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        visibleExercises.forEach { exercise ->
            RoutineExercisePreviewRow(exercise = exercise)
        }
        if (hiddenExerciseCount > 0) {
            Text(
                text = pluralStringResource(
                    Res.plurals.today_hidden_exercises_more,
                    hiddenExerciseCount,
                    hiddenExerciseCount,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun RoutineExercisePreviewRow(exercise: ExerciseSummary) {
    val palette = LocalAppPalette.current
    val resolvedTitle = localizedExerciseTitle(
        mediaKey = exercise.mediaKey,
        fallbackName = exercise.title,
    )
    val resolvedTarget = localizedExerciseTargetDescription(exercise)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(
                Res.string.routine_exercise_numbered_format,
                exercise.orderNumber,
                resolvedTitle,
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Text(
            text = resolvedTarget,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun RoutineStartActionButton(
    isGoalMetToday: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current

    if (isGoalMetToday) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.primarySoft,
                contentColor = palette.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Text(
                text = stringResource(Res.string.today_completed_repeat_action),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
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
                text = stringResource(Res.string.today_start_session),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Preview
@Composable
private fun RoutineSummaryCardPreview() {
    AppTheme {
        RoutineSummaryCard(
            routine = RoutineOverview.sampleLowerBackRecovery(),
            onStartSession = {},
        )
    }
}
