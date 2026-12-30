package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.progress_pain_decimal
import com.jhonnyb.recoveroo.generated.resources.today_pain_axis_today
import com.jhonnyb.recoveroo.generated.resources.today_pain_trend_empty_note
import com.jhonnyb.recoveroo.generated.resources.today_pain_trend_no_pain_note
import com.jhonnyb.recoveroo.generated.resources.today_pain_trend_single_note
import com.jhonnyb.recoveroo.generated.resources.today_pain_trend_title
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_cta
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_no_sessions
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_sessions_only
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_sessions_pain
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_single_session
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_single_session_pain
import com.jhonnyb.recoveroo.generated.resources.weekday_friday_two
import com.jhonnyb.recoveroo.generated.resources.weekday_monday_two
import com.jhonnyb.recoveroo.generated.resources.weekday_saturday_two
import com.jhonnyb.recoveroo.generated.resources.weekday_sunday_two
import com.jhonnyb.recoveroo.generated.resources.weekday_thursday_two
import com.jhonnyb.recoveroo.generated.resources.weekday_tuesday_two
import com.jhonnyb.recoveroo.generated.resources.weekday_wednesday_two
import com.jhonnyb.recoveroo.presentation.today.DailyPainSlot
import com.jhonnyb.recoveroo.presentation.today.TodayRecoverySnapshot
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val TwoLetterWeekdays: List<StringResource> = listOf(
    Res.string.weekday_monday_two,
    Res.string.weekday_tuesday_two,
    Res.string.weekday_wednesday_two,
    Res.string.weekday_thursday_two,
    Res.string.weekday_friday_two,
    Res.string.weekday_saturday_two,
    Res.string.weekday_sunday_two,
)

private const val TENTHS_PER_UNIT = 10
private const val HALF_UNIT_TENTHS = 5
private const val MIN_PAIN_TENTHS = 10f
private const val MAX_PAIN_TENTHS = 50f
private const val GUIDE_LINE_ALPHA = 0.55f
private const val TREND_LINE_ALPHA = 0.72f
private const val BASELINE_Y_FRACTION = 0.90f

@Composable
fun TodayRecoverySnapshotCard(
    snapshot: TodayRecoverySnapshot,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val isCompactWidth = LocalAdaptiveWindowLayout.current.widthTier == WindowWidthTier.COMPACT
    val summaryText = formatRecoverySnapshotSummary(snapshot)
    val resolvedSlots = remember(snapshot.dailyPainSlots, snapshot.recentPainScores) {
        snapshot.dailyPainSlots.ifEmpty { fallbackSlotsFromScores(snapshot.recentPainScores) }
    }
    val loggedCount = remember(resolvedSlots) {
        resolvedSlots.count { it.averagePainScoreTenths != null }
    }
    val helperNote = when {
        snapshot.sessionsLastSevenDays == 0 -> stringResource(Res.string.today_pain_trend_empty_note)
        loggedCount == 0 -> stringResource(Res.string.today_pain_trend_no_pain_note)
        loggedCount == 1 -> stringResource(Res.string.today_pain_trend_single_note)
        else -> null
    }

    RecoverooSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onOpenProgress,
    ) {
        Column(
            modifier = Modifier.padding(if (isCompactWidth) 16.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactWidth) 11.dp else 13.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(Res.string.today_pain_trend_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (isCompactWidth) 17.sp else 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = if (isCompactWidth) 14.sp else 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            PainTrendSparkline(
                slots = resolvedSlots,
                chartHeight = if (isCompactWidth) 58.dp else 72.dp,
                horizontalPadding = if (isCompactWidth) 10.dp else 12.dp,
                axisLabelFontSize = if (isCompactWidth) 13.sp else 14.sp,
                modifier = Modifier.fillMaxWidth(),
            )

            if (helperNote != null) {
                Text(
                    text = helperNote,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                    color = palette.textMuted,
                )
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = stringResource(Res.string.today_progress_snapshot_cta),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = if (isCompactWidth) 14.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.accentText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun PainTrendSparkline(
    slots: List<DailyPainSlot>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 68.dp,
    horizontalPadding: Dp = 12.dp,
    axisLabelFontSize: androidx.compose.ui.unit.TextUnit = 13.sp,
) {
    val palette = LocalAppPalette.current
    val trendPath = remember { Path() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceVariant)
            .padding(horizontal = horizontalPadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
        ) {
            if (slots.isEmpty() || size.width <= 0f || size.height <= 0f) return@Canvas

            val topPad = 9.dp.toPx()
            val bottomPad = 9.dp.toPx()
            val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
            val slotWidth = size.width / slots.size.toFloat()
            val guideColor = palette.border.copy(alpha = GUIDE_LINE_ALPHA)
            val guideStroke = 1.dp.toPx()

            listOf(0f, 0.5f, 1f).forEach { fraction ->
                val y = topPad + usableHeight * fraction
                drawLine(
                    color = guideColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = guideStroke,
                )
            }

            trendPath.reset()
            var hasStarted = false
            slots.forEachIndexed { index, slot ->
                val tenths = slot.averagePainScoreTenths ?: return@forEachIndexed
                val x = slotWidth * (index + 0.5f)
                val y = painScoreToY(tenths = tenths, topPad = topPad, usableHeight = usableHeight)
                if (!hasStarted) {
                    trendPath.moveTo(x, y)
                    hasStarted = true
                } else {
                    trendPath.lineTo(x, y)
                }
            }

            if (hasStarted) {
                drawPath(
                    path = trendPath,
                    color = palette.primary.copy(alpha = TREND_LINE_ALPHA),
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            val baselineY = size.height * BASELINE_Y_FRACTION
            slots.forEachIndexed { index, slot ->
                val x = slotWidth * (index + 0.5f)
                val tenths = slot.averagePainScoreTenths
                if (tenths == null) {
                    drawCircle(
                        color = palette.border,
                        radius = 2.6.dp.toPx(),
                        center = Offset(x, baselineY),
                    )
                } else {
                    val y = painScoreToY(tenths = tenths, topPad = topPad, usableHeight = usableHeight)
                    val roundedScore = ((tenths + HALF_UNIT_TENTHS) / TENTHS_PER_UNIT)
                        .coerceIn(SessionLog.MINIMUM_PAIN_SCORE, SessionLog.MAXIMUM_PAIN_SCORE)
                    val dotRadius = if (slot.isToday) 5.5.dp.toPx() else 4.6.dp.toPx()
                    drawCircle(
                        color = palette.surface,
                        radius = dotRadius + 2.2.dp.toPx(),
                        center = Offset(x, y),
                    )
                    drawCircle(
                        color = palette.painColorForScore(roundedScore),
                        radius = dotRadius,
                        center = Offset(x, y),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            slots.forEach { slot ->
                val label = if (slot.isToday) {
                    stringResource(Res.string.today_pain_axis_today)
                } else {
                    stringResource(TwoLetterWeekdays[slot.dayOfWeekIndex.coerceIn(0, TwoLetterWeekdays.lastIndex)])
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = axisLabelFontSize,
                        fontWeight = if (slot.isToday) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (slot.isToday) palette.accentText else palette.textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun painScoreToY(
    tenths: Int,
    topPad: Float,
    usableHeight: Float,
): Float {
    val normalized = ((tenths.toFloat() - MIN_PAIN_TENTHS) / (MAX_PAIN_TENTHS - MIN_PAIN_TENTHS))
        .coerceIn(0f, 1f)
    return topPad + usableHeight * (1f - normalized)
}

private fun fallbackSlotsFromScores(scores: List<Int>): List<DailyPainSlot> {
    val totalDays = SessionLog.DAYS_IN_WEEK
    val trailingScores = scores.takeLast(totalDays)
    val emptyPrefix = totalDays - trailingScores.size
    return List(totalDays) { index ->
        val score = if (index >= emptyPrefix) trailingScores[index - emptyPrefix] else null
        DailyPainSlot(
            dayOfWeekIndex = index,
            isToday = index == totalDays - 1,
            averagePainScoreTenths = score?.times(TENTHS_PER_UNIT),
        )
    }
}

@Composable
private fun formatRecoverySnapshotSummary(snapshot: TodayRecoverySnapshot): String {
    val averageTenths = snapshot.averagePainScoreTenths
    return when {
        snapshot.sessionsLastSevenDays == 0 -> stringResource(Res.string.today_progress_snapshot_no_sessions)
        averageTenths != null -> {
            val formattedPain = stringResource(
                Res.string.progress_pain_decimal,
                averageTenths / TENTHS_PER_UNIT,
                averageTenths % TENTHS_PER_UNIT,
            )
            if (snapshot.sessionsLastSevenDays == 1) {
                stringResource(Res.string.today_progress_snapshot_single_session_pain, formattedPain)
            } else {
                stringResource(
                    Res.string.today_progress_snapshot_sessions_pain,
                    snapshot.sessionsLastSevenDays,
                    formattedPain,
                )
            }
        }

        snapshot.sessionsLastSevenDays == 1 -> stringResource(Res.string.today_progress_snapshot_single_session)
        else -> stringResource(Res.string.today_progress_snapshot_sessions_only, snapshot.sessionsLastSevenDays)
    }
}

@Preview(widthDp = 380)
@Composable
private fun TodayRecoverySnapshotCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            TodayRecoverySnapshotCard(
                snapshot = TodayRecoverySnapshot(
                    sessionsLastSevenDays = 0,
                    averagePainScoreTenths = null,
                    recentPainScores = emptyList(),
                    dailyPainSlots = listOf(
                        DailyPainSlot(dayOfWeekIndex = 5, isToday = false, averagePainScoreTenths = null),
                        DailyPainSlot(dayOfWeekIndex = 6, isToday = false, averagePainScoreTenths = null),
                        DailyPainSlot(dayOfWeekIndex = 0, isToday = false, averagePainScoreTenths = null),
                        DailyPainSlot(dayOfWeekIndex = 1, isToday = false, averagePainScoreTenths = null),
                        DailyPainSlot(dayOfWeekIndex = 2, isToday = false, averagePainScoreTenths = null),
                        DailyPainSlot(dayOfWeekIndex = 3, isToday = false, averagePainScoreTenths = null),
                        DailyPainSlot(dayOfWeekIndex = 4, isToday = true, averagePainScoreTenths = null),
                    ),
                ),
                onOpenProgress = {},
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
