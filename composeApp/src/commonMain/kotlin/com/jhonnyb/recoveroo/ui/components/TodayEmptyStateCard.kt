package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routines_empty_chip_guided
import com.jhonnyb.recoveroo.generated.resources.routines_empty_chip_sets
import com.jhonnyb.recoveroo.generated.resources.routines_empty_create_label
import com.jhonnyb.recoveroo.generated.resources.routines_empty_eyebrow
import com.jhonnyb.recoveroo.generated.resources.routines_empty_subtitle
import com.jhonnyb.recoveroo.generated.resources.routines_empty_title
import com.jhonnyb.recoveroo.generated.resources.today_empty_build_label
import com.jhonnyb.recoveroo.generated.resources.today_empty_chip_animations
import com.jhonnyb.recoveroo.generated.resources.today_empty_chip_pain
import com.jhonnyb.recoveroo.generated.resources.today_empty_chip_voice
import com.jhonnyb.recoveroo.generated.resources.today_empty_eyebrow
import com.jhonnyb.recoveroo.generated.resources.today_empty_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_empty_title
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private const val BADGE_BORDER_ALPHA = 0.28f
private const val TRACK_RING_ALPHA = 0.22f
private const val RING_START_ANGLE = -90f
private const val RING_SWEEP_ANGLE = 250f
private const val PLAY_TRIANGLE_LEFT = 0.41f
private const val PLAY_TRIANGLE_RIGHT = 0.67f
private const val PLAY_TRIANGLE_TOP = 0.34f
private const val PLAY_TRIANGLE_BOTTOM = 0.66f

@Immutable
private data class EmptyCrestCardCopy(
    val title: String,
    val eyebrow: String,
    val subtitle: String,
    val chips: List<String>,
    val actionLabel: String,
)

@Composable
fun TodayEmptyStateCard(
    onCreateFirstRoutine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RecoverooEmptyCrestCard(
        copy = EmptyCrestCardCopy(
            title = stringResource(Res.string.today_empty_title),
            eyebrow = stringResource(Res.string.today_empty_eyebrow),
            subtitle = stringResource(Res.string.today_empty_subtitle),
            chips = listOf(
                stringResource(Res.string.today_empty_chip_animations),
                stringResource(Res.string.today_empty_chip_voice),
                stringResource(Res.string.today_empty_chip_pain),
            ),
            actionLabel = stringResource(Res.string.today_empty_build_label),
        ),
        onActionClick = onCreateFirstRoutine,
        badgeContent = { GuidedPlayerRingBadge() },
        modifier = modifier,
    )
}

@Composable
fun RoutinesEmptyStateCard(
    onCreateRoutine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RecoverooEmptyCrestCard(
        copy = EmptyCrestCardCopy(
            title = stringResource(Res.string.routines_empty_title),
            eyebrow = stringResource(Res.string.routines_empty_eyebrow),
            subtitle = stringResource(Res.string.routines_empty_subtitle),
            chips = listOf(
                stringResource(Res.string.routines_empty_chip_sets),
                stringResource(Res.string.routines_empty_chip_guided),
            ),
            actionLabel = stringResource(Res.string.routines_empty_create_label),
        ),
        onActionClick = onCreateRoutine,
        badgeContent = { RoutineBuilderCrestBadge() },
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecoverooEmptyCrestCard(
    copy: EmptyCrestCardCopy,
    onActionClick: () -> Unit,
    badgeContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    RecoverooSurfaceCard(modifier = modifier.fillMaxWidth()) {
        EmptyCrestHeaderRow(
            title = copy.title,
            eyebrow = copy.eyebrow,
            badgeContent = badgeContent,
        )
        HorizontalDivider(thickness = 1.dp, color = palette.border)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = copy.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                ),
                color = palette.textMuted,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                copy.chips.forEach { chip ->
                    EmptyFeatureCueChip(label = chip)
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            RecoverooActionPillButton(
                text = copy.actionLabel,
                onClick = onActionClick,
                icon = ActionPillIcon.PLUS,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun EmptyCrestHeaderRow(
    title: String,
    eyebrow: String,
    badgeContent: @Composable () -> Unit,
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.primarySoft)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        badgeContent()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
            )
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.accentText,
            )
        }
    }
}

@Composable
private fun GuidedPlayerRingBadge() {
    val palette = LocalAppPalette.current
    val badgeShape = RoundedCornerShape(15.dp)
    val playPath = remember { Path() }

    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(badgeShape)
            .background(palette.surface)
            .border(1.5.dp, palette.primary.copy(alpha = BADGE_BORDER_ALPHA), badgeShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(28.dp)) {
            val strokePx = 2.6.dp.toPx()
            val inset = strokePx * 0.5f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawArc(
                color = palette.primary.copy(alpha = TRACK_RING_ALPHA),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx),
            )
            drawArc(
                color = palette.primary,
                startAngle = RING_START_ANGLE,
                sweepAngle = RING_SWEEP_ANGLE,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            playPath.reset()
            playPath.moveTo(size.width * PLAY_TRIANGLE_LEFT, size.height * PLAY_TRIANGLE_TOP)
            playPath.lineTo(size.width * PLAY_TRIANGLE_RIGHT, size.height * 0.5f)
            playPath.lineTo(size.width * PLAY_TRIANGLE_LEFT, size.height * PLAY_TRIANGLE_BOTTOM)
            playPath.close()
            drawPath(path = playPath, color = palette.primary, style = Fill)
        }
    }
}

@Suppress("MagicNumber")
@Composable
private fun RoutineBuilderCrestBadge() {
    val palette = LocalAppPalette.current
    val badgeShape = RoundedCornerShape(15.dp)

    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(badgeShape)
            .background(palette.surface)
            .border(1.5.dp, palette.primary.copy(alpha = BADGE_BORDER_ALPHA), badgeShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(28.dp)) {
            val unit = size.width / 28f
            val stroke = 2.1.dp.toPx()
            drawRoundRect(
                color = palette.primary,
                topLeft = Offset(5f * unit, 5f * unit),
                size = Size(14.5f * unit, 18f * unit),
                cornerRadius = CornerRadius(3.5f * unit, 3.5f * unit),
                style = Stroke(width = stroke),
            )
            val lineStartX = 9f * unit
            val lineEndX = 15.2f * unit
            drawLine(palette.primary, Offset(lineStartX, 10.5f * unit), Offset(lineEndX, 10.5f * unit), stroke, StrokeCap.Round)
            drawLine(palette.primary, Offset(lineStartX, 14.0f * unit), Offset(lineEndX, 14.0f * unit), stroke, StrokeCap.Round)
            drawLine(palette.primary, Offset(lineStartX, 17.5f * unit), Offset(13.0f * unit, 17.5f * unit), stroke, StrokeCap.Round)
            val cx = 20.5f * unit
            val cy = 18.5f * unit
            drawCircle(color = palette.primary, radius = 4.6f * unit, center = Offset(cx, cy))
            val plusStroke = 1.8.dp.toPx()
            drawLine(palette.onPrimary, Offset(cx, 16.5f * unit), Offset(cx, 20.5f * unit), plusStroke, StrokeCap.Round)
            drawLine(palette.onPrimary, Offset(18.5f * unit, cy), Offset(22.5f * unit, cy), plusStroke, StrokeCap.Round)
        }
    }
}

@Composable
private fun EmptyFeatureCueChip(label: String) {
    val palette = LocalAppPalette.current
    val chipShape = RoundedCornerShape(999.dp)

    Row(
        modifier = Modifier
            .clip(chipShape)
            .background(palette.surfaceVariant)
            .border(1.dp, palette.border, chipShape)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(palette.primary),
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.textPrimary,
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 380)
@Composable
private fun TodayEmptyStateCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TodayEmptyStateCard(onCreateFirstRoutine = {})
                RoutinesEmptyStateCard(onCreateRoutine = {})
            }
        }
    }
}
