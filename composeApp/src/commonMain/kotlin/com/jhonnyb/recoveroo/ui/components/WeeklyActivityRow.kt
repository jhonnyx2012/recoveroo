package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.weekday_completed
import com.jhonnyb.recoveroo.generated.resources.weekday_friday
import com.jhonnyb.recoveroo.generated.resources.weekday_friday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_missed
import com.jhonnyb.recoveroo.generated.resources.weekday_monday
import com.jhonnyb.recoveroo.generated.resources.weekday_monday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_saturday
import com.jhonnyb.recoveroo.generated.resources.weekday_saturday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_sunday
import com.jhonnyb.recoveroo.generated.resources.weekday_sunday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_thursday
import com.jhonnyb.recoveroo.generated.resources.weekday_thursday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_today_completed
import com.jhonnyb.recoveroo.generated.resources.weekday_today_open
import com.jhonnyb.recoveroo.generated.resources.weekday_tuesday
import com.jhonnyb.recoveroo.generated.resources.weekday_tuesday_short
import com.jhonnyb.recoveroo.generated.resources.weekday_upcoming
import com.jhonnyb.recoveroo.generated.resources.weekday_wednesday
import com.jhonnyb.recoveroo.generated.resources.weekday_wednesday_short
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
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

private val FallbackArchLiftRatios = floatArrayOf(0.52f, 0.23f, 0.06f, 0f, 0.06f, 0.23f, 0.52f)
private const val CENTER_DAY_INDEX = 3f
private const val DAY_SLOT_COUNT = 7f
private const val DAY_GAP_COUNT = 6f
private const val TODAY_PULSE_DURATION_MS = 1600

@Immutable
internal data class WeekDayMarker(val isToday: Boolean, val isCompleted: Boolean?)

@Composable
internal fun WeeklyActivityRow(
    markers: List<WeekDayMarker>,
    modifier: Modifier = Modifier,
    dotSize: Dp = 16.dp,
) {
    val todayIndex = markers.indexOfFirst { it.isToday }
    val statuses = markers.mapIndexed { index, marker ->
        when {
            marker.isToday && marker.isCompleted == true -> WeekDayStatus.TODAY_DONE
            marker.isToday -> WeekDayStatus.TODAY_READY
            marker.isCompleted == true -> WeekDayStatus.COMPLETED
            todayIndex >= 0 && index > todayIndex -> WeekDayStatus.UPCOMING
            else -> WeekDayStatus.MISSED
        }
    }
    val compact = dotSize <= 14.dp
    WeeklyActivityRow(
        statuses = statuses,
        modifier = modifier,
        arcDepth = 0.dp,
        animateTodayPulse = false,
        compact = compact,
    )
}

@Composable
fun WeeklyActivityRow(
    statuses: List<WeekDayStatus>,
    modifier: Modifier = Modifier,
    arcDepth: Dp = 0.dp,
    archContainerWidthPx: (() -> Float)? = null,
    collapseProgressProvider: (() -> Float)? = null,
    animateTodayPulse: Boolean = true,
    compact: Boolean = false,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val isTablet = !compact && !adaptiveLayout.isCompactHeight &&
        adaptiveLayout.widthTier != WindowWidthTier.COMPACT
    val hasPulsingToday = animateTodayPulse && statuses.any { it == WeekDayStatus.TODAY_READY }
    val pulseScaleState = rememberTodayDotPulseScale(active = hasPulsingToday)
    val density = LocalDensity.current
    val arcDepthPx = with(density) { arcDepth.toPx() }
    val tileSize = when {
        compact -> 30.dp
        isTablet -> 42.dp
        else -> 35.dp
    }
    val tileSpacing = when {
        compact -> 4.dp
        isTablet -> 12.dp
        else -> 5.5.dp
    }
    val dayLabelFontSize = when {
        compact -> 12.sp
        isTablet -> 14.sp
        else -> 13.sp
    }
    val tileSpacingPx = with(density) { tileSpacing.toPx() }
    val maxRowWidth = if (isTablet) 468.dp else 348.dp
    val stripWidthPxState = remember { mutableFloatStateOf(0f) }

    Row(
        modifier = modifier
            .widthIn(max = maxRowWidth)
            .fillMaxWidth()
            .onSizeChanged { stripWidthPxState.floatValue = it.width.toFloat() },
        horizontalArrangement = Arrangement.spacedBy(tileSpacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Top,
    ) {
        statuses.take(WeekDayLabels.size).forEachIndexed { index, status ->
            val (shortLabel, dayName) = WeekDayLabels[index]
            WeekDaySquircleColumn(
                index = index,
                status = status,
                shortLabel = shortLabel,
                dayName = dayName,
                tileSize = tileSize,
                dayLabelFontSize = dayLabelFontSize,
                arcDepthPx = arcDepthPx,
                tileSpacingPx = tileSpacingPx,
                stripWidthPxProvider = { stripWidthPxState.floatValue },
                archContainerWidthPx = archContainerWidthPx,
                collapseProgressProvider = collapseProgressProvider,
                pulseScaleState = pulseScaleState,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun rememberTodayDotPulseScale(active: Boolean): State<Float> {
    if (!active) {
        return remember { mutableFloatStateOf(1f) }
    }
    val transition = rememberInfiniteTransition(label = "today-dot-pulse")
    return transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = TODAY_PULSE_DURATION_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "today-dot-pulse-scale",
    )
}

@Composable
private fun WeekDaySquircleColumn(
    index: Int,
    status: WeekDayStatus,
    shortLabel: StringResource,
    dayName: StringResource,
    tileSize: Dp,
    dayLabelFontSize: androidx.compose.ui.unit.TextUnit,
    arcDepthPx: Float,
    tileSpacingPx: Float,
    stripWidthPxProvider: () -> Float,
    archContainerWidthPx: (() -> Float)?,
    collapseProgressProvider: (() -> Float)?,
    pulseScaleState: State<Float>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val isToday = status == WeekDayStatus.TODAY_READY || status == WeekDayStatus.TODAY_DONE
    val description = stringResource(status.accessibilityLabel(), stringResource(dayName))

    Column(
        modifier = modifier
            .graphicsLayer {
                if (arcDepthPx > 0f) {
                    val collapse = collapseProgressProvider?.invoke()?.coerceIn(0f, 1f) ?: 0f
                    val containerWidth = archContainerWidthPx?.invoke() ?: 0f
                    val stripWidth = stripWidthPxProvider()
                    val liftPx = if (containerWidth > 0f && stripWidth > 0f) {
                        val colWidth = (stripWidth - tileSpacingPx * DAY_GAP_COUNT) / DAY_SLOT_COUNT
                        val dx = (index - CENTER_DAY_INDEX) * (colWidth + tileSpacingPx)
                        val u = (dx / (containerWidth * 0.5f)).coerceIn(-1f, 1f)
                        -arcDepthPx * u * u
                    } else {
                        -arcDepthPx * FallbackArchLiftRatios[index]
                    }
                    translationY = liftPx * (1f - collapse)
                }
            }
            .clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        WeekDayTile(
            status = status,
            tileSize = tileSize,
            pulseScaleState = pulseScaleState,
        )
        Box(
            modifier = if (isToday) {
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.primarySoft)
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            } else {
                Modifier.padding(vertical = 1.dp)
            },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(shortLabel),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = dayLabelFontSize,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (isToday) palette.accentText else palette.textMuted,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WeekDayTile(
    status: WeekDayStatus,
    tileSize: Dp,
    pulseScaleState: State<Float>,
) {
    val palette = LocalAppPalette.current
    val cornerRadius = if (tileSize <= 30.dp) 10.dp else 11.5.dp
    val shape = RoundedCornerShape(cornerRadius)
    val haloShape = RoundedCornerShape(cornerRadius + 3.dp)
    val isToday = status == WeekDayStatus.TODAY_READY || status == WeekDayStatus.TODAY_DONE

    Box(
        modifier = Modifier
            .size(tileSize + 7.dp)
            .then(
                if (isToday) {
                    Modifier
                        .clip(haloShape)
                        .background(palette.primarySoft)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        when (status) {
            WeekDayStatus.COMPLETED,
            WeekDayStatus.TODAY_DONE,
            -> CompletedSquircleTile(tileSize = tileSize, shape = shape)

            WeekDayStatus.MISSED -> MissedSquircleTile(tileSize = tileSize, shape = shape)

            WeekDayStatus.TODAY_READY -> TodayReadySquircleTile(
                tileSize = tileSize,
                shape = shape,
                pulseScaleState = pulseScaleState,
            )

            WeekDayStatus.UPCOMING -> UpcomingSquircleTile(
                tileSize = tileSize,
                cornerRadius = cornerRadius,
                shape = shape,
            )
        }
    }
}

@Composable
private fun CompletedSquircleTile(
    tileSize: Dp,
    shape: RoundedCornerShape,
) {
    val palette = LocalAppPalette.current
    val checkPath = remember { Path() }

    Box(
        modifier = Modifier
            .size(tileSize)
            .clip(shape)
            .background(palette.primaryDeep)
            .padding(bottom = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(palette.primary),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(14.dp)) {
                checkPath.reset()
                checkPath.moveTo(size.width * 0.16f, size.height * 0.54f)
                checkPath.lineTo(size.width * 0.42f, size.height * 0.78f)
                checkPath.lineTo(size.width * 0.86f, size.height * 0.24f)
                drawPath(
                    path = checkPath,
                    color = Color.White,
                    style = Stroke(
                        width = 2.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}

@Composable
private fun MissedSquircleTile(
    tileSize: Dp,
    shape: RoundedCornerShape,
) {
    val palette = LocalAppPalette.current
    Box(
        modifier = Modifier
            .size(tileSize)
            .clip(shape)
            .background(palette.missedBg)
            .border(1.5.dp, palette.missedBorder, shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawLine(
                color = palette.missedInk,
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun TodayReadySquircleTile(
    tileSize: Dp,
    shape: RoundedCornerShape,
    pulseScaleState: State<Float>,
) {
    val palette = LocalAppPalette.current
    Box(
        modifier = Modifier
            .size(tileSize)
            .clip(shape)
            .background(palette.surface)
            .border(2.2.dp, palette.primary, shape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(8.5.dp)
                .graphicsLayer {
                    val s = pulseScaleState.value
                    scaleX = s
                    scaleY = s
                }
                .clip(CircleShape)
                .background(palette.primary),
        )
    }
}

@Composable
private fun UpcomingSquircleTile(
    tileSize: Dp,
    cornerRadius: Dp,
    shape: RoundedCornerShape,
) {
    val palette = LocalAppPalette.current
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f) }

    Box(
        modifier = Modifier
            .size(tileSize)
            .clip(shape)
            .background(palette.canvas)
            .drawBehind {
                val strokeWidth = 1.5.dp.toPx()
                val inset = strokeWidth * 0.5f
                val radiusPx = (cornerRadius.toPx() - inset).coerceAtLeast(0f)
                drawRoundRect(
                    color = palette.futureBorder,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - strokeWidth, size.height - strokeWidth),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = strokeWidth, pathEffect = dashEffect),
                )
            },
    )
}

private fun WeekDayStatus.accessibilityLabel(): StringResource = when (this) {
    WeekDayStatus.COMPLETED -> Res.string.weekday_completed
    WeekDayStatus.MISSED -> Res.string.weekday_missed
    WeekDayStatus.TODAY_READY -> Res.string.weekday_today_open
    WeekDayStatus.TODAY_DONE -> Res.string.weekday_today_completed
    WeekDayStatus.UPCOMING -> Res.string.weekday_upcoming
}

@Preview(widthDp = 360, heightDp = 160)
@Composable
private fun WeeklyActivityRowPreview() {
    val sampleStatuses = listOf(
        WeekDayStatus.COMPLETED,
        WeekDayStatus.MISSED,
        WeekDayStatus.COMPLETED,
        WeekDayStatus.COMPLETED,
        WeekDayStatus.TODAY_READY,
        WeekDayStatus.UPCOMING,
        WeekDayStatus.UPCOMING,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppTheme(darkTheme = false) {
            Surface(color = LocalAppPalette.current.canvas) {
                WeeklyActivityRow(
                    statuses = sampleStatuses,
                    arcDepth = 10.dp,
                    animateTodayPulse = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                )
            }
        }
        AppTheme(darkTheme = true) {
            Surface(color = LocalAppPalette.current.canvas) {
                WeeklyActivityRow(
                    statuses = sampleStatuses,
                    arcDepth = 0.dp,
                    animateTodayPulse = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                )
            }
        }
    }
}
