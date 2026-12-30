package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

private val RailActivePillCornerRadius = 17.dp
private const val RAIL_CONTENT_COLOR_DURATION_MS = 220

@Composable
fun AppNavigationRail(
    selectedDestination: TopLevelDestination,
    onSelectDestination: (TopLevelDestination) -> Unit,
    railWidth: Dp = 76.dp,
    modifier: Modifier = Modifier,
    pageOffsetProvider: (() -> Float)? = null,
) {
    val palette = LocalAppPalette.current
    val isCompactHeight = LocalAdaptiveWindowLayout.current.isCompactHeight
    val itemSpacing = if (isCompactHeight) 4.dp else 6.dp
    val tabCount = TopLevelDestination.entries.size
    val animatedSelectedIndex = animateFloatAsState(
        targetValue = selectedDestination.ordinal.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "NavigationRailIndicatorOffset",
    )

    Surface(
        modifier = modifier.fillMaxHeight(),
        color = palette.surface,
        tonalElevation = 0.dp,
    ) {
        Row(modifier = Modifier.fillMaxHeight()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Start + WindowInsetsSides.Vertical,
                        ),
                    )
                    .width(railWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = if (isCompactHeight) 5.dp else 6.dp,
                        vertical = if (isCompactHeight) 12.dp else 18.dp,
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            if (tabCount <= 0) return@drawBehind
                            val spacingPx = itemSpacing.toPx()
                            val pillHeight = (size.height - spacingPx * (tabCount - 1)) / tabCount
                            val currentIndex = pageOffsetProvider?.invoke() ?: animatedSelectedIndex.value
                            val pillTop = currentIndex * (pillHeight + spacingPx)
                            val cornerRadiusPx = RailActivePillCornerRadius.toPx()
                            drawRoundRect(
                                color = palette.primarySoft,
                                topLeft = Offset(x = 0f, y = pillTop),
                                size = Size(width = size.width, height = pillHeight),
                                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(itemSpacing),
                ) {
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationRailItemPill(
                            destination = destination,
                            isSelected = destination == selectedDestination,
                            isCompactHeight = isCompactHeight,
                            pageOffsetProvider = pageOffsetProvider,
                            onSelect = { onSelectDestination(destination) },
                        )
                    }
                }
            }
            NavigationRailEndBorder(borderColor = palette.plaqueEdge)
        }
    }
}

@Composable
private fun NavigationRailItemPill(
    destination: TopLevelDestination,
    isSelected: Boolean,
    isCompactHeight: Boolean,
    pageOffsetProvider: (() -> Float)?,
    onSelect: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val animatedFallbackColor by animateColorAsState(
        targetValue = if (isSelected) palette.accentText else palette.textMuted,
        animationSpec = tween(durationMillis = RAIL_CONTENT_COLOR_DURATION_MS),
        label = "NavigationRailTabContentColor",
    )
    val contentColor = if (pageOffsetProvider != null) {
        val overlapFraction = (1f - abs(pageOffsetProvider() - destination.ordinal)).coerceIn(0f, 1f)
        lerp(palette.textMuted, palette.accentText, overlapFraction)
    } else {
        animatedFallbackColor
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RailActivePillCornerRadius))
            .clickable(onClick = onSelect)
            .padding(
                vertical = if (isCompactHeight) 7.dp else 9.dp,
                horizontal = 3.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        DestinationVectorIcon(
            destination = destination,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = stringResource(destination.labelResource),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (isCompactHeight) 10.sp else 11.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NavigationRailEndBorder(borderColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(2.dp)
            .background(borderColor),
    )
}

@Preview(widthDp = 100, heightDp = 640)
@Composable
private fun AppNavigationRailPreview() {
    AppTheme {
        AppNavigationRail(
            selectedDestination = TopLevelDestination.TODAY,
            onSelectDestination = {},
        )
    }
}
