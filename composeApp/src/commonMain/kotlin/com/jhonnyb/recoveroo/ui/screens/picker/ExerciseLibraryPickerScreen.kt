package com.jhonnyb.recoveroo.ui.screens.picker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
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
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_clear_filters
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_close_content_description
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_discard_dialog_body
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_discard_dialog_confirm
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_discard_dialog_keep
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_discard_dialog_title
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_done
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_done_count
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_empty_subtitle
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_empty_title
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_results_count
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_subtitle
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_tap_customize_hint
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_title
import com.jhonnyb.recoveroo.generated.resources.loading_exercise_library
import com.jhonnyb.recoveroo.platform.SystemBackHandlerEffect
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerIntent
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerState
import com.jhonnyb.recoveroo.presentation.picker.ExercisePickerItemUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.ExercisePickerCard
import com.jhonnyb.recoveroo.ui.components.ExercisePickerUtilityBar
import com.jhonnyb.recoveroo.ui.components.LocalSheetTopBarDragModifier
import com.jhonnyb.recoveroo.ui.components.RecoverooSheetCloseButton
import com.jhonnyb.recoveroo.ui.components.RecoverooSurfaceCard
import com.jhonnyb.recoveroo.ui.components.RecoverooTopBarPrimaryPill
import com.jhonnyb.recoveroo.ui.components.SearchMagnifierIcon
import com.jhonnyb.recoveroo.ui.components.resolveRoutineEditorGridColumns
import com.jhonnyb.recoveroo.ui.dialogs.EditExerciseBottomSheet
import com.jhonnyb.recoveroo.ui.dialogs.RecoverooConfirmationDialog
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val PICKER_META_KEY = "picker-results-meta"
private const val PICKER_LOADING_KEY = "picker-loading"
private const val PICKER_EMPTY_KEY = "picker-empty"
private val PickerContentMaxWidth = 1240.dp
private val PillShape = RoundedCornerShape(999.dp)
private val EmptyCrestShape = RoundedCornerShape(18.dp)

@Composable
fun ExerciseLibraryPickerScreen(
    state: ExerciseLibraryPickerState,
    onIntent: (ExerciseLibraryPickerIntent) -> Unit,
    modifier: Modifier = Modifier,
    inModalSheet: Boolean = false,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val palette = LocalAppPalette.current
    val insetModifier = if (inModalSheet) Modifier.navigationBarsPadding() else Modifier.safeDrawingPadding()

    SystemBackHandlerEffect(enabled = state.previewingExerciseDraft == null) {
        onIntent(ExerciseLibraryPickerIntent.RequestClose)
    }

    ExercisePickerModals(state = state, onIntent = onIntent)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = palette.canvas,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(insetModifier),
        ) {
            ExercisePickerTopBar(
                selectedCount = state.selectedCount,
                adaptiveLayout = adaptiveLayout,
                onClose = { onIntent(ExerciseLibraryPickerIntent.RequestClose) },
                onConfirm = { onIntent(ExerciseLibraryPickerIntent.ConfirmSelection) },
            )
            HorizontalDivider(thickness = 1.5.dp, color = palette.border)
            ExercisePickerUtilityBar(
                searchQuery = state.searchQuery,
                selectedBodyArea = state.selectedBodyArea,
                showSelectedOnly = state.showSelectedOnly,
                selectedCount = state.selectedCount,
                adaptiveLayout = adaptiveLayout,
                contentMaxWidth = PickerContentMaxWidth,
                onSearchQueryChange = { onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery(it)) },
                onSelectBodyArea = { onIntent(ExerciseLibraryPickerIntent.SelectBodyArea(it)) },
                onToggleSelectedOnly = { onIntent(ExerciseLibraryPickerIntent.ToggleSelectedOnlyFilter) },
            )
            HorizontalDivider(thickness = 1.5.dp, color = palette.border)
            ExercisePickerGridBody(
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

@Composable
private fun ExercisePickerModals(
    state: ExerciseLibraryPickerState,
    onIntent: (ExerciseLibraryPickerIntent) -> Unit,
) {
    state.previewingExerciseDraft?.let { previewDraft ->
        EditExerciseBottomSheet(
            draft = previewDraft,
            isAlreadyInRoutine = state.isPreviewingExerciseSelected,
            isVoiceGuideAvailable = true,
            onSpeakVoiceCue = { cueText ->
                onIntent(ExerciseLibraryPickerIntent.SpeakExercisePreviewCue(cueText))
            },
            onStopVoiceCue = { onIntent(ExerciseLibraryPickerIntent.StopExercisePreviewCue) },
            onSelectVariant = { exerciseId ->
                onIntent(ExerciseLibraryPickerIntent.SelectPreviewVariation(exerciseId))
            },
            onAdjustRepetitions = { delta ->
                onIntent(ExerciseLibraryPickerIntent.AdjustPreviewRepetitions(delta))
            },
            onAdjustSets = { delta ->
                onIntent(ExerciseLibraryPickerIntent.AdjustPreviewSets(delta))
            },
            onAdjustHoldSeconds = { delta ->
                onIntent(ExerciseLibraryPickerIntent.AdjustPreviewHoldSeconds(delta))
            },
            onAdjustRepetitionPaceSeconds = { delta ->
                onIntent(ExerciseLibraryPickerIntent.AdjustPreviewRepetitionPaceSeconds(delta))
            },
            onUpdatePractitionerNote = { note ->
                onIntent(ExerciseLibraryPickerIntent.UpdatePreviewPractitionerNote(note))
            },
            onSave = { onIntent(ExerciseLibraryPickerIntent.SavePreviewDraft) },
            onRemove = { onIntent(ExerciseLibraryPickerIntent.RemovePreviewExercise) },
            onDismiss = { onIntent(ExerciseLibraryPickerIntent.DismissExercisePreview) },
        )
    }

    if (state.isDiscardConfirmationVisible) {
        RecoverooConfirmationDialog(
            title = stringResource(Res.string.exercise_picker_discard_dialog_title),
            body = stringResource(Res.string.exercise_picker_discard_dialog_body),
            confirmLabel = stringResource(Res.string.exercise_picker_discard_dialog_confirm),
            dismissLabel = stringResource(Res.string.exercise_picker_discard_dialog_keep),
            onConfirm = { onIntent(ExerciseLibraryPickerIntent.ConfirmDiscardChanges) },
            onDismiss = { onIntent(ExerciseLibraryPickerIntent.DismissDiscardConfirmation) },
        )
    }
}

@Composable
private fun ExercisePickerTopBar(
    selectedCount: Int,
    adaptiveLayout: AdaptiveWindowLayout,
    onClose: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val isCompactWidth = adaptiveLayout.widthTier == WindowWidthTier.COMPACT
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val horizontalPadding = if (isCompactWidth) 14.dp else 22.dp
    val verticalPadding = if (isCompactHeight) 6.dp else 8.dp
    val doneLabel = if (selectedCount > 0) {
        stringResource(Res.string.exercise_picker_done_count, selectedCount)
    } else {
        stringResource(Res.string.exercise_picker_done)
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
            contentDescription = stringResource(Res.string.exercise_picker_close_content_description),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(Res.string.exercise_picker_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = if (isCompactHeight || isCompactWidth) 19.sp else 21.sp,
                    fontWeight = FontWeight.Black,
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(Res.string.exercise_picker_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = if (isCompactHeight) 13.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = if (isCompactHeight) 16.sp else 18.sp,
                ),
                color = palette.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        RecoverooTopBarPrimaryPill(
            text = doneLabel,
            onClick = onConfirm,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExercisePickerGridBody(
    state: ExerciseLibraryPickerState,
    adaptiveLayout: AdaptiveWindowLayout,
    onIntent: (ExerciseLibraryPickerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCompactWidth = adaptiveLayout.widthTier == WindowWidthTier.COMPACT
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val horizontalPadding = if (isCompactWidth) 14.dp else 22.dp
    val verticalPadding = if (isCompactHeight) 10.dp else 14.dp

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        val gridContentWidth = (maxWidth - horizontalPadding * 2).coerceAtMost(PickerContentMaxWidth)
        val columnCount = resolveRoutineEditorGridColumns(gridContentWidth)

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier
                .widthIn(max = PickerContentMaxWidth + horizontalPadding * 2)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = horizontalPadding,
                vertical = verticalPadding,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isLoading) {
                item(
                    key = PICKER_LOADING_KEY,
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "loading",
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        CalmLoadingPlaceholder(
                            label = stringResource(Res.string.loading_exercise_library),
                            modifier = Modifier
                                .widthIn(max = 440.dp)
                                .fillMaxWidth(),
                        )
                    }
                }
            } else if (state.exercises.isEmpty()) {
                item(
                    key = PICKER_EMPTY_KEY,
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "empty",
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        EmptySearchStateCard(
                            hasActiveFilters = state.hasActiveFilters,
                            onClearFilters = { onIntent(ExerciseLibraryPickerIntent.ClearFilters) },
                            modifier = Modifier
                                .widthIn(max = 440.dp)
                                .fillMaxWidth(),
                        )
                    }
                }
            } else {
                item(
                    key = PICKER_META_KEY,
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "results-meta",
                ) {
                    val palette = LocalAppPalette.current
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = pluralStringResource(
                                Res.plurals.exercise_picker_results_count,
                                state.exercises.size,
                                state.exercises.size,
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = palette.textMuted,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                        Text(
                            text = stringResource(Res.string.exercise_picker_tap_customize_hint),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.textHint,
                        )
                    }
                }

                items(
                    items = state.exercises,
                    key = { it.familyId },
                    contentType = { "exercise-card" },
                ) { exercise ->
                    ExercisePickerCard(
                        exercise = exercise,
                        isPlaying = state.playingPreviewExerciseId == exercise.id,
                        onTogglePreview = {
                            onIntent(ExerciseLibraryPickerIntent.ToggleInlinePreview(exercise.id))
                        },
                        onCustomize = {
                            onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview(exercise.id))
                        },
                        onToggleSelection = {
                            onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection(exercise.id))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySearchStateCard(
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    RecoverooSurfaceCard(
        cornerRadius = 24.dp,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.primarySoft)
                    .padding(vertical = 22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(EmptyCrestShape)
                        .background(palette.surface)
                        .border(1.5.dp, palette.cushionBorder, EmptyCrestShape),
                    contentAlignment = Alignment.Center,
                ) {
                    SearchMagnifierIcon(color = palette.accentText, iconSize = 24)
                }
            }
            HorizontalDivider(thickness = 1.dp, color = palette.border)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.exercise_picker_empty_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.exercise_picker_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                )
                if (hasActiveFilters) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(PillShape)
                            .background(palette.primarySoft)
                            .border(1.5.dp, palette.secondaryPillBorder, PillShape)
                            .clickable(role = Role.Button, onClick = onClearFilters)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.exercise_picker_clear_filters),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = palette.accentText,
                        )
                    }
                }
            }
        }
    }
}

@Preview(widthDp = 1200, heightDp = 760)
@Composable
private fun ExerciseLibraryPickerScreenPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProvideAdaptiveWindowLayout {
                ExerciseLibraryPickerScreen(
                    state = ExerciseLibraryPickerState(
                        isLoading = false,
                        selectedExerciseIds = listOf("ex-cat-cow", "ex-bird-dog", "ex-standing-hip-abd"),
                        playingPreviewExerciseId = "ex-bird-dog",
                        exercises = listOf(
                            ExercisePickerItemUiModel(
                                id = "ex-standing-hip-abd",
                                name = "Standing Banded Hip Abduction",
                                bodyArea = BodyArea.HIPS_GLUTES,
                                mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                                isBilateral = true,
                                defaultMode = ExerciseExecutionMode.REPETITIONS,
                                defaultRepetitions = 10,
                                defaultSets = 2,
                                defaultHoldSeconds = 3,
                                isSelected = true,
                                familyId = "fam-hip-abd",
                                variantCount = 2,
                                selectedVariantCount = 1,
                            ),
                            ExercisePickerItemUiModel(
                                id = "ex-bird-dog",
                                name = "Bird Dog",
                                bodyArea = BodyArea.CORE,
                                mediaKey = ExerciseMediaKeys.BIRD_DOG,
                                isBilateral = true,
                                defaultMode = ExerciseExecutionMode.REPETITIONS,
                                defaultRepetitions = 8,
                                defaultSets = 2,
                                defaultHoldSeconds = 3,
                                isSelected = true,
                            ),
                            ExercisePickerItemUiModel(
                                id = "ex-prayer-stretch",
                                name = "Palms-Together Prayer Stretch",
                                bodyArea = BodyArea.ELBOW_WRIST_HAND,
                                mediaKey = ExerciseMediaKeys.CHILDS_POSE,
                                isBilateral = false,
                                defaultMode = ExerciseExecutionMode.TIMED_HOLD,
                                defaultRepetitions = 1,
                                defaultSets = 1,
                                defaultHoldSeconds = 30,
                                isSelected = false,
                                familyId = "fam-prayer",
                                variantCount = 3,
                                selectedVariantCount = 0,
                            ),
                            ExercisePickerItemUiModel(
                                id = "ex-cat-cow",
                                name = "Cat-Cow",
                                bodyArea = BodyArea.LOWER_BACK,
                                mediaKey = ExerciseMediaKeys.CAT_COW,
                                isBilateral = false,
                                defaultMode = ExerciseExecutionMode.REPETITIONS,
                                defaultRepetitions = 5,
                                defaultSets = 2,
                                defaultHoldSeconds = 5,
                                isSelected = true,
                            ),
                        ),
                    ),
                    onIntent = {},
                )
            }
        }
    }
}
