package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_between_sets_rest_subtitle
import com.jhonnyb.recoveroo.generated.resources.player_between_sets_rest_title_format
import com.jhonnyb.recoveroo.generated.resources.player_between_sets_start_action_format
import com.jhonnyb.recoveroo.generated.resources.player_break_add_five_seconds
import com.jhonnyb.recoveroo.generated.resources.player_left_side
import com.jhonnyb.recoveroo.generated.resources.player_pause_action
import com.jhonnyb.recoveroo.generated.resources.player_resume_action
import com.jhonnyb.recoveroo.generated.resources.player_right_side
import com.jhonnyb.recoveroo.generated.resources.player_switch_sides_countdown
import com.jhonnyb.recoveroo.generated.resources.player_switch_sides_heading
import com.jhonnyb.recoveroo.generated.resources.player_switch_sides_start_action
import com.jhonnyb.recoveroo.generated.resources.player_transition_paused_subtitle
import com.jhonnyb.recoveroo.presentation.player.GuidedPlayerMode
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerIntent
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerState
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun BetweenSetsRestBottomStrip(
    state: GuidedSessionPlayerState,
    onIntent: (GuidedSessionPlayerIntent) -> Unit,
    remainingSecondsProvider: () -> Float = { state.remainingBreakSeconds.toFloat() },
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    PlayerTransitionBottomStrip(
        remainingSecondsProvider = remainingSecondsProvider,
        totalDurationSeconds = state.totalBreakSeconds.toFloat(),
        accentColor = if (state.isPaused) palette.secondary else palette.primary,
        title = stringResource(
            Res.string.player_between_sets_rest_title_format,
            state.currentSet,
            state.currentExercise.sets,
        ),
        subtitle = stringResource(
            if (state.isPaused) {
                Res.string.player_transition_paused_subtitle
            } else {
                Res.string.player_between_sets_rest_subtitle
            },
        ),
        adaptiveMetrics = adaptiveMetrics,
        modifier = modifier,
    ) {
        TransitionPauseToggleButton(
            isPaused = state.isPaused,
            adaptiveMetrics = adaptiveMetrics,
            onTogglePause = { onIntent(GuidedSessionPlayerIntent.TogglePause) },
        )
        OutlinedButton(
            onClick = { onIntent(GuidedSessionPlayerIntent.AddBreakTime) },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.surface,
                contentColor = palette.textPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            modifier = Modifier.height(adaptiveMetrics.bottomStripButtonHeight),
        ) {
            Text(
                text = stringResource(Res.string.player_break_add_five_seconds),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = adaptiveMetrics.bottomStripButtonFontSize,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Button(
            onClick = { onIntent(GuidedSessionPlayerIntent.SkipBreak) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
            modifier = Modifier.height(adaptiveMetrics.bottomStripButtonHeight),
        ) {
            Text(
                text = stringResource(
                    Res.string.player_between_sets_start_action_format,
                    state.currentSet,
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = adaptiveMetrics.bottomStripButtonFontSize,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
fun SwitchSidesBottomStrip(
    state: GuidedSessionPlayerState,
    onStartNextSide: () -> Unit,
    onTogglePause: () -> Unit = {},
    remainingSecondsProvider: () -> Float = { state.remainingSwitchSidesSeconds.toFloat() },
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val nextSideLabel = stringResource(
        if (state.currentSide == ExerciseSide.LEFT) {
            Res.string.player_left_side
        } else {
            Res.string.player_right_side
        },
    )

    PlayerTransitionBottomStrip(
        remainingSecondsProvider = remainingSecondsProvider,
        totalDurationSeconds = GuidedSessionPlayerState.SWITCH_SIDES_DURATION_SECONDS.toFloat(),
        accentColor = palette.secondary,
        title = stringResource(Res.string.player_switch_sides_heading, nextSideLabel),
        subtitle = if (state.isPaused) {
            stringResource(Res.string.player_transition_paused_subtitle)
        } else {
            stringResource(
                Res.string.player_switch_sides_countdown,
                state.remainingSwitchSidesSeconds,
                state.currentExercise.targetRepetitions,
            )
        },
        adaptiveMetrics = adaptiveMetrics,
        modifier = modifier,
    ) {
        TransitionPauseToggleButton(
            isPaused = state.isPaused,
            adaptiveMetrics = adaptiveMetrics,
            onTogglePause = onTogglePause,
        )
        Button(
            onClick = onStartNextSide,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 0.dp),
            modifier = Modifier.height(adaptiveMetrics.bottomStripButtonHeight),
        ) {
            Text(
                text = stringResource(Res.string.player_switch_sides_start_action, nextSideLabel),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = adaptiveMetrics.bottomStripButtonFontSize,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
private fun TransitionPauseToggleButton(
    isPaused: Boolean,
    adaptiveMetrics: PlayerAdaptiveMetrics,
    onTogglePause: () -> Unit,
) {
    val palette = LocalAppPalette.current
    OutlinedButton(
        onClick = onTogglePause,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isPaused) palette.primary else palette.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isPaused) palette.primarySoft else palette.surface,
            contentColor = if (isPaused) palette.primary else palette.textPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        modifier = Modifier.height(adaptiveMetrics.bottomStripButtonHeight),
    ) {
        Text(
            text = stringResource(
                if (isPaused) Res.string.player_resume_action else Res.string.player_pause_action,
            ),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = adaptiveMetrics.bottomStripButtonFontSize,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Composable
private fun PlayerTransitionBottomStrip(
    remainingSecondsProvider: () -> Float,
    totalDurationSeconds: Float,
    accentColor: Color,
    title: String,
    subtitle: String,
    adaptiveMetrics: PlayerAdaptiveMetrics,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit,
) {
    val palette = LocalAppPalette.current
    val cardHorizontalPadding = (22f + 8f * adaptiveMetrics.tabletProgress).dp
    val cardVerticalPadding = (16f + 6f * adaptiveMetrics.tabletProgress).dp
    val contentSpacing = (18f + 6f * adaptiveMetrics.tabletProgress).dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = adaptiveMetrics.horizontalPadding,
                vertical = adaptiveMetrics.bottomHudPadding,
            )
            .clip(RoundedCornerShape(18.dp))
            .background(palette.canvas)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(horizontal = cardHorizontalPadding, vertical = cardVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(contentSpacing),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(contentSpacing),
        ) {
            CountdownRing(
                remainingSecondsProvider = remainingSecondsProvider,
                totalDurationSeconds = totalDurationSeconds,
                ringSize = adaptiveMetrics.bottomStripRingSize,
                numberFontSize = adaptiveMetrics.bottomStripRingFontSize,
                finalNumberFontSize = adaptiveMetrics.bottomStripRingFontSize * 1.2f,
                accentColor = accentColor,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = adaptiveMetrics.bottomStripTitleFontSize,
                        lineHeight = adaptiveMetrics.bottomStripTitleFontSize * 1.15f,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = adaptiveMetrics.bottomStripSubtitleFontSize,
                        lineHeight = adaptiveMetrics.bottomStripSubtitleFontSize * 1.25f,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            content = actions,
        )
    }
}

@Preview(widthDp = 1180, heightDp = 160, showBackground = true)
@Composable
private fun BetweenSetsRestBottomStripPreview() {
    AppTheme {
        BetweenSetsRestBottomStrip(
            state = GuidedSessionPlayerState(
                routineName = RoutineOverview.sampleLowerBackRecovery().name,
                exercises = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises(),
                currentExerciseIndex = 3,
                mode = GuidedPlayerMode.BREAK,
                currentSet = 2,
                isBetweenSetsBreak = true,
                remainingBreakSeconds = 8,
                totalBreakSeconds = 10,
            ),
            onIntent = {},
            adaptiveMetrics = PlayerAdaptiveMetrics.compute(1180.dp, 820.dp),
        )
    }
}
