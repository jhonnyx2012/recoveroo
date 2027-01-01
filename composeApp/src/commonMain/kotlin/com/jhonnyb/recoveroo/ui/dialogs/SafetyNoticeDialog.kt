package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_about_body
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_about_label
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_confirm
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_point_follow_plan
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_point_follow_plan_title
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_point_no_prescription
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_point_no_prescription_title
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_point_stop_on_pain
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_point_stop_on_pain_title
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_subtitle
import com.jhonnyb.recoveroo.generated.resources.safety_dialog_title
import com.jhonnyb.recoveroo.ui.components.ActionPillIcon
import com.jhonnyb.recoveroo.ui.components.RecoverooActionPillButton
import com.jhonnyb.recoveroo.ui.components.RecoverooSurfaceCard
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

private val RecessedWellShape = RoundedCornerShape(18.dp)
private val AboutStripShape = RoundedCornerShape(14.dp)
private val RowIconChipShape = RoundedCornerShape(11.dp)
private const val PAIN_CHIP_BORDER_ALPHA = 0.36f

private enum class SafetyPointIcon {
    PRACTITIONER,
    ROUTINE,
    PAIN_ALERT,
}

@Composable
fun SafetyNoticeDialog(
    onDismiss: () -> Unit,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val horizontalMargin = if (adaptiveLayout.isCompactHeight) 24.dp else 20.dp
    val verticalMargin = if (adaptiveLayout.isCompactHeight) 12.dp else 20.dp
    val maxDialogWidth = if (adaptiveLayout.isCompactHeight) 480.dp else 428.dp

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = horizontalMargin, vertical = verticalMargin),
            contentAlignment = Alignment.Center,
        ) {
            SafetyNoticeDialogContent(
                onDismiss = onDismiss,
                modifier = Modifier
                    .widthIn(max = maxDialogWidth)
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun SafetyNoticeDialogContent(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val cornerRadius = if (isCompactHeight) 22.dp else 26.dp

    RecoverooSurfaceCard(
        cornerRadius = cornerRadius,
        modifier = modifier,
    ) {
        SafetyCrestHeaderBand(isCompactHeight = isCompactHeight)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (isCompactHeight) 16.dp else 18.dp,
                    vertical = if (isCompactHeight) 12.dp else 16.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 12.dp),
        ) {
            SafetyGuidanceWell(isCompactHeight = isCompactHeight)
            SafetyPrivacyAboutStrip()
        }

        HorizontalDivider(thickness = 1.dp, color = palette.border)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(
                    start = if (isCompactHeight) 16.dp else 18.dp,
                    end = if (isCompactHeight) 16.dp else 18.dp,
                    top = if (isCompactHeight) 10.dp else 12.dp,
                    bottom = if (isCompactHeight) 12.dp else 16.dp,
                ),
        ) {
            RecoverooActionPillButton(
                text = stringResource(Res.string.safety_dialog_confirm),
                onClick = onDismiss,
                icon = ActionPillIcon.CHECK,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SafetyCrestHeaderBand(isCompactHeight: Boolean) {
    val palette = LocalAppPalette.current
    val badgeSize = if (isCompactHeight) 40.dp else 48.dp
    val badgeShape = RoundedCornerShape(if (isCompactHeight) 13.dp else 16.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.primarySoft)
                .padding(
                    horizontal = if (isCompactHeight) 18.dp else 20.dp,
                    vertical = if (isCompactHeight) 12.dp else 16.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 12.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .clip(badgeShape)
                    .background(palette.surface)
                    .border(1.5.dp, palette.border, badgeShape),
                contentAlignment = Alignment.Center,
            ) {
                SafetyShieldIcon(
                    strokeColor = palette.primary,
                    fillColor = palette.primarySoft,
                    modifier = Modifier.size(if (isCompactHeight) 22.dp else 24.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(Res.string.safety_dialog_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (isCompactHeight) 18.5.sp else 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.3).sp,
                        lineHeight = if (isCompactHeight) 22.sp else 24.sp,
                    ),
                    color = palette.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(Res.string.safety_dialog_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 18.5.sp,
                    ),
                    color = palette.accentText,
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.border)
    }
}

@Composable
private fun SafetyGuidanceWell(isCompactHeight: Boolean) {
    val palette = LocalAppPalette.current
    val wellPadding = if (isCompactHeight) 12.dp else 14.dp
    val rowSpacing = if (isCompactHeight) 10.dp else 12.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RecessedWellShape)
            .background(palette.surfaceVariant)
            .border(1.5.dp, palette.border, RecessedWellShape)
            .padding(wellPadding),
        verticalArrangement = Arrangement.spacedBy(rowSpacing),
    ) {
        SafetyPointRow(
            icon = SafetyPointIcon.PRACTITIONER,
            title = stringResource(Res.string.safety_dialog_point_no_prescription_title),
            body = stringResource(Res.string.safety_dialog_point_no_prescription),
        )
        HorizontalDivider(thickness = 1.dp, color = palette.border)
        SafetyPointRow(
            icon = SafetyPointIcon.ROUTINE,
            title = stringResource(Res.string.safety_dialog_point_follow_plan_title),
            body = stringResource(Res.string.safety_dialog_point_follow_plan),
        )
        HorizontalDivider(thickness = 1.dp, color = palette.border)
        SafetyPointRow(
            icon = SafetyPointIcon.PAIN_ALERT,
            title = stringResource(Res.string.safety_dialog_point_stop_on_pain_title),
            body = stringResource(Res.string.safety_dialog_point_stop_on_pain),
        )
    }
}

@Composable
private fun SafetyPointRow(
    icon: SafetyPointIcon,
    title: String,
    body: String,
) {
    val palette = LocalAppPalette.current
    val isPainAlert = icon == SafetyPointIcon.PAIN_ALERT
    val chipBackground = if (isPainAlert) palette.secondarySoft else palette.primarySoft
    val chipBorder = if (isPainAlert) {
        palette.secondary.copy(alpha = PAIN_CHIP_BORDER_ALPHA)
    } else {
        palette.secondaryPillBorder
    }
    val iconTint = if (isPainAlert) palette.secondary else palette.accentText

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(34.dp)
                .clip(RowIconChipShape)
                .background(chipBackground)
                .border(1.5.dp, chipBorder, RowIconChipShape),
            contentAlignment = Alignment.Center,
        ) {
            SafetyPointVectorIcon(
                icon = icon,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 18.sp,
                ),
                color = palette.textPrimary,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 19.sp,
                ),
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun SafetyPrivacyAboutStrip() {
    val palette = LocalAppPalette.current
    val aboutLabel = stringResource(Res.string.safety_dialog_about_label)
    val aboutBody = stringResource(Res.string.safety_dialog_about_body)
    val annotatedText = remember(aboutLabel, aboutBody, palette.textPrimary, palette.textMuted) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = palette.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                ),
            ) {
                append(aboutLabel)
            }
            append(' ')
            withStyle(
                SpanStyle(
                    color = palette.textMuted,
                    fontWeight = FontWeight.SemiBold,
                ),
            ) {
                append(aboutBody)
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AboutStripShape)
            .background(palette.surface)
            .border(1.5.dp, palette.border, AboutStripShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SafetyLockIcon(
            tint = palette.accentText,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = annotatedText,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                lineHeight = 18.5.sp,
            ),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SafetyShieldIcon(
    strokeColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier,
) {
    val shieldPath = remember { Path() }
    val checkPath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.9.dp.toPx()

        shieldPath.reset()
        shieldPath.moveTo(w * 0.50f, h * 0.10f)
        shieldPath.lineTo(w * 0.18f, h * 0.23f)
        shieldPath.lineTo(w * 0.18f, h * 0.47f)
        shieldPath.cubicTo(
            w * 0.18f, h * 0.68f,
            w * 0.32f, h * 0.85f,
            w * 0.50f, h * 0.91f,
        )
        shieldPath.cubicTo(
            w * 0.68f, h * 0.85f,
            w * 0.82f, h * 0.68f,
            w * 0.82f, h * 0.47f,
        )
        shieldPath.lineTo(w * 0.82f, h * 0.23f)
        shieldPath.close()

        drawPath(path = shieldPath, color = fillColor, style = Fill)
        drawPath(
            path = shieldPath,
            color = strokeColor,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round),
        )

        checkPath.reset()
        checkPath.moveTo(w * 0.37f, h * 0.51f)
        checkPath.lineTo(w * 0.46f, h * 0.60f)
        checkPath.lineTo(w * 0.64f, h * 0.41f)
        drawPath(
            path = checkPath,
            color = strokeColor,
            style = Stroke(
                width = 2.1.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
private fun SafetyPointVectorIcon(
    icon: SafetyPointIcon,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val vectorPath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.9.dp.toPx()

        when (icon) {
            SafetyPointIcon.PRACTITIONER -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.21f, h * 0.18f),
                    size = Size(w * 0.58f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = Stroke(width = stroke),
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.38f, h * 0.10f),
                    end = Offset(w * 0.62f, h * 0.10f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.39f),
                    end = Offset(w * 0.50f, h * 0.65f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.37f, h * 0.52f),
                    end = Offset(w * 0.63f, h * 0.52f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }

            SafetyPointIcon.ROUTINE -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.36f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = stroke),
                )
                vectorPath.reset()
                vectorPath.moveTo(w * 0.36f, h * 0.51f)
                vectorPath.lineTo(w * 0.46f, h * 0.61f)
                vectorPath.lineTo(w * 0.65f, h * 0.40f)
                drawPath(
                    path = vectorPath,
                    color = tint,
                    style = Stroke(
                        width = stroke,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            SafetyPointIcon.PAIN_ALERT -> {
                vectorPath.reset()
                vectorPath.moveTo(w * 0.50f, h * 0.14f)
                vectorPath.lineTo(w * 0.86f, h * 0.82f)
                vectorPath.lineTo(w * 0.14f, h * 0.82f)
                vectorPath.close()
                drawPath(
                    path = vectorPath,
                    color = tint,
                    style = Stroke(width = stroke, join = StrokeJoin.Round),
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.39f),
                    end = Offset(w * 0.50f, h * 0.58f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = tint,
                    radius = 1.15.dp.toPx(),
                    center = Offset(w * 0.50f, h * 0.70f),
                )
            }
        }
    }
}

@Composable
private fun SafetyLockIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val shacklePath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.9.dp.toPx()

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.44f),
            size = Size(w * 0.60f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = stroke),
        )
        shacklePath.reset()
        shacklePath.moveTo(w * 0.34f, h * 0.44f)
        shacklePath.lineTo(w * 0.34f, h * 0.32f)
        shacklePath.cubicTo(
            w * 0.34f, h * 0.16f,
            w * 0.66f, h * 0.16f,
            w * 0.66f, h * 0.32f,
        )
        shacklePath.lineTo(w * 0.66f, h * 0.44f)
        drawPath(
            path = shacklePath,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

@Preview(widthDp = 412, heightDp = 640)
@Composable
private fun SafetyNoticeDialogPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            Surface(color = LocalAppPalette.current.canvas) {
                Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SafetyNoticeDialogContent(onDismiss = {})
                }
            }
        }
    }
}
