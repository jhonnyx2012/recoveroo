package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.welcome_cue_plan_desc
import com.jhonnyb.recoveroo.generated.resources.welcome_cue_plan_title
import com.jhonnyb.recoveroo.generated.resources.welcome_cue_private_desc
import com.jhonnyb.recoveroo.generated.resources.welcome_cue_private_title
import com.jhonnyb.recoveroo.generated.resources.welcome_cue_voice_desc
import com.jhonnyb.recoveroo.generated.resources.welcome_cue_voice_title
import com.jhonnyb.recoveroo.generated.resources.welcome_disclaimer_point_clinician_plan
import com.jhonnyb.recoveroo.generated.resources.welcome_disclaimer_point_no_prescription
import com.jhonnyb.recoveroo.generated.resources.welcome_disclaimer_point_stop_on_pain
import com.jhonnyb.recoveroo.generated.resources.welcome_privacy_note
import com.jhonnyb.recoveroo.generated.resources.welcome_safety_subtitle
import com.jhonnyb.recoveroo.generated.resources.welcome_safety_title
import com.jhonnyb.recoveroo.generated.resources.welcome_subtitle
import com.jhonnyb.recoveroo.generated.resources.welcome_title
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val CueWellShape = RoundedCornerShape(18.dp)
private val CueIconShape = RoundedCornerShape(13.dp)
private val DisclaimerIconShape = RoundedCornerShape(10.dp)

private enum class WelcomeCueIcon {
    PLAY,
    VOICE,
    LOCK,
}

private enum class SafetyPointIcon {
    HEART,
    CLIPBOARD,
    ALERT,
}

@Composable
internal fun WelcomeSlideHeading(
    title: String,
    subtitle: String,
) {
    val palette = LocalAppPalette.current
    val isCompactHeight = LocalAdaptiveWindowLayout.current.isCompactHeight

    Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = if (isCompactHeight) 19.sp else 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.35).sp,
                lineHeight = if (isCompactHeight) 22.sp else 28.sp,
            ),
            color = palette.textPrimary,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = if (isCompactHeight) 14.sp else 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = if (isCompactHeight) 19.sp else 21.sp,
            ),
            color = palette.textMuted,
        )
    }
}

@Composable
internal fun WelcomeIntroSlide() {
    val isCompactHeight = LocalAdaptiveWindowLayout.current.isCompactHeight

    WelcomeSlideHeading(
        title = stringResource(Res.string.welcome_title),
        subtitle = stringResource(Res.string.welcome_subtitle),
    )

    RecoverooSurfaceCard(
        cornerRadius = if (isCompactHeight) 20.dp else 26.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(if (isCompactHeight) 11.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            WelcomeCueRow(
                icon = WelcomeCueIcon.PLAY,
                titleRes = Res.string.welcome_cue_plan_title,
                descriptionRes = Res.string.welcome_cue_plan_desc,
            )
            WelcomeCueRow(
                icon = WelcomeCueIcon.VOICE,
                titleRes = Res.string.welcome_cue_voice_title,
                descriptionRes = Res.string.welcome_cue_voice_desc,
            )
            WelcomeCueRow(
                icon = WelcomeCueIcon.LOCK,
                titleRes = Res.string.welcome_cue_private_title,
                descriptionRes = Res.string.welcome_cue_private_desc,
            )
        }
    }
}

@Composable
internal fun WelcomeSafetySlide() {
    val palette = LocalAppPalette.current
    val isCompactHeight = LocalAdaptiveWindowLayout.current.isCompactHeight

    WelcomeSlideHeading(
        title = stringResource(Res.string.welcome_safety_title),
        subtitle = stringResource(Res.string.welcome_safety_subtitle),
    )

    RecoverooSurfaceCard(
        cornerRadius = if (isCompactHeight) 20.dp else 26.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(if (isCompactHeight) 11.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            SafetyCommitmentRow(
                icon = SafetyPointIcon.HEART,
                textRes = Res.string.welcome_disclaimer_point_no_prescription,
                isWarning = false,
            )
            SafetyCommitmentRow(
                icon = SafetyPointIcon.CLIPBOARD,
                textRes = Res.string.welcome_disclaimer_point_clinician_plan,
                isWarning = false,
            )
            SafetyCommitmentRow(
                icon = SafetyPointIcon.ALERT,
                textRes = Res.string.welcome_disclaimer_point_stop_on_pain,
                isWarning = true,
            )
        }
    }

    Text(
        text = stringResource(Res.string.welcome_privacy_note),
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        ),
        color = palette.textMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun WelcomeCueRow(
    icon: WelcomeCueIcon,
    titleRes: StringResource,
    descriptionRes: StringResource,
) {
    val palette = LocalAppPalette.current
    val isCompactHeight = LocalAdaptiveWindowLayout.current.isCompactHeight

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CueWellShape)
            .background(palette.surfaceVariant)
            .border(1.5.dp, palette.border, CueWellShape)
            .padding(
                horizontal = if (isCompactHeight) 12.dp else 14.dp,
                vertical = if (isCompactHeight) 9.dp else 12.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CueIconShape)
                .background(palette.primarySoft),
            contentAlignment = Alignment.Center,
        ) {
            WelcomeCueVector(icon = icon, tint = palette.accentText)
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
            )
            Text(
                text = stringResource(descriptionRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun SafetyCommitmentRow(
    icon: SafetyPointIcon,
    textRes: StringResource,
    isWarning: Boolean,
) {
    val palette = LocalAppPalette.current
    val badgeBg = if (isWarning) palette.secondarySoft else palette.surface
    val badgeBorder = if (isWarning) palette.secondary else palette.border
    val iconTint = if (isWarning) palette.secondary else palette.accentText

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CueWellShape)
            .background(palette.surfaceVariant)
            .border(1.5.dp, palette.border, CueWellShape)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(DisclaimerIconShape)
                .background(badgeBg)
                .border(1.5.dp, badgeBorder, DisclaimerIconShape),
            contentAlignment = Alignment.Center,
        ) {
            SafetyPointVector(icon = icon, tint = iconTint)
        }
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
            ),
            color = palette.textPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun WelcomeCueVector(
    icon: WelcomeCueIcon,
    tint: Color,
) {
    val path = remember { Path() }
    val density = LocalDensity.current
    val stroke = remember(density) {
        Stroke(
            width = with(density) { 1.9.dp.toPx() },
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
    }

    Canvas(modifier = Modifier.size(19.dp)) {
        when (icon) {
            WelcomeCueIcon.PLAY -> {
                path.reset()
                path.moveTo(size.width * 0.28f, size.height * 0.16f)
                path.lineTo(size.width * 0.84f, size.height * 0.50f)
                path.lineTo(size.width * 0.28f, size.height * 0.84f)
                path.close()
                drawPath(path = path, color = tint, style = Fill)
            }

            WelcomeCueIcon.VOICE -> {
                path.reset()
                path.moveTo(size.width * 0.14f, size.height * 0.38f)
                path.lineTo(size.width * 0.32f, size.height * 0.38f)
                path.lineTo(size.width * 0.52f, size.height * 0.22f)
                path.lineTo(size.width * 0.52f, size.height * 0.78f)
                path.lineTo(size.width * 0.32f, size.height * 0.62f)
                path.lineTo(size.width * 0.14f, size.height * 0.62f)
                path.close()
                drawPath(path = path, color = tint, style = stroke)
                path.reset()
                path.moveTo(size.width * 0.68f, size.height * 0.34f)
                path.quadraticTo(size.width * 0.82f, size.height * 0.50f, size.width * 0.68f, size.height * 0.66f)
                path.moveTo(size.width * 0.80f, size.height * 0.23f)
                path.quadraticTo(size.width * 0.96f, size.height * 0.50f, size.width * 0.80f, size.height * 0.77f)
                drawPath(path = path, color = tint, style = stroke)
            }

            WelcomeCueIcon.LOCK -> {
                val radius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(size.width * 0.20f, size.height * 0.46f),
                    size = Size(size.width * 0.60f, size.height * 0.42f),
                    cornerRadius = radius,
                    style = stroke,
                )
                path.reset()
                path.moveTo(size.width * 0.33f, size.height * 0.46f)
                path.lineTo(size.width * 0.33f, size.height * 0.32f)
                path.cubicTo(
                    size.width * 0.33f,
                    size.height * 0.12f,
                    size.width * 0.67f,
                    size.height * 0.12f,
                    size.width * 0.67f,
                    size.height * 0.32f,
                )
                path.lineTo(size.width * 0.67f, size.height * 0.46f)
                drawPath(path = path, color = tint, style = stroke)
            }
        }
    }
}

@Composable
private fun SafetyPointVector(
    icon: SafetyPointIcon,
    tint: Color,
) {
    val path = remember { Path() }
    val density = LocalDensity.current
    val stroke = remember(density) {
        Stroke(
            width = with(density) { 1.7.dp.toPx() },
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
    }

    Canvas(modifier = Modifier.size(15.dp)) {
        when (icon) {
            SafetyPointIcon.HEART -> {
                path.reset()
                path.moveTo(size.width * 0.50f, size.height * 0.84f)
                path.cubicTo(
                    size.width * 0.12f,
                    size.height * 0.58f,
                    size.width * 0.10f,
                    size.height * 0.22f,
                    size.width * 0.34f,
                    size.height * 0.20f,
                )
                path.cubicTo(
                    size.width * 0.44f,
                    size.height * 0.20f,
                    size.width * 0.50f,
                    size.height * 0.30f,
                    size.width * 0.50f,
                    size.height * 0.34f,
                )
                path.cubicTo(
                    size.width * 0.50f,
                    size.height * 0.30f,
                    size.width * 0.56f,
                    size.height * 0.20f,
                    size.width * 0.66f,
                    size.height * 0.20f,
                )
                path.cubicTo(
                    size.width * 0.90f,
                    size.height * 0.22f,
                    size.width * 0.88f,
                    size.height * 0.58f,
                    size.width * 0.50f,
                    size.height * 0.84f,
                )
                drawPath(path = path, color = tint, style = stroke)
            }

            SafetyPointIcon.CLIPBOARD -> {
                val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(size.width * 0.20f, size.height * 0.18f),
                    size = Size(size.width * 0.60f, size.height * 0.70f),
                    cornerRadius = radius,
                    style = stroke,
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.35f, size.height * 0.44f),
                    end = Offset(size.width * 0.65f, size.height * 0.44f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.35f, size.height * 0.64f),
                    end = Offset(size.width * 0.56f, size.height * 0.64f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round,
                )
            }

            SafetyPointIcon.ALERT -> {
                drawCircle(color = tint, radius = size.minDimension * 0.42f, style = stroke)
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.50f, size.height * 0.30f),
                    end = Offset(size.width * 0.50f, size.height * 0.54f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = tint,
                    radius = 1.0.dp.toPx(),
                    center = Offset(size.width * 0.50f, size.height * 0.70f),
                )
            }
        }
    }
}

@Preview(widthDp = 412)
@Composable
private fun WelcomeSlideSectionsPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                WelcomeIntroSlide()
                WelcomeSafetySlide()
            }
        }
    }
}
