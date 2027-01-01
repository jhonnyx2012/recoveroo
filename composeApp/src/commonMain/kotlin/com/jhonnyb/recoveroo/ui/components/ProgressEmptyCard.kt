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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.progress_empty_body
import com.jhonnyb.recoveroo.generated.resources.progress_empty_chip_body_feel
import com.jhonnyb.recoveroo.generated.resources.progress_empty_chip_pain_trend
import com.jhonnyb.recoveroo.generated.resources.progress_empty_chip_weekly
import com.jhonnyb.recoveroo.generated.resources.progress_empty_eyebrow
import com.jhonnyb.recoveroo.generated.resources.progress_empty_title
import com.jhonnyb.recoveroo.generated.resources.progress_go_to_today
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private const val BADGE_BORDER_ALPHA = 0.28f

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProgressEmptyCard(
    onGoToToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val chips = listOf(
        stringResource(Res.string.progress_empty_chip_weekly),
        stringResource(Res.string.progress_empty_chip_pain_trend),
        stringResource(Res.string.progress_empty_chip_body_feel),
    )

    RecoverooSurfaceCard(modifier = modifier.fillMaxWidth()) {
        ProgressEmptyCrestHeaderRow()
        HorizontalDivider(thickness = 1.dp, color = palette.border)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(Res.string.progress_empty_body),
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
                chips.forEach { label ->
                    ProgressEmptyFeatureChip(label = label)
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            RecoverooActionPillButton(
                text = stringResource(Res.string.progress_go_to_today),
                onClick = onGoToToday,
                icon = ActionPillIcon.ARROW_FORWARD,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ProgressEmptyCrestHeaderRow() {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.primarySoft)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ProgressTrendCrestBadge()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(Res.string.progress_empty_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
            )
            Text(
                text = stringResource(Res.string.progress_empty_eyebrow),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.accentText,
            )
        }
    }
}

@Suppress("MagicNumber")
@Composable
private fun ProgressTrendCrestBadge() {
    val palette = LocalAppPalette.current
    val badgeShape = RoundedCornerShape(15.dp)
    val linePath = remember { Path() }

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
            linePath.reset()
            linePath.moveTo(5f * unit, 20.5f * unit)
            linePath.lineTo(10.5f * unit, 14.5f * unit)
            linePath.lineTo(15.2f * unit, 17.5f * unit)
            linePath.lineTo(22.5f * unit, 9f * unit)
            drawPath(
                path = linePath,
                color = palette.primary,
                style = Stroke(
                    width = 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
            drawCircle(color = palette.primary, radius = 2.2f * unit, center = Offset(5f * unit, 20.5f * unit))
            drawCircle(color = palette.gold, radius = 3.0f * unit, center = Offset(22.5f * unit, 9f * unit))
        }
    }
}

@Composable
private fun ProgressEmptyFeatureChip(label: String) {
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
private fun ProgressEmptyCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProgressEmptyCard(
                onGoToToday = {},
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
