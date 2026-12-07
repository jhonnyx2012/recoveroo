package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_break_add_five_seconds
import com.jhonnyb.recoveroo.generated.resources.player_break_label
import com.jhonnyb.recoveroo.generated.resources.player_break_meta_format
import com.jhonnyb.recoveroo.generated.resources.player_break_meta_single_set_format
import com.jhonnyb.recoveroo.generated.resources.player_break_skip_action
import com.jhonnyb.recoveroo.generated.resources.player_pause_action
import com.jhonnyb.recoveroo.generated.resources.player_paused_ring_label
import com.jhonnyb.recoveroo.generated.resources.player_resume_action
import com.jhonnyb.recoveroo.generated.resources.player_up_next_badge
import com.jhonnyb.recoveroo.presentation.player.GuidedPlayerMode
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerIntent
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerState
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun UpNextBreakPanel(
    state: GuidedSessionPlayerState,
    exerciseCopy: ExerciseCopyResources,
    onIntent: (GuidedSessionPlayerIntent) -> Unit,
    remainingSecondsProvider: () -> Float = { state.remainingBreakSeconds.toFloat() },
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = modifier
            .fillMaxHeight()
            .fillMaxWidth(0.47f)
            .padding(
                start = adaptiveMetrics.horizontalPadding,
                top = adaptiveMetrics.headerTopPadding + 10.dp,
                bottom = 20.dp,
                end = 12.dp,
            )
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CountdownRing(
                remainingSecondsProvider = remainingSecondsProvider,
                totalDurationSeconds = state.totalBreakSeconds.toFloat(),
                ringSize = adaptiveMetrics.upNextRingSize,
                numberFontSize = adaptiveMetrics.upNextRingNumberFontSize,
                label = stringResource(
                    if (state.isPaused) {
                        Res.string.player_paused_ring_label
                    } else {
                        Res.string.player_break_label
                    },
                ),
                labelFontSize = adaptiveMetrics.upNextRingLabelFontSize,
                accentColor = if (state.isPaused) palette.secondary else palette.primary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = stringResource(
                        Res.string.player_up_next_badge,
                        state.currentExerciseIndex + 1,
                        state.totalExercises,
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = adaptiveMetrics.upNextBadgeFontSize,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.secondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.secondarySoft)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Text(
                    text = stringResource(exerciseCopy.title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = adaptiveMetrics.upNextTitleFontSize,
                        lineHeight = adaptiveMetrics.upNextTitleFontSize * 1.15f,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textPrimary,
                )
                Text(
                    text = if (state.currentExercise.sets == 1) {
                        stringResource(
                            Res.string.player_break_meta_single_set_format,
                            state.currentExercise.targetRepetitions,
                        )
                    } else {
                        stringResource(
                            Res.string.player_break_meta_format,
                            state.currentExercise.targetRepetitions,
                            state.currentExercise.sets,
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = adaptiveMetrics.upNextMetaFontSize,
                    ),
                    color = palette.textMuted,
                )
            }
        }

        Text(
            text = stringResource(exerciseCopy.setupInstruction),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = adaptiveMetrics.upNextSetupFontSize,
                lineHeight = adaptiveMetrics.upNextSetupLineHeight,
                fontWeight = FontWeight.Medium,
            ),
            color = palette.textPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onIntent(GuidedSessionPlayerIntent.TogglePause) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (state.isPaused) palette.primary else palette.border,
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (state.isPaused) palette.primarySoft else palette.surface,
                    contentColor = if (state.isPaused) palette.primary else palette.textPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(adaptiveMetrics.upNextButtonHeight),
            ) {
                Text(
                    text = stringResource(
                        if (state.isPaused) {
                            Res.string.player_resume_action
                        } else {
                            Res.string.player_pause_action
                        },
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = adaptiveMetrics.upNextButtonFontSize,
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = { onIntent(GuidedSessionPlayerIntent.AddBreakTime) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.border),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = palette.surface,
                    contentColor = palette.textPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(adaptiveMetrics.upNextButtonHeight),
            ) {
                Text(
                    text = stringResource(Res.string.player_break_add_five_seconds),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = adaptiveMetrics.upNextButtonFontSize,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Button(
                onClick = { onIntent(GuidedSessionPlayerIntent.SkipBreak) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(adaptiveMetrics.upNextButtonHeight),
            ) {
                Text(
                    text = stringResource(Res.string.player_break_skip_action),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = adaptiveMetrics.upNextButtonFontSize,
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(widthDp = 1180, heightDp = 820, showBackground = true)
@Composable
private fun UpNextBreakPanelPreview() {
    AppTheme {
        UpNextBreakPanel(
            state = GuidedSessionPlayerState(
                routineName = RoutineOverview.sampleLowerBackRecovery().name,
                exercises = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises(),
                currentExerciseIndex = 1,
                mode = GuidedPlayerMode.BREAK,
                remainingBreakSeconds = 12,
                totalBreakSeconds = 15,
            ),
            exerciseCopy = ExerciseCopyCatalog.resolve(ExerciseMediaKeys.BIRD_DOG),
            onIntent = {},
            adaptiveMetrics = PlayerAdaptiveMetrics.compute(1180.dp, 820.dp),
        )
    }
}
