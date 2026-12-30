package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routines_new_short_action
import com.jhonnyb.recoveroo.generated.resources.routines_new_wide_action
import com.jhonnyb.recoveroo.generated.resources.routines_subtitle
import com.jhonnyb.recoveroo.generated.resources.routines_title
import com.jhonnyb.recoveroo.ui.animation.PRACTICE_STRETCH_ROO_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.PRACTICE_STRETCH_ROO_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.animation.PracticeStudioBackdropSpec
import com.jhonnyb.recoveroo.ui.animation.PracticeStudioScratchPaths
import com.jhonnyb.recoveroo.ui.animation.PracticeWindowGeometry
import com.jhonnyb.recoveroo.ui.animation.drawPracticeStudioBackdrop
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.SkyTimeOfDay
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val HALF_FACTOR = 0.5f
private const val SUBTITLE_FADE_SPEED = 2.3f
private const val FLOOR_PROPS_FADE_SPEED = 2.2f
private const val ROO_VIEWPORT_CENTER_X = 96f
private const val ROO_VISIBLE_BODY_UNITS = 93f
private const val ROO_VISIBLE_CENTER_Y = 48.5f
private const val MIN_COLLAPSED_REL_SCALE = 0.20f
private const val MAX_COLLAPSED_REL_SCALE = 0.75f
private const val PLUS_ICON_START_FRACTION = 0.20f
private const val PLUS_ICON_END_FRACTION = 0.80f
private const val CREATE_DISC_ALPHA = 0.98f
private val CreatePillShape = RoundedCornerShape(999.dp)
private val MinimumTouchTargetHeight = 48.dp
private val CreatePillBottomLip = 2.5.dp

@Suppress("LongParameterList")
internal enum class PracticeHeaderPreset(
    val expandedContent: Dp,
    val collapsedContent: Dp,
    val archDepth: Dp,
    val horizontalPadding: Dp,
    val rooScale: Float,
    val titleFontSize: TextUnit,
    val subtitleFontSize: TextUnit,
    val collapsedTitleScale: Float,
    val expandedTopOffset: Dp,
    val windowWidth: Dp,
    val windowEndMargin: Dp,
    val windowTopOffset: Dp,
    val floorOffsetFromBottom: Dp,
    val floorBow: Dp,
    val isWideNewLabel: Boolean,
) {
    COMPACT_LANDSCAPE(
        expandedContent = 138.dp,
        collapsedContent = 52.dp,
        archDepth = 14.dp,
        horizontalPadding = 22.dp,
        rooScale = 0.72f,
        titleFontSize = 22.sp,
        subtitleFontSize = 14.sp,
        collapsedTitleScale = 0.88f,
        expandedTopOffset = 11.dp,
        windowWidth = 36.dp,
        windowEndMargin = 26.dp,
        windowTopOffset = 54.dp,
        floorOffsetFromBottom = 36.dp,
        floorBow = 8.dp,
        isWideNewLabel = false,
    ),
    COMPACT_PHONE(
        expandedContent = 244.dp,
        collapsedContent = 64.dp,
        archDepth = 22.dp,
        horizontalPadding = 20.dp,
        rooScale = 1.08f,
        titleFontSize = 27.sp,
        subtitleFontSize = 14.5.sp,
        collapsedTitleScale = 0.82f,
        expandedTopOffset = 15.dp,
        windowWidth = 46.dp,
        windowEndMargin = 22.dp,
        windowTopOffset = 66.dp,
        floorOffsetFromBottom = 56.dp,
        floorBow = 13.dp,
        isWideNewLabel = false,
    ),
    MEDIUM_FOLDABLE(
        expandedContent = 258.dp,
        collapsedContent = 64.dp,
        archDepth = 22.dp,
        horizontalPadding = 28.dp,
        rooScale = 1.20f,
        titleFontSize = 28.sp,
        subtitleFontSize = 15.5.sp,
        collapsedTitleScale = 0.82f,
        expandedTopOffset = 15.dp,
        windowWidth = 54.dp,
        windowEndMargin = 36.dp,
        windowTopOffset = 66.dp,
        floorOffsetFromBottom = 56.dp,
        floorBow = 13.dp,
        isWideNewLabel = true,
    ),
    EXPANDED_TABLET(
        expandedContent = 282.dp,
        collapsedContent = 64.dp,
        archDepth = 22.dp,
        horizontalPadding = 36.dp,
        rooScale = 1.44f,
        titleFontSize = 32.sp,
        subtitleFontSize = 17.sp,
        collapsedTitleScale = 0.74f,
        expandedTopOffset = 15.dp,
        windowWidth = 66.dp,
        windowEndMargin = 56.dp,
        windowTopOffset = 68.dp,
        floorOffsetFromBottom = 56.dp,
        floorBow = 13.dp,
        isWideNewLabel = true,
    ),
}

@Immutable
data class RoutinesPracticeHeaderMetrics(
    val topInset: Dp,
    val expandedSkyHeight: Dp,
    val collapsedSkyHeight: Dp,
    val maxArchDepth: Dp,
    val expandedTotalHeight: Dp,
    val collapseRange: Dp,
    val horizontalPadding: Dp,
    val rooScale: Float,
    val widthTier: WindowWidthTier,
    val isCompactLandscape: Boolean,
) {
    internal val preset: PracticeHeaderPreset
        get() = when {
            isCompactLandscape -> PracticeHeaderPreset.COMPACT_LANDSCAPE
            widthTier == WindowWidthTier.EXPANDED -> PracticeHeaderPreset.EXPANDED_TABLET
            widthTier == WindowWidthTier.MEDIUM -> PracticeHeaderPreset.MEDIUM_FOLDABLE
            else -> PracticeHeaderPreset.COMPACT_PHONE
        }
}

@Composable
fun rememberRoutinesPracticeHeaderMetrics(): RoutinesPracticeHeaderMetrics {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val safeTop = WindowInsets.safeDrawing
        .only(WindowInsetsSides.Top)
        .asPaddingValues()
        .calculateTopPadding()
    return remember(adaptiveLayout, safeTop) {
        computeRoutinesPracticeHeaderMetrics(adaptiveLayout = adaptiveLayout, topInset = safeTop)
    }
}

private fun computeRoutinesPracticeHeaderMetrics(
    adaptiveLayout: AdaptiveWindowLayout,
    topInset: Dp,
): RoutinesPracticeHeaderMetrics {
    val preset = when {
        adaptiveLayout.isCompactHeight -> PracticeHeaderPreset.COMPACT_LANDSCAPE
        adaptiveLayout.widthTier == WindowWidthTier.EXPANDED -> PracticeHeaderPreset.EXPANDED_TABLET
        adaptiveLayout.widthTier == WindowWidthTier.MEDIUM -> PracticeHeaderPreset.MEDIUM_FOLDABLE
        else -> PracticeHeaderPreset.COMPACT_PHONE
    }
    val expandedSky = topInset + preset.expandedContent
    val collapsedSky = topInset + preset.collapsedContent
    return RoutinesPracticeHeaderMetrics(
        topInset = topInset,
        expandedSkyHeight = expandedSky,
        collapsedSkyHeight = collapsedSky,
        maxArchDepth = preset.archDepth,
        expandedTotalHeight = expandedSky,
        collapseRange = (expandedSky - collapsedSky).coerceAtLeast(1.dp),
        horizontalPadding = preset.horizontalPadding,
        rooScale = preset.rooScale,
        widthTier = adaptiveLayout.widthTier,
        isCompactLandscape = adaptiveLayout.isCompactHeight,
    )
}

@Composable
fun RoutinesPracticeHeader(
    showCreateAction: Boolean,
    collapseProgressProvider: () -> Float,
    onCreateRoutine: () -> Unit,
    modifier: Modifier = Modifier,
    timeOfDay: SkyTimeOfDay = SkyTimeOfDay.AFTERNOON,
) {
    val metrics = rememberRoutinesPracticeHeaderMetrics()
    val palette = LocalAppPalette.current
    val studioPalette = remember(palette, timeOfDay) { palette.practiceStudio(timeOfDay) }
    val scratchPaths = remember { PracticeStudioScratchPaths() }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safeHorizontal = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()
    val startInsetDp = safeHorizontal.calculateLeftPadding(layoutDirection)
    val endInsetDp = safeHorizontal.calculateRightPadding(layoutDirection)
    val headerWidthPxState = remember { mutableFloatStateOf(0f) }

    val isInspection = LocalInspectionMode.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var isVisibleInWindow by remember { mutableStateOf(true) }
    val isHeaderActive = !isInspection &&
        lifecycleState.isAtLeast(Lifecycle.State.RESUMED) &&
        isVisibleInWindow

    val expandedSkyPx = with(density) { metrics.expandedSkyHeight.toPx() }
    val collapsedSkyPx = with(density) { metrics.collapsedSkyHeight.toPx() }
    val topInsetPx = with(density) { metrics.topInset.toPx() }
    val maxArchPx = with(density) { metrics.maxArchDepth.toPx() }
    val startInsetPx = with(density) { startInsetDp.toPx() }
    val endInsetPx = with(density) { endInsetDp.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { headerWidthPxState.floatValue = it.width.toFloat() }
            .onGloballyPositioned { coords -> isVisibleInWindow = !coords.boundsInWindow().isEmpty }
            .layout { measurable, constraints ->
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                val heightPx = (expandedSkyPx + (collapsedSkyPx - expandedSkyPx) * collapse)
                    .roundToInt()
                    .coerceAtLeast(collapsedSkyPx.roundToInt())
                val placeable = measurable.measure(constraints.copy(minHeight = heightPx, maxHeight = heightPx))
                layout(placeable.width, heightPx) { placeable.place(0, 0) }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val collapse = collapseProgressProvider().coerceIn(0f, 1f)
            val skyBottomY = expandedSkyPx + (collapsedSkyPx - expandedSkyPx) * collapse
            drawPracticeStudioBackdrop(
                studio = studioPalette,
                spec = PracticeStudioBackdropSpec(
                    borderColor = palette.border,
                    timeOfDay = timeOfDay,
                    skyBottomY = skyBottomY,
                    expandedSkyPx = expandedSkyPx,
                    archDepthPx = maxArchPx * (1f - collapse),
                    collapse = collapse,
                    windowGeometry = computePracticeWindowGeometry(
                        widthPx = size.width - endInsetPx,
                        expandedSkyPx = expandedSkyPx,
                        topInsetPx = topInsetPx,
                        preset = metrics.preset,
                        density = this,
                    ),
                ),
                paths = scratchPaths,
            )
        }

        RoutinesHeaderCompanionLayer(
            metrics = metrics,
            isHeaderActive = isHeaderActive,
            startInsetPx = startInsetPx,
            headerWidthProvider = { headerWidthPxState.floatValue },
            collapseProgressProvider = collapseProgressProvider,
        )

        RoutinesHeaderTitleBlock(
            metrics = metrics,
            startInsetPx = startInsetPx,
            collapseProgressProvider = collapseProgressProvider,
        )

        if (showCreateAction) {
            RoutinesHeaderCreateActionSlot(
                metrics = metrics,
                endInsetDp = endInsetDp,
                collapseProgressProvider = collapseProgressProvider,
                onCreateRoutine = onCreateRoutine,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

@Composable
private fun RoutinesHeaderCompanionLayer(
    metrics: RoutinesPracticeHeaderMetrics,
    isHeaderActive: Boolean,
    startInsetPx: Float,
    headerWidthProvider: () -> Float,
    collapseProgressProvider: () -> Float,
) {
    val density = LocalDensity.current
    val rooWidth = (PRACTICE_STRETCH_ROO_VIEWPORT_WIDTH * metrics.rooScale).dp
    val rooHeight = (PRACTICE_STRETCH_ROO_VIEWPORT_HEIGHT * metrics.rooScale).dp
    val rooHeightPx = with(density) { rooHeight.toPx() }
    val expandedSkyPx = with(density) { metrics.expandedSkyHeight.toPx() }
    val collapsedSkyPx = with(density) { metrics.collapsedSkyHeight.toPx() }
    val topInsetPx = with(density) { metrics.topInset.toPx() }
    val bottomMarginPx = with(density) { if (metrics.isCompactLandscape) 7.dp.toPx() else 12.dp.toPx() }
    val expandedRooTopPx = expandedSkyPx - rooHeightPx - bottomMarginPx

    val targetMiniBodyPx = with(density) { if (metrics.isCompactLandscape) 35.dp.toPx() else 43.dp.toPx() }
    val targetViewportScalePx = targetMiniBodyPx / ROO_VISIBLE_BODY_UNITS
    val unscaledPxPerUnit = rooHeightPx / PRACTICE_STRETCH_ROO_VIEWPORT_HEIGHT
    val collapsedRelScale = (targetViewportScalePx / unscaledPxPerUnit)
        .coerceIn(MIN_COLLAPSED_REL_SCALE, MAX_COLLAPSED_REL_SCALE)
    val miniSlotHalfWPx = with(density) { if (metrics.isCompactLandscape) 23.dp.toPx() else 28.dp.toPx() }
    val padXPx = with(density) { metrics.horizontalPadding.toPx() }
    val collapsedRooLeftPx = startInsetPx + padXPx + miniSlotHalfWPx - ROO_VIEWPORT_CENTER_X * targetViewportScalePx
    val collapsedBarCenterY = topInsetPx + (collapsedSkyPx - topInsetPx) * HALF_FACTOR + with(density) { 1.5.dp.toPx() }
    val collapsedRooTopPx = collapsedBarCenterY - ROO_VISIBLE_CENTER_Y * targetViewportScalePx

    CompanionFigure(
        pose = CompanionPose.PracticeStretch,
        animate = isHeaderActive,
        floorPropsAlphaProvider = {
            (1f - collapseProgressProvider().coerceIn(0f, 1f) * FLOOR_PROPS_FADE_SPEED).coerceIn(0f, 1f)
        },
        modifier = Modifier
            .wrapContentSize(align = Alignment.TopStart, unbounded = true)
            .size(width = rooWidth, height = rooHeight)
            .graphicsLayer {
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                transformOrigin = TransformOrigin(0f, 0f)
                val expandedLeftPx = computeExpandedRooLeftPx(
                    widthPx = headerWidthProvider(),
                    startInsetPx = startInsetPx,
                    preset = metrics.preset,
                    density = density,
                )
                val currentScale = 1f + (collapsedRelScale - 1f) * collapse
                scaleX = currentScale
                scaleY = currentScale
                translationX = expandedLeftPx + (collapsedRooLeftPx - expandedLeftPx) * collapse
                translationY = expandedRooTopPx + (collapsedRooTopPx - expandedRooTopPx) * collapse
            },
    )
}

@Composable
private fun RoutinesHeaderTitleBlock(
    metrics: RoutinesPracticeHeaderMetrics,
    startInsetPx: Float,
    collapseProgressProvider: () -> Float,
) {
    val palette = LocalAppPalette.current
    val preset = metrics.preset
    val density = LocalDensity.current
    val topInsetPx = with(density) { metrics.topInset.toPx() }
    val collapsedContentPx = with(density) { preset.collapsedContent.toPx() }
    val expandedLeftPx = startInsetPx + with(density) { preset.horizontalPadding.toPx() }
    val miniSlotWidthPx = with(density) { if (metrics.isCompactLandscape) 60.dp.toPx() else 72.dp.toPx() }
    val collapsedLeftPx = expandedLeftPx + miniSlotWidthPx
    val expandedTopPx = topInsetPx + with(density) { preset.expandedTopOffset.toPx() }
    val fallbackTitleHeightPx = with(density) { if (metrics.isCompactLandscape) 26.dp.toPx() else 33.dp.toPx() }
    val measuredTitleHeightPx = remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .padding(end = if (preset.isWideNewLabel) 176.dp else 124.dp)
            .graphicsLayer {
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                val rawTitleH = if (measuredTitleHeightPx.floatValue > 0f) {
                    measuredTitleHeightPx.floatValue
                } else {
                    fallbackTitleHeightPx
                }
                val collapsedTopPx = topInsetPx +
                    (collapsedContentPx - rawTitleH * preset.collapsedTitleScale) * HALF_FACTOR
                translationX = expandedLeftPx + (collapsedLeftPx - expandedLeftPx) * collapse
                translationY = expandedTopPx + (collapsedTopPx - expandedTopPx) * collapse
            },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(Res.string.routines_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = preset.titleFontSize,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
            ),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .onSizeChanged { measuredTitleHeightPx.floatValue = it.height.toFloat() }
                .graphicsLayer {
                    val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0f, 0f)
                    val currentScale = 1f + (preset.collapsedTitleScale - 1f) * collapse
                    scaleX = currentScale
                    scaleY = currentScale
                },
        )
        Text(
            text = stringResource(Res.string.routines_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = preset.subtitleFontSize,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer {
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                alpha = (1f - collapse * SUBTITLE_FADE_SPEED).coerceIn(0f, 1f)
            },
        )
    }
}

@Composable
private fun RoutinesHeaderCreateActionSlot(
    metrics: RoutinesPracticeHeaderMetrics,
    endInsetDp: Dp,
    collapseProgressProvider: () -> Float,
    onCreateRoutine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preset = metrics.preset
    val density = LocalDensity.current
    val pillHeight = if (metrics.isCompactLandscape) 36.dp else 40.dp
    val topInsetPx = with(density) { metrics.topInset.toPx() }
    val collapsedContentPx = with(density) { preset.collapsedContent.toPx() }
    val touchExtraTopPx = with(density) { ((MinimumTouchTargetHeight - pillHeight) * HALF_FACTOR).toPx() }
    val expandedBtnTopPx = topInsetPx + with(density) { preset.expandedTopOffset.toPx() } - touchExtraTopPx
    val collapsedBtnTopPx = topInsetPx +
        (collapsedContentPx - with(density) { MinimumTouchTargetHeight.toPx() }) * HALF_FACTOR
    val labelRes = if (preset.isWideNewLabel) {
        Res.string.routines_new_wide_action
    } else {
        Res.string.routines_new_short_action
    }

    RoutinesHeaderCreatePillButton(
        text = stringResource(labelRes),
        isCompactLandscape = metrics.isCompactLandscape,
        onClick = onCreateRoutine,
        modifier = modifier
            .padding(end = endInsetDp + preset.horizontalPadding)
            .graphicsLayer {
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                translationY = expandedBtnTopPx + (collapsedBtnTopPx - expandedBtnTopPx) * collapse
            },
    )
}

@Composable
private fun RoutinesHeaderCreatePillButton(
    text: String,
    isCompactLandscape: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val pillHeight = if (isCompactLandscape) 36.dp else 40.dp
    val discSize = if (isCompactLandscape) 22.dp else 24.dp
    val labelSize = if (isCompactLandscape) 14.sp else 14.5.sp
    val faceGradient = remember(palette.primaryBright, palette.primary) {
        Brush.verticalGradient(listOf(palette.primaryBright, palette.primary))
    }

    Box(
        modifier = modifier
            .height(MinimumTouchTargetHeight)
            .clip(CreatePillShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(pillHeight)
                .clip(CreatePillShape)
                .background(palette.primaryDeep)
                .padding(bottom = CreatePillBottomLip),
        ) {
            Row(
                modifier = Modifier
                    .height((pillHeight - CreatePillBottomLip).coerceAtLeast(1.dp))
                    .clip(CreatePillShape)
                    .background(faceGradient)
                    .padding(start = 7.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(discSize)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = CREATE_DISC_ALPHA)),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(12.dp)) {
                        val stroke = 2.1.dp.toPx()
                        val mid = size.width * HALF_FACTOR
                        drawLine(
                            palette.primary,
                            Offset(mid, size.height * PLUS_ICON_START_FRACTION),
                            Offset(mid, size.height * PLUS_ICON_END_FRACTION),
                            stroke,
                            StrokeCap.Round,
                        )
                        drawLine(
                            palette.primary,
                            Offset(size.width * PLUS_ICON_START_FRACTION, size.height * HALF_FACTOR),
                            Offset(size.width * PLUS_ICON_END_FRACTION, size.height * HALF_FACTOR),
                            stroke,
                            StrokeCap.Round,
                        )
                    }
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = labelSize,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.onPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun computePracticeWindowGeometry(
    widthPx: Float,
    expandedSkyPx: Float,
    topInsetPx: Float,
    preset: PracticeHeaderPreset,
    density: Density,
): PracticeWindowGeometry = with(density) {
    val floorTopY = expandedSkyPx - preset.floorOffsetFromBottom.toPx()
    val winWidth = preset.windowWidth.toPx()
    val defaultWinLeft = widthPx - preset.windowEndMargin.toPx() - winWidth
    val winLeft = if (preset == PracticeHeaderPreset.EXPANDED_TABLET) {
        min(defaultWinLeft, widthPx * HALF_FACTOR + 290.dp.toPx())
    } else {
        defaultWinLeft
    }
    val winTop = topInsetPx + preset.windowTopOffset.toPx()
    val isLandscape = preset == PracticeHeaderPreset.COMPACT_LANDSCAPE
    val minWinH = if (isLandscape) 44.dp.toPx() else 82.dp.toPx()
    val sillClearance = if (isLandscape) 8.dp.toPx() else 14.dp.toPx()
    PracticeWindowGeometry(
        leftPx = winLeft,
        topPx = winTop,
        widthPx = winWidth,
        heightPx = max(minWinH, floorTopY - winTop - sillClearance),
        floorTopYPx = floorTopY,
        floorBowPx = preset.floorBow.toPx(),
    )
}

private fun computeExpandedRooLeftPx(
    widthPx: Float,
    startInsetPx: Float,
    preset: PracticeHeaderPreset,
    density: Density,
): Float = with(density) {
    val usableWidth = (widthPx - startInsetPx).coerceAtLeast(1f)
    val rooCenterOffset = ROO_VIEWPORT_CENTER_X.dp.toPx() * preset.rooScale
    startInsetPx + when (preset) {
        PracticeHeaderPreset.COMPACT_LANDSCAPE -> {
            val windowClearLimit = usableWidth - preset.windowEndMargin.toPx() - preset.windowWidth.toPx() - 164.dp.toPx()
            val centered = usableWidth * HALF_FACTOR - rooCenterOffset
            min(max(248.dp.toPx(), centered), windowClearLimit).coerceAtLeast(16.dp.toPx())
        }

        PracticeHeaderPreset.COMPACT_PHONE -> {
            max(48.dp.toPx(), usableWidth * HALF_FACTOR - rooCenterOffset - 38.dp.toPx())
        }

        PracticeHeaderPreset.MEDIUM_FOLDABLE -> usableWidth * HALF_FACTOR - rooCenterOffset - 22.dp.toPx()
        PracticeHeaderPreset.EXPANDED_TABLET -> usableWidth * HALF_FACTOR - rooCenterOffset - 18.dp.toPx()
    }
}

@Preview(widthDp = 412, heightDp = 280)
@Composable
private fun RoutinesPracticeHeaderPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            RoutinesPracticeHeader(
                showCreateAction = true,
                collapseProgressProvider = { 0f },
                onCreateRoutine = {},
            )
        }
    }
}
