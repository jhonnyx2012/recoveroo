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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.model.SessionProgress
import com.jhonnyb.recoveroo.domain.model.WeekActivityDay
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.progress_current_streak
import com.jhonnyb.recoveroo.generated.resources.progress_current_week
import com.jhonnyb.recoveroo.generated.resources.progress_date_range
import com.jhonnyb.recoveroo.generated.resources.progress_rhythm_subtitle
import com.jhonnyb.recoveroo.generated.resources.progress_rhythm_title
import com.jhonnyb.recoveroo.generated.resources.progress_rhythm_week_pill
import com.jhonnyb.recoveroo.generated.resources.progress_session_window
import com.jhonnyb.recoveroo.generated.resources.progress_start_today
import com.jhonnyb.recoveroo.generated.resources.progress_streak_days
import com.jhonnyb.recoveroo.generated.resources.progress_whole_number
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Instant

private const val STAR_POINTS = 5
private const val STAR_INNER_RATIO = 0.44f
private const val FULL_CIRCLE_RAD = (PI * 2.0).toFloat()
private const val HALF_PI_RAD = (PI * 0.5).toFloat()
private const val ZERO_STREAK_STAR_ALPHA = 0.6f

@Composable
internal fun ProgressConsistencyCard(
    progress: SessionProgress,
    formatShortDate: @Composable (LocalDate) -> String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val cardPadding = if (adaptiveLayout.isCompactHeight) 15.dp else 18.dp
    val completedThisWeek = remember(progress.currentWeek) { progress.currentWeek.count { it.isCompleted } }
    val weekStatuses = remember(progress.currentWeek) { progress.currentWeek.toWeekDayStatuses() }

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
                        text = stringResource(Res.string.progress_rhythm_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = stringResource(Res.string.progress_rhythm_subtitle),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                        color = palette.textMuted,
                    )
                }
                ProgressTintedBadge(
                    text = stringResource(Res.string.progress_rhythm_week_pill, completedThisWeek, SessionLog.DAYS_IN_WEEK),
                    containerColor = palette.primarySoft,
                    contentColor = palette.accentText,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProgressStreakStatTile(
                    streakDays = progress.currentStreakDays,
                    modifier = Modifier.weight(1f),
                )
                ProgressSessionsCountTile(
                    sessionsCount = progress.sessionsInLastThirtyDays,
                    modifier = Modifier.weight(1f),
                )
            }

            ProgressWeekActivityWell(
                week = progress.currentWeek,
                statuses = weekStatuses,
                formatShortDate = formatShortDate,
            )
        }
    }
}

@Composable
private fun ProgressStreakStatTile(
    streakDays: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val shape = RoundedCornerShape(18.dp)
    val starPath = remember { Path() }
    val caption = if (streakDays > 0) {
        stringResource(Res.string.progress_current_streak)
    } else {
        stringResource(Res.string.progress_start_today)
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.cushionBg)
            .border(1.5.dp, palette.cushionBorder, shape)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(palette.surface)
                    .border(1.5.dp, palette.cushionBorder, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val outerR = size.minDimension * 0.48f
                    val innerR = outerR * STAR_INNER_RATIO
                    starPath.reset()
                    for (i in 0 until STAR_POINTS * 2) {
                        val angle = -HALF_PI_RAD + i * (FULL_CIRCLE_RAD / (STAR_POINTS * 2))
                        val r = if (i % 2 == 0) outerR else innerR
                        val x = cx + cos(angle) * r
                        val y = cy + sin(angle) * r
                        if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
                    }
                    starPath.close()
                    val alpha = if (streakDays > 0) 1f else ZERO_STREAK_STAR_ALPHA
                    drawPath(starPath, color = palette.gold.copy(alpha = alpha), style = Fill)
                }
            }
            Text(
                text = pluralStringResource(Res.plurals.progress_streak_days, streakDays, streakDays),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.cushionText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = palette.cushionText.copy(alpha = 0.9f),
            maxLines = 2,
        )
    }
}

@Suppress("MagicNumber")
@Composable
private fun ProgressSessionsCountTile(
    sessionsCount: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surfaceVariant)
            .border(1.5.dp, palette.border, shape)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(palette.surface)
                    .border(1.5.dp, palette.border, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val unit = size.width / 20f
                    val stroke = 1.9.dp.toPx()
                    drawRoundRect(
                        color = palette.primary,
                        topLeft = Offset(3.5f * unit, 4.5f * unit),
                        size = Size(13f * unit, 12f * unit),
                        cornerRadius = CornerRadius(3f * unit, 3f * unit),
                        style = Stroke(width = stroke),
                    )
                    drawLine(palette.primary, Offset(7f * unit, 2.8f * unit), Offset(7f * unit, 5.8f * unit), stroke, StrokeCap.Round)
                    drawLine(palette.primary, Offset(13f * unit, 2.8f * unit), Offset(13f * unit, 5.8f * unit), stroke, StrokeCap.Round)
                    drawLine(palette.primary, Offset(3.5f * unit, 8.5f * unit), Offset(16.5f * unit, 8.5f * unit), stroke, StrokeCap.Round)
                }
            }
            Text(
                text = stringResource(Res.string.progress_whole_number, sessionsCount),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.textPrimary,
                maxLines = 1,
            )
        }
        Text(
            text = stringResource(Res.string.progress_session_window, SessionProgress.SESSION_COUNT_DAYS),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = palette.textMuted,
            maxLines = 2,
        )
    }
}

@Composable
private fun ProgressWeekActivityWell(
    week: List<WeekActivityDay>,
    statuses: List<WeekDayStatus>,
    formatShortDate: @Composable (LocalDate) -> String,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val useCompactTiles = adaptiveLayout.isCompactHeight || adaptiveLayout.widthTier == WindowWidthTier.COMPACT

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.progress_current_week),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary,
            )
            if (week.isNotEmpty()) {
                Text(
                    text = stringResource(
                        Res.string.progress_date_range,
                        formatShortDate(week.first().date),
                        formatShortDate(week.last().date),
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textMuted,
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            WeeklyActivityRow(
                statuses = statuses,
                arcDepth = 0.dp,
                compact = useCompactTiles,
            )
        }
    }
}

@Composable
internal fun ProgressTintedBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .then(if (borderColor != null) Modifier.border(1.dp, borderColor, shape) else Modifier)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = contentColor,
            maxLines = 1,
        )
    }
}

private fun List<WeekActivityDay>.toWeekDayStatuses(): List<WeekDayStatus> {
    val todayIndex = indexOfFirst { it.isToday }
    return mapIndexed { index, day ->
        when {
            day.isToday && day.isCompleted -> WeekDayStatus.TODAY_DONE
            day.isToday -> WeekDayStatus.TODAY_READY
            day.isCompleted -> WeekDayStatus.COMPLETED
            todayIndex >= 0 && index > todayIndex -> WeekDayStatus.UPCOMING
            else -> WeekDayStatus.MISSED
        }
    }
}

@Preview(widthDp = 390)
@Composable
private fun ProgressConsistencyCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            val sessions = listOf(
                ProgressSession("1", "Lower Back Recovery", 1_775_503_800_000L, 2, FeelingTag.GOOD),
            )
            val zone = TimeZone.UTC
            val today = Instant.fromEpochMilliseconds(sessions.first().completedAtEpochMilliseconds)
                .toLocalDateTime(zone).date
            val progress = SessionProgress.fromHistory(sessions, today, zone, recentSessionLimit = 3)
            ProgressConsistencyCard(
                progress = progress,
                formatShortDate = { "Apr ${it.day}" },
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
