package com.jhonnyb.recoveroo.ui.screens.editor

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.loading_routine_editor
import com.jhonnyb.recoveroo.generated.resources.routine_editor_close_content_description
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_cancel
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_short_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_discard_dialog_body
import com.jhonnyb.recoveroo.generated.resources.routine_editor_discard_dialog_confirm
import com.jhonnyb.recoveroo.generated.resources.routine_editor_discard_dialog_keep
import com.jhonnyb.recoveroo.generated.resources.routine_editor_discard_dialog_title
import com.jhonnyb.recoveroo.generated.resources.routine_editor_edit_title
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_placeholder
import com.jhonnyb.recoveroo.generated.resources.routine_editor_new_title
import com.jhonnyb.recoveroo.generated.resources.routine_editor_remove_exercise_dialog_body
import com.jhonnyb.recoveroo.generated.resources.routine_editor_remove_exercise_dialog_confirm
import com.jhonnyb.recoveroo.generated.resources.routine_editor_remove_exercise_dialog_title
import com.jhonnyb.recoveroo.generated.resources.routine_editor_save_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_subtitle_duration_cadence
import com.jhonnyb.recoveroo.generated.resources.routine_editor_subtitle_empty
import com.jhonnyb.recoveroo.generated.resources.routine_editor_unsaved_badge
import com.jhonnyb.recoveroo.platform.SystemBackHandlerEffect
import com.jhonnyb.recoveroo.presentation.editor.EditableRoutineExerciseUiModel
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorIntent
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.animation.localizedRoutineName
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.LocalSheetTopBarDragModifier
import com.jhonnyb.recoveroo.ui.components.RecoverooSheetCloseButton
import com.jhonnyb.recoveroo.ui.components.RecoverooTrashIcon
import com.jhonnyb.recoveroo.ui.components.RoutineEditorExercisesCard
import com.jhonnyb.recoveroo.ui.components.RoutineSetupCard
import com.jhonnyb.recoveroo.ui.dialogs.DeleteRoutineConfirmationDialog
import com.jhonnyb.recoveroo.ui.dialogs.EditExerciseBottomSheet
import com.jhonnyb.recoveroo.ui.dialogs.RecoverooConfirmationDialog
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.stringResource

private val EditorContentMaxWidth = 1240.dp
private val PillShape = RoundedCornerShape(999.dp)
private val TopSaveButtonHeight = 44.dp
private const val DELETE_BORDER_ALPHA = 0.35f
private const val SAVE_DISC_ENABLED_ALPHA = 0.96f
private const val SAVE_DISC_DISABLED_ALPHA = 0.55f

@Composable
fun RoutineEditorScreen(
    state: RoutineEditorState,
    onIntent: (RoutineEditorIntent) -> Unit,
    modifier: Modifier = Modifier,
    inModalSheet: Boolean = false,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val palette = LocalAppPalette.current
    val insetModifier = if (inModalSheet) Modifier.navigationBarsPadding() else Modifier.safeDrawingPadding()

    SystemBackHandlerEffect(enabled = !state.isSaving) {
        onIntent(RoutineEditorIntent.NavigateBack)
    }

    RoutineEditorModals(state = state, onIntent = onIntent)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = palette.canvas,
    ) {
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(insetModifier)
                    .padding(horizontal = adaptiveLayout.horizontalScreenPadding),
                contentAlignment = Alignment.Center,
            ) {
                CalmLoadingPlaceholder(
                    label = stringResource(Res.string.loading_routine_editor),
                    modifier = Modifier.widthIn(max = adaptiveLayout.contentMaxWidth),
                )
            }
        } else {
            val defaultRoutineName = stringResource(Res.string.routine_editor_name_placeholder)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(insetModifier),
            ) {
                RoutineEditorTopBar(
                    state = state,
                    adaptiveLayout = adaptiveLayout,
                    onClose = { onIntent(RoutineEditorIntent.NavigateBack) },
                    onRequestDelete = { onIntent(RoutineEditorIntent.RequestDeleteRoutine) },
                    onSave = { onIntent(RoutineEditorIntent.SaveRoutine(defaultRoutineName)) },
                )
                HorizontalDivider(thickness = 1.5.dp, color = palette.border)
                RoutineEditorScrollBody(
                    state = state,
                    adaptiveLayout = adaptiveLayout,
                    onIntent = onIntent,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun RoutineEditorModals(
    state: RoutineEditorState,
    onIntent: (RoutineEditorIntent) -> Unit,
) {
    state.editingExerciseDraft?.let { draft ->
        EditExerciseBottomSheet(
            draft = draft,
            isAlreadyInRoutine = true,
            onSelectVariant = { exerciseId ->
                onIntent(RoutineEditorIntent.SelectDraftVariation(exerciseId))
            },
            onAdjustRepetitions = { delta -> onIntent(RoutineEditorIntent.AdjustDraftRepetitions(delta)) },
            onAdjustSets = { delta -> onIntent(RoutineEditorIntent.AdjustDraftSets(delta)) },
            onAdjustHoldSeconds = { delta -> onIntent(RoutineEditorIntent.AdjustDraftHoldSeconds(delta)) },
            onAdjustRepetitionPaceSeconds = { delta ->
                onIntent(RoutineEditorIntent.AdjustDraftRepetitionPaceSeconds(delta))
            },
            onUpdatePractitionerNote = { note ->
                onIntent(RoutineEditorIntent.UpdateDraftPractitionerNote(note))
            },
            onSave = { onIntent(RoutineEditorIntent.SaveExerciseDraft) },
            onRemove = { onIntent(RoutineEditorIntent.RemoveEditingExercise) },
            onDismiss = { onIntent(RoutineEditorIntent.DismissExerciseEditor) },
        )
    }

    if (state.isDeleteConfirmationVisible) {
        DeleteRoutineConfirmationDialog(
            routineName = localizedRoutineName(state.routineName),
            onDismiss = { onIntent(RoutineEditorIntent.DismissDeleteConfirmation) },
            onConfirm = { onIntent(RoutineEditorIntent.ConfirmDeleteRoutine) },
        )
    }

    if (state.isDiscardConfirmationVisible) {
        RecoverooConfirmationDialog(
            title = stringResource(Res.string.routine_editor_discard_dialog_title),
            body = stringResource(Res.string.routine_editor_discard_dialog_body),
            confirmLabel = stringResource(Res.string.routine_editor_discard_dialog_confirm),
            dismissLabel = stringResource(Res.string.routine_editor_discard_dialog_keep),
            onConfirm = { onIntent(RoutineEditorIntent.ConfirmDiscardChanges) },
            onDismiss = { onIntent(RoutineEditorIntent.DismissDiscardConfirmation) },
        )
    }

    state.pendingRemoveExercise?.let { exerciseToRemove ->
        val exerciseTitle = localizedExerciseTitle(
            mediaKey = exerciseToRemove.mediaKey,
            fallbackName = exerciseToRemove.name,
        )
        RecoverooConfirmationDialog(
            title = stringResource(Res.string.routine_editor_remove_exercise_dialog_title),
            body = stringResource(Res.string.routine_editor_remove_exercise_dialog_body, exerciseTitle),
            confirmLabel = stringResource(Res.string.routine_editor_remove_exercise_dialog_confirm),
            dismissLabel = stringResource(Res.string.routine_editor_delete_dialog_cancel),
            onConfirm = { onIntent(RoutineEditorIntent.ConfirmRemoveExercise) },
            onDismiss = { onIntent(RoutineEditorIntent.DismissRemoveExerciseConfirmation) },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoutineEditorTopBar(
    state: RoutineEditorState,
    adaptiveLayout: AdaptiveWindowLayout,
    onClose: () -> Unit,
    onRequestDelete: () -> Unit,
    onSave: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val isCompactWidth = adaptiveLayout.widthTier == WindowWidthTier.COMPACT
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val horizontalPadding = if (isCompactWidth) 14.dp else 22.dp
    val verticalPadding = if (isCompactHeight) 6.dp else 8.dp
    val subtitleText = if (state.exercises.isNotEmpty()) {
        stringResource(
            Res.string.routine_editor_subtitle_duration_cadence,
            state.estimatedDurationMinutes,
            state.dailyTargetCount,
        )
    } else {
        stringResource(Res.string.routine_editor_subtitle_empty)
    }

    val topBarDragModifier = LocalSheetTopBarDragModifier.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(topBarDragModifier)
            .background(palette.canvas)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RecoverooSheetCloseButton(
            onClick = onClose,
            contentDescription = stringResource(Res.string.routine_editor_close_content_description),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(
                    if (state.isNewRoutine) {
                        Res.string.routine_editor_new_title
                    } else {
                        Res.string.routine_editor_edit_title
                    },
                ),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = if (isCompactHeight || isCompactWidth) 19.sp else 21.sp,
                    fontWeight = FontWeight.Black,
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (state.hasUnsavedChanges) {
                    UnsavedChangesBadge()
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!state.isNewRoutine) {
                QuietDeleteButton(
                    showLabel = !isCompactWidth,
                    onClick = onRequestDelete,
                )
            }
            TopBarSavePillButton(
                enabled = state.canSave,
                onClick = onSave,
            )
        }
    }
}

@Composable
private fun TopBarSavePillButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val faceGradient = remember(palette.primaryBright, palette.primary) {
        Brush.verticalGradient(listOf(palette.primaryBright, palette.primary))
    }
    val checkPath = remember { Path() }
    val lipColor = if (enabled) palette.primaryDeep else palette.border
    val discColor = Color.White.copy(
        alpha = if (enabled) SAVE_DISC_ENABLED_ALPHA else SAVE_DISC_DISABLED_ALPHA,
    )
    val iconTint = if (enabled) palette.primary else palette.textMuted
    val textColor = if (enabled) palette.onPrimary else palette.textMuted

    Box(
        modifier = Modifier
            .height(TopSaveButtonHeight)
            .clip(PillShape)
            .background(lipColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(bottom = if (enabled) 3.dp else 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(PillShape)
                .then(
                    if (enabled) {
                        Modifier.background(faceGradient)
                    } else {
                        Modifier.background(palette.surfaceVariant)
                    },
                )
                .padding(start = 6.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(discColor),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    checkPath.reset()
                    checkPath.moveTo(size.width * 0.16f, size.height * 0.54f)
                    checkPath.lineTo(size.width * 0.42f, size.height * 0.78f)
                    checkPath.lineTo(size.width * 0.86f, size.height * 0.24f)
                    drawPath(
                        path = checkPath,
                        color = iconTint,
                        style = Stroke(
                            width = 2.3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
            Text(
                text = stringResource(Res.string.routine_editor_save_action),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun UnsavedChangesBadge() {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .clip(PillShape)
            .background(palette.secondarySoft)
            .padding(horizontal = 9.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(palette.secondary),
        )
        Text(
            text = stringResource(Res.string.routine_editor_unsaved_badge),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.secondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun QuietDeleteButton(
    showLabel: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val deleteDescription = stringResource(Res.string.routine_editor_delete_action)

    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(PillShape)
            .semantics { contentDescription = deleteDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .height(40.dp)
                .clip(PillShape)
                .background(palette.secondarySoft)
                .border(1.5.dp, palette.secondary.copy(alpha = DELETE_BORDER_ALPHA), PillShape)
                .padding(horizontal = if (showLabel) 14.dp else 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RecoverooTrashIcon(color = palette.secondary)
            if (showLabel) {
                Text(
                    text = stringResource(Res.string.routine_editor_delete_short_action),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.secondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun RoutineEditorScrollBody(
    state: RoutineEditorState,
    adaptiveLayout: AdaptiveWindowLayout,
    onIntent: (RoutineEditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCompactWidth = adaptiveLayout.widthTier == WindowWidthTier.COMPACT
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val horizontalPadding = if (isCompactWidth) 16.dp else 22.dp
    val verticalPadding = if (isCompactHeight) 10.dp else 14.dp
    val cardSpacing = if (isCompactHeight) 12.dp else 14.dp
    val displayName = if (state.routineName.isEmpty()) "" else localizedRoutineName(state.routineName)
    val scrollState = rememberScrollState()
    var viewportBoundsInRoot by remember { mutableStateOf<Rect?>(null) }

    Box(
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                viewportBoundsInRoot = coordinates.boundsInRoot()
            }
            .verticalScroll(scrollState)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = EditorContentMaxWidth)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(cardSpacing),
        ) {
            RoutineSetupCard(
                routineName = displayName,
                dailyTargetCount = state.dailyTargetCount,
                breakDurationSeconds = state.breakDurationSeconds,
                adaptiveLayout = adaptiveLayout,
                onNameChange = { onIntent(RoutineEditorIntent.UpdateName(it)) },
                onSelectDailyGoal = { onIntent(RoutineEditorIntent.SelectDailyGoal(it)) },
                onSelectBreakDuration = { onIntent(RoutineEditorIntent.SelectBreakDuration(it)) },
            )
            RoutineEditorExercisesCard(
                exercises = state.exercises,
                requiredEquipment = state.requiredEquipment,
                playingPreviewItemId = state.playingPreviewItemId,
                isCompactHeight = isCompactHeight,
                onAddExercises = { onIntent(RoutineEditorIntent.OpenExercisePicker) },
                onTogglePreview = { onIntent(RoutineEditorIntent.ToggleExercisePreview(it)) },
                onEditExercise = { onIntent(RoutineEditorIntent.OpenExerciseEditor(it)) },
                onRemoveExercise = { onIntent(RoutineEditorIntent.RequestRemoveExercise(it)) },
                onReorderExercise = { from, to ->
                    onIntent(RoutineEditorIntent.ReorderExercise(fromIndex = from, toIndex = to))
                },
                scrollState = scrollState,
                viewportBoundsProvider = { viewportBoundsInRoot },
            )
        }
    }
}

@Preview(widthDp = 1200, heightDp = 760)
@Composable
private fun RoutineEditorScreenPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProvideAdaptiveWindowLayout {
                RoutineEditorScreen(
                    state = RoutineEditorState(
                        isLoading = false,
                        isNewRoutine = false,
                        routineName = "Lower Back Recovery",
                        dailyTargetCount = 2,
                        breakDurationSeconds = 8,
                        playingPreviewItemId = "preview-1",
                        hasUnsavedChanges = true,
                        exercises = listOf(
                            EditableRoutineExerciseUiModel(
                                id = "preview-1",
                                exerciseId = "ex-cat-cow",
                                name = "Cat-Cow",
                                bodyArea = BodyArea.LOWER_BACK,
                                isBilateral = false,
                                mode = ExerciseExecutionMode.REPETITIONS,
                                targetRepetitions = 8,
                                sets = 2,
                                holdSeconds = 3,
                                repetitionPaceSeconds = 5,
                                practitionerNote = "Move gently within range",
                                mediaKey = ExerciseMediaKeys.CAT_COW,
                                requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
                            ),
                            EditableRoutineExerciseUiModel(
                                id = "preview-2",
                                exerciseId = "ex-bird-dog",
                                name = "Bird Dog",
                                bodyArea = BodyArea.CORE,
                                isBilateral = true,
                                mode = ExerciseExecutionMode.REPETITIONS,
                                targetRepetitions = 8,
                                sets = 2,
                                holdSeconds = 3,
                                repetitionPaceSeconds = 5,
                                mediaKey = ExerciseMediaKeys.BIRD_DOG,
                                requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
                            ),
                            EditableRoutineExerciseUiModel(
                                id = "preview-3",
                                exerciseId = "ex-glute-bridge",
                                name = "Glute Bridge",
                                bodyArea = BodyArea.HIPS_GLUTES,
                                isBilateral = false,
                                mode = ExerciseExecutionMode.REPETITIONS,
                                targetRepetitions = 10,
                                sets = 2,
                                holdSeconds = 3,
                                repetitionPaceSeconds = 5,
                                mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                                requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
                            ),
                            EditableRoutineExerciseUiModel(
                                id = "preview-4",
                                exerciseId = "ex-childs-pose",
                                name = "Child's Pose",
                                bodyArea = BodyArea.LOWER_BACK,
                                isBilateral = false,
                                mode = ExerciseExecutionMode.TIMED_HOLD,
                                targetRepetitions = 1,
                                sets = 1,
                                holdSeconds = 45,
                                repetitionPaceSeconds = 30,
                                mediaKey = ExerciseMediaKeys.CHILDS_POSE,
                                requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT, ExerciseEquipment.WALL),
                            ),
                        ),
                    ),
                    onIntent = {},
                )
            }
        }
    }
}
