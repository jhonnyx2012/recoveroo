package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppBottomNavigationBar(
    selectedDestination: TopLevelDestination,
    onSelectDestination: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
    pageOffsetProvider: (() -> Float)? = null,
) {
    val palette = LocalAppPalette.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.surface,
        tonalElevation = 0.dp,
    ) {
        Column {
            NavigationTopBorder(borderColor = palette.border)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                NavigationTabRow(
                    selectedDestination = selectedDestination,
                    onSelectDestination = onSelectDestination,
                    pageOffsetProvider = pageOffsetProvider,
                    modifier = Modifier.widthIn(max = CompactFormMaxContentWidth),
                )
            }
        }
    }
}

@Composable
private fun NavigationTopBorder(borderColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(borderColor),
    )
}

private val BottomBarTabSpacing = 8.dp
private val ActivePillCornerRadius = 14.dp
private const val TAB_CONTENT_COLOR_DURATION_MS = 220

@Composable
private fun NavigationTabRow(
    selectedDestination: TopLevelDestination,
    onSelectDestination: (TopLevelDestination) -> Unit,
    pageOffsetProvider: (() -> Float)?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val tabCount = TopLevelDestination.entries.size
    val animatedSelectedIndex = animateFloatAsState(
        targetValue = selectedDestination.ordinal.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "BottomBarIndicatorOffset",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .drawBehind {
                if (tabCount <= 0) return@drawBehind
                val spacingPx = BottomBarTabSpacing.toPx()
                val pillWidth = (size.width - spacingPx * (tabCount - 1)) / tabCount
                val rawIndex = pageOffsetProvider?.invoke() ?: animatedSelectedIndex.value
                val visualIndex = if (layoutDirection == LayoutDirection.Rtl) {
                    (tabCount - 1) - rawIndex
                } else {
                    rawIndex
                }
                val pillLeft = visualIndex * (pillWidth + spacingPx)
                val cornerRadiusPx = ActivePillCornerRadius.toPx()
                drawRoundRect(
                    color = palette.primary,
                    topLeft = Offset(x = pillLeft, y = 0f),
                    size = Size(width = pillWidth, height = size.height),
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                )
            },
        horizontalArrangement = Arrangement.spacedBy(BottomBarTabSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationTabItemPill(
                destination = destination,
                isSelected = destination == selectedDestination,
                pageOffsetProvider = pageOffsetProvider,
                onSelect = { onSelectDestination(destination) },
            )
        }
    }
}

@Composable
private fun RowScope.NavigationTabItemPill(
    destination: TopLevelDestination,
    isSelected: Boolean,
    pageOffsetProvider: (() -> Float)?,
    onSelect: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val animatedFallbackColor by animateColorAsState(
        targetValue = if (isSelected) palette.onPrimary else palette.textMuted,
        animationSpec = tween(durationMillis = TAB_CONTENT_COLOR_DURATION_MS),
        label = "BottomBarTabContentColor",
    )
    val contentColor = if (pageOffsetProvider != null) {
        val overlapFraction = (1f - abs(pageOffsetProvider() - destination.ordinal)).coerceIn(0f, 1f)
        lerp(palette.textMuted, palette.onPrimary, overlapFraction)
    } else {
        animatedFallbackColor
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(ActivePillCornerRadius))
            .clickable(onClick = onSelect)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DestinationVectorIcon(
            destination = destination,
            tint = contentColor,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = stringResource(destination.labelResource),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private val RoutineRowVerticalFractions = floatArrayOf(0.27f, 0.50f, 0.73f)
private val GearToothDirections = listOf(
    1.0f to 0.0f,
    0.5f to 0.8660254f,
    -0.5f to 0.8660254f,
    -1.0f to 0.0f,
    -0.5f to -0.8660254f,
    0.5f to -0.8660254f,
)

@Composable
internal fun DestinationVectorIcon(
    destination: TopLevelDestination,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val houseOutlinePath = remember { Path() }

    Canvas(modifier = modifier) {
        val iconWidth = size.width
        val iconHeight = size.height
        val strokeWidth = iconWidth * 0.095f
        val iconStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (destination) {
            TopLevelDestination.TODAY -> {
                houseOutlinePath.reset()
                houseOutlinePath.apply {
                    moveTo(iconWidth * 0.18f, iconHeight * 0.46f)
                    lineTo(iconWidth * 0.50f, iconHeight * 0.18f)
                    lineTo(iconWidth * 0.82f, iconHeight * 0.46f)
                    lineTo(iconWidth * 0.82f, iconHeight * 0.84f)
                    lineTo(iconWidth * 0.18f, iconHeight * 0.84f)
                    close()
                }
                drawPath(houseOutlinePath, color = tint, style = iconStroke)
                drawLine(tint, Offset(iconWidth * 0.42f, iconHeight * 0.84f), Offset(iconWidth * 0.42f, iconHeight * 0.60f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(iconWidth * 0.58f, iconHeight * 0.84f), Offset(iconWidth * 0.58f, iconHeight * 0.60f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(iconWidth * 0.42f, iconHeight * 0.60f), Offset(iconWidth * 0.58f, iconHeight * 0.60f), strokeWidth, StrokeCap.Round)
            }

            TopLevelDestination.ROUTINES -> {
                RoutineRowVerticalFractions.forEach { rowCenterY ->
                    drawCircle(color = tint, radius = iconWidth * 0.055f, center = Offset(iconWidth * 0.22f, iconHeight * rowCenterY))
                    drawLine(tint, Offset(iconWidth * 0.38f, iconHeight * rowCenterY), Offset(iconWidth * 0.82f, iconHeight * rowCenterY), strokeWidth, StrokeCap.Round)
                }
            }

            TopLevelDestination.PROGRESS -> {
                val barWidth = iconWidth * 0.16f
                drawRoundRect(tint, Offset(iconWidth * 0.18f, iconHeight * 0.54f), Size(barWidth, iconHeight * 0.30f), CornerRadius(3f, 3f), style = iconStroke)
                drawRoundRect(tint, Offset(iconWidth * 0.42f, iconHeight * 0.36f), Size(barWidth, iconHeight * 0.48f), CornerRadius(3f, 3f), style = iconStroke)
                drawRoundRect(tint, Offset(iconWidth * 0.66f, iconHeight * 0.20f), Size(barWidth, iconHeight * 0.64f), CornerRadius(3f, 3f), style = iconStroke)
            }

            TopLevelDestination.SETTINGS -> {
                val centerX = iconWidth * 0.50f
                val centerY = iconHeight * 0.50f
                val outerRadius = iconWidth * 0.27f
                val innerRadius = iconWidth * 0.12f
                val toothStartRadius = iconWidth * 0.28f
                val toothEndRadius = iconWidth * 0.39f
                drawCircle(
                    color = tint,
                    radius = outerRadius,
                    center = Offset(centerX, centerY),
                    style = iconStroke,
                )
                drawCircle(
                    color = tint,
                    radius = innerRadius,
                    center = Offset(centerX, centerY),
                    style = iconStroke,
                )
                GearToothDirections.forEach { (directionX, directionY) ->
                    drawLine(
                        color = tint,
                        start = Offset(
                            x = centerX + directionX * toothStartRadius,
                            y = centerY + directionY * toothStartRadius,
                        ),
                        end = Offset(
                            x = centerX + directionX * toothEndRadius,
                            y = centerY + directionY * toothEndRadius,
                        ),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun AppBottomNavigationBarPreview() {
    AppTheme {
        AppBottomNavigationBar(
            selectedDestination = TopLevelDestination.TODAY,
            onSelectDestination = {},
        )
    }
}
