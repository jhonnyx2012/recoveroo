package com.jhonnyb.recoveroo.ui.screens.checkin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_good
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_manageable
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_stiff
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_title
import com.jhonnyb.recoveroo.generated.resources.check_in_high_pain
import com.jhonnyb.recoveroo.generated.resources.check_in_no_pain
import com.jhonnyb.recoveroo.generated.resources.check_in_pain_score
import com.jhonnyb.recoveroo.generated.resources.check_in_pain_score_label
import com.jhonnyb.recoveroo.generated.resources.check_in_pain_title
import com.jhonnyb.recoveroo.generated.resources.check_in_safety_body
import com.jhonnyb.recoveroo.generated.resources.check_in_safety_title
import com.jhonnyb.recoveroo.generated.resources.check_in_save
import com.jhonnyb.recoveroo.generated.resources.check_in_save_error
import com.jhonnyb.recoveroo.generated.resources.check_in_saving
import com.jhonnyb.recoveroo.generated.resources.check_in_title
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInIntent
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInState
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInState.Status
import com.jhonnyb.recoveroo.ui.components.CompanionFigure
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import com.jhonnyb.recoveroo.ui.components.ResponsiveScrollableColumn
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

private val CheckInFormMaxWidth = 440.dp
private val MinimumChoiceWidth = 48.dp
private val PainChoiceGap = 6.dp
private const val SelectionDurationMillis = 180
private const val NoticeEnterDurationMillis = 220
private const val NoticeExitDurationMillis = 160

@Composable
fun PostSessionCheckInScreen(
    routineName: String,
    state: PostSessionCheckInState,
    onIntent: (PostSessionCheckInIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val landscape = adaptiveLayout.isMultiColumnSupported &&
        adaptiveLayout.windowWidth > adaptiveLayout.windowHeight

    if (landscape) {
        CheckInLandscape(routineName, state, onIntent, modifier)
    } else {
        val screenPadding = if (adaptiveLayout.windowWidth < 360.dp) 12.dp else adaptiveLayout.horizontalScreenPadding
        val extraTopSpace = (adaptiveLayout.windowHeight - 700.dp).coerceAtLeast(0.dp) / 2
        ResponsiveScrollableColumn(
            modifier = modifier.background(LocalAppPalette.current.canvas),
            maxContentWidth = CheckInFormMaxWidth,
            applySafeDrawingInsets = true,
            contentPadding = PaddingValues(
                start = screenPadding,
                top = adaptiveLayout.verticalScreenPadding + extraTopSpace,
                end = screenPadding,
                bottom = adaptiveLayout.verticalScreenPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CheckInCelebrationHeader(routineName)
            CheckInForm(state, onIntent)
        }
    }
}

@Composable
private fun CheckInLandscape(
    routineName: String,
    state: PostSessionCheckInState,
    onIntent: (PostSessionCheckInIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val formTopSpace = (adaptiveLayout.windowHeight - 528.dp).coerceAtLeast(0.dp) / 2
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(LocalAppPalette.current.canvas)
            .safeDrawingPadding()
            .padding(horizontal = adaptiveLayout.horizontalScreenPadding),
        contentAlignment = Alignment.Center,
    ) {
        val compact = maxHeight < 400.dp
        Row(
            modifier = Modifier.widthIn(max = 800.dp).fillMaxWidth().fillMaxHeight()
                .padding(vertical = if (compact) 8.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(
                if (adaptiveLayout.isExpandedWidth) 40.dp else 24.dp,
                Alignment.CenterHorizontally,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (compact) {
                CompactCheckInCelebration(
                    routineName = routineName,
                    showWarning = state.isHighPain,
                    modifier = Modifier.weight(0.42f),
                )
            } else {
                Box(
                    modifier = Modifier.weight(0.38f)
                        .align(Alignment.Top)
                        .padding(top = formTopSpace)
                        .height(350.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CheckInCelebrationHeader(
                        routineName = routineName,
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        mascotWidth = 284.dp,
                        mascotHeight = 228.dp,
                    )
                }
            }
            CheckInForm(
                state = state,
                onIntent = onIntent,
                compact = compact,
                modifier = Modifier
                    .weight(if (compact) 0.58f else 0.62f, fill = false)
                    .align(Alignment.Top)
                    .widthIn(max = CheckInFormMaxWidth)
                    .padding(top = formTopSpace)
                    .verticalScroll(rememberScrollState()),
            )
        }
    }
}

@Composable
private fun CompactCheckInCelebration(
    routineName: String,
    showWarning: Boolean,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val viewportHeight = maxHeight
        Layout(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            content = {
                CompanionFigure(pose = CompanionPose.Celebration)
                CheckInCelebrationCaption(routineName, compact = true)
                Box(modifier = Modifier.fillMaxWidth()) {
                    CheckInSafetyNoticeVisibility(showWarning, compact = true)
                }
            },
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val gap = 4.dp.roundToPx()
            val caption = measurables[1].measure(constraints)
            val warning = measurables[2].measure(constraints)
            // AnimatedVisibility supplies the warning's current height during layout.
            val remainingHeight = viewportHeight.roundToPx() - caption.height - warning.height - gap
            val mascot = measurables[0].measure(Constraints.fixed(width, remainingHeight.coerceAtLeast(64.dp.roundToPx())))
            val captionTop = mascot.height + gap
            val warningTop = captionTop + caption.height
            layout(width, warningTop + warning.height) {
                mascot.placeRelative(0, 0)
                caption.placeRelative((width - caption.width) / 2, captionTop)
                warning.placeRelative(0, warningTop)
            }
        }
    }
}

@Composable
private fun CheckInCelebrationHeader(
    routineName: String,
    modifier: Modifier = Modifier,
    mascotWidth: Dp = 236.dp,
    mascotHeight: Dp = 180.dp,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompanionFigure(
            pose = CompanionPose.Celebration,
            modifier = Modifier.size(width = mascotWidth, height = mascotHeight),
        )
        CheckInCelebrationCaption(routineName, compact = false)
    }
}

@Composable
private fun CheckInCelebrationCaption(routineName: String, compact: Boolean) {
    val palette = LocalAppPalette.current
    Column(
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.check_in_title),
            modifier = Modifier.semantics { heading() },
            style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = routineName,
            style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
            color = palette.textMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CheckInForm(
    state: PostSessionCheckInState,
    onIntent: (PostSessionCheckInIntent) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 20.dp else 28.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 20.dp)) {
            Column {
                PainSelector(state.painScore, state.canEdit, compact) {
                    onIntent(PostSessionCheckInIntent.SelectPainScore(it))
                }
                if (!compact) {
                    CheckInSafetyNoticeVisibility(state.isHighPain)
                }
            }
            FeelingSelector(state.feelingTag, state.canEdit, compact) {
                onIntent(PostSessionCheckInIntent.SelectFeeling(it))
            }
        }
        CheckInActions(state.status, state.canSave, compact) { onIntent(PostSessionCheckInIntent.Save) }
    }
}

@Composable
private fun PainSelector(
    selectedScore: Int?,
    enabled: Boolean,
    compact: Boolean,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalAppPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.surface,
        shape = MaterialTheme.shapes.medium,
    ) {
        val horizontalPadding = if (LocalAdaptiveWindowLayout.current.windowWidth < 360.dp) 12.dp else 16.dp
        Column(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = if (compact) 6.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp),
        ) {
            Text(
                text = stringResource(Res.string.check_in_pain_title),
                style = MaterialTheme.typography.titleMedium,
            )
            PainChoices(selectedScore, enabled, if (compact) 48.dp else 56.dp, onSelect)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = stringResource(Res.string.check_in_no_pain),
                    color = palette.textMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(Res.string.check_in_high_pain),
                    color = palette.textMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun PainChoices(
    selectedScore: Int?,
    enabled: Boolean,
    minimumHeight: Dp,
    onSelect: (Int) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val scores = SessionLog.MINIMUM_PAIN_SCORE..SessionLog.MAXIMUM_PAIN_SCORE
        val gapCount = scores.last - scores.first
        val choiceWidth = with(LocalDensity.current) {
            val availableWidth = constraints.maxWidth - PainChoiceGap.roundToPx() * gapCount
            (availableWidth / (gapCount + 1)).toDp().coerceAtLeast(MinimumChoiceWidth)
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(PainChoiceGap),
            verticalArrangement = Arrangement.spacedBy(PainChoiceGap),
        ) {
            for (score in scores) {
                PainChoice(
                    score = score,
                    selected = selectedScore == score,
                    enabled = enabled,
                    onSelect = onSelect,
                    modifier = Modifier.width(choiceWidth).heightIn(min = minimumHeight),
                )
            }
        }
    }
}

@Composable
private fun PainChoice(
    score: Int,
    selected: Boolean,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val label = stringResource(Res.string.check_in_pain_score_label, score, SessionLog.MAXIMUM_PAIN_SCORE)
    Box(
        modifier = modifier
            .checkInChoiceAppearance(selected, cornerRadius = 12.dp, elevated = score >= SessionLog.HIGH_PAIN_THRESHOLD)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton) { onSelect(score) }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.check_in_pain_score, score),
            modifier = Modifier.clearAndSetSemantics { },
            color = palette.textPrimary,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun CheckInSafetyNoticeVisibility(visible: Boolean, compact: Boolean = false) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(tween(NoticeEnterDurationMillis), expandFrom = Alignment.Top) +
            fadeIn(tween(NoticeEnterDurationMillis)),
        exit = shrinkVertically(tween(NoticeExitDurationMillis), shrinkTowards = Alignment.Top) +
            fadeOut(tween(NoticeExitDurationMillis)),
    ) {
        Box(modifier = Modifier.padding(top = 12.dp)) {
            CheckInSafetyNotice(compact)
        }
    }
}

@Composable
private fun CheckInSafetyNotice(compact: Boolean) {
    val palette = LocalAppPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
        color = palette.secondarySoft,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 10.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
        ) {
            Text(
                text = stringResource(Res.string.check_in_safety_title),
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.check_in_safety_body),
                color = palette.textPrimary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun FeelingSelector(
    selectedFeeling: FeelingTag?,
    enabled: Boolean,
    compact: Boolean,
    onSelect: (FeelingTag?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)) {
        Text(
            text = stringResource(Res.string.check_in_feeling_title),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FeelingTag.entries.forEach { feeling ->
                FeelingChoice(feeling, feeling == selectedFeeling, enabled, onSelect)
            }
        }
    }
}

@Composable
private fun FeelingChoice(
    feeling: FeelingTag,
    selected: Boolean,
    enabled: Boolean,
    onSelect: (FeelingTag?) -> Unit,
) {
    val label = when (feeling) {
        FeelingTag.STIFF -> Res.string.check_in_feeling_stiff
        FeelingTag.MANAGEABLE -> Res.string.check_in_feeling_manageable
        FeelingTag.GOOD -> Res.string.check_in_feeling_good
    }
    Box(
        modifier = Modifier
            .widthIn(min = MinimumChoiceWidth)
            .heightIn(min = 48.dp)
            .checkInChoiceAppearance(selected, cornerRadius = 9.dp)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton) {
                onSelect(feeling.takeUnless { selected })
            }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            color = LocalAppPalette.current.textPrimary,
        )
    }
}

@Composable
private fun Modifier.checkInChoiceAppearance(
    selected: Boolean,
    cornerRadius: Dp,
    elevated: Boolean = false,
): Modifier {
    val palette = LocalAppPalette.current
    val fill = if (elevated) palette.secondarySoft else palette.primarySoft
    val outline = if (elevated) palette.secondary else palette.primary
    val selectionProgress = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(SelectionDurationMillis),
        label = "Check-in choice selection",
    )
    return clip(RoundedCornerShape(cornerRadius)).drawWithCache {
        val strokeWidth = 2.dp.toPx()
        val stroke = Stroke(strokeWidth)
        val strokeOffset = Offset(strokeWidth / 2, strokeWidth / 2)
        val strokeSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val strokeRadius = CornerRadius(cornerRadius.toPx() - strokeWidth / 2)
        onDrawBehind {
            // Reading progress here keeps animation frames out of composition and layout.
            val progress = selectionProgress.value
            if (progress < 1f) {
                drawRect(palette.surfaceVariant)
            }
            if (progress > 0f) {
                drawRect(fill, alpha = progress)
                drawRoundRect(
                    color = outline,
                    topLeft = strokeOffset,
                    size = strokeSize,
                    cornerRadius = strokeRadius,
                    style = stroke,
                    alpha = progress,
                )
            }
        }
    }
}

@Composable
private fun CheckInActions(
    status: Status,
    canSave: Boolean,
    compact: Boolean,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(color = LocalAppPalette.current.border)
        if (status == Status.SAVE_FAILED) {
            Text(
                text = stringResource(Res.string.check_in_save_error),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Button(
            onClick = onSave,
            enabled = canSave,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.widthIn(max = 280.dp).fillMaxWidth().heightIn(min = 56.dp),
        ) {
            val label = if (status == Status.SAVING) Res.string.check_in_saving else Res.string.check_in_save
            Text(text = stringResource(label), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview(widthDp = 874, heightDp = 402)
@Composable
private fun PostSessionCheckInScreenPreview() {
    AppTheme(darkTheme = true) {
        ProvideAdaptiveWindowLayout {
            PostSessionCheckInScreen(
                routineName = RoutineOverview.sampleLowerBackRecovery().name,
                state = PostSessionCheckInState(painScore = 4, feelingTag = FeelingTag.MANAGEABLE),
                onIntent = {},
            )
        }
    }
}
