package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.progress_header_subtitle
import com.jhonnyb.recoveroo.generated.resources.progress_title
import com.jhonnyb.recoveroo.ui.animation.PROGRESS_FLEX_ROO_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.PROGRESS_FLEX_ROO_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppColorTheme
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max
import kotlin.math.roundToInt

private const val HALF = 0.5f
private const val ACTIVE_COLLAPSE_THRESHOLD = 0.96f
private const val SUBTITLE_FADE_SPEED = 2.4f
private const val DETAIL_FADE_SPEED = 1.45f
private const val HAIRLINE_START_COLLAPSE = 0.75f
private const val HAIRLINE_FADE_RATE = 4f
private const val MIN_COLLAPSED_REL_SCALE = 0.20f
private const val MAX_COLLAPSED_REL_SCALE = 0.75f

@Immutable
private data class ProgressCourtyardPalette(
    val top: Color,
    val bottom: Color,
    val accent: Color,
    val accentDeep: Color,
    val light: Color,
)

private class ProgressCourtyardScratchPaths {
    val archClip = Path()
    val ground = Path()
    val ribbon = Path()
    val leftLeaf = Path()
    val rightLeaf = Path()
}

@Suppress("LongParameterList")
internal enum class ProgressHeaderPreset(
    val expandedContent: Dp,
    val collapsedContent: Dp,
    val archDepth: Dp,
    val curveClearance: Dp,
    val horizontalPadding: Dp,
    val rooScale: Float,
    val titleFontSize: TextUnit,
    val subtitleFontSize: TextUnit,
    val collapsedTitleScale: Float,
    val expandedTopOffset: Dp,
    val rooBottomMargin: Dp,
) {
    COMPACT_LANDSCAPE(
        expandedContent = 126.dp,
        collapsedContent = 52.dp,
        archDepth = 14.dp,
        curveClearance = 16.dp,
        horizontalPadding = 20.dp,
        rooScale = 0.78f,
        titleFontSize = 22.sp,
        subtitleFontSize = 14.sp,
        collapsedTitleScale = 0.86f,
        expandedTopOffset = 10.dp,
        rooBottomMargin = 8.dp,
    ),
    COMPACT_PHONE(
        expandedContent = 216.dp,
        collapsedContent = 64.dp,
        archDepth = 20.dp,
        curveClearance = 20.dp,
        horizontalPadding = 18.dp,
        rooScale = 1.20f,
        titleFontSize = 27.sp,
        subtitleFontSize = 14.5.sp,
        collapsedTitleScale = 0.82f,
        expandedTopOffset = 15.dp,
        rooBottomMargin = 14.dp,
    ),
    MEDIUM_FOLDABLE(
        expandedContent = 226.dp,
        collapsedContent = 64.dp,
        archDepth = 20.dp,
        curveClearance = 22.dp,
        horizontalPadding = 28.dp,
        rooScale = 1.32f,
        titleFontSize = 28.sp,
        subtitleFontSize = 15.5.sp,
        collapsedTitleScale = 0.80f,
        expandedTopOffset = 15.dp,
        rooBottomMargin = 14.dp,
    ),
    EXPANDED_TABLET(
        expandedContent = 238.dp,
        collapsedContent = 64.dp,
        archDepth = 20.dp,
        curveClearance = 24.dp,
        horizontalPadding = 36.dp,
        rooScale = 1.48f,
        titleFontSize = 32.sp,
        subtitleFontSize = 17.sp,
        collapsedTitleScale = 0.74f,
        expandedTopOffset = 15.dp,
        rooBottomMargin = 14.dp,
    ),
}

@Immutable
data class ProgressHeaderMetrics(
    val topInset: Dp,
    val expandedHeight: Dp,
    val collapsedHeight: Dp,
    val maxArchDepth: Dp,
    val curveClearance: Dp,
    val collapseRange: Dp,
    val horizontalPadding: Dp,
    val rooScale: Float,
    val widthTier: WindowWidthTier,
    val isCompactLandscape: Boolean,
) {
    internal val preset: ProgressHeaderPreset
        get() = when {
            isCompactLandscape -> ProgressHeaderPreset.COMPACT_LANDSCAPE
            widthTier == WindowWidthTier.EXPANDED -> ProgressHeaderPreset.EXPANDED_TABLET
            widthTier == WindowWidthTier.MEDIUM -> ProgressHeaderPreset.MEDIUM_FOLDABLE
            else -> ProgressHeaderPreset.COMPACT_PHONE
        }
}

@Composable
fun rememberProgressHeaderMetrics(): ProgressHeaderMetrics {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val safeTop = WindowInsets.safeDrawing
        .only(WindowInsetsSides.Top)
        .asPaddingValues()
        .calculateTopPadding()
    return remember(adaptiveLayout, safeTop) {
        computeProgressHeaderMetrics(adaptiveLayout = adaptiveLayout, topInset = safeTop)
    }
}

private fun computeProgressHeaderMetrics(
    adaptiveLayout: AdaptiveWindowLayout,
    topInset: Dp,
): ProgressHeaderMetrics {
    val preset = when {
        adaptiveLayout.isCompactHeight -> ProgressHeaderPreset.COMPACT_LANDSCAPE
        adaptiveLayout.widthTier == WindowWidthTier.EXPANDED -> ProgressHeaderPreset.EXPANDED_TABLET
        adaptiveLayout.widthTier == WindowWidthTier.MEDIUM -> ProgressHeaderPreset.MEDIUM_FOLDABLE
        else -> ProgressHeaderPreset.COMPACT_PHONE
    }
    val expanded = topInset + preset.expandedContent
    val collapsed = topInset + preset.collapsedContent
    return ProgressHeaderMetrics(
        topInset = topInset,
        expandedHeight = expanded,
        collapsedHeight = collapsed,
        maxArchDepth = preset.archDepth,
        curveClearance = preset.curveClearance,
        collapseRange = (expanded - collapsed).coerceAtLeast(1.dp),
        horizontalPadding = preset.horizontalPadding,
        rooScale = preset.rooScale,
        widthTier = adaptiveLayout.widthTier,
        isCompactLandscape = adaptiveLayout.isCompactHeight,
    )
}

@Composable
fun ProgressCourtyardHeader(
    collapseProgressProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val metrics = rememberProgressHeaderMetrics()
    val palette = LocalAppPalette.current
    val courtyardPalette = remember(palette.colorTheme, palette.isDark) {
        courtyardPaletteFor(palette)
    }
    val scratchPaths = remember { ProgressCourtyardScratchPaths() }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safeHorizontal = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()
    val startInsetPx = with(density) { safeHorizontal.calculateLeftPadding(layoutDirection).toPx() }
    val headerWidthPxState = remember { mutableFloatStateOf(0f) }

    val isInspection = LocalInspectionMode.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var isVisibleInWindow by remember { mutableStateOf(true) }
    val isHeaderActive by remember(lifecycleState, isVisibleInWindow, isInspection, collapseProgressProvider) {
        derivedStateOf {
            !isInspection &&
                lifecycleState.isAtLeast(Lifecycle.State.RESUMED) &&
                isVisibleInWindow &&
                collapseProgressProvider() < ACTIVE_COLLAPSE_THRESHOLD
        }
    }

    val expandedPx = with(density) { metrics.expandedHeight.toPx() }
    val collapsedPx = with(density) { metrics.collapsedHeight.toPx() }
    val maxArchPx = with(density) { metrics.maxArchDepth.toPx() }
    val backgroundBrush = remember(courtyardPalette, expandedPx) {
        Brush.verticalGradient(
            colors = listOf(courtyardPalette.top, courtyardPalette.bottom),
            startY = 0f,
            endY = expandedPx.coerceAtLeast(1f),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { headerWidthPxState.floatValue = it.width.toFloat() }
            .onGloballyPositioned { coords -> isVisibleInWindow = !coords.boundsInWindow().isEmpty }
            .layout { measurable, constraints ->
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                val heightPx = (expandedPx + (collapsedPx - expandedPx) * collapse)
                    .roundToInt()
                    .coerceAtLeast(collapsedPx.roundToInt())
                val placeable = measurable.measure(constraints.copy(minHeight = heightPx, maxHeight = heightPx))
                layout(placeable.width, heightPx) { placeable.place(0, 0) }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val collapse = collapseProgressProvider().coerceIn(0f, 1f)
            val currentHeightPx = expandedPx + (collapsedPx - expandedPx) * collapse
            drawCourtyardBackdrop(
                courtyard = courtyardPalette,
                backgroundBrush = backgroundBrush,
                borderColor = palette.border,
                heightPx = currentHeightPx,
                archDepthPx = maxArchPx * (1f - collapse),
                collapse = collapse,
                isCompactLandscape = metrics.isCompactLandscape,
                paths = scratchPaths,
            )
        }

        ProgressHeaderCompanionLayer(
            metrics = metrics,
            isHeaderActive = isHeaderActive,
            startInsetPx = startInsetPx,
            headerWidthProvider = { headerWidthPxState.floatValue },
            collapseProgressProvider = collapseProgressProvider,
        )

        ProgressHeaderTitleBlock(
            metrics = metrics,
            startInsetPx = startInsetPx,
            collapseProgressProvider = collapseProgressProvider,
        )
    }
}

@Composable
private fun ProgressHeaderCompanionLayer(
    metrics: ProgressHeaderMetrics,
    isHeaderActive: Boolean,
    startInsetPx: Float,
    headerWidthProvider: () -> Float,
    collapseProgressProvider: () -> Float,
) {
    val density = LocalDensity.current
    val rooWidth = (PROGRESS_FLEX_ROO_VIEWPORT_WIDTH * metrics.rooScale).dp
    val rooHeight = (PROGRESS_FLEX_ROO_VIEWPORT_HEIGHT * metrics.rooScale).dp
    val rooWidthPx = with(density) { rooWidth.toPx() }
    val rooHeightPx = with(density) { rooHeight.toPx() }
    val expandedPx = with(density) { metrics.expandedHeight.toPx() }
    val collapsedPx = with(density) { metrics.collapsedHeight.toPx() }
    val topInsetPx = with(density) { metrics.topInset.toPx() }
    val bottomMarginPx = with(density) { metrics.preset.rooBottomMargin.toPx() }
    val expandedTopPx = expandedPx - rooHeightPx - bottomMarginPx

    val targetMiniHeightPx = with(density) { if (metrics.isCompactLandscape) 38.dp.toPx() else 46.dp.toPx() }
    val collapsedRelScale = (targetMiniHeightPx / rooHeightPx).coerceIn(MIN_COLLAPSED_REL_SCALE, MAX_COLLAPSED_REL_SCALE)
    val padXPx = with(density) { metrics.horizontalPadding.toPx() }
    val collapsedLeftPx = startInsetPx + padXPx - with(density) { 10.dp.toPx() }
    val collapsedBarCenterY = topInsetPx + (collapsedPx - topInsetPx) * HALF + with(density) { 1.dp.toPx() }
    val collapsedTopPx = collapsedBarCenterY - (rooHeightPx * collapsedRelScale) * HALF
    val minLandscapeLeftPx = with(density) { 210.dp.toPx() }

    CompanionFigure(
        pose = CompanionPose.ProgressFlex,
        animate = isHeaderActive,
        modifier = Modifier
            .wrapContentSize(align = Alignment.TopStart, unbounded = true)
            .size(width = rooWidth, height = rooHeight)
            .graphicsLayer {
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                transformOrigin = TransformOrigin(0f, 0f)
                val usableWidth = (headerWidthProvider() - startInsetPx).coerceAtLeast(1f)
                val centeredLeft = startInsetPx + usableWidth * HALF - rooWidthPx * HALF
                val expandedLeftPx = if (metrics.isCompactLandscape) {
                    max(startInsetPx + minLandscapeLeftPx, centeredLeft)
                } else {
                    centeredLeft
                }
                val currentScale = 1f + (collapsedRelScale - 1f) * collapse
                scaleX = currentScale
                scaleY = currentScale
                translationX = expandedLeftPx + (collapsedLeftPx - expandedLeftPx) * collapse
                translationY = expandedTopPx + (collapsedTopPx - expandedTopPx) * collapse
            },
    )
}

@Composable
private fun ProgressHeaderTitleBlock(
    metrics: ProgressHeaderMetrics,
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
            .padding(end = 24.dp)
            .graphicsLayer {
                val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                val rawTitleH = if (measuredTitleHeightPx.floatValue > 0f) {
                    measuredTitleHeightPx.floatValue
                } else {
                    fallbackTitleHeightPx
                }
                val collapsedTopPx = topInsetPx +
                    (collapsedContentPx - rawTitleH * preset.collapsedTitleScale) * HALF
                translationX = expandedLeftPx + (collapsedLeftPx - expandedLeftPx) * collapse
                translationY = expandedTopPx + (collapsedTopPx - expandedTopPx) * collapse
            },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(Res.string.progress_title),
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
            text = stringResource(Res.string.progress_header_subtitle),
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

@Suppress("MagicNumber")
private fun DrawScope.drawCourtyardBackdrop(
    courtyard: ProgressCourtyardPalette,
    backgroundBrush: Brush,
    borderColor: Color,
    heightPx: Float,
    archDepthPx: Float,
    collapse: Float,
    isCompactLandscape: Boolean,
    paths: ProgressCourtyardScratchPaths,
) {
    val w = size.width
    val h = heightPx
    if (w <= 0f || h <= 0f) return

    val archY = h - archDepthPx
    paths.archClip.reset()
    paths.archClip.moveTo(0f, 0f)
    paths.archClip.lineTo(w, 0f)
    paths.archClip.lineTo(w, archY)
    paths.archClip.quadraticTo(w * HALF, h + archDepthPx, 0f, archY)
    paths.archClip.close()

    val detailAlpha = (1f - collapse * DETAIL_FADE_SPEED).coerceIn(0f, 1f)
    val cx = w * HALF
    val horizonY = if (isCompactLandscape) h * 0.46f else h * 0.52f

    clipPath(path = paths.archClip) {
        drawRect(brush = backgroundBrush, size = Size(w, h))

        if (detailAlpha > 0.01f) {
            val haloRx = if (isCompactLandscape) 76.dp.toPx() else 114.dp.toPx()
            val haloRy = if (isCompactLandscape) 52.dp.toPx() else 80.dp.toPx()
            drawOval(
                color = courtyard.light.copy(alpha = 0.34f * detailAlpha),
                topLeft = Offset(cx - haloRx, h * 0.60f - haloRy),
                size = Size(haloRx * 2f, haloRy * 2f),
            )

            paths.ground.reset()
            paths.ground.moveTo(0f, horizonY + 18.dp.toPx())
            paths.ground.quadraticTo(cx, horizonY, w, horizonY + 18.dp.toPx())
            paths.ground.lineTo(w, h)
            paths.ground.lineTo(0f, h)
            paths.ground.close()
            drawPath(paths.ground, color = courtyard.accent.copy(alpha = 0.72f * detailAlpha), style = Fill)

            val topHalf = 26.dp.toPx()
            val midHalf = 38.dp.toPx()
            val lowerHalf = 92.dp.toPx()
            val bottomHalf = 134.dp.toPx()
            val extraBottom = h + 6.dp.toPx()
            paths.ribbon.reset()
            paths.ribbon.moveTo(cx - topHalf, horizonY + 8.dp.toPx())
            paths.ribbon.cubicTo(cx - midHalf, h * 0.68f, cx - lowerHalf, h * 0.80f, cx - bottomHalf, extraBottom)
            paths.ribbon.lineTo(cx + bottomHalf, extraBottom)
            paths.ribbon.cubicTo(cx + lowerHalf, h * 0.80f, cx + midHalf, h * 0.68f, cx + topHalf, horizonY + 8.dp.toPx())
            paths.ribbon.close()
            drawPath(paths.ribbon, color = courtyard.light.copy(alpha = 0.58f * detailAlpha), style = Fill)

            val leafColor = courtyard.accentDeep.copy(alpha = 0.55f * detailAlpha)
            paths.leftLeaf.reset()
            paths.leftLeaf.moveTo(-8.dp.toPx(), h)
            paths.leftLeaf.cubicTo(4.dp.toPx(), h - 46.dp.toPx(), 34.dp.toPx(), h - 54.dp.toPx(), 52.dp.toPx(), h - 22.dp.toPx())
            paths.leftLeaf.cubicTo(30.dp.toPx(), h - 14.dp.toPx(), 10.dp.toPx(), h - 6.dp.toPx(), -8.dp.toPx(), h)
            paths.leftLeaf.close()
            drawPath(paths.leftLeaf, color = leafColor, style = Fill)

            paths.rightLeaf.reset()
            paths.rightLeaf.moveTo(w + 8.dp.toPx(), h)
            paths.rightLeaf.cubicTo(w - 6.dp.toPx(), h - 48.dp.toPx(), w - 38.dp.toPx(), h - 56.dp.toPx(), w - 56.dp.toPx(), h - 20.dp.toPx())
            paths.rightLeaf.cubicTo(w - 32.dp.toPx(), h - 12.dp.toPx(), w - 10.dp.toPx(), h - 4.dp.toPx(), w + 8.dp.toPx(), h)
            paths.rightLeaf.close()
            drawPath(paths.rightLeaf, color = leafColor, style = Fill)
        }
    }

    val hairlineAlpha = ((collapse - HAIRLINE_START_COLLAPSE) * HAIRLINE_FADE_RATE).coerceIn(0f, 1f)
    if (hairlineAlpha > 0.01f) {
        drawLine(
            color = borderColor.copy(alpha = hairlineAlpha),
            start = Offset(0f, h - 1.dp.toPx()),
            end = Offset(w, h - 1.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
        )
    }
}

@Suppress("MagicNumber")
private fun courtyardPaletteFor(palette: AppPalette): ProgressCourtyardPalette = when (palette.colorTheme) {
    AppColorTheme.MEADOW -> if (palette.isDark) {
        ProgressCourtyardPalette(Color(0xFF24363A), Color(0xFF2D4347), Color(0xFF1E2E32), Color(0xFF375458), Color(0xFF3A595D))
    } else {
        ProgressCourtyardPalette(Color(0xFFD1EBDD), Color(0xFFE5F4EC), Color(0xFFBBE0CD), Color(0xFFA3D2BA), Color(0xFFF3FAF6))
    }

    AppColorTheme.TERRACOTTA -> if (palette.isDark) {
        ProgressCourtyardPalette(Color(0xFF3B3137), Color(0xFF483B41), Color(0xFF30282D), Color(0xFF5D484C), Color(0xFF634C50))
    } else {
        ProgressCourtyardPalette(Color(0xFFF4DBCD), Color(0xFFFBF0E9), Color(0xFFEBC7B4), Color(0xFFDFB19A), Color(0xFFFDF8F4))
    }

    AppColorTheme.COASTAL -> if (palette.isDark) {
        ProgressCourtyardPalette(Color(0xFF243643), Color(0xFF2E4454), Color(0xFF1E2D39), Color(0xFF3B586D), Color(0xFF416178))
    } else {
        ProgressCourtyardPalette(Color(0xFFCCE5F3), Color(0xFFE4F2FA), Color(0xFFB5D7EA), Color(0xFF9AC6DF), Color(0xFFF4FAFD))
    }

    AppColorTheme.LAVENDER -> if (palette.isDark) {
        ProgressCourtyardPalette(Color(0xFF323248), Color(0xFF3E3E58), Color(0xFF29293C), Color(0xFF504E72), Color(0xFF58567D))
    } else {
        ProgressCourtyardPalette(Color(0xFFDFDBF4), Color(0xFFEFEBF9), Color(0xFFCDC6EA), Color(0xFFB8AFDF), Color(0xFFF8F7FD))
    }
}

@Preview(widthDp = 412, heightDp = 240)
@Composable
private fun ProgressCourtyardHeaderPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProgressCourtyardHeader(collapseProgressProvider = { 0f })
        }
    }
}
