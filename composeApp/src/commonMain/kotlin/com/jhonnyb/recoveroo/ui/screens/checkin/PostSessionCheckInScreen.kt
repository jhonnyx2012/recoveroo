package com.jhonnyb.recoveroo.ui.screens.checkin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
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
import com.jhonnyb.recoveroo.generated.resources.check_in_skip
import com.jhonnyb.recoveroo.generated.resources.check_in_title
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInIntent
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInState
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInState.Status
import com.jhonnyb.recoveroo.ui.components.CompactFormMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.CompanionFigure
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import com.jhonnyb.recoveroo.ui.components.ResponsiveScrollableColumn
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

private val PainTouchTargetSize = 56.dp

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
        ResponsiveScrollableColumn(
            modifier = modifier.background(LocalAppPalette.current.canvas),
            maxContentWidth = CompactFormMaxContentWidth,
            applySafeDrawingInsets = true,
            contentPadding = PaddingValues(
                horizontal = if (adaptiveLayout.windowWidth < 360.dp) 12.dp else adaptiveLayout.horizontalScreenPadding,
                vertical = adaptiveLayout.verticalScreenPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LocalAppPalette.current.canvas)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CheckInCelebrationHeader(
                routineName = routineName,
                modifier = Modifier.weight(0.40f).verticalScroll(rememberScrollState()),
                mascotHeight = minOf(180.dp, adaptiveLayout.windowHeight * 0.40f),
            )
            CheckInForm(
                state = state,
                onIntent = onIntent,
                modifier = Modifier.weight(0.60f).verticalScroll(rememberScrollState()),
            )
        }
    }
}

@Composable
private fun CheckInCelebrationHeader(
    routineName: String,
    modifier: Modifier = Modifier,
    mascotHeight: Dp = 180.dp,
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompanionFigure(
            pose = CompanionPose.Celebration,
            modifier = Modifier.size(width = 236.dp, height = mascotHeight),
        )
        Text(
            text = stringResource(Res.string.check_in_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = routineName,
            style = MaterialTheme.typography.bodyLarge,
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
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PainSelector(state.painScore, state.canEdit) { onIntent(PostSessionCheckInIntent.SelectPainScore(it)) }
        if (state.isHighPain) {
            CheckInSafetyNotice()
        }
        FeelingSelector(state.feelingTag, state.canEdit) { onIntent(PostSessionCheckInIntent.SelectFeeling(it)) }
        CheckInActions(state, onIntent)
    }
}

@Composable
private fun PainSelector(
    selectedScore: Int?,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalAppPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.surface,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.check_in_pain_title),
                style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (score in SessionLog.MINIMUM_PAIN_SCORE..SessionLog.MAXIMUM_PAIN_SCORE) {
                    PainChoice(score, selectedScore == score, enabled) { onSelect(score) }
                }
            }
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
private fun PainChoice(
    score: Int,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val shape = MaterialTheme.shapes.small
    val elevated = selected && score >= SessionLog.HIGH_PAIN_THRESHOLD
    val background = when {
        elevated -> palette.secondarySoft
        selected -> palette.primary
        else -> palette.surfaceVariant
    }
    val foreground = if (selected && !elevated) palette.onPrimary else palette.textPrimary
    val border = if (elevated) Modifier.border(2.dp, palette.secondary, shape) else Modifier
    val label = stringResource(Res.string.check_in_pain_score_label, score, SessionLog.MAXIMUM_PAIN_SCORE)
    Box(
        modifier = Modifier
            .width(PainTouchTargetSize)
            .heightIn(min = PainTouchTargetSize)
            .clip(shape)
            .background(background)
            .then(border)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.check_in_pain_score, score),
            modifier = Modifier.clearAndSetSemantics { },
            color = foreground,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun CheckInSafetyNotice() {
    val palette = LocalAppPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
        color = palette.secondarySoft,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
    onSelect: (FeelingTag?) -> Unit,
) {
    val palette = LocalAppPalette.current
    val shape = MaterialTheme.shapes.extraSmall
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(Res.string.check_in_feeling_title),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FeelingTag.entries.forEach { feeling ->
                val selected = feeling == selectedFeeling
                val label = when (feeling) {
                    FeelingTag.STIFF -> Res.string.check_in_feeling_stiff
                    FeelingTag.MANAGEABLE -> Res.string.check_in_feeling_manageable
                    FeelingTag.GOOD -> Res.string.check_in_feeling_good
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .background(if (selected) palette.primary else palette.surfaceVariant)
                        .selectable(selected = selected, enabled = enabled, role = Role.RadioButton) {
                            onSelect(feeling.takeUnless { selected })
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) palette.onPrimary else palette.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckInActions(
    state: PostSessionCheckInState,
    onIntent: (PostSessionCheckInIntent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (state.status == Status.SAVE_FAILED) {
            Text(
                text = stringResource(Res.string.check_in_save_error),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Button(
            onClick = { onIntent(PostSessionCheckInIntent.Save) },
            enabled = state.canSave,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            val label = if (state.status == Status.SAVING) Res.string.check_in_saving else Res.string.check_in_save
            Text(text = stringResource(label), style = MaterialTheme.typography.labelLarge)
        }
        TextButton(onClick = { onIntent(PostSessionCheckInIntent.Skip) }, enabled = state.canEdit) {
            Text(
                text = stringResource(Res.string.check_in_skip),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Preview(widthDp = 402, heightDp = 874)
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
