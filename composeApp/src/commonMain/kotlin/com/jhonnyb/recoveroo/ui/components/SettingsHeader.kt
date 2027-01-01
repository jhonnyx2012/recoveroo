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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.settings_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_title
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private const val HALF = 0.5f
private const val SUBTITLE_FADE_SPEED = 2.4f
private const val HAIRLINE_START_COLLAPSE = 0.72f
private const val HAIRLINE_FADE_RATE = 3.6f

@Suppress("LongParameterList")
internal enum class SettingsHeaderPreset(
    val expandedContent: Dp,
    val collapsedContent: Dp,
    val horizontalPadding: Dp,
    val titleFontSize: TextUnit,
    val subtitleFontSize: TextUnit,
    val collapsedTitleScale: Float,
    val expandedTopOffset: Dp,
) {
    COMPACT_LANDSCAPE(
        expandedContent = 80.dp,
        collapsedContent = 52.dp,
        horizontalPadding = 20.dp,
        titleFontSize = 22.sp,
        subtitleFontSize = 14.sp,
        collapsedTitleScale = 0.86f,
        expandedTopOffset = 10.dp,
    ),
    COMPACT_PHONE(
        expandedContent = 98.dp,
        collapsedContent = 58.dp,
        horizontalPadding = 18.dp,
        titleFontSize = 27.sp,
        subtitleFontSize = 14.5.sp,
        collapsedTitleScale = 0.82f,
        expandedTopOffset = 14.dp,
    ),
    MEDIUM_FOLDABLE(
        expandedContent = 104.dp,
        collapsedContent = 60.dp,
        horizontalPadding = 28.dp,
        titleFontSize = 28.sp,
        subtitleFontSize = 15.sp,
        collapsedTitleScale = 0.80f,
        expandedTopOffset = 16.dp,
    ),
    EXPANDED_TABLET(
        expandedContent = 112.dp,
        collapsedContent = 64.dp,
        horizontalPadding = 36.dp,
        titleFontSize = 32.sp,
        subtitleFontSize = 16.sp,
        collapsedTitleScale = 0.74f,
        expandedTopOffset = 18.dp,
    ),
}

@Immutable
internal data class SettingsHeaderMetrics(
    val topInset: Dp,
    val expandedHeight: Dp,
    val collapsedHeight: Dp,
    val collapseRange: Dp,
    val preset: SettingsHeaderPreset,
)

@Composable
internal fun rememberSettingsHeaderMetrics(): SettingsHeaderMetrics {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val safeTop = WindowInsets.safeDrawing
        .only(WindowInsetsSides.Top)
        .asPaddingValues()
        .calculateTopPadding()
    return remember(adaptiveLayout, safeTop) {
        val preset = when {
            adaptiveLayout.isCompactHeight -> SettingsHeaderPreset.COMPACT_LANDSCAPE
            adaptiveLayout.widthTier == WindowWidthTier.EXPANDED -> SettingsHeaderPreset.EXPANDED_TABLET
            adaptiveLayout.widthTier == WindowWidthTier.MEDIUM -> SettingsHeaderPreset.MEDIUM_FOLDABLE
            else -> SettingsHeaderPreset.COMPACT_PHONE
        }
        val expanded = safeTop + preset.expandedContent
        val collapsed = safeTop + preset.collapsedContent
        SettingsHeaderMetrics(
            topInset = safeTop,
            expandedHeight = expanded,
            collapsedHeight = collapsed,
            collapseRange = (expanded - collapsed).coerceAtLeast(1.dp),
            preset = preset,
        )
    }
}

@Composable
internal fun SettingsCollapsingHeader(
    metrics: SettingsHeaderMetrics,
    collapseProgressProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val preset = metrics.preset
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safeHorizontal = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()
    val startInsetPx = with(density) { safeHorizontal.calculateLeftPadding(layoutDirection).toPx() }
    val expandedPx = with(density) { metrics.expandedHeight.toPx() }
    val collapsedPx = with(density) { metrics.collapsedHeight.toPx() }
    val topInsetPx = with(density) { metrics.topInset.toPx() }
    val collapsedContentPx = with(density) { preset.collapsedContent.toPx() }
    val leftPx = startInsetPx + with(density) { preset.horizontalPadding.toPx() }
    val expandedTopPx = topInsetPx + with(density) { preset.expandedTopOffset.toPx() }
    val fallbackTitleHeightPx = with(density) {
        if (preset == SettingsHeaderPreset.COMPACT_LANDSCAPE) 26.dp.toPx() else 33.dp.toPx()
    }
    val measuredTitleHeightPx = remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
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
            drawRect(color = palette.canvas)
            val hairlineAlpha = ((collapse - HAIRLINE_START_COLLAPSE) * HAIRLINE_FADE_RATE).coerceIn(0f, 1f)
            if (hairlineAlpha > 0.01f) {
                val strokePx = 1.5.dp.toPx()
                drawLine(
                    color = palette.border.copy(alpha = hairlineAlpha),
                    start = Offset(0f, size.height - strokePx * HALF),
                    end = Offset(size.width, size.height - strokePx * HALF),
                    strokeWidth = strokePx,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = preset.horizontalPadding * 2)
                .graphicsLayer {
                    val collapse = collapseProgressProvider().coerceIn(0f, 1f)
                    val rawTitleH = if (measuredTitleHeightPx.floatValue > 0f) {
                        measuredTitleHeightPx.floatValue
                    } else {
                        fallbackTitleHeightPx
                    }
                    val collapsedTopPx = topInsetPx +
                        (collapsedContentPx - rawTitleH * preset.collapsedTitleScale) * HALF
                    translationX = leftPx
                    translationY = expandedTopPx + (collapsedTopPx - expandedTopPx) * collapse
                },
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = preset.titleFontSize,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .semantics { heading() }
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
                text = stringResource(Res.string.settings_subtitle),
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
}

@Preview(widthDp = 412, heightDp = 110)
@Composable
private fun SettingsCollapsingHeaderPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            SettingsCollapsingHeader(
                metrics = rememberSettingsHeaderMetrics(),
                collapseProgressProvider = { 0f },
            )
        }
    }
}
