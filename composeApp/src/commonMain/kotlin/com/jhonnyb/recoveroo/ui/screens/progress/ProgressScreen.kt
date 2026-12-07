package com.jhonnyb.recoveroo.ui.screens.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.PainTrendDay
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.model.SessionProgress
import com.jhonnyb.recoveroo.domain.model.WeekActivityDay
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_good
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_manageable
import com.jhonnyb.recoveroo.generated.resources.check_in_feeling_stiff
import com.jhonnyb.recoveroo.generated.resources.progress_current_streak
import com.jhonnyb.recoveroo.generated.resources.progress_current_week
import com.jhonnyb.recoveroo.generated.resources.progress_date_range
import com.jhonnyb.recoveroo.generated.resources.progress_date_with_year
import com.jhonnyb.recoveroo.generated.resources.progress_loading
import com.jhonnyb.recoveroo.generated.resources.progress_month_apr
import com.jhonnyb.recoveroo.generated.resources.progress_month_aug
import com.jhonnyb.recoveroo.generated.resources.progress_month_dec
import com.jhonnyb.recoveroo.generated.resources.progress_month_feb
import com.jhonnyb.recoveroo.generated.resources.progress_month_jan
import com.jhonnyb.recoveroo.generated.resources.progress_month_jul
import com.jhonnyb.recoveroo.generated.resources.progress_month_jun
import com.jhonnyb.recoveroo.generated.resources.progress_month_mar
import com.jhonnyb.recoveroo.generated.resources.progress_month_may
import com.jhonnyb.recoveroo.generated.resources.progress_month_nov
import com.jhonnyb.recoveroo.generated.resources.progress_month_oct
import com.jhonnyb.recoveroo.generated.resources.progress_month_sep
import com.jhonnyb.recoveroo.generated.resources.progress_pain_day_value
import com.jhonnyb.recoveroo.generated.resources.progress_pain_decimal
import com.jhonnyb.recoveroo.generated.resources.progress_pain_legend_high
import com.jhonnyb.recoveroo.generated.resources.progress_pain_legend_low
import com.jhonnyb.recoveroo.generated.resources.progress_pain_legend_moderate
import com.jhonnyb.recoveroo.generated.resources.progress_pain_no_scores
import com.jhonnyb.recoveroo.generated.resources.progress_pain_scale
import com.jhonnyb.recoveroo.generated.resources.progress_pain_score_average
import com.jhonnyb.recoveroo.generated.resources.progress_pain_trend
import com.jhonnyb.recoveroo.generated.resources.progress_pain_window
import com.jhonnyb.recoveroo.generated.resources.progress_read_error
import com.jhonnyb.recoveroo.generated.resources.progress_recent_sessions
import com.jhonnyb.recoveroo.generated.resources.progress_retry
import com.jhonnyb.recoveroo.generated.resources.progress_session_pain
import com.jhonnyb.recoveroo.generated.resources.progress_session_timestamp
import com.jhonnyb.recoveroo.generated.resources.progress_session_window
import com.jhonnyb.recoveroo.generated.resources.progress_short_date
import com.jhonnyb.recoveroo.generated.resources.progress_streak_days
import com.jhonnyb.recoveroo.generated.resources.progress_title
import com.jhonnyb.recoveroo.generated.resources.progress_unnamed_routine
import com.jhonnyb.recoveroo.generated.resources.progress_whole_number
import com.jhonnyb.recoveroo.presentation.progress.ProgressIntent
import com.jhonnyb.recoveroo.presentation.progress.ProgressState
import com.jhonnyb.recoveroo.ui.components.DefaultScreenMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.ProgressEmptyCard
import com.jhonnyb.recoveroo.ui.components.RecoverooScreenHeader
import com.jhonnyb.recoveroo.ui.components.WeekDayMarker
import com.jhonnyb.recoveroo.ui.components.WeeklyActivityRow
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Instant

private val ProgressSectionSpacing = 12.dp
private val MonthLabels = listOf(
    Res.string.progress_month_jan, Res.string.progress_month_feb, Res.string.progress_month_mar,
    Res.string.progress_month_apr, Res.string.progress_month_may, Res.string.progress_month_jun,
    Res.string.progress_month_jul, Res.string.progress_month_aug, Res.string.progress_month_sep,
    Res.string.progress_month_oct, Res.string.progress_month_nov, Res.string.progress_month_dec,
)
private val SessionTimeFormat = LocalTime.Format {
    hour()
    chars(":")
    minute()
}

@Composable
fun ProgressScreen(
    state: ProgressState,
    onIntent: (ProgressIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopTrigger: Int = 0,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    Column(
        modifier = modifier.fillMaxSize().padding(top = adaptiveLayout.verticalScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ProgressSectionSpacing),
    ) {
        RecoverooScreenHeader(
            title = stringResource(Res.string.progress_title),
            modifier = Modifier
                .widthIn(max = adaptiveLayout.contentMaxWidth)
                .padding(horizontal = adaptiveLayout.horizontalScreenPadding),
        )
        when (state) {
            ProgressState.Empty -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(
                        start = adaptiveLayout.horizontalScreenPadding,
                        end = adaptiveLayout.horizontalScreenPadding,
                        bottom = adaptiveLayout.verticalScreenPadding,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    ProgressEmptyCard(
                        onGoToToday = { onIntent(ProgressIntent.GoToToday) },
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                    )
                }
            }
            ProgressState.Loading -> ProgressLoading()
            ProgressState.ReadError -> Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = adaptiveLayout.horizontalScreenPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                ProgressReadError(
                    modifier = Modifier.widthIn(max = DefaultScreenMaxContentWidth)
                        .verticalScroll(rememberScrollState()),
                    onRetry = { onIntent(ProgressIntent.Refresh) },
                )
            }
            is ProgressState.Ready -> ProgressHistory(state, scrollToTopTrigger)
        }
    }
}

@Composable
private fun ProgressHistory(
    state: ProgressState.Ready,
    scrollToTopTrigger: Int,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val sideBySide = adaptiveLayout.windowWidth >= 680.dp
    val listState = rememberLazyListState()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            listState.animateScrollToItem(0)
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier.widthIn(max = if (sideBySide) 960.dp else DefaultScreenMaxContentWidth).fillMaxSize(),
            contentPadding = PaddingValues(
                start = adaptiveLayout.horizontalScreenPadding,
                end = adaptiveLayout.horizontalScreenPadding,
                bottom = adaptiveLayout.verticalScreenPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(ProgressSectionSpacing),
        ) {
            item { ProgressOverview(state.progress, sideBySide) }
            item { ProgressSectionTitle(stringResource(Res.string.progress_recent_sessions)) }
            items(state.progress.recentSessions, key = { it.id }) { session ->
                RecentSessionRow(session = session, timeZone = state.timeZone)
            }
        }
    }
}

@Composable
private fun ProgressOverview(progress: SessionProgress, sideBySide: Boolean) {
    if (sideBySide) {
        Row(horizontalArrangement = Arrangement.spacedBy(ProgressSectionSpacing)) {
            ConsistencySummary(progress, Modifier.weight(1f))
            PainTrendCard(progress.painTrend, Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(ProgressSectionSpacing)) {
            ConsistencySummary(progress)
            PainTrendCard(progress.painTrend)
        }
    }
}

@Composable
private fun ConsistencySummary(progress: SessionProgress, modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(ProgressSectionSpacing)) {
        Row(horizontalArrangement = Arrangement.spacedBy(ProgressSectionSpacing)) {
            ProgressStat(
                value = pluralStringResource(
                    Res.plurals.progress_streak_days,
                    progress.currentStreakDays,
                    progress.currentStreakDays,
                ),
                label = stringResource(Res.string.progress_current_streak),
                modifier = Modifier.weight(1f),
                color = if (palette.isDark) palette.secondary else palette.textPrimary,
            )
            ProgressStat(
                value = stringResource(Res.string.progress_whole_number, progress.sessionsInLastThirtyDays),
                label = stringResource(Res.string.progress_session_window, SessionProgress.SESSION_COUNT_DAYS),
                modifier = Modifier.weight(1f),
                color = palette.primary,
            )
        }
        WeeklyActivityCard(progress.currentWeek)
    }
}

@Composable
private fun ProgressStat(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    ProgressCard(modifier = modifier.heightIn(min = 92.dp)) {
        Text(text = value, color = color, style = MaterialTheme.typography.headlineMedium)
        Text(text = label, color = LocalAppPalette.current.textMuted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun WeeklyActivityCard(week: List<WeekActivityDay>) {
    ProgressCard {
        ProgressSectionTitle(stringResource(Res.string.progress_current_week))
        Text(
            text = stringResource(Res.string.progress_date_range, dateLabel(week.first().date), dateLabel(week.last().date)),
            color = LocalAppPalette.current.textMuted,
            style = MaterialTheme.typography.bodyMedium,
        )
        WeeklyActivityRow(
            markers = week.map { WeekDayMarker(it.isToday, it.isCompleted) },
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun PainTrendCard(days: List<PainTrendDay>, modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    ProgressCard(modifier) {
        ProgressSectionTitle(stringResource(Res.string.progress_pain_trend))
        Text(
            text = stringResource(Res.string.progress_pain_window, SessionProgress.PAIN_TREND_DAYS),
            color = palette.textMuted,
            style = MaterialTheme.typography.bodyMedium,
        )
        if (days.any { it.averagePainScore != null }) {
            PainTrendPlot(days, Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(dateLabel(days.first().date), color = palette.textMuted, style = MaterialTheme.typography.bodyMedium)
                Text(dateLabel(days.last().date), color = palette.textMuted, style = MaterialTheme.typography.bodyMedium)
            }
            PainTrendLegend(modifier = Modifier.padding(top = 4.dp))
        } else {
            Text(
                text = stringResource(Res.string.progress_pain_no_scores),
                modifier = Modifier.padding(vertical = 10.dp),
                color = palette.textMuted,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun PainTrendPlot(days: List<PainTrendDay>, modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    val dailyDescriptions = days.mapNotNull { day ->
        day.averagePainScore?.let { average ->
            val tenths = (average * 10).roundToInt()
            val score = if (tenths % 10 == 0) {
                stringResource(Res.string.progress_whole_number, tenths / 10)
            } else {
                stringResource(Res.string.progress_pain_decimal, tenths / 10, tenths % 10)
            }
            stringResource(Res.string.progress_pain_day_value, dateLabel(day.date), score, SessionLog.MAXIMUM_PAIN_SCORE)
        }
    }
    val description = stringResource(
        Res.string.progress_pain_score_average,
        dateLabel(days.first().date),
        dateLabel(days.last().date),
        dailyDescriptions.joinToString(" "),
    )
    val lowPainColor = palette.primary
    val moderatePainColor = if (palette.isDark) Color(0xFFE5B567) else Color(0xFFC98B2B)
    val highPainColor = if (palette.isDark) Color(0xFFE07A68) else Color(0xFFC95A47)

    Canvas(
        modifier = modifier.fillMaxWidth().height(92.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        val maximum = SessionLog.MAXIMUM_PAIN_SCORE.toFloat()
        val slotWidth = size.width / days.size
        val barWidth = minOf(slotWidth * 0.62f, 22.dp.toPx())
        val minLoggedBarHeight = 12.dp.toPx()
        val baseline = size.height - 1.dp.toPx()
        val scaleHeight = baseline - 4.dp.toPx()
        for (score in SessionLog.MINIMUM_PAIN_SCORE..SessionLog.MAXIMUM_PAIN_SCORE) {
            val y = baseline - scaleHeight * score / maximum
            drawLine(palette.border.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        days.forEachIndexed { index, day ->
            val centerX = (index + 0.5f) * slotWidth
            val score = day.averagePainScore
            if (score == null) {
                drawCircle(
                    color = palette.border,
                    radius = 2.5.dp.toPx(),
                    center = Offset(centerX, baseline - 3.dp.toPx()),
                )
            } else {
                val barHeight = maxOf(
                    minLoggedBarHeight,
                    scaleHeight * score.toFloat() / maximum,
                )
                val barColor = when {
                    score <= 1.5 -> lowPainColor
                    score <= 3.2 -> moderatePainColor
                    else -> highPainColor
                }
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(centerX - barWidth / 2f, baseline - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )
            }
        }
    }
}

@Composable
private fun PainTrendLegend(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    val moderatePainColor = if (palette.isDark) Color(0xFFE5B567) else Color(0xFFC98B2B)
    val highPainColor = if (palette.isDark) Color(0xFFE07A68) else Color(0xFFC95A47)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PainLegendChip(color = palette.primary, label = stringResource(Res.string.progress_pain_legend_low))
        PainLegendChip(color = moderatePainColor, label = stringResource(Res.string.progress_pain_legend_moderate))
        PainLegendChip(color = highPainColor, label = stringResource(Res.string.progress_pain_legend_high))
    }
}

@Composable
private fun PainLegendChip(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color),
        )
        Text(
            text = label,
            color = LocalAppPalette.current.textMuted,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun RecentSessionRow(session: ProgressSession, timeZone: TimeZone) {
    val palette = LocalAppPalette.current
    val completedAt = Instant.fromEpochMilliseconds(session.completedAtEpochMilliseconds).toLocalDateTime(timeZone)
    ProgressCard {
        Text(
            text = session.routineName?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.progress_unnamed_routine),
            color = palette.textPrimary,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(
                Res.string.progress_session_timestamp,
                dateLabel(completedAt.date, includeYear = true),
                SessionTimeFormat.format(completedAt.time),
            ),
            color = palette.textMuted,
            style = MaterialTheme.typography.bodyMedium,
        )
        if (session.painScore != null || session.feelingTag != null) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 2.dp),
            ) {
                session.painScore?.let { painScore ->
                    ProgressTag(stringResource(Res.string.progress_session_pain, painScore), palette.secondarySoft)
                }
                session.feelingTag?.let { feeling ->
                    val label = when (feeling) {
                        FeelingTag.STIFF -> Res.string.check_in_feeling_stiff
                        FeelingTag.MANAGEABLE -> Res.string.check_in_feeling_manageable
                        FeelingTag.GOOD -> Res.string.check_in_feeling_good
                    }
                    ProgressTag(stringResource(label), palette.primarySoft)
                }
            }
        }
    }
}

@Composable
private fun ProgressTag(text: String, background: Color) {
    Text(
        text = text,
        modifier = Modifier.clip(MaterialTheme.shapes.extraSmall).background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = LocalAppPalette.current.textPrimary,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Composable
private fun ProgressLoading() {
    val label = stringResource(Res.string.progress_loading)
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            .clearAndSetSemantics {
                contentDescription = label
                liveRegion = LiveRegionMode.Polite
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator()
        Text(label, color = LocalAppPalette.current.textMuted, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ProgressReadError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    ProgressCard(modifier) {
        Text(
            text = stringResource(Res.string.progress_read_error),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            color = LocalAppPalette.current.textPrimary,
            style = MaterialTheme.typography.bodyLarge,
        )
        TextButton(onClick = onRetry) { Text(stringResource(Res.string.progress_retry)) }
    }
}

@Composable
private fun ProgressSectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.semantics { heading() },
        color = LocalAppPalette.current.textPrimary,
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun ProgressCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val palette = LocalAppPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, palette.border),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content,
        )
    }
}

@Composable
private fun dateLabel(date: LocalDate, includeYear: Boolean = false): String {
    val month = stringResource(MonthLabels[date.month.ordinal])
    return if (includeYear) {
        stringResource(Res.string.progress_date_with_year, month, date.day, date.year)
    } else {
        stringResource(Res.string.progress_short_date, month, date.day)
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ProgressScreenPreview() {
    AppTheme(darkTheme = true) {
        ProvideAdaptiveWindowLayout {
            val sessions = listOf(
                ProgressSession("today", "Lower Back Recovery", 1_775_503_800_000L, 2, FeelingTag.GOOD),
                ProgressSession("yesterday", "Lower Back Recovery", 1_775_417_400_000L, null, null),
                ProgressSession("prior", "Shoulder Mobility", 1_775_331_000_000L, 4, FeelingTag.STIFF),
            )
            val zone = TimeZone.UTC
            val today = Instant.fromEpochMilliseconds(sessions.first().completedAtEpochMilliseconds)
                .toLocalDateTime(zone).date
            val snapshot = SessionProgress.fromHistory(sessions, today, zone, recentSessionLimit = 30)
            ProgressScreen(state = ProgressState.Ready(snapshot, zone), onIntent = {})
        }
    }
}
