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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.settings_voice_enhanced_badge
import com.jhonnyb.recoveroo.generated.resources.settings_voice_loading
import com.jhonnyb.recoveroo.generated.resources.settings_voice_system_default_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_voice_system_default_title
import com.jhonnyb.recoveroo.generated.resources.welcome_voice_more_action
import com.jhonnyb.recoveroo.generated.resources.welcome_voice_speaking
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.sin

private const val SYSTEM_DEFAULT_VOICE_TOKEN = "__system_default__"
private const val SPEAKING_PULSE_DURATION_MS = 2600L
private const val EQUALIZER_CYCLE_MS = 900
private const val TWO_PI = (PI * 2.0).toFloat()
private val VoiceDiscShape = RoundedCornerShape(14.dp)
private val EnhancedChipShape = RoundedCornerShape(9.dp)

@Composable
fun VoiceSelectionCard(
    selectedVoiceId: String?,
    availableVoices: List<VoiceOption>,
    isLoadingVoices: Boolean,
    onSelectAndPreviewVoice: (String?) -> Unit,
    onOpenSystemVoiceSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val cornerRadius = if (adaptiveLayout.isCompactHeight) 20.dp else 26.dp

    var speakingToken by remember { mutableStateOf<String?>(null) }
    var speakingNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(speakingToken, speakingNonce) {
        if (speakingToken != null) {
            delay(SPEAKING_PULSE_DURATION_MS)
            speakingToken = null
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        RecoverooSurfaceCard(
            cornerRadius = cornerRadius,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isLoadingVoices) {
                VoiceSelectionLoadingState()
            } else {
                val systemDefaultToken = SYSTEM_DEFAULT_VOICE_TOKEN
                VoiceUnifiedRow(
                    title = stringResource(Res.string.settings_voice_system_default_title),
                    subtitle = stringResource(Res.string.settings_voice_system_default_subtitle),
                    isEnhanced = false,
                    isSelected = selectedVoiceId == null,
                    isSpeaking = speakingToken == systemDefaultToken,
                    onClick = {
                        speakingToken = systemDefaultToken
                        speakingNonce += 1
                        onSelectAndPreviewVoice(null)
                    },
                )

                availableVoices.forEach { voice ->
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    VoiceUnifiedRow(
                        title = voice.displayName,
                        subtitle = voice.localeTag,
                        isEnhanced = voice.isEnhancedQuality,
                        isSelected = selectedVoiceId == voice.id,
                        isSpeaking = speakingToken == voice.id,
                        onClick = {
                            speakingToken = voice.id
                            speakingNonce += 1
                            onSelectAndPreviewVoice(voice.id)
                        },
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onOpenSystemVoiceSettings)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.welcome_voice_more_action),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textDecoration = TextDecoration.Underline,
                ),
                color = palette.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun VoiceSelectionLoadingState() {
    val palette = LocalAppPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(
            color = palette.primary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = stringResource(Res.string.settings_voice_loading),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.textMuted,
        )
    }
}

@Composable
private fun VoiceUnifiedRow(
    title: String,
    subtitle: String,
    isEnhanced: Boolean,
    isSelected: Boolean,
    isSpeaking: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val rowBackground = if (isSelected) palette.primarySoft else Color.Transparent
    val titleColor = if (isSelected) palette.accentText else palette.textPrimary
    val subtitleText = if (isSpeaking) stringResource(Res.string.welcome_voice_speaking) else subtitle
    val subtitleColor = if (isSpeaking) palette.accentText else palette.textMuted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .background(rowBackground)
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VoiceSpeakerDisc(
            isSelected = isSelected,
            isSpeaking = isSpeaking,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (isEnhanced) {
                    VoiceQualityChip(isSelected = isSelected)
                }
            }
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = if (isSpeaking) FontWeight.ExtraBold else FontWeight.SemiBold,
                ),
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isSelected) {
            SettingsCheckBadge(
                containerColor = palette.primary,
                iconColor = palette.onPrimary,
                sizeDp = 22,
            )
        }
    }
}

@Composable
private fun VoiceSpeakerDisc(
    isSelected: Boolean,
    isSpeaking: Boolean,
) {
    val palette = LocalAppPalette.current
    val containerColor = if (isSelected) palette.primary else palette.surfaceVariant
    val borderColor = if (isSelected) palette.primary else palette.border
    val iconColor = if (isSelected) palette.onPrimary else palette.accentText

    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(VoiceDiscShape)
            .background(containerColor)
            .border(1.5.dp, borderColor, VoiceDiscShape),
        contentAlignment = Alignment.Center,
    ) {
        if (isSpeaking) {
            AnimatedEqualizerBars(color = iconColor)
        } else {
            SpeakerVectorIcon(color = iconColor)
        }
    }
}

@Composable
private fun AnimatedEqualizerBars(color: Color) {
    val transition = rememberInfiniteTransition(label = "voice-equalizer")
    val phaseState: State<Float> = transition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = EQUALIZER_CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "voice-equalizer-phase",
    )

    Canvas(modifier = Modifier.size(18.dp)) {
        val barCount = 4
        val barWidth = 2.6.dp.toPx()
        val gap = (size.width - barWidth * barCount) / (barCount - 1)
        val phase = phaseState.value
        val corner = CornerRadius(barWidth * 0.5f, barWidth * 0.5f)
        for (index in 0 until barCount) {
            val wave = 0.5f + 0.5f * sin(phase + index * 1.15f)
            val barHeight = size.height * (0.30f + 0.65f * wave)
            val left = index * (barWidth + gap)
            val top = (size.height - barHeight) * 0.5f
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = corner,
            )
        }
    }
}

@Composable
private fun SpeakerVectorIcon(color: Color) {
    val speakerPath = remember { Path() }
    val wavePath = remember { Path() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val stroke = remember(density) {
        Stroke(
            width = with(density) { 1.9.dp.toPx() },
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
    }

    Canvas(modifier = Modifier.size(20.dp)) {
        speakerPath.reset()
        speakerPath.moveTo(size.width * 0.14f, size.height * 0.38f)
        speakerPath.lineTo(size.width * 0.32f, size.height * 0.38f)
        speakerPath.lineTo(size.width * 0.52f, size.height * 0.22f)
        speakerPath.lineTo(size.width * 0.52f, size.height * 0.78f)
        speakerPath.lineTo(size.width * 0.32f, size.height * 0.62f)
        speakerPath.lineTo(size.width * 0.14f, size.height * 0.62f)
        speakerPath.close()
        drawPath(path = speakerPath, color = color, style = stroke)

        wavePath.reset()
        wavePath.moveTo(size.width * 0.68f, size.height * 0.34f)
        wavePath.quadraticTo(
            size.width * 0.80f,
            size.height * 0.50f,
            size.width * 0.68f,
            size.height * 0.66f,
        )
        wavePath.moveTo(size.width * 0.80f, size.height * 0.23f)
        wavePath.quadraticTo(
            size.width * 0.96f,
            size.height * 0.50f,
            size.width * 0.80f,
            size.height * 0.77f,
        )
        drawPath(path = wavePath, color = color, style = stroke)
    }
}

@Composable
private fun VoiceQualityChip(isSelected: Boolean) {
    val palette = LocalAppPalette.current
    val backgroundColor = if (isSelected) palette.surface else palette.surfaceVariant
    val borderColor = if (isSelected) palette.secondaryPillBorder else palette.border
    val textColor = if (isSelected) palette.accentText else palette.textMuted

    Box(
        modifier = Modifier
            .clip(EnhancedChipShape)
            .background(backgroundColor)
            .border(1.dp, borderColor, EnhancedChipShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = stringResource(Res.string.settings_voice_enhanced_badge),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 412)
@Composable
private fun VoiceSelectionCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            VoiceSelectionCard(
                selectedVoiceId = "en-us-samantha",
                availableVoices = listOf(
                    VoiceOption(
                        id = "en-us-samantha",
                        displayName = "Samantha",
                        localeTag = "en-US",
                        isEnhancedQuality = true,
                    ),
                    VoiceOption(
                        id = "en-gb-daniel",
                        displayName = "Daniel",
                        localeTag = "en-GB",
                        isEnhancedQuality = true,
                    ),
                    VoiceOption(
                        id = "en-au-karen",
                        displayName = "Karen",
                        localeTag = "en-AU",
                        isEnhancedQuality = false,
                    ),
                ),
                isLoadingVoices = false,
                onSelectAndPreviewVoice = {},
                onOpenSystemVoiceSettings = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
