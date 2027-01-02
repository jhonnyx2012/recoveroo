package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_voice_cue_disable
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_voice_cue_enable
import com.jhonnyb.recoveroo.generated.resources.routine_editor_pause_preview_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_play_preview_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_playing_badge
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.ExerciseVariantOptionUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.STATIC_EXERCISE_PREVIEW_PROGRESS
import com.jhonnyb.recoveroo.ui.animation.exercisePreviewTiming
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val StageWellShape = RoundedCornerShape(16.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val PhaseStepShape = RoundedCornerShape(12.dp)

internal fun resolvePreviewPhaseIndex(
    cycleProgress: Float,
    peakHoldRatio: Float,
): Int {
    val safeHold = peakHoldRatio.coerceIn(0.05f, 0.8f)
    val ramp = (1f - safeHold) * 0.5f
    return when {
        cycleProgress < ramp -> 0
        cycleProgress < ramp + safeHold -> 1
        else -> 2
    }
}

@Composable
fun EditExercisePreviewCard(
    draft: ExerciseEditDraft,
    copy: ExerciseCopyResources?,
    stageHeight: Dp,
    isCompactHeight: Boolean,
    isVoiceGuideAvailable: Boolean,
    onSpeakVoiceCue: (String) -> Unit,
    onStopVoiceCue: () -> Unit,
    onSelectVariant: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPlaying by remember(draft.itemId) { mutableStateOf(true) }
    var isVoiceEnabled by remember(draft.itemId) { mutableStateOf(false) }

    val exerciseTitle = localizedExerciseTitle(
        mediaKey = draft.mediaKey,
        fallbackName = draft.name,
    )
    val timing = remember(draft.mode, draft.holdSeconds, draft.repetitionPaceSeconds) {
        exercisePreviewTiming(
            mode = draft.mode,
            holdSeconds = draft.holdSeconds,
            repetitionPaceSeconds = draft.repetitionPaceSeconds,
        )
    }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isInspection = LocalInspectionMode.current
    val shouldTick = isPlaying && !isInspection && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    val spokenCueText = if (copy != null) {
        val setup = stringResource(copy.setupInstruction).trim()
        val movement = stringResource(copy.steadyFormCue).trim()
        listOf(setup, movement).filter { it.isNotEmpty() }.joinToString(separator = "\n")
    } else {
        ""
    }

    LaunchedEffect(draft.exerciseId, isVoiceEnabled, shouldTick, spokenCueText) {
        if (isVoiceGuideAvailable && isVoiceEnabled && shouldTick && spokenCueText.isNotEmpty()) {
            onSpeakVoiceCue(spokenCueText)
        } else {
            onStopVoiceCue()
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopVoiceCue() }
    }

    RecoverooSurfaceCard(
        cornerRadius = if (isCompactHeight) 20.dp else 24.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompactHeight) 12.dp else 15.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 13.dp),
        ) {
            if (draft.mediaKey.isNotBlank()) {
                PreviewStageAndPhaseFlow(
                    mediaKey = draft.mediaKey,
                    exerciseTitle = exerciseTitle,
                    copy = copy,
                    stageHeight = stageHeight,
                    cycleDurationMs = timing.cycleDurationMs,
                    peakHoldRatio = timing.peakHoldRatio,
                    isPlaying = isPlaying,
                    shouldTick = shouldTick,
                    showVoiceToggle = isVoiceGuideAvailable && spokenCueText.isNotEmpty(),
                    isVoiceEnabled = isVoiceEnabled,
                    onTogglePlay = {
                        isPlaying = !isPlaying
                        if (!isPlaying) onStopVoiceCue()
                    },
                    onToggleVoice = {
                        val nextVoice = !isVoiceEnabled
                        isVoiceEnabled = nextVoice
                        if (nextVoice && !isPlaying) {
                            isPlaying = true
                        }
                        if (!nextVoice) {
                            onStopVoiceCue()
                        }
                    },
                )
            }
            if (draft.availableVariants.size > 1) {
                ExerciseVariationChipRow(
                    selectedExerciseId = draft.exerciseId,
                    variants = draft.availableVariants,
                    onSelectVariant = onSelectVariant,
                )
            }
            if (draft.requiredEquipment.isNotEmpty()) {
                RoutineEquipmentRow(
                    equipment = draft.requiredEquipment,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PreviewStageAndPhaseFlow(
    mediaKey: String,
    exerciseTitle: String,
    copy: ExerciseCopyResources?,
    stageHeight: Dp,
    cycleDurationMs: Int,
    peakHoldRatio: Float,
    isPlaying: Boolean,
    shouldTick: Boolean,
    showVoiceToggle: Boolean,
    isVoiceEnabled: Boolean,
    onTogglePlay: () -> Unit,
    onToggleVoice: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val cycleProgressState = if (shouldTick) {
        val infiniteTransition = rememberInfiniteTransition(label = "editExerciseStageCycle")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "editExerciseStageProgress",
        )
    } else {
        null
    }

    val activePhaseIndex by remember(cycleProgressState, peakHoldRatio, isPlaying) {
        derivedStateOf {
            if (!isPlaying || cycleProgressState == null) {
                -1
            } else {
                resolvePreviewPhaseIndex(
                    cycleProgress = cycleProgressState.value,
                    peakHoldRatio = peakHoldRatio,
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight)
                .clip(StageWellShape)
                .background(palette.surfaceVariant)
                .border(
                    width = 1.5.dp,
                    color = if (isPlaying) palette.cushionBorder else palette.border,
                    shape = StageWellShape,
                ),
        ) {
            ExerciseAnimationStage(
                mediaKey = mediaKey,
                peakHoldRatio = peakHoldRatio,
                activeSide = ExerciseSide.LEFT,
                cycleProgressProvider = { cycleProgressState?.value ?: STATIC_EXERCISE_PREVIEW_PROGRESS },
                modifier = Modifier.fillMaxSize(),
            )

            if (isPlaying) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(PillShape)
                        .background(palette.primarySoft)
                        .border(1.dp, palette.cushionBorder, PillShape)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.primary),
                    )
                    Text(
                        text = stringResource(Res.string.routine_editor_playing_badge),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = palette.accentText,
                        maxLines = 1,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showVoiceToggle) {
                    StageVoiceToggleButton(
                        isVoiceEnabled = isVoiceEnabled,
                        onClick = onToggleVoice,
                    )
                }
                StagePlayPauseButton(
                    isPlaying = isPlaying,
                    exerciseTitle = exerciseTitle,
                    onClick = onTogglePlay,
                )
            }
        }

        if (copy != null) {
            LivePhaseFlowStrip(
                extendLabel = stringResource(copy.phaseExtendLabel),
                holdLabel = stringResource(copy.phaseHoldLabel),
                returnLabel = stringResource(copy.phaseReturnLabel),
                activePhaseIndex = activePhaseIndex,
            )
        }
    }
}

@Composable
private fun LivePhaseFlowStrip(
    extendLabel: String,
    holdLabel: String,
    returnLabel: String,
    activePhaseIndex: Int,
) {
    val labels = listOf(extendLabel, holdLabel, returnLabel)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            PhaseStepPill(
                stepNumber = index + 1,
                label = label,
                isActive = index == activePhaseIndex,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PhaseStepPill(
    stepNumber: Int,
    label: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val backgroundColor = if (isActive) palette.primarySoft else palette.surfaceVariant
    val borderColor = if (isActive) palette.primary else palette.border
    val badgeBg = if (isActive) palette.primary else palette.surface
    val badgeBorder = if (isActive) palette.primary else palette.border
    val badgeText = if (isActive) palette.onPrimary else palette.textMuted
    val labelColor = if (isActive) palette.accentText else palette.textMuted

    Row(
        modifier = modifier
            .clip(PhaseStepShape)
            .background(backgroundColor)
            .border(1.5.dp, borderColor, PhaseStepShape)
            .padding(horizontal = 7.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(badgeBg)
                .border(1.dp, badgeBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stepNumber.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = badgeText,
                maxLines = 1,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StageVoiceToggleButton(
    isVoiceEnabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val description = stringResource(
        if (isVoiceEnabled) {
            Res.string.edit_exercise_voice_cue_disable
        } else {
            Res.string.edit_exercise_voice_cue_enable
        },
    )
    val speakerPath = remember { Path() }
    val discBackground = if (isVoiceEnabled) palette.primary else palette.surface
    val discBorder = if (isVoiceEnabled) palette.primaryDeep else palette.secondaryPillBorder
    val iconTint = if (isVoiceEnabled) palette.onPrimary else palette.accentText

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(discBackground)
                .border(1.5.dp, discBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val strokeWidth = 1.8.dp.toPx()
                speakerPath.reset()
                speakerPath.moveTo(size.width * 0.14f, size.height * 0.38f)
                speakerPath.lineTo(size.width * 0.34f, size.height * 0.38f)
                speakerPath.lineTo(size.width * 0.56f, size.height * 0.18f)
                speakerPath.lineTo(size.width * 0.56f, size.height * 0.82f)
                speakerPath.lineTo(size.width * 0.34f, size.height * 0.62f)
                speakerPath.lineTo(size.width * 0.14f, size.height * 0.62f)
                speakerPath.close()
                drawPath(path = speakerPath, color = iconTint, style = Fill)

                if (isVoiceEnabled) {
                    drawArc(
                        color = iconTint,
                        startAngle = -45f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.50f, size.height * 0.28f),
                        size = Size(size.width * 0.26f, size.height * 0.44f),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = iconTint,
                        startAngle = -45f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.58f, size.height * 0.16f),
                        size = Size(size.width * 0.34f, size.height * 0.68f),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                } else {
                    drawLine(
                        color = iconTint,
                        start = Offset(size.width * 0.68f, size.height * 0.34f),
                        end = Offset(size.width * 0.90f, size.height * 0.66f),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = iconTint,
                        start = Offset(size.width * 0.90f, size.height * 0.34f),
                        end = Offset(size.width * 0.68f, size.height * 0.66f),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun StagePlayPauseButton(
    isPlaying: Boolean,
    exerciseTitle: String,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val actionDescription = stringResource(
        if (isPlaying) {
            Res.string.routine_editor_pause_preview_action
        } else {
            Res.string.routine_editor_play_preview_action
        },
        exerciseTitle,
    )
    val playPath = remember { Path() }
    val discBackground = if (isPlaying) palette.primary else palette.surface
    val discBorder = if (isPlaying) palette.primaryDeep else palette.secondaryPillBorder
    val iconTint = if (isPlaying) palette.onPrimary else palette.accentText

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics { contentDescription = actionDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(discBackground)
                .border(1.5.dp, discBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(15.dp)) {
                if (isPlaying) {
                    val barWidth = size.width * 0.28f
                    val barHeight = size.height * 0.72f
                    val topY = (size.height - barHeight) * 0.5f
                    val radius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    drawRoundRect(
                        color = iconTint,
                        topLeft = Offset(size.width * 0.16f, topY),
                        size = Size(barWidth, barHeight),
                        cornerRadius = radius,
                    )
                    drawRoundRect(
                        color = iconTint,
                        topLeft = Offset(size.width * 0.56f, topY),
                        size = Size(barWidth, barHeight),
                        cornerRadius = radius,
                    )
                } else {
                    playPath.reset()
                    playPath.moveTo(size.width * 0.26f, size.height * 0.14f)
                    playPath.lineTo(size.width * 0.84f, size.height * 0.5f)
                    playPath.lineTo(size.width * 0.26f, size.height * 0.86f)
                    playPath.close()
                    drawPath(path = playPath, color = iconTint, style = Fill)
                }
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 420)
@Composable
private fun EditExercisePreviewCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            EditExercisePreviewCard(
                draft = ExerciseEditDraft(
                    itemId = "preview-1",
                    exerciseId = "ex-glute-bridge",
                    name = "Glute Bridge",
                    bodyArea = BodyArea.HIPS_GLUTES,
                    isBilateral = false,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 10,
                    sets = 2,
                    holdSeconds = 3,
                    repetitionPaceSeconds = 5,
                    practitionerNote = "",
                    mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                    familyId = "fam-glute-bridge",
                    requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
                    availableVariants = listOf(
                        ExerciseVariantOptionUiModel(
                            exerciseId = "ex-glute-bridge",
                            mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                            fallbackName = "Glute Bridge",
                            variantLabel = "Standard",
                        ),
                        ExerciseVariantOptionUiModel(
                            exerciseId = "ex-hamstring-bridge",
                            mediaKey = ExerciseMediaKeys.HAMSTRING_BRIDGE,
                            fallbackName = "Hamstring Bridge",
                            variantLabel = "Hamstring",
                        ),
                    ),
                ),
                copy = null,
                stageHeight = 190.dp,
                isCompactHeight = false,
                isVoiceGuideAvailable = true,
                onSpeakVoiceCue = {},
                onStopVoiceCue = {},
                onSelectVariant = {},
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
