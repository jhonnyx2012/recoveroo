package com.jhonnyb.recoveroo.ui.screens.routines

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.ExerciseSummary
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.loading_routines
import com.jhonnyb.recoveroo.generated.resources.routine_exercise_numbered_format
import com.jhonnyb.recoveroo.generated.resources.routine_exercises_overflow
import com.jhonnyb.recoveroo.generated.resources.routine_metadata_summary
import com.jhonnyb.recoveroo.generated.resources.routine_metadata_summary_empty
import com.jhonnyb.recoveroo.generated.resources.routine_metadata_summary_single
import com.jhonnyb.recoveroo.generated.resources.routines_daily_frequency_badge
import com.jhonnyb.recoveroo.generated.resources.routines_edit_action
import com.jhonnyb.recoveroo.generated.resources.routines_empty_create_action
import com.jhonnyb.recoveroo.generated.resources.routines_empty_exercises_note
import com.jhonnyb.recoveroo.generated.resources.routines_empty_subtitle
import com.jhonnyb.recoveroo.generated.resources.routines_empty_title
import com.jhonnyb.recoveroo.generated.resources.routines_exercise_preview_overflow
import com.jhonnyb.recoveroo.generated.resources.routines_new_action
import com.jhonnyb.recoveroo.generated.resources.routines_subtitle
import com.jhonnyb.recoveroo.generated.resources.routines_title
import com.jhonnyb.recoveroo.generated.resources.today_start_session
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.presentation.routines.RoutineListItemUiModel
import com.jhonnyb.recoveroo.presentation.routines.RoutinesIntent
import com.jhonnyb.recoveroo.presentation.routines.RoutinesState
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTargetDescription
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.animation.localizedRoutineName
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.CompanionFigure
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import com.jhonnyb.recoveroo.ui.components.DefaultScreenMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.components.RecoverooScreenHeader
import com.jhonnyb.recoveroo.ui.components.RecoverooTabScreenScaffold
import com.jhonnyb.recoveroo.ui.components.RecoverooTopBarActionButton
import com.jhonnyb.recoveroo.ui.components.RoutineEquipmentRow
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

private const val ROUTINES_HEADER_KEY = "routines-header"
private const val ROUTINES_EMPTY_KEY = "routines-empty"
private const val ROUTINE_PREVIEW_SEPARATOR = " · "

@Composable
fun RoutinesScreen(
    state: RoutinesState,
    onIntent: (RoutinesIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopTrigger: Int = 0,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val effectiveColumns = if (state.routines.size <= 1) 1 else adaptiveLayout.routineCardColumns
    val effectiveMaxWidth = if (state.routines.size <= 1) 680.dp else adaptiveLayout.routineListMaxWidth
    val gridState = rememberLazyGridState()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            gridState.animateScrollToItem(0)
        }
    }

    RecoverooTabScreenScaffold(
        header = {
            RoutinesHeader(
                onCreateRoutine = { onIntent(RoutinesIntent.CreateNewRoutine) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        modifier = modifier,
    ) {
        if (!state.isLoading && state.routines.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        start = adaptiveLayout.horizontalScreenPadding,
                        end = adaptiveLayout.horizontalScreenPadding,
                        bottom = adaptiveLayout.verticalScreenPadding,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                RoutinesEmptyStateCard(
                    onCreateRoutine = { onIntent(RoutinesIntent.CreateNewRoutine) },
                    modifier = Modifier
                        .widthIn(max = DefaultScreenMaxContentWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(effectiveColumns),
                    state = gridState,
                    modifier = Modifier
                        .widthIn(max = effectiveMaxWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = adaptiveLayout.horizontalScreenPadding,
                        end = adaptiveLayout.horizontalScreenPadding,
                        top = 4.dp,
                        bottom = adaptiveLayout.verticalScreenPadding,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.isLoading) {
                        item(
                            key = "routines-loading",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "loading",
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                CalmLoadingPlaceholder(
                                    label = stringResource(Res.string.loading_routines),
                                    modifier = Modifier
                                        .widthIn(max = DefaultScreenMaxContentWidth)
                                        .fillMaxWidth(),
                                )
                            }
                        }
                    } else {
                        items(
                            items = state.routines,
                            key = { it.id },
                            contentType = { "routine-card" },
                        ) { routine ->
                            RoutinePlanCard(
                                routine = routine,
                                useRichPresentation = state.useRichCardPresentation,
                                onEdit = { onIntent(RoutinesIntent.EditRoutine(routine.id)) },
                                onStartSession = { onIntent(RoutinesIntent.StartSession(routine.id)) },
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
private fun RoutinesHeader(
    onCreateRoutine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RecoverooScreenHeader(
        title = stringResource(Res.string.routines_title),
        subtitle = stringResource(Res.string.routines_subtitle),
        modifier = modifier,
        trailingAction = {
            RecoverooTopBarActionButton(
                text = stringResource(Res.string.routines_new_action),
                onClick = onCreateRoutine,
            )
        },
    )
}

@Composable
private fun RoutinePlanCard(
    routine: RoutineListItemUiModel,
    useRichPresentation: Boolean,
    onEdit: () -> Unit,
    onStartSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = if (useRichPresentation) 20.dp else 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(if (useRichPresentation) 12.dp else 10.dp),
        ) {
            RoutinePlanCardTopRow(
                name = localizedRoutineName(routine.name),
                dailyTargetCount = routine.dailyTargetCount,
            )
            RoutineMetadataLine(routine = routine)
            RoutineEquipmentRow(
                equipment = routine.requiredEquipment,
                modifier = Modifier.fillMaxWidth(),
            )
            if (useRichPresentation && routine.exerciseSummaries.isNotEmpty()) {
                RoutineRichExerciseList(exercises = routine.exerciseSummaries)
            } else {
                RoutineExercisePreviewLine(
                    previewExerciseNames = routine.previewExerciseNames,
                    previewExerciseMediaKeys = routine.previewExerciseMediaKeys,
                    hiddenExerciseCount = routine.hiddenExerciseCount,
                )
            }
            RoutineCardActions(
                canStartSession = routine.canStartSession,
                onEdit = onEdit,
                onStartSession = onStartSession,
            )
        }
    }
}

private const val MAX_RICH_EXERCISES_SHOWN = 6

@Composable
private fun RoutineRichExerciseList(
    exercises: List<ExerciseSummary>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val visible = exercises.take(MAX_RICH_EXERCISES_SHOWN)
    val overflowCount = (exercises.size - visible.size).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.canvas)
            .border(1.dp, palette.border, RoundedCornerShape(12.dp)),
    ) {
        visible.forEachIndexed { index, summary ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val resolvedTitle = localizedExerciseTitle(
                    mediaKey = summary.mediaKey,
                    fallbackName = summary.title,
                )
                val resolvedTarget = localizedExerciseTargetDescription(summary)
                Text(
                    text = stringResource(
                        Res.string.routine_exercise_numbered_format,
                        summary.orderNumber,
                        resolvedTitle,
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                )
                Text(
                    text = resolvedTarget,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textMuted,
                    maxLines = 1,
                )
            }
            if (index < visible.lastIndex || overflowCount > 0) {
                HorizontalDivider(color = palette.border, thickness = 1.dp)
            }
        }
        if (overflowCount > 0) {
            Text(
                text = stringResource(Res.string.routine_exercises_overflow, overflowCount),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = palette.textMuted,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun RoutinePlanCardTopRow(
    name: String,
    dailyTargetCount: Int,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        RoutineFrequencyBadge(dailyTargetCount = dailyTargetCount)
    }
}

@Composable
private fun RoutineFrequencyBadge(dailyTargetCount: Int) {
    val palette = LocalAppPalette.current
    val usePrimaryAccent = dailyTargetCount >= 2
    val backgroundColor = if (usePrimaryAccent) palette.primarySoft else palette.secondarySoft
    val contentColor = if (usePrimaryAccent) palette.primary else palette.secondary

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(
            text = stringResource(Res.string.routines_daily_frequency_badge, dailyTargetCount),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = contentColor,
        )
    }
}

@Composable
private fun RoutineMetadataLine(routine: RoutineListItemUiModel) {
    val palette = LocalAppPalette.current
    val metadataText = when (routine.exerciseCount) {
        0 -> stringResource(
            Res.string.routine_metadata_summary_empty,
            routine.breakDurationSeconds,
        )

        1 -> stringResource(
            Res.string.routine_metadata_summary_single,
            routine.estimatedDurationMinutes,
            routine.breakDurationSeconds,
        )

        else -> stringResource(
            Res.string.routine_metadata_summary,
            routine.exerciseCount,
            routine.estimatedDurationMinutes,
            routine.breakDurationSeconds,
        )
    }

    Text(
        text = metadataText,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textMuted,
    )
}

@Composable
private fun RoutineExercisePreviewLine(
    previewExerciseNames: List<String>,
    previewExerciseMediaKeys: List<String>,
    hiddenExerciseCount: Int,
) {
    val palette = LocalAppPalette.current
    val localizedNames = previewExerciseNames.mapIndexed { index, fallbackName ->
        val mediaKey = previewExerciseMediaKeys.getOrElse(index) { "" }
        localizedExerciseTitle(mediaKey = mediaKey, fallbackName = fallbackName)
    }
    val previewText = when {
        localizedNames.isEmpty() -> stringResource(Res.string.routines_empty_exercises_note)
        hiddenExerciseCount > 0 -> stringResource(
            Res.string.routines_exercise_preview_overflow,
            localizedNames.joinToString(separator = ROUTINE_PREVIEW_SEPARATOR),
            hiddenExerciseCount,
        )

        else -> localizedNames.joinToString(separator = ROUTINE_PREVIEW_SEPARATOR)
    }

    Text(
        text = previewText,
        style = MaterialTheme.typography.bodyMedium,
        color = if (previewExerciseNames.isEmpty()) palette.textMuted else palette.textPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun RoutineCardActions(
    canStartSession: Boolean,
    onEdit: () -> Unit,
    onStartSession: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onEdit,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.surfaceVariant,
                contentColor = palette.textPrimary,
            ),
            modifier = Modifier
                .weight(0.37f)
                .height(44.dp),
        ) {
            Text(
                text = stringResource(Res.string.routines_edit_action),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                maxLines = 1,
            )
        }
        Button(
            onClick = onStartSession,
            enabled = canStartSession,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            modifier = Modifier
                .weight(0.63f)
                .height(44.dp),
        ) {
            Text(
                text = stringResource(Res.string.today_start_session),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RoutinesEmptyStateCard(
    onCreateRoutine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CompanionFigure(
                pose = CompanionPose.Empty,
                modifier = Modifier.size(width = 152.dp, height = 122.dp),
            )
            Text(
                text = stringResource(Res.string.routines_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.routines_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onCreateRoutine,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = stringResource(Res.string.routines_empty_create_action),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Preview(widthDp = 1194, heightDp = 834)
@Composable
private fun RoutinesScreenPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.ROUTINES,
                onSelectDestination = {},
            ) {
                RoutinesScreen(
                state = RoutinesState(
                    isLoading = false,
                    routines = listOf(
                        RoutineListItemUiModel(
                            id = "preview-back",
                            name = "Lower Back Recovery",
                            dailyTargetCount = 2,
                            exerciseCount = 5,
                            estimatedDurationMinutes = 8,
                            breakDurationSeconds = 5,
                            previewExerciseNames = listOf(
                                "Cat-Cow",
                                "Bird Dog",
                                "Glute Bridge",
                                "Dead Bug",
                                "Child's Pose",
                            ),
                            hiddenExerciseCount = 0,
                        ),
                        RoutineListItemUiModel(
                            id = "preview-shoulder",
                            name = "Shoulder Mobility",
                            dailyTargetCount = 1,
                            exerciseCount = 6,
                            estimatedDurationMinutes = 6,
                            breakDurationSeconds = 10,
                            previewExerciseNames = listOf(
                                "Wall Slide",
                                "Chin Tuck",
                                "Thoracic Open Book",
                                "Cat-Cow",
                                "Child's Pose",
                            ),
                            hiddenExerciseCount = 1,
                        ),
                    ),
                ),
                onIntent = {},
            )
            }
        }
    }
}
