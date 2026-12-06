package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.weekday_completed
import com.jhonnyb.recoveroo.generated.resources.weekday_friday
import com.jhonnyb.recoveroo.generated.resources.weekday_friday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_monday
import com.jhonnyb.recoveroo.generated.resources.weekday_monday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_open
import com.jhonnyb.recoveroo.generated.resources.weekday_saturday
import com.jhonnyb.recoveroo.generated.resources.weekday_saturday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_sunday
import com.jhonnyb.recoveroo.generated.resources.weekday_sunday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_thursday
import com.jhonnyb.recoveroo.generated.resources.weekday_thursday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_today
import com.jhonnyb.recoveroo.generated.resources.weekday_today_completed
import com.jhonnyb.recoveroo.generated.resources.weekday_today_open
import com.jhonnyb.recoveroo.generated.resources.weekday_tuesday
import com.jhonnyb.recoveroo.generated.resources.weekday_tuesday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_wednesday
import com.jhonnyb.recoveroo.generated.resources.weekday_wednesday_short
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val WeekDayLabels: List<Pair<StringResource, StringResource>> = listOf(
    Res.string.weekday_monday_short to Res.string.weekday_monday,
    Res.string.weekday_tuesday_short to Res.string.weekday_tuesday,
    Res.string.weekday_wednesday_short to Res.string.weekday_wednesday,
    Res.string.weekday_thursday_short to Res.string.weekday_thursday,
    Res.string.weekday_friday_short to Res.string.weekday_friday,
    Res.string.weekday_saturday_short to Res.string.weekday_saturday,
    Res.string.weekday_sunday_short to Res.string.weekday_sunday,
)

@Immutable
internal data class WeekDayMarker(val isToday: Boolean, val isCompleted: Boolean?)

@Composable
internal fun WeeklyActivityRow(
    markers: List<WeekDayMarker>,
    modifier: Modifier = Modifier,
    dotSize: Dp = 16.dp,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        markers.forEachIndexed { index, marker ->
            val (shortLabel, dayName) = WeekDayLabels[index]
            WeekDayDot(marker, shortLabel, dayName, dotSize)
        }
    }
}

@Composable
private fun WeekDayDot(
    marker: WeekDayMarker,
    shortLabel: StringResource,
    dayName: StringResource,
    dotSize: Dp,
) {
    val palette = LocalAppPalette.current
    val label = when {
        marker.isToday && marker.isCompleted == null -> Res.string.weekday_today
        marker.isToday && marker.isCompleted == true -> Res.string.weekday_today_completed
        marker.isToday -> Res.string.weekday_today_open
        marker.isCompleted == true -> Res.string.weekday_completed
        else -> Res.string.weekday_open
    }
    val description = stringResource(label, stringResource(dayName))
    Column(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(
            text = stringResource(shortLabel),
            style = MaterialTheme.typography.bodyMedium,
            color = if (marker.isToday) palette.textPrimary else palette.textMuted,
        )
        val showTodayRing = marker.isToday && marker.isCompleted != null
        val outline = if (showTodayRing) Modifier.border(2.dp, palette.secondary, CircleShape) else Modifier
        val fill = when {
            marker.isCompleted == true -> palette.primary
            showTodayRing -> Color.Transparent
            marker.isToday -> palette.secondary
            else -> palette.border
        }
        Box(modifier = Modifier.size(dotSize).then(outline), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(if (showTodayRing) dotSize - 6.dp else dotSize)
                    .background(fill, CircleShape),
            )
        }
    }
}

@Preview(widthDp = 340)
@Composable
private fun WeeklyActivityRowPreview() {
    AppTheme {
        WeeklyActivityRow(
            markers = List(7) { index -> WeekDayMarker(isToday = index == 2, isCompleted = index <= 2) },
        )
    }
}
