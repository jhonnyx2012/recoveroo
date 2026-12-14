package com.jhonnyb.recoveroo.ui.screens.picker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_add_action
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_added_action
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_added_count
import com.jhonnyb.recoveroo.generated.resources.loading_exercise_library
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_clear_filters
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_clear_search
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_done
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_done_count
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_empty_subtitle
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_empty_title
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_filter_all
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_meta_bilateral_reps
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_meta_bilateral_reps_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_meta_bilateral_timed_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_meta_reps
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_meta_reps_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_meta_timed_hold
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_preview_hint
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_search_placeholder
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_sets_plural
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_sets_singular
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_subtitle
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_title
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_variations_count
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerIntent
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerState
import com.jhonnyb.recoveroo.presentation.picker.ExercisePickerItemUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.components.AnimatedSelectionChip
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.DefaultScreenMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.RecoverooEmptyStateCard
import com.jhonnyb.recoveroo.ui.components.RecoverooSecondaryButton
import com.jhonnyb.recoveroo.ui.components.RecoverooSheetHeader
import com.jhonnyb.recoveroo.ui.components.RecoverooTopBarActionButton
import com.jhonnyb.recoveroo.ui.dialogs.EditExerciseBottomSheet
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.labelResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val PICKER_HEADER_KEY = "picker-header"
private const val PICKER_HINT_KEY = "picker-hint"
private const val PICKER_SEARCH_KEY = "picker-search"
private const val PICKER_FILTERS_KEY = "picker-filters"
private const val PICKER_EMPTY_KEY = "picker-empty"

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

    val gridMaxWidth = if (inModalSheet) 1200.dp else adaptiveLayout.contentMaxWidth
    val horizontalPadding = if (inModalSheet) 20.dp else adaptiveLayout.horizontalScreenPadding

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .then(insetModifier),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 380.dp),
            modifier = Modifier
                .widthIn(max = gridMaxWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = horizontalPadding,
                vertical = adaptiveLayout.verticalScreenPadding,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(
                key = PICKER_HEADER_KEY,
                span = { GridItemSpan(maxLineSpan) },
                contentType = "header",
            ) {
                ExercisePickerTopBar(
                    selectedCount = state.selectedCount,
                    onConfirm = { onIntent(ExerciseLibraryPickerIntent.ConfirmSelection) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item(
                key = PICKER_HINT_KEY,
                span = { GridItemSpan(maxLineSpan) },
                contentType = "hint",
            ) {
                ExercisePickerSafetyHint(modifier = Modifier.fillMaxWidth())
            }

            item(
                key = PICKER_SEARCH_KEY,
                span = { GridItemSpan(maxLineSpan) },
                contentType = "search",
            ) {
                ExerciseSearchField(
                    query = state.searchQuery,
                    onQueryChange = { query ->
                        onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery(query))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item(
                key = PICKER_FILTERS_KEY,
                span = { GridItemSpan(maxLineSpan) },
                contentType = "filters",
            ) {
                BodyAreaFilterRow(
                    selectedBodyArea = state.selectedBodyArea,
                    onSelectBodyArea = { bodyArea ->
                        onIntent(ExerciseLibraryPickerIntent.SelectBodyArea(bodyArea))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (state.isLoading) {
                item(
                    key = "picker-loading",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "loading",
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        CalmLoadingPlaceholder(
                            label = stringResource(Res.string.loading_exercise_library),
                            modifier = Modifier
                                .widthIn(max = DefaultScreenMaxContentWidth)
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
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        EmptySearchStateCard(
                            hasActiveFilters = state.hasActiveFilters,
                            onClearFilters = { onIntent(ExerciseLibraryPickerIntent.ClearFilters) },
                            modifier = Modifier
                                .widthIn(max = DefaultScreenMaxContentWidth)
                                .fillMaxWidth(),
                        )
                    }
                }
            } else {
                items(
                    items = state.exercises,
                    key = { it.familyId },
                    contentType = { "exercise-row" },
                ) { exercise ->
                    ExerciseCatalogRow(
                        exercise = exercise,
                        onPreview = {
                            onIntent(ExerciseLibraryPickerIntent.OpenExercisePreview(exercise.id))
                        },
                        onToggle = {
                            onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection(exercise.id))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    state.previewingExerciseDraft?.let { previewDraft ->
        EditExerciseBottomSheet(
            draft = previewDraft,
            isAlreadyInRoutine = state.isPreviewingExerciseSelected,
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
            onSave = {
                onIntent(ExerciseLibraryPickerIntent.SavePreviewDraft)
            },
            onRemove = {
                onIntent(ExerciseLibraryPickerIntent.RemovePreviewExercise)
            },
            onDismiss = {
                onIntent(ExerciseLibraryPickerIntent.DismissExercisePreview)
            },
        )
    }
}

@Composable
private fun ExercisePickerTopBar(
    selectedCount: Int,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val doneLabel = if (selectedCount > 0) {
        stringResource(Res.string.exercise_picker_done_count, selectedCount)
    } else {
        stringResource(Res.string.exercise_picker_done)
    }

    RecoverooSheetHeader(
        title = stringResource(Res.string.exercise_picker_title),
        modifier = modifier,
        trailingAction = {
            RecoverooTopBarActionButton(
                text = doneLabel,
                onClick = onConfirm,
            )
        },
    )
}

@Composable
private fun ExercisePickerSafetyHint(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current

    Text(
        text = stringResource(Res.string.exercise_picker_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = if (palette.isDark) palette.textMuted else palette.secondary,
        modifier = modifier,
    )
}

@Composable
private fun ExerciseSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.height(46.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.exercise_picker_search_placeholder),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = palette.textHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        color = palette.textPrimary,
                    ),
                    cursorBrush = SolidColor(palette.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceVariant)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.exercise_picker_clear_search),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun BodyAreaFilterRow(
    selectedBodyArea: BodyArea?,
    onSelectBodyArea: (BodyArea?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "filter-all") {
            FilterChipPill(
                label = stringResource(Res.string.exercise_picker_filter_all),
                isSelected = selectedBodyArea == null,
                onClick = { onSelectBodyArea(null) },
            )
        }
        items(
            items = BodyArea.entries,
            key = { it.name },
        ) { bodyArea ->
            FilterChipPill(
                label = stringResource(bodyArea.labelResource()),
                isSelected = selectedBodyArea == bodyArea,
                onClick = { onSelectBodyArea(bodyArea) },
            )
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    AnimatedSelectionChip(
        label = label,
        selected = isSelected,
        onClick = onClick,
        cornerRadius = 14.dp,
        horizontalPadding = 14.dp,
        verticalPadding = 8.dp,
    )
}

@Composable
private fun ExerciseCatalogRow(
    exercise: ExercisePickerItemUiModel,
    onPreview: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onPreview),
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
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = exerciseMetadataLabel(exercise = exercise),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.exercise_picker_preview_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (exercise.variantCount > 1) {
                        Text(
                            text = pluralStringResource(
                                Res.plurals.exercise_picker_variations_count,
                                exercise.variantCount,
                                exercise.variantCount,
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(palette.primarySoft)
                                .border(1.dp, palette.border, RoundedCornerShape(9.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            SelectionTogglePill(
                isSelected = exercise.isSelected,
                selectedVariantCount = exercise.selectedVariantCount,
                onClick = onToggle,
            )
        }
    }
}

@Composable
private fun SelectionTogglePill(
    isSelected: Boolean,
    selectedVariantCount: Int,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val backgroundColor = when {
        isSelected && palette.isDark -> palette.primarySoft
        isSelected -> palette.primary
        palette.isDark -> palette.primary
        else -> palette.surfaceVariant
    }
    val contentColor = when {
        isSelected && palette.isDark -> palette.primary
        isSelected -> palette.onPrimary
        palette.isDark -> palette.onPrimary
        else -> palette.textPrimary
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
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
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun EmptySearchStateCard(
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RecoverooEmptyStateCard(
        title = stringResource(Res.string.exercise_picker_empty_title),
        subtitle = stringResource(Res.string.exercise_picker_empty_subtitle),
        modifier = modifier,
        action = if (hasActiveFilters) {
            {
                RecoverooSecondaryButton(
                    text = stringResource(Res.string.exercise_picker_clear_filters),
                    onClick = onClearFilters,
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun exerciseMetadataLabel(exercise: ExercisePickerItemUiModel): String {
    val areaLabel = stringResource(exercise.bodyArea.labelResource())
    val setsLabel = if (exercise.defaultSets == 1) {
        stringResource(Res.string.exercise_picker_sets_singular)
    } else {
        stringResource(Res.string.exercise_picker_sets_plural, exercise.defaultSets)
    }
    return when (exercise.defaultMode) {
        ExerciseExecutionMode.TIMED_HOLD -> if (exercise.isBilateral) {
            stringResource(
                Res.string.exercise_picker_meta_bilateral_timed_hold,
                areaLabel,
                exercise.defaultHoldSeconds,
                setsLabel,
            )
        } else {
            stringResource(
                Res.string.exercise_picker_meta_timed_hold,
                areaLabel,
                exercise.defaultHoldSeconds,
                setsLabel,
            )
        }

        ExerciseExecutionMode.REPETITIONS -> when {
            exercise.isBilateral && exercise.defaultHoldSeconds > 0 -> stringResource(
                Res.string.exercise_picker_meta_bilateral_reps_hold,
                areaLabel,
                exercise.defaultRepetitions,
                setsLabel,
                exercise.defaultHoldSeconds,
            )

            exercise.isBilateral -> stringResource(
                Res.string.exercise_picker_meta_bilateral_reps,
                areaLabel,
                exercise.defaultRepetitions,
                setsLabel,
            )

            exercise.defaultHoldSeconds > 0 -> stringResource(
                Res.string.exercise_picker_meta_reps_hold,
                areaLabel,
                exercise.defaultRepetitions,
                setsLabel,
                exercise.defaultHoldSeconds,
            )

            else -> stringResource(
                Res.string.exercise_picker_meta_reps,
                areaLabel,
                exercise.defaultRepetitions,
                setsLabel,
            )
        }
    }
}

@Preview(widthDp = 1024, heightDp = 768)
@Composable
private fun ExerciseLibraryPickerScreenPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProvideAdaptiveWindowLayout {
                ExerciseLibraryPickerScreen(
                state = ExerciseLibraryPickerState(
                    isLoading = false,
                    selectedBodyArea = BodyArea.LOWER_BACK,
                    selectedExerciseIds = listOf("ex-cat-cow", "ex-bird-dog", "ex-childs-pose"),
                    exercises = listOf(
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
                            id = "ex-glute-bridge",
                            name = "Glute Bridge",
                            bodyArea = BodyArea.HIPS_GLUTES,
                            mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                            isBilateral = false,
                            defaultMode = ExerciseExecutionMode.REPETITIONS,
                            defaultRepetitions = 6,
                            defaultSets = 1,
                            defaultHoldSeconds = 3,
                            isSelected = false,
                            familyId = "fam-glute-bridge",
                            variantCount = 2,
                            selectedVariantCount = 0,
                        ),
                    ),
                ),
                onIntent = {},
            )
            }
        }
    }
}
