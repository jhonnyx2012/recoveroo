package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_exit_dialog_body
import com.jhonnyb.recoveroo.generated.resources.player_exit_dialog_end_session
import com.jhonnyb.recoveroo.generated.resources.player_exit_dialog_keep_going
import com.jhonnyb.recoveroo.generated.resources.player_exit_dialog_title
import com.jhonnyb.recoveroo.ui.components.PlayerAdaptiveMetrics
import com.jhonnyb.recoveroo.ui.components.RecoverooDestructiveButton
import com.jhonnyb.recoveroo.ui.components.RecoverooPrimaryButton
import com.jhonnyb.recoveroo.ui.components.playerOverlayVignette
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun EndSessionConfirmationDialog(
    currentExerciseNumber: Int,
    totalExercises: Int,
    exerciseTitle: String,
    onKeepGoing: () -> Unit,
    onConfirmEndSession: () -> Unit,
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    visibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    val dialogMaxWidth = (436.dp.value + 104f * adaptiveMetrics.tabletProgress).dp

    val cardMotionModifier = if (visibilityScope != null) {
        with(visibilityScope) {
            Modifier.animateEnterExit(
                enter = scaleIn(
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 115f),
                    initialScale = 0.88f,
                ) + fadeIn(tween(360, easing = FastOutSlowInEasing)),
                exit = scaleOut(
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                    targetScale = 0.92f,
                ) + fadeOut(tween(260, easing = FastOutSlowInEasing)),
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .playerOverlayVignette(palette)
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onKeepGoing,
            )
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .then(cardMotionModifier)
                .widthIn(max = dialogMaxWidth)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.canvas)
                .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {},
                )
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.player_exit_dialog_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = adaptiveMetrics.infoTitleFontSize,
                        lineHeight = adaptiveMetrics.infoTitleFontSize * 1.18f,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textPrimary,
                )
                Text(
                    text = stringResource(
                        Res.string.player_exit_dialog_body,
                        currentExerciseNumber,
                        totalExercises,
                        exerciseTitle,
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = adaptiveMetrics.infoCardBodyFontSize,
                        lineHeight = adaptiveMetrics.infoCardBodyLineHeight,
                    ),
                    color = palette.textMuted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RecoverooPrimaryButton(
                    text = stringResource(Res.string.player_exit_dialog_keep_going),
                    onClick = onKeepGoing,
                    height = adaptiveMetrics.infoResumeButtonHeight,
                    modifier = Modifier.weight(1f),
                )
                RecoverooDestructiveButton(
                    text = stringResource(Res.string.player_exit_dialog_end_session),
                    onClick = onConfirmEndSession,
                    height = adaptiveMetrics.infoResumeButtonHeight,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Preview(widthDp = 874, heightDp = 402)
@Composable
private fun EndSessionConfirmationDialogPreview() {
    AppTheme(darkTheme = true) {
        EndSessionConfirmationDialog(
            currentExerciseNumber = 2,
            totalExercises = 5,
            exerciseTitle = "Bird Dog",
            onKeepGoing = {},
            onConfirmEndSession = {},
        )
    }
}
