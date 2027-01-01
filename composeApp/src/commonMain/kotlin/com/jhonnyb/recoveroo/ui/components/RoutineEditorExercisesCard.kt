package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_add_exercises_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_add_short_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_drag_reorder_hint
import com.jhonnyb.recoveroo.generated.resources.routine_editor_empty_exercises_subtitle
import com.jhonnyb.recoveroo.generated.resources.routine_editor_empty_exercises_title
import com.jhonnyb.recoveroo.generated.resources.routine_editor_exercises_heading
import com.jhonnyb.recoveroo.presentation.editor.EditableRoutineExerciseUiModel
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val PillShape = RoundedCornerShape(999.dp)
private val EquipmentBarShape = RoundedCornerShape(14.dp)
private val EmptyWellShape = RoundedCornerShape(20.dp)
private val EmptyCrestShape = RoundedCornerShape(18.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutineEditorExercisesCard(
    exercises: List<EditableRoutineExerciseUiModel>,
    requiredEquipment: List<ExerciseEquipment>,
    playingPreviewItemId: String?,
    isCompactHeight: Boolean,
    onAddExercises: () -> Unit,
    onTogglePreview: (String) -> Unit,
    onEditExercise: (String) -> Unit,
    onRemoveExercise: (String) -> Unit,
    onReorderExercise: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState? = null,
    viewportBoundsProvider: (() -> Rect?)? = null,
) {
    val palette = LocalAppPalette.current
    val cardPadding = if (isCompactHeight) 14.dp else 18.dp
    val cardCornerRadius = if (isCompactHeight) 22.dp else 26.dp

    RecoverooSurfaceCard(
        cornerRadius = cardCornerRadius,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.routine_editor_exercises_heading),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = palette.textPrimary,
                    )
                    Box(
                        modifier = Modifier
                            .clip(PillShape)
                            .background(palette.primarySoft)
                            .padding(horizontal = 9.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = exercises.size.toString(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = palette.accentText,
                        )
                    }
                    if (exercises.size > 1) {
                        Text(
                            text = stringResource(Res.string.routine_editor_drag_reorder_hint),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = palette.textHint,
                        )
                    }
                }
                if (exercises.isNotEmpty()) {
                    AddShortTonalButton(onClick = onAddExercises)
                }
            }

            if (requiredEquipment.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EquipmentBarShape)
                        .background(palette.surfaceVariant)
                        .border(1.dp, palette.border, EquipmentBarShape)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    RoutineEquipmentRow(
                        equipment = requiredEquipment,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (exercises.isEmpty()) {
                EmptyExercisesWell(onAddExercises = onAddExercises)
            } else {
                RoutineEditorReorderGrid(
                    exercises = exercises,
                    playingPreviewItemId = playingPreviewItemId,
                    onTogglePreview = onTogglePreview,
                    onEditExercise = onEditExercise,
                    onRemoveExercise = onRemoveExercise,
                    onReorder = onReorderExercise,
                    scrollState = scrollState,
                    viewportBoundsProvider = viewportBoundsProvider,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AddShortTonalButton(onClick: () -> Unit) {
    val palette = LocalAppPalette.current
    val faceGradient = remember(palette.primaryBright, palette.primary) {
        Brush.verticalGradient(listOf(palette.primaryBright, palette.primary))
    }

    Box(
        modifier = Modifier
            .height(44.dp)
            .clip(PillShape)
            .background(palette.primaryDeep)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(bottom = 3.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(PillShape)
                .background(faceGradient)
                .padding(start = 6.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.96f)),
                contentAlignment = Alignment.Center,
            ) {
                PlusVectorIcon(color = palette.primary)
            }
            Text(
                text = stringResource(Res.string.routine_editor_add_short_action),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.onPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EmptyExercisesWell(onAddExercises: () -> Unit) {
    val palette = LocalAppPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(EmptyWellShape)
            .background(palette.surfaceVariant)
            .border(1.5.dp, palette.border, EmptyWellShape)
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(EmptyCrestShape)
                .background(palette.primarySoft)
                .border(1.5.dp, palette.cushionBorder, EmptyCrestShape),
            contentAlignment = Alignment.Center,
        ) {
            ChecklistCrestIcon(color = palette.accentText)
        }
        Text(
            text = stringResource(Res.string.routine_editor_empty_exercises_title),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.routine_editor_empty_exercises_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp),
        )
        RecoverooActionPillButton(
            text = stringResource(Res.string.routine_editor_add_exercises_action),
            onClick = onAddExercises,
            icon = ActionPillIcon.PLUS,
            modifier = Modifier
                .padding(top = 4.dp)
                .widthIn(max = 290.dp)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun PlusVectorIcon(color: Color) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val stroke = 2.2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(size.width * 0.5f, size.height * 0.14f),
            end = Offset(size.width * 0.5f, size.height * 0.86f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.14f, size.height * 0.5f),
            end = Offset(size.width * 0.86f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ChecklistCrestIcon(color: Color) {
    Canvas(modifier = Modifier.size(26.dp)) {
        val stroke = 2.1.dp.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.14f, size.height * 0.14f),
            size = Size(size.width * 0.72f, size.height * 0.72f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = stroke),
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.32f, size.height * 0.36f),
            end = Offset(size.width * 0.68f, size.height * 0.36f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.32f, size.height * 0.52f),
            end = Offset(size.width * 0.68f, size.height * 0.52f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.32f, size.height * 0.68f),
            end = Offset(size.width * 0.56f, size.height * 0.68f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Preview(widthDp = 420, heightDp = 340)
@Composable
private fun RoutineEditorExercisesCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            RoutineEditorExercisesCard(
                exercises = emptyList(),
                requiredEquipment = emptyList(),
                playingPreviewItemId = null,
                isCompactHeight = false,
                onAddExercises = {},
                onTogglePreview = {},
                onEditExercise = {},
                onRemoveExercise = {},
                onReorderExercise = { _, _ -> },
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
