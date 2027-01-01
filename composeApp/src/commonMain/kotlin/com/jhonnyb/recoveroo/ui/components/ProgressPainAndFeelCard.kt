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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.PainTrendDay
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.model.SessionProgress
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_good
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_manageable
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_stiff
import com.jhonnyb.recoveroo.generated.resources.progress_body_feel_check_ins
import com.jhonnyb.recoveroo.generated.resources.progress_body_feel_empty_note
import com.jhonnyb.recoveroo.generated.resources.progress_body_feel_none
import com.jhonnyb.recoveroo.generated.resources.progress_body_feel_title
import com.jhonnyb.recoveroo.generated.resources.progress_pain_avg_badge
import com.jhonnyb.recoveroo.generated.resources.progress_pain_card_subtitle
import com.jhonnyb.recoveroo.generated.resources.progress_pain_card_title
import com.jhonnyb.recoveroo.generated.resources.progress_pain_day_value
import com.jhonnyb.recoveroo.generated.resources.progress_pain_decimal
import com.jhonnyb.recoveroo.generated.resources.progress_pain_legend_high
import com.jhonnyb.recoveroo.generated.resources.progress_pain_legend_low
import com.jhonnyb.recoveroo.generated.resources.progress_pain_legend_moderate
import com.jhonnyb.recoveroo.generated.resources.progress_pain_no_scores_badge
import com.jhonnyb.recoveroo.generated.resources.progress_pain_no_scores_note
import com.jhonnyb.recoveroo.generated.resources.progress_pain_one_score_note
import com.jhonnyb.recoveroo.generated.resources.progress_pain_score_average
import com.jhonnyb.recoveroo.generated.resources.progress_session_pain_out_of
import com.jhonnyb.recoveroo.generated.resources.progress_session_timestamp
import com.jhonnyb.recoveroo.generated.resources.progress_unnamed_routine
import com.jhonnyb.recoveroo.generated.resources.progress_whole_number
import com.jhonnyb.recoveroo.generated.resources.today_pain_axis_today
import com.jhonnyb.recoveroo.presentation.progress.BodyFeelingSummary
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Instant

private const val TENTHS_PER_UNIT = 10
private const val GUIDE_LINE_ALPHA = 0.65f
private const val TREND_LINE_ALPHA = 0.72f
private const val PILL_TINT_ALPHA = 0.14f
private const val PILL_BORDER_ALPHA = 0.34f
private const val MID_TREND_INDEX = 6
private const val MID_PAIN_SCORE = 3

private val SessionTimeFormat = LocalTime.Format {
    hour()
    chars(":")
    minute()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProgressPainAndFeelCard(
    days: List<PainTrendDay>,
    bodyFeelingSummary: BodyFeelingSummary,
    formatShortDate: @Composable (LocalDate) -> String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val cardPadding = if (adaptiveLayout.isCompactHeight) 15.dp else 18.dp
    val validScores = remember(days) { days.mapNotNull { it.averagePainScore } }
    val avgTenths = remember(validScores) {
        validScores.takeIf { it.isNotEmpty() }?.average()?.times(TENTHS_PER_UNIT)?.roundToInt()
    }

    RecoverooSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = if (adaptiveLayout.isCompactHeight) 22.dp else 26.dp,
    ) {
        Column(
            modifier = Modifier.padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.progress_pain_card_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = stringResource(Res.string.progress_pain_card_subtitle, SessionProgress.PAIN_TREND_DAYS),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                        color = palette.textMuted,
                    )
                }
                if (avgTenths != null) {
                    val roundedScore = ((avgTenths + 5) / TENTHS_PER_UNIT)
                        .coerceIn(SessionLog.MINIMUM_PAIN_SCORE, SessionLog.MAXIMUM_PAIN_SCORE)
                    val avgColor = palette.painColorForScore(roundedScore)
                    val formatted = stringResource(
                        Res.string.progress_pain_decimal,
                        avgTenths / TENTHS_PER_UNIT,
                        avgTenths % TENTHS_PER_UNIT,
                    )
                    ProgressTintedBadge(
                        text = stringResource(Res.string.progress_pain_avg_badge, formatted),
                        containerColor = avgColor.copy(alpha = PILL_TINT_ALPHA),
                        contentColor = avgColor,
                    )
                } else {
                    ProgressTintedBadge(
                        text = stringResource(Res.string.progress_pain_no_scores_badge),
                        containerColor = palette.surfaceVariant,
                        contentColor = palette.textMuted,
                        borderColor = palette.border,
                    )
                }
            }

            ProgressPainSparklineWell(days = days, formatShortDate = formatShortDate)

            when (validScores.size) {
                0 -> Text(
                    text = stringResource(Res.string.progress_pain_no_scores_note),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                    color = palette.textMuted,
                )

                1 -> Text(
                    text = stringResource(Res.string.progress_pain_one_score_note),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                    color = palette.textMuted,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProgressLegendItem(palette.painColorForScore(1), stringResource(Res.string.progress_pain_legend_low))
                ProgressLegendItem(palette.painColorForScore(3), stringResource(Res.string.progress_pain_legend_moderate))
                ProgressLegendItem(palette.painColorForScore(5), stringResource(Res.string.progress_pain_legend_high))
            }

            ProgressBodyFeelWell(summary = bodyFeelingSummary)
        }
    }
}

@Suppress("MagicNumber")
@Composable
private fun ProgressPainSparklineWell(
    days: List<PainTrendDay>,
    formatShortDate: @Composable (LocalDate) -> String,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val isCompact = adaptiveLayout.widthTier == WindowWidthTier.COMPACT || adaptiveLayout.isCompactHeight
    val trendPath = remember { Path() }
    val chartHeight = if (isCompact) 86.dp else 98.dp
    val axisFontSize = if (isCompact) 13.sp else 14.sp
    val axisTextStyle = MaterialTheme.typography.labelSmall.copy(fontSize = axisFontSize, fontWeight = FontWeight.Bold)

    val dailyDescriptions = days.mapNotNull { day ->
        day.averagePainScore?.let { avg ->
            val tenths = (avg * TENTHS_PER_UNIT).roundToInt()
            val score = if (tenths % TENTHS_PER_UNIT == 0) {
                stringResource(Res.string.progress_whole_number, tenths / TENTHS_PER_UNIT)
            } else {
                stringResource(Res.string.progress_pain_decimal, tenths / TENTHS_PER_UNIT, tenths % TENTHS_PER_UNIT)
            }
            stringResource(Res.string.progress_pain_day_value, formatShortDate(day.date), score, SessionLog.MAXIMUM_PAIN_SCORE)
        }
    }
    val description = if (days.isNotEmpty()) {
        stringResource(
            Res.string.progress_pain_score_average,
            formatShortDate(days.first().date),
            formatShortDate(days.last().date),
            dailyDescriptions.joinToString(" "),
        )
    } else {
        ""
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(chartHeight),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                Text(stringResource(Res.string.progress_whole_number, SessionLog.MAXIMUM_PAIN_SCORE), style = axisTextStyle, color = palette.textMuted)
                Text(stringResource(Res.string.progress_whole_number, MID_PAIN_SCORE), style = axisTextStyle, color = palette.textMuted)
                Text(stringResource(Res.string.progress_whole_number, SessionLog.MINIMUM_PAIN_SCORE), style = axisTextStyle, color = palette.textMuted)
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clearAndSetSemantics { contentDescription = description },
            ) {
                if (days.isEmpty() || size.width <= 0f || size.height <= 0f) return@Canvas
                val topPad = 10.dp.toPx()
                val bottomPad = 12.dp.toPx()
                val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val slotWidth = size.width / days.size.toFloat()
                val guideColor = palette.border.copy(alpha = GUIDE_LINE_ALPHA)

                listOf(0f, 0.5f, 1f).forEach { fraction ->
                    val y = topPad + usableHeight * fraction
                    drawLine(guideColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                }

                trendPath.reset()
                var started = false
                days.forEachIndexed { index, day ->
                    val score = day.averagePainScore ?: return@forEachIndexed
                    val x = slotWidth * (index + 0.5f)
                    val norm = ((score.toFloat() - 1f) / 4f).coerceIn(0f, 1f)
                    val y = topPad + usableHeight * (1f - norm)
                    if (!started) {
                        trendPath.moveTo(x, y)
                        started = true
                    } else {
                        trendPath.lineTo(x, y)
                    }
                }
                if (started) {
                    drawPath(
                        path = trendPath,
                        color = palette.primary.copy(alpha = TREND_LINE_ALPHA),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }

                val baselineY = size.height - 4.dp.toPx()
                days.forEachIndexed { index, day ->
                    val x = slotWidth * (index + 0.5f)
                    val score = day.averagePainScore
                    if (score == null) {
                        drawCircle(color = palette.border, radius = 2.4.dp.toPx(), center = Offset(x, baselineY))
                    } else {
                        val norm = ((score.toFloat() - 1f) / 4f).coerceIn(0f, 1f)
                        val y = topPad + usableHeight * (1f - norm)
                        val rounded = score.roundToInt().coerceIn(SessionLog.MINIMUM_PAIN_SCORE, SessionLog.MAXIMUM_PAIN_SCORE)
                        val radius = if (index == days.lastIndex) 5.4.dp.toPx() else 4.4.dp.toPx()
                        drawCircle(color = palette.surface, radius = radius + 2.2.dp.toPx(), center = Offset(x, y))
                        drawCircle(color = palette.painColorForScore(rounded), radius = radius, center = Offset(x, y))
                    }
                }
            }
        }

        if (days.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = formatShortDate(days.first().date), style = axisTextStyle, color = palette.textMuted)
                if (days.size > MID_TREND_INDEX) {
                    Text(text = formatShortDate(days[MID_TREND_INDEX].date), style = axisTextStyle, color = palette.textMuted)
                }
                Text(
                    text = stringResource(Res.string.today_pain_axis_today),
                    style = axisTextStyle.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.accentText,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgressBodyFeelWell(summary: BodyFeelingSummary) {
    val palette = LocalAppPalette.current
    val goodColor = palette.painColorForScore(1)
    val manageableColor = palette.painColorForScore(3)
    val stiffColor = palette.painColorForScore(4)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.progress_body_feel_title),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary,
            )
            Text(
                text = if (summary.totalCount > 0) {
                    pluralStringResource(Res.plurals.progress_body_feel_check_ins, summary.totalCount, summary.totalCount)
                } else {
                    stringResource(Res.string.progress_body_feel_none)
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.textMuted,
            )
        }

        if (summary.totalCount == 0) {
            Text(
                text = stringResource(Res.string.progress_body_feel_empty_note),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                color = palette.textMuted,
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.border),
                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            ) {
                if (summary.goodCount > 0) {
                    Box(modifier = Modifier.weight(summary.goodCount.toFloat()).fillMaxHeight().clip(RoundedCornerShape(999.dp)).background(goodColor))
                }
                if (summary.manageableCount > 0) {
                    Box(modifier = Modifier.weight(summary.manageableCount.toFloat()).fillMaxHeight().clip(RoundedCornerShape(999.dp)).background(manageableColor))
                }
                if (summary.stiffCount > 0) {
                    Box(modifier = Modifier.weight(summary.stiffCount.toFloat()).fillMaxHeight().clip(RoundedCornerShape(999.dp)).background(stiffColor))
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProgressFeelingCountPill(goodColor, stringResource(Res.string.check_in_feeling_good), summary.goodCount)
                ProgressFeelingCountPill(manageableColor, stringResource(Res.string.check_in_feeling_manageable), summary.manageableCount)
                ProgressFeelingCountPill(stiffColor, stringResource(Res.string.check_in_feeling_stiff), summary.stiffCount)
            }
        }
    }
}

@Composable
private fun ProgressFeelingCountPill(color: Color, label: String, count: Int) {
    val palette = LocalAppPalette.current
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(palette.surface)
            .border(1.5.dp, palette.border, shape)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
        )
        Text(
            text = stringResource(Res.string.progress_whole_number, count),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
            ),
            color = palette.textPrimary,
        )
    }
}

@Composable
internal fun ProgressSessionCard(
    session: ProgressSession,
    timeZone: TimeZone,
    formatFullDate: @Composable (LocalDate) -> String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val completedAt = remember(session.completedAtEpochMilliseconds, timeZone) {
        Instant.fromEpochMilliseconds(session.completedAtEpochMilliseconds).toLocalDateTime(timeZone)
    }

    RecoverooSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = session.routineName?.takeIf { it.isNotBlank() }
                        ?: stringResource(Res.string.progress_unnamed_routine),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        Res.string.progress_session_timestamp,
                        formatFullDate(completedAt.date),
                        SessionTimeFormat.format(completedAt.time),
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textMuted,
                )
                session.feelingTag?.let { feeling ->
                    ProgressFeelingChip(feeling = feeling, modifier = Modifier.padding(top = 3.dp))
                }
            }

            session.painScore?.let { painScore ->
                val painColor = palette.painColorForScore(painScore)
                val pillShape = RoundedCornerShape(14.dp)
                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(painColor.copy(alpha = PILL_TINT_ALPHA))
                        .border(1.5.dp, painColor.copy(alpha = PILL_BORDER_ALPHA), pillShape)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(painColor))
                    Text(
                        text = stringResource(
                            Res.string.progress_session_pain_out_of,
                            painScore,
                            SessionLog.MAXIMUM_PAIN_SCORE,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = painColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressFeelingChip(
    feeling: FeelingTag,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val shape = RoundedCornerShape(999.dp)
    val isGood = feeling == FeelingTag.GOOD
    val dotColor = when (feeling) {
        FeelingTag.GOOD -> palette.painColorForScore(1)
        FeelingTag.MANAGEABLE -> palette.painColorForScore(3)
        FeelingTag.STIFF -> palette.painColorForScore(4)
    }
    val labelRes = when (feeling) {
        FeelingTag.GOOD -> Res.string.check_in_feeling_good
        FeelingTag.MANAGEABLE -> Res.string.check_in_feeling_manageable
        FeelingTag.STIFF -> Res.string.check_in_feeling_stiff
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(if (isGood) palette.primarySoft else palette.surfaceVariant)
            .border(1.2.dp, if (isGood) palette.cushionBorder else palette.border, shape)
            .padding(horizontal = 11.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = if (isGood) palette.accentText else palette.textPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ProgressLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = LocalAppPalette.current.textMuted,
        )
    }
}

@Preview(widthDp = 390)
@Composable
private fun ProgressPainAndFeelCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            val sessions = listOf(
                ProgressSession("1", "Lower Back Recovery", 1_775_503_800_000L, 2, FeelingTag.GOOD),
                ProgressSession("2", "Shoulder Mobility", 1_775_417_400_000L, 3, FeelingTag.MANAGEABLE),
            )
            val zone = TimeZone.UTC
            val today = Instant.fromEpochMilliseconds(sessions.first().completedAtEpochMilliseconds)
                .toLocalDateTime(zone).date
            val progress = SessionProgress.fromHistory(sessions, today, zone, recentSessionLimit = 3)
            ProgressPainAndFeelCard(
                days = progress.painTrend,
                bodyFeelingSummary = BodyFeelingSummary(goodCount = 2, manageableCount = 1, stiffCount = 1),
                formatShortDate = { "Apr ${it.day}" },
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
