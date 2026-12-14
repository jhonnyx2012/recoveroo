package com.jhonnyb.recoveroo.ui.screens.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.loading_routine_editor
import com.jhonnyb.recoveroo.generated.resources.navigation_back_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_add_exercises_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_break_label
import com.jhonnyb.recoveroo.generated.resources.routine_editor_break_pill
import com.jhonnyb.recoveroo.generated.resources.routine_editor_daily_goal_label
import com.jhonnyb.recoveroo.generated.resources.routine_editor_daily_goal_pill
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_edit_title
import com.jhonnyb.recoveroo.generated.resources.routine_editor_empty_exercises_subtitle
import com.jhonnyb.recoveroo.generated.resources.routine_editor_empty_exercises_title
import com.jhonnyb.recoveroo.generated.resources.routine_editor_exercises_heading
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_label
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_placeholder
import com.jhonnyb.recoveroo.generated.resources.routine_editor_new_title
import com.jhonnyb.recoveroo.generated.resources.routine_editor_save_action
import com.jhonnyb.recoveroo.presentation.editor.EditableRoutineExerciseUiModel
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorIntent
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.animation.localizedRoutineName
import com.jhonnyb.recoveroo.ui.components.AnimatedSegmentedControl
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.DefaultScreenMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.RecoverooDestructiveButton
import com.jhonnyb.recoveroo.ui.components.RecoverooEmptyStateCard
import com.jhonnyb.recoveroo.ui.components.RecoverooSecondaryButton
import com.jhonnyb.recoveroo.ui.components.RecoverooSheetHeader
import com.jhonnyb.recoveroo.ui.components.RecoverooTopBarActionButton
import com.jhonnyb.recoveroo.ui.components.RoutineEditorExerciseRow
import com.jhonnyb.recoveroo.ui.components.RoutineEquipmentRow
import com.jhonnyb.recoveroo.ui.components.RoutineNameCard
import com.jhonnyb.recoveroo.ui.dialogs.DeleteRoutineConfirmationDialog
import com.jhonnyb.recoveroo.ui.dialogs.EditExerciseBottomSheet
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

private const val EDITOR_TOP_BAR_KEY = "editor-top-bar"
private const val EDITOR_NAME_KEY = "editor-name"
private const val EDITOR_SCHEDULE_KEY = "editor-schedule"
private const val EDITOR_EQUIPMENT_KEY = "editor-equipment"
private const val EDITOR_EXERCISES_HEADING_KEY = "editor-exercises-heading"
private const val EDITOR_EXERCISES_EMPTY_KEY = "editor-exercises-empty"
private const val EDITOR_FOOTER_KEY = "editor-footer"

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
        } else if (adaptiveLayout.useTwoPaneLayout) {
            RoutineEditorTwoPaneLayout(
                state = state,
                adaptiveLayout = adaptiveLayout,
                onIntent = onIntent,
                modifier = insetModifier,
            )
        } else {
            RoutineEditorSingleColumnLayout(
                state = state,
                adaptiveLayout = adaptiveLayout,
                onIntent = onIntent,
                modifier = insetModifier,
            )
        }
    }
}

@Composable
private fun RoutineEditorTwoPaneLayout(
    state: RoutineEditorState,
    adaptiveLayout: AdaptiveWindowLayout,
    onIntent: (RoutineEditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = adaptiveLayout.contentMaxWidth)
                .fillMaxSize()
                .padding(
                    horizontal = adaptiveLayout.horizontalScreenPadding,
                    vertical = adaptiveLayout.verticalScreenPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            val defaultRoutineName = stringResource(Res.string.routine_editor_name_placeholder)
            RoutineEditorTopBar(
                isNewRoutine = state.isNewRoutine,
                canSave = state.canSave,
                onBack = { onIntent(RoutineEditorIntent.NavigateBack) },
                onSave = { onIntent(RoutineEditorIntent.SaveRoutine(defaultRoutineName)) },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RoutineNameCard(
                        name = if (state.routineName.isEmpty()) "" else localizedRoutineName(state.routineName),
                        onNameChange = { name -> onIntent(RoutineEditorIntent.UpdateName(name)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    RoutineScheduleRow(
                        dailyTargetCount = state.dailyTargetCount,
                        breakDurationSeconds = state.breakDurationSeconds,
                        onSelectDailyGoal = { goal -> onIntent(RoutineEditorIntent.SelectDailyGoal(goal)) },
                        onSelectBreakDuration = { seconds ->
                            onIntent(RoutineEditorIntent.SelectBreakDuration(seconds))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    RoutineEquipmentRow(equipment = state.requiredEquipment, modifier = Modifier.fillMaxWidth())
                    RoutineEditorFooter(
                        showDeleteAction = !state.isNewRoutine,
                        onAddExercises = { onIntent(RoutineEditorIntent.OpenExercisePicker) },
                        onRequestDelete = { onIntent(RoutineEditorIntent.RequestDeleteRoutine) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    item(key = EDITOR_EXERCISES_HEADING_KEY, contentType = "section-heading") {
                        Text(
                            text = stringResource(Res.string.routine_editor_exercises_heading),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = LocalAppPalette.current.textPrimary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (!state.isLoading && state.exercises.isEmpty()) {
                        item(key = EDITOR_EXERCISES_EMPTY_KEY, contentType = "empty-exercises") {
                            EmptyExercisesCard(modifier = Modifier.fillMaxWidth())
                        }
                    } else {
                        items(
                            items = state.exercises,
                            key = { it.id },
                            contentType = { "exercise-item" },
                        ) { exercise ->
                            RoutineEditorExerciseRow(
                                exercise = exercise,
                                onEdit = { onIntent(RoutineEditorIntent.OpenExerciseEditor(exercise.id)) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineEditorSingleColumnLayout(
    state: RoutineEditorState,
    adaptiveLayout: AdaptiveWindowLayout,
    onIntent: (RoutineEditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val maxColumnWidth = if (adaptiveLayout.isMultiColumnSupported) 720.dp else DefaultScreenMaxContentWidth

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(
            horizontal = adaptiveLayout.horizontalScreenPadding,
            vertical = 14.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = EDITOR_TOP_BAR_KEY, contentType = "top-bar") {
            val defaultRoutineName = stringResource(Res.string.routine_editor_name_placeholder)
            RoutineEditorTopBar(
                isNewRoutine = state.isNewRoutine,
                canSave = state.canSave,
                onBack = { onIntent(RoutineEditorIntent.NavigateBack) },
                onSave = { onIntent(RoutineEditorIntent.SaveRoutine(defaultRoutineName)) },
                modifier = Modifier
                    .widthIn(max = maxColumnWidth)
                    .fillMaxWidth(),
            )
        }

        item(key = EDITOR_NAME_KEY, contentType = "name") {
            RoutineNameCard(
                name = if (state.routineName.isEmpty()) "" else localizedRoutineName(state.routineName),
                onNameChange = { name -> onIntent(RoutineEditorIntent.UpdateName(name)) },
                modifier = Modifier
                    .widthIn(max = maxColumnWidth)
                    .fillMaxWidth(),
            )
        }

        item(key = EDITOR_SCHEDULE_KEY, contentType = "schedule") {
            RoutineScheduleRow(
                dailyTargetCount = state.dailyTargetCount,
                breakDurationSeconds = state.breakDurationSeconds,
                onSelectDailyGoal = { goal -> onIntent(RoutineEditorIntent.SelectDailyGoal(goal)) },
                onSelectBreakDuration = { seconds ->
                    onIntent(RoutineEditorIntent.SelectBreakDuration(seconds))
                },
                modifier = Modifier
                    .widthIn(max = maxColumnWidth)
                    .fillMaxWidth(),
            )
        }

        if (state.requiredEquipment.isNotEmpty()) {
            item(key = EDITOR_EQUIPMENT_KEY, contentType = "equipment") {
                RoutineEquipmentRow(
                    equipment = state.requiredEquipment,
                    modifier = Modifier
                        .widthIn(max = maxColumnWidth)
                        .fillMaxWidth(),
                )
            }
        }

        item(key = EDITOR_EXERCISES_HEADING_KEY, contentType = "section-heading") {
            Text(
                text = stringResource(Res.string.routine_editor_exercises_heading),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = LocalAppPalette.current.textPrimary,
                modifier = Modifier
                    .widthIn(max = maxColumnWidth)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }

        if (!state.isLoading && state.exercises.isEmpty()) {
            item(key = EDITOR_EXERCISES_EMPTY_KEY, contentType = "empty-exercises") {
                EmptyExercisesCard(
                    modifier = Modifier
                        .widthIn(max = maxColumnWidth)
                        .fillMaxWidth(),
                )
            }
        } else {
            items(
                items = state.exercises,
                key = { it.id },
                contentType = { "exercise-item" },
            ) { exercise ->
                RoutineEditorExerciseRow(
                    exercise = exercise,
                    onEdit = { onIntent(RoutineEditorIntent.OpenExerciseEditor(exercise.id)) },
                    modifier = Modifier
                        .widthIn(max = maxColumnWidth)
                        .fillMaxWidth(),
                )
            }
        }

        item(key = EDITOR_FOOTER_KEY, contentType = "footer") {
            RoutineEditorFooter(
                showDeleteAction = !state.isNewRoutine,
                onAddExercises = { onIntent(RoutineEditorIntent.OpenExercisePicker) },
                onRequestDelete = { onIntent(RoutineEditorIntent.RequestDeleteRoutine) },
                modifier = Modifier
                    .widthIn(max = maxColumnWidth)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun RoutineEditorTopBar(
    isNewRoutine: Boolean,
    canSave: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RecoverooSheetHeader(
        title = stringResource(
            if (isNewRoutine) {
                Res.string.routine_editor_new_title
            } else {
                Res.string.routine_editor_edit_title
            },
        ),
        modifier = modifier,
        trailingAction = {
            RecoverooTopBarActionButton(
                text = stringResource(Res.string.routine_editor_save_action),
                onClick = onSave,
                enabled = canSave,
            )
        },
    )
}

@Composable
private fun RoutineScheduleRow(
    dailyTargetCount: Int,
    breakDurationSeconds: Int,
    onSelectDailyGoal: (Int) -> Unit,
    onSelectBreakDuration: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.weight(1f),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.routine_editor_daily_goal_label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textPrimary,
                )
                val dailyGoalLabels = RoutineEditorState.DAILY_GOAL_OPTIONS.map { option ->
                    stringResource(Res.string.routine_editor_daily_goal_pill, option)
                }
                AnimatedSegmentedControl(
                    options = dailyGoalLabels,
                    selectedIndex = RoutineEditorState.DAILY_GOAL_OPTIONS.indexOf(dailyTargetCount).coerceAtLeast(0),
                    onSelect = { index -> onSelectDailyGoal(RoutineEditorState.DAILY_GOAL_OPTIONS[index]) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.weight(1f),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.routine_editor_break_label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textPrimary,
                )
                val breakLabels = RoutineEditorState.BREAK_DURATION_OPTIONS.map { option ->
                    stringResource(Res.string.routine_editor_break_pill, option)
                }
                AnimatedSegmentedControl(
                    options = breakLabels,
                    selectedIndex = RoutineEditorState.BREAK_DURATION_OPTIONS.indexOf(breakDurationSeconds).coerceAtLeast(0),
                    onSelect = { index -> onSelectBreakDuration(RoutineEditorState.BREAK_DURATION_OPTIONS[index]) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun EmptyExercisesCard(modifier: Modifier = Modifier) {
    RecoverooEmptyStateCard(
        title = stringResource(Res.string.routine_editor_empty_exercises_title),
        subtitle = stringResource(Res.string.routine_editor_empty_exercises_subtitle),
        modifier = modifier,
    )
}

@Composable
private fun RoutineEditorFooter(
    showDeleteAction: Boolean,
    onAddExercises: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RecoverooSecondaryButton(
            text = stringResource(Res.string.routine_editor_add_exercises_action),
            onClick = onAddExercises,
            modifier = Modifier.fillMaxWidth(),
        )

        if (showDeleteAction) {
            RecoverooDestructiveButton(
                text = stringResource(Res.string.routine_editor_delete_action),
                onClick = onRequestDelete,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(widthDp = 1194, heightDp = 834)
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
                    breakDurationSeconds = 5,
                    exercises = listOf(
                        EditableRoutineExerciseUiModel(
                            id = "preview-1",
                            exerciseId = "ex-bird-dog",
                            name = "Bird Dog",
                            bodyArea = BodyArea.CORE,
                            isBilateral = true,
                            mode = ExerciseExecutionMode.REPETITIONS,
                            targetRepetitions = 8,
                            sets = 1,
                            holdSeconds = 3,
                            repetitionPaceSeconds = 4,
                        ),
                        EditableRoutineExerciseUiModel(
                            id = "preview-2",
                            exerciseId = "ex-childs-pose",
                            name = "Child's Pose",
                            bodyArea = BodyArea.LOWER_BACK,
                            isBilateral = false,
                            mode = ExerciseExecutionMode.TIMED_HOLD,
                            targetRepetitions = 1,
                            sets = 1,
                            holdSeconds = 45,
                            repetitionPaceSeconds = 45,
                        ),
                    ),
                ),
                onIntent = {},
            )
            }
        }
    }
}
