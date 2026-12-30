package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routines_card_cadence_meta
import com.jhonnyb.recoveroo.generated.resources.routines_card_draft_empty_meta
import com.jhonnyb.recoveroo.generated.resources.routines_card_draft_well_hint
import com.jhonnyb.recoveroo.generated.resources.routines_edit_action
import com.jhonnyb.recoveroo.generated.resources.today_play_routine
import com.jhonnyb.recoveroo.generated.resources.today_repeat_routine
import com.jhonnyb.recoveroo.generated.resources.today_routine_done_meta
import com.jhonnyb.recoveroo.generated.resources.today_routine_duration_min
import com.jhonnyb.recoveroo.generated.resources.today_routine_moves
import com.jhonnyb.recoveroo.generated.resources.today_routine_progress_meta
import com.jhonnyb.recoveroo.ui.animation.localizedRoutineName
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val CREST_SUBTITLE_ALPHA = 0.85f
private val EditPillShape = RoundedCornerShape(999.dp)
private val TactileEditButtonHeight = 56.dp
private val TactileEditBottomLip = 3.5.dp

@Composable
fun RoutineSummaryCard(
    routine: RoutineOverview,
    onStartSession: (String) -> Unit,
    modifier: Modifier = Modifier,
    onEditRoutine: ((String) -> Unit)? = null,
) {
    val isCompactWidth = LocalAdaptiveWindowLayout.current.widthTier == WindowWidthTier.COMPACT
    val isManagementMode = onEditRoutine != null
    var isExercisesExpanded by rememberSaveable(routine.identifier) { mutableStateOf(false) }

    RecoverooSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onEditRoutine?.let { editRoutine -> { editRoutine(routine.identifier) } },
    ) {
        Column(
            modifier = Modifier.padding(if (isCompactWidth) 16.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactWidth) 12.dp else 14.dp),
        ) {
            RoutineCardHeader(
                routine = routine,
                isCompactWidth = isCompactWidth,
                isManagementMode = isManagementMode,
            )
            if (routine.requiredEquipment.isNotEmpty()) {
                RoutineEquipmentRow(
                    equipment = routine.requiredEquipment,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (routine.exercises.isNotEmpty()) {
                RoutineExercisePreviewWell(
                    routine = routine,
                    isExpanded = isExercisesExpanded,
                    isCompactWidth = isCompactWidth,
                    onToggleExpanded = { isExercisesExpanded = !isExercisesExpanded },
                )
            } else if (isManagementMode) {
                RoutineEmptyDraftWell(isCompactWidth = isCompactWidth)
            }
            RoutineCardActionsRow(
                routine = routine,
                isCompactWidth = isCompactWidth,
                onStartSession = onStartSession,
                onEditRoutine = onEditRoutine,
            )
        }
    }
}

@Composable
private fun RoutineCardHeader(
    routine: RoutineOverview,
    isCompactWidth: Boolean,
    isManagementMode: Boolean,
) {
    val palette = LocalAppPalette.current
    val brk = routine.breakDurationSeconds
    val done = routine.completedSessionsToday
    val goal = routine.dailyTargetSessions
    val metaText = when {
        isManagementMode && !routine.canStartSession -> stringResource(Res.string.routines_card_draft_empty_meta, brk)
        isManagementMode -> stringResource(Res.string.routines_card_cadence_meta, goal, brk)
        routine.isGoalMetToday -> stringResource(Res.string.today_routine_done_meta, done, goal, brk)
        else -> stringResource(Res.string.today_routine_progress_meta, done, goal, brk)
    }
    val metaColor = if (!isManagementMode && routine.isGoalMetToday) palette.accentText else palette.textMuted

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = localizedRoutineName(routine.name),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = if (isCompactWidth) 20.sp else 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metaText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = metaColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        RoutineDurationCrest(
            estimatedMinutes = routine.estimatedMinutes,
            moveCount = routine.exercises.size,
            isCompactWidth = isCompactWidth,
        )
    }
}

@Composable
private fun RoutineDurationCrest(
    estimatedMinutes: Int,
    moveCount: Int,
    isCompactWidth: Boolean,
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.primarySoft)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(
            text = stringResource(Res.string.today_routine_duration_min, estimatedMinutes),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = if (isCompactWidth) 15.sp else 16.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = palette.accentText,
            maxLines = 1,
        )
        Text(
            text = pluralStringResource(Res.plurals.today_routine_moves, moveCount, moveCount),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = palette.accentText.copy(alpha = CREST_SUBTITLE_ALPHA),
            maxLines = 1,
        )
    }
}

@Composable
private fun RoutineEmptyDraftWell(isCompactWidth: Boolean) {
    val palette = LocalAppPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceVariant)
            .padding(horizontal = if (isCompactWidth) 12.dp else 14.dp, vertical = 12.dp),
    ) {
        Text(
            text = stringResource(Res.string.routines_card_draft_well_hint),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.textMuted,
        )
    }
}

@Composable
private fun RoutineCardActionsRow(
    routine: RoutineOverview,
    isCompactWidth: Boolean,
    onStartSession: (String) -> Unit,
    onEditRoutine: ((String) -> Unit)?,
) {
    if (onEditRoutine != null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoutineTactileEditButton(
                isCompactWidth = isCompactWidth,
                onClick = { onEditRoutine(routine.identifier) },
            )
            RecoverooActionPillButton(
                text = stringResource(Res.string.today_play_routine),
                onClick = { onStartSession(routine.identifier) },
                enabled = routine.canStartSession,
                icon = ActionPillIcon.PLAY,
                modifier = Modifier.weight(1f),
            )
        }
    } else if (routine.isGoalMetToday) {
        RecoverooSecondaryPillButton(
            text = stringResource(Res.string.today_repeat_routine),
            onClick = { onStartSession(routine.identifier) },
            enabled = routine.canStartSession,
            icon = ActionPillIcon.CHECK,
            modifier = Modifier.fillMaxWidth(),
        )
    } else {
        RecoverooActionPillButton(
            text = stringResource(Res.string.today_play_routine),
            onClick = { onStartSession(routine.identifier) },
            enabled = routine.canStartSession,
            icon = ActionPillIcon.PLAY,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Suppress("MagicNumber")
@Composable
private fun RoutineTactileEditButton(
    isCompactWidth: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val pencilPath = remember { Path() }

    Box(
        modifier = Modifier
            .height(TactileEditButtonHeight)
            .clip(EditPillShape)
            .background(palette.secondaryPillLip)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(bottom = TactileEditBottomLip),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(EditPillShape)
                .background(palette.primarySoft)
                .border(1.5.dp, palette.secondaryPillBorder, EditPillShape)
                .padding(horizontal = if (isCompactWidth) 16.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                val stroke = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                pencilPath.reset()
                pencilPath.moveTo(w * 0.68f, h * 0.15f)
                pencilPath.lineTo(w * 0.85f, h * 0.32f)
                pencilPath.lineTo(w * 0.34f, h * 0.83f)
                pencilPath.lineTo(w * 0.14f, h * 0.86f)
                pencilPath.lineTo(w * 0.17f, h * 0.66f)
                pencilPath.close()
                drawPath(path = pencilPath, color = palette.accentText, style = stroke)
                drawLine(
                    color = palette.accentText,
                    start = Offset(w * 0.57f, h * 0.26f),
                    end = Offset(w * 0.74f, h * 0.43f),
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            Text(
                text = stringResource(Res.string.routines_edit_action),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.accentText,
                maxLines = 1,
            )
        }
    }
}

@Preview(widthDp = 380)
@Composable
private fun RoutineSummaryCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            RoutineSummaryCard(
                routine = RoutineOverview.sampleLowerBackRecovery(),
                onStartSession = {},
                onEditRoutine = {},
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
