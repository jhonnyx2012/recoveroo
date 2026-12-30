package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.today_greeting
import com.jhonnyb.recoveroo.generated.resources.today_greeting_afternoon
import com.jhonnyb.recoveroo.generated.resources.today_greeting_evening
import com.jhonnyb.recoveroo.generated.resources.today_header_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_practitioner_reminder_title
import com.jhonnyb.recoveroo.generated.resources.today_streak_badge
import com.jhonnyb.recoveroo.generated.resources.today_streak_start
import com.jhonnyb.recoveroo.presentation.today.TimeOfDayGreeting
import com.jhonnyb.recoveroo.ui.animation.LivingSkyScratchPaths
import com.jhonnyb.recoveroo.ui.animation.drawLivingSkyDiorama
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.SkyTimeOfDay
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val SKY_DRIFT_CYCLE_MS = 220000
private const val ACTIVE_COLLAPSE_THRESHOLD = 0.96f
private const val SUBTITLE_FADE_END = 0.44f
private const val CUSHION_FADE_END = 0.42f
private const val STRIP_FADE_END = 0.55f
private const val TITLE_COLLAPSED_SCALE_PHONE = 0.80f
private const val TITLE_COLLAPSED_SCALE_TABLET = 0.74f
private const val MINI_ROO_VISIBLE_WIDTH_FACTOR = 0.68f
private const val STAR_POINTS = 5
private const val STAR_INNER_RATIO = 0.44f
private const val ZERO_STREAK_STAR_ALPHA = 0.65f
private const val FULL_CIRCLE_RAD = (PI * 2.0).toFloat()
private const val HALF_PI_RAD = (PI * 0.5).toFloat()

@Immutable
data class TodayDioramaHeaderData(
    val greeting: TimeOfDayGreeting,
    val streakDayCount: Int,
    val hasWeeklyStrip: Boolean,
)

@Immutable
data class TodayDioramaMetrics(
    val topInset: Dp,
    val expandedSkyHeight: Dp,
    val collapsedSkyHeight: Dp,
    val maxArchDepth: Dp,
    val weeklyStripOverhang: Dp,
    val expandedTotalHeight: Dp,
    val collapseRange: Dp,
    val isCompactLandscape: Boolean,
    val isTablet: Boolean,
    val isExpandedTablet: Boolean,
)

@Composable
fun rememberTodayDioramaMetrics(hasWeeklyStrip: Boolean): TodayDioramaMetrics {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val safeTop = WindowInsets.safeDrawing
        .only(WindowInsetsSides.Top)
        .asPaddingValues()
        .calculateTopPadding()
    return remember(adaptiveLayout, hasWeeklyStrip, safeTop) {
        computeTodayDioramaMetrics(
            adaptiveLayout = adaptiveLayout,
            hasWeeklyStrip = hasWeeklyStrip,
            topInset = safeTop,
        )
    }
}

private fun computeTodayDioramaMetrics(
    adaptiveLayout: AdaptiveWindowLayout,
    hasWeeklyStrip: Boolean,
    topInset: Dp,
): TodayDioramaMetrics {
    val isCompactLandscape = adaptiveLayout.isCompactHeight
    val isTablet = !isCompactLandscape && adaptiveLayout.widthTier != WindowWidthTier.COMPACT
    val isExpandedTablet = !isCompactLandscape && adaptiveLayout.widthTier == WindowWidthTier.EXPANDED
    val expandedContent = when {
        isCompactLandscape && hasWeeklyStrip -> 148.dp
        isCompactLandscape -> 122.dp
        isTablet -> 276.dp
        else -> 256.dp
    }
    val collapsedContent = if (isCompactLandscape) 48.dp else 64.dp
    val maxArchDepth = if (isCompactLandscape) 14.dp else 22.dp
    val overhang = if (hasWeeklyStrip) {
        when {
            isCompactLandscape -> 40.dp
            isTablet -> 56.dp
            else -> 48.dp
        }
    } else {
        0.dp
    }
    val expandedSky = topInset + expandedContent
    val collapsedSky = topInset + collapsedContent
    return TodayDioramaMetrics(
        topInset = topInset,
        expandedSkyHeight = expandedSky,
        collapsedSkyHeight = collapsedSky,
        maxArchDepth = maxArchDepth,
        weeklyStripOverhang = overhang,
        expandedTotalHeight = expandedSky + overhang,
        collapseRange = (expandedSky - collapsedSky).coerceAtLeast(1.dp),
        isCompactLandscape = isCompactLandscape,
        isTablet = isTablet,
        isExpandedTablet = isExpandedTablet,
    )
}

@Composable
fun TodayDioramaHeader(
    data: TodayDioramaHeaderData,
    collapseProgressProvider: () -> Float,
    onOpenSafetyNotice: () -> Unit,
    modifier: Modifier = Modifier,
    weeklyStripContent: (@Composable (archContainerWidthPx: () -> Float) -> Unit)? = null,
) {
    val metrics = rememberTodayDioramaMetrics(hasWeeklyStrip = data.hasWeeklyStrip)
    val palette = LocalAppPalette.current
    val timeOfDay = data.greeting.toSkyTimeOfDay()
    val skyPalette = remember(palette, timeOfDay) { palette.livingSky(timeOfDay) }
    val scratchPaths = remember { LivingSkyScratchPaths() }
    val density = LocalDensity.current
    val headerWidthPxState = remember { mutableFloatStateOf(0f) }

    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isHeaderActive by remember(lifecycleState, collapseProgressProvider) {
        derivedStateOf {
            lifecycleState.isAtLeast(Lifecycle.State.RESUMED) &&
                collapseProgressProvider() < ACTIVE_COLLAPSE_THRESHOLD
        }
    }
    val driftProgressState = rememberSkyDriftProgress(active = isHeaderActive)

    val expandedSkyPx = with(density) { metrics.expandedSkyHeight.toPx() }
    val collapsedSkyPx = with(density) { metrics.collapsedSkyHeight.toPx() }
    val maxArchPx = with(density) { metrics.maxArchDepth.toPx() }
    val overhangPx = with(density) { metrics.weeklyStripOverhang.toPx() }
    val topInsetPx = with(density) { metrics.topInset.toPx() }

    val rooWidth = when {
        metrics.isCompactLandscape -> 136.dp
        metrics.isExpandedTablet -> 260.dp
        metrics.isTablet -> 212.dp
        else -> 194.dp
    }
    val rooHeight = when {
        metrics.isCompactLandscape -> 79.dp
        metrics.isExpandedTablet -> 152.dp
        metrics.isTablet -> 124.dp
        else -> 113.dp
    }
    val rooWidthPx = with(density) { rooWidth.toPx() }
    val rooHeightPx = with(density) { rooHeight.toPx() }
    val targetMiniHeightPx = with(density) {
        if (metrics.isCompactLandscape) 38.dp.toPx() else 46.dp.toPx()
    }
    val miniRooScale = (targetMiniHeightPx / rooHeightPx).coerceIn(0.22f, 0.56f)

    val baseOffsetFromArch = when {
        !data.hasWeeklyStrip && metrics.isCompactLandscape -> 20.dp
        !data.hasWeeklyStrip -> 34.dp
        metrics.isCompactLandscape -> 46.dp
        metrics.isTablet -> 64.dp
        else -> 60.dp
    }
    val expandedRooBottomY = expandedSkyPx - with(density) { baseOffsetFromArch.toPx() }
    val collapsedRooBottomY = collapsedSkyPx - with(density) {
        if (metrics.isCompactLandscape) 3.dp.toPx() else 4.dp.toPx()
    }
    val miniRooVisibleWidthPx = rooWidthPx * miniRooScale * MINI_ROO_VISIBLE_WIDTH_FACTOR
    val miniRooStartX = with(density) { 18.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { headerWidthPxState.floatValue = it.width.toFloat() }
            .layout { measurable, constraints ->
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                val skyPx = lerpHeaderFloat(expandedSkyPx, collapsedSkyPx, collapse)
                val extraPx = if (data.hasWeeklyStrip) {
                    overhangPx * (1f - collapse / STRIP_FADE_END).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val totalHeightPx = (skyPx + extraPx).roundToInt().coerceAtLeast(collapsedSkyPx.roundToInt())
                val placeable = measurable.measure(
                    constraints.copy(minHeight = totalHeightPx, maxHeight = totalHeightPx),
                )
                layout(placeable.width, totalHeightPx) {
                    placeable.place(0, 0)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val collapse = collapseProgressProvider().coerceIn(0f, 1f)
            val skyBottomY = lerpHeaderFloat(expandedSkyPx, collapsedSkyPx, collapse)
            val archPx = maxArchPx * (1f - collapse)
            drawLivingSkyDiorama(
                sky = skyPalette,
                timeOfDay = timeOfDay,
                skyBottomY = skyBottomY,
                archDepthPx = archPx,
                collapse = collapse,
                driftProgress = driftProgressState.value,
                paths = scratchPaths,
            )
        }

        DioramaGreetingHud(
            greeting = data.greeting,
            skyText = skyPalette.skyText,
            skySubtitle = skyPalette.skySubtitle,
            metrics = metrics,
            miniRooEndX = miniRooStartX + miniRooVisibleWidthPx + with(density) { 12.dp.toPx() },
            collapseProgressProvider = collapseProgressProvider,
        )

        val safetyExpandedY = topInsetPx + with(density) {
            if (metrics.isCompactLandscape) 2.dp.toPx() else 10.dp.toPx()
        }
        val safetyCollapsedY = topInsetPx + (collapsedSkyPx - topInsetPx - with(density) { 48.dp.toPx() }) * 0.5f
        RecoverooSafetyInfoButton(
            onClick = onOpenSafetyNotice,
            contentDescription = stringResource(Res.string.today_practitioner_reminder_title),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
                .padding(end = if (metrics.isTablet) 16.dp else 10.dp)
                .graphicsLayer {
                    val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                    translationY = lerpHeaderFloat(safetyExpandedY, safetyCollapsedY, collapse)
                },
        )

        DioramaRooBasePlatform(
            streakDayCount = data.streakDayCount,
            showStreakCushion = data.hasWeeklyStrip,
            isCompactLandscape = metrics.isCompactLandscape,
            isTablet = metrics.isTablet,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                    alpha = (1f - collapse / CUSHION_FADE_END).coerceIn(0f, 1f)
                    translationY = expandedRooBottomY - 1.dp.toPx() - collapse * 16.dp.toPx()
                    val s = lerpHeaderFloat(1f, 0.88f, collapse)
                    scaleX = s
                    scaleY = s
                },
        )

        CompanionFigure(
            pose = CompanionPose.DioramaHero,
            animate = isHeaderActive,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .wrapContentSize(align = Alignment.TopCenter, unbounded = true)
                .size(width = rooWidth, height = rooHeight)
                .graphicsLayer {
                    val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    val currentScale = lerpHeaderFloat(1f, miniRooScale, collapse)
                    scaleX = currentScale
                    scaleY = currentScale
                    val expandedTopY = expandedRooBottomY - rooHeightPx
                    val collapsedTopY = collapsedRooBottomY - rooHeightPx
                    translationY = lerpHeaderFloat(expandedTopY, collapsedTopY, collapse)
                    val parentWidth = headerWidthPxState.floatValue
                    if (parentWidth > 0f) {
                        val collapsedCenterX = miniRooStartX + miniRooVisibleWidthPx * 0.5f
                        val expandedCenterX = parentWidth * 0.5f
                        translationX = lerpHeaderFloat(0f, collapsedCenterX - expandedCenterX, collapse)
                    }
                },
        )

        if (weeklyStripContent != null && data.hasWeeklyStrip) {
            val stripHalfTilePx = with(density) {
                when {
                    metrics.isCompactLandscape -> 18.5.dp.toPx()
                    metrics.isTablet -> 24.5.dp.toPx()
                    else -> 21.dp.toPx()
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .graphicsLayer {
                        val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                        val skyBottomY = lerpHeaderFloat(expandedSkyPx, collapsedSkyPx, collapse)
                        alpha = (1f - collapse / STRIP_FADE_END).coerceIn(0f, 1f)
                        translationY = skyBottomY - stripHalfTilePx
                        val s = lerpHeaderFloat(1f, 0.92f, collapse)
                        scaleX = s
                        scaleY = s
                    },
                contentAlignment = Alignment.TopCenter,
            ) {
                weeklyStripContent { headerWidthPxState.floatValue }
            }
        }
    }
}

@Composable
private fun DioramaGreetingHud(
    greeting: TimeOfDayGreeting,
    skyText: Color,
    skySubtitle: Color,
    metrics: TodayDioramaMetrics,
    miniRooEndX: Float,
    collapseProgressProvider: () -> Float,
) {
    val density = LocalDensity.current
    val greetingRes = when (greeting) {
        TimeOfDayGreeting.MORNING -> Res.string.today_greeting
        TimeOfDayGreeting.AFTERNOON -> Res.string.today_greeting_afternoon
        TimeOfDayGreeting.EVENING -> Res.string.today_greeting_evening
    }
    val topInsetPx = with(density) { metrics.topInset.toPx() }
    val collapsedContentPx = with(density) { (metrics.collapsedSkyHeight - metrics.topInset).toPx() }
    val expandedX = with(density) { if (metrics.isTablet) 28.dp.toPx() else 20.dp.toPx() }
    val expandedY = topInsetPx + with(density) {
        if (metrics.isCompactLandscape) 8.dp.toPx() else 14.dp.toPx()
    }
    val titleFontSize = when {
        metrics.isCompactLandscape -> 22.sp
        metrics.isExpandedTablet -> 32.sp
        metrics.isTablet -> 28.sp
        else -> 27.sp
    }
    val subtitleFontSize = when {
        metrics.isCompactLandscape -> 15.sp
        metrics.isExpandedTablet -> 18.sp
        else -> 16.sp
    }
    val titleCollapsedScale = if (metrics.isTablet) {
        TITLE_COLLAPSED_SCALE_TABLET
    } else {
        TITLE_COLLAPSED_SCALE_PHONE
    }
    val fallbackTitleHeightPx = with(density) {
        when {
            metrics.isCompactLandscape -> 28.dp.toPx()
            metrics.isExpandedTablet -> 40.dp.toPx()
            metrics.isTablet -> 35.dp.toPx()
            else -> 34.dp.toPx()
        }
    }
    val measuredTitleHeightPx = remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .padding(end = 68.dp)
            .graphicsLayer {
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                val titleHeight = if (measuredTitleHeightPx.floatValue > 0f) {
                    measuredTitleHeightPx.floatValue
                } else {
                    fallbackTitleHeightPx
                }
                val collapsedY = topInsetPx + (collapsedContentPx - titleHeight) * 0.5f
                translationX = lerpHeaderFloat(expandedX, miniRooEndX, collapse)
                translationY = lerpHeaderFloat(expandedY, collapsedY, collapse)
            },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(greetingRes),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = titleFontSize,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.4).sp,
            ),
            color = skyText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .onSizeChanged { measuredTitleHeightPx.floatValue = it.height.toFloat() }
                .graphicsLayer {
                    val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    val s = lerpHeaderFloat(1f, titleCollapsedScale, collapse)
                    scaleX = s
                    scaleY = s
                },
        )
        Text(
            text = stringResource(Res.string.today_header_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = subtitleFontSize,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = skySubtitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer {
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                alpha = (1f - collapse / SUBTITLE_FADE_END).coerceIn(0f, 1f)
            },
        )
    }
}

@Composable
private fun DioramaRooBasePlatform(
    streakDayCount: Int,
    showStreakCushion: Boolean,
    isCompactLandscape: Boolean,
    isTablet: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    if (showStreakCushion) {
        val pillShape = RoundedCornerShape(999.dp)
        val starPath = remember { Path() }
        val label = if (streakDayCount > 0) {
            stringResource(Res.string.today_streak_badge, streakDayCount)
        } else {
            stringResource(Res.string.today_streak_start)
        }
        val starColor = if (streakDayCount > 0) {
            palette.gold
        } else {
            palette.gold.copy(alpha = ZERO_STREAK_STAR_ALPHA)
        }
        val labelFontSize = when {
            isCompactLandscape -> 13.sp
            isTablet -> 15.sp
            else -> 14.sp
        }
        Row(
            modifier = modifier
                .clip(pillShape)
                .background(palette.cushionBg)
                .border(1.5.dp, palette.cushionBorder, pillShape)
                .padding(
                    horizontal = if (isCompactLandscape) 12.dp else 15.dp,
                    vertical = if (isCompactLandscape) 4.5.dp else 6.5.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Canvas(modifier = Modifier.size(if (isCompactLandscape) 12.dp else 14.dp)) {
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
                drawPath(path = starPath, color = starColor, style = Fill)
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.cushionText,
                maxLines = 1,
            )
        }
    } else {
        Box(
            modifier = modifier
                .width(if (isCompactLandscape) 96.dp else 124.dp)
                .height(if (isCompactLandscape) 9.dp else 11.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(palette.matFill),
        )
    }
}

@Composable
private fun rememberSkyDriftProgress(active: Boolean): State<Float> {
    if (!active) {
        return remember { mutableFloatStateOf(0f) }
    }
    val transition = rememberInfiniteTransition(label = "living-sky-drift")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SKY_DRIFT_CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "living-sky-drift-progress",
    )
}

internal fun TimeOfDayGreeting.toSkyTimeOfDay(): SkyTimeOfDay = when (this) {
    TimeOfDayGreeting.MORNING -> SkyTimeOfDay.MORNING
    TimeOfDayGreeting.AFTERNOON -> SkyTimeOfDay.AFTERNOON
    TimeOfDayGreeting.EVENING -> SkyTimeOfDay.EVENING
}

private fun lerpHeaderFloat(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction

@Preview(widthDp = 412, heightDp = 310)
@Composable
private fun TodayDioramaHeaderPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            Surface(color = LocalAppPalette.current.canvas) {
                TodayDioramaHeader(
                    data = TodayDioramaHeaderData(
                        greeting = TimeOfDayGreeting.AFTERNOON,
                        streakDayCount = 4,
                        hasWeeklyStrip = true,
                    ),
                    collapseProgressProvider = { 0f },
                    onOpenSafetyNotice = {},
                    weeklyStripContent = { archContainerWidthPx ->
                        WeeklyActivityRow(
                            statuses = listOf(
                                WeekDayStatus.COMPLETED,
                                WeekDayStatus.MISSED,
                                WeekDayStatus.COMPLETED,
                                WeekDayStatus.COMPLETED,
                                WeekDayStatus.TODAY_READY,
                                WeekDayStatus.UPCOMING,
                                WeekDayStatus.UPCOMING,
                            ),
                            arcDepth = 22.dp,
                            archContainerWidthPx = archContainerWidthPx,
                            animateTodayPulse = false,
                        )
                    },
                )
            }
        }
    }
}
