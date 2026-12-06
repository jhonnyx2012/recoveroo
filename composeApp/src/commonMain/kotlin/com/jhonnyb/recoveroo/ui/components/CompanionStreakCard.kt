package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.today_companion_all_done_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_companion_all_done_title
import com.jhonnyb.recoveroo.generated.resources.today_companion_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_companion_title
import com.jhonnyb.recoveroo.generated.resources.today_companion_title_plural
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun CompanionStreakCard(
    remainingSessionsToday: Int,
    isAllDoneToday: Boolean,
    weekDayStatuses: List<WeekDayStatus>,
    isExpandedSidePanel: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val cardPadding = if (isExpandedSidePanel) 20.dp else 16.dp
    val sectionSpacing = 14.dp

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(sectionSpacing),
        ) {
            if (isExpandedSidePanel) {
                CompanionExpandedHeroBlock(
                    remainingSessionsToday = remainingSessionsToday,
                    isAllDoneToday = isAllDoneToday,
                )
            } else {
                CompanionMessageRow(
                    remainingSessionsToday = remainingSessionsToday,
                    isAllDoneToday = isAllDoneToday,
                )
            }
            if (weekDayStatuses.size == SessionLog.DAYS_IN_WEEK) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.border),
                )
                WeeklyActivityRow(
                    markers = weekDayStatuses.map { status ->
                        WeekDayMarker(
                            isToday = status == WeekDayStatus.TODAY,
                            isCompleted = when (status) {
                                WeekDayStatus.TODAY -> null
                                WeekDayStatus.COMPLETED -> true
                                WeekDayStatus.INCOMPLETE -> false
                            },
                        )
                    },
                    dotSize = if (isExpandedSidePanel) 16.dp else 14.dp,
                )
            }
        }
    }
}

@Composable
private fun CompanionExpandedHeroBlock(
    remainingSessionsToday: Int,
    isAllDoneToday: Boolean,
) {
    val palette = LocalAppPalette.current
    val titleText = companionStatusTitle(
        remainingSessionsToday = remainingSessionsToday,
        isAllDoneToday = isAllDoneToday,
    )
    val subtitleText = companionStatusSubtitle(isAllDoneToday = isAllDoneToday)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CompanionFigure(
            pose = CompanionPose.TodayCompanion,
            modifier = Modifier.size(width = 164.dp, height = 122.dp),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CompanionMessageRow(
    remainingSessionsToday: Int,
    isAllDoneToday: Boolean,
) {
    val palette = LocalAppPalette.current
    val titleText = companionStatusTitle(
        remainingSessionsToday = remainingSessionsToday,
        isAllDoneToday = isAllDoneToday,
    )
    val subtitleText = companionStatusSubtitle(isAllDoneToday = isAllDoneToday)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CompanionFigure(
            pose = CompanionPose.TodayCompanion,
            modifier = Modifier.size(width = 96.dp, height = 88.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
            )
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun companionStatusTitle(
    remainingSessionsToday: Int,
    isAllDoneToday: Boolean,
): String = when {
    isAllDoneToday -> stringResource(Res.string.today_companion_all_done_title)
    remainingSessionsToday <= 1 -> stringResource(Res.string.today_companion_title)
    else -> stringResource(Res.string.today_companion_title_plural, remainingSessionsToday)
}

@Composable
private fun companionStatusSubtitle(isAllDoneToday: Boolean): String = stringResource(
    if (isAllDoneToday) {
        Res.string.today_companion_all_done_subtitle
    } else {
        Res.string.today_companion_subtitle
    },
)

@Preview(widthDp = 380)
@Composable
private fun CompanionStreakCardPreview() {
    AppTheme {
        CompanionStreakCard(
            remainingSessionsToday = 1,
            isAllDoneToday = false,
            isExpandedSidePanel = true,
            weekDayStatuses = listOf(
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.TODAY,
                WeekDayStatus.INCOMPLETE,
                WeekDayStatus.INCOMPLETE,
            ),
        )
    }
}
