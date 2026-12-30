package com.jhonnyb.recoveroo.ui.theme

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
enum class WindowWidthTier {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

@Immutable
enum class WindowHeightTier {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

/**
 * Shared Compose Multiplatform window-size metrics that drive adaptive navigation chrome and
 * responsive multi-column / two-pane screen layouts across phones, foldables, Android tablets,
 * and iPad Split View / Slide Over / Stage Manager — with zero platform-specific UI code.
 */
@Immutable
data class AdaptiveWindowLayout(
    val windowWidth: Dp,
    val windowHeight: Dp,
    val widthTier: WindowWidthTier,
    val heightTier: WindowHeightTier,
) {
    val useNavigationRail: Boolean
        get() = widthTier != WindowWidthTier.COMPACT

    val isExpandedWidth: Boolean
        get() = widthTier == WindowWidthTier.EXPANDED

    val isMultiColumnSupported: Boolean
        get() = widthTier != WindowWidthTier.COMPACT

    val useTwoPaneLayout: Boolean
        get() = widthTier == WindowWidthTier.EXPANDED

    val useHorizontalHeroLayout: Boolean
        get() = windowWidth >= HORIZONTAL_HERO_BREAKPOINT_DP

    val cardGridColumns: Int
        get() = if (isMultiColumnSupported) 2 else 1

    val routineCardColumns: Int
        get() = if (isExpandedWidth) 2 else 1

    val routineListMaxWidth: Dp
        get() = when (widthTier) {
            WindowWidthTier.COMPACT -> 640.dp
            WindowWidthTier.MEDIUM -> 680.dp
            WindowWidthTier.EXPANDED -> contentMaxWidth
        }

    val horizontalScreenPadding: Dp
        get() = when (widthTier) {
            WindowWidthTier.COMPACT -> 20.dp
            WindowWidthTier.MEDIUM -> 28.dp
            WindowWidthTier.EXPANDED -> 36.dp
        }

    val verticalScreenPadding: Dp
        get() = when (widthTier) {
            WindowWidthTier.COMPACT -> 16.dp
            WindowWidthTier.MEDIUM -> 20.dp
            WindowWidthTier.EXPANDED -> 24.dp
        }

    val contentMaxWidth: Dp
        get() = when (widthTier) {
            WindowWidthTier.COMPACT -> 640.dp
            WindowWidthTier.MEDIUM -> 880.dp
            WindowWidthTier.EXPANDED -> 1120.dp
        }

    val modalSheetMaxWidth: Dp
        get() = if (useNavigationRail) {
            (windowWidth * MODAL_SHEET_WIDTH_FRACTION).coerceIn(
                minimumValue = MODAL_SHEET_MIN_WIDTH_DP,
                maximumValue = MODAL_SHEET_MAX_WIDTH_DP,
            )
        } else {
            MODAL_SHEET_MIN_WIDTH_DP
        }

    val modalSheetHeightFraction: Float
        get() = if (useTwoPaneLayout) 0.90f else 0.92f

    val isCompactHeight: Boolean
        get() = heightTier == WindowHeightTier.COMPACT

    val navigationRailWidth: Dp
        get() = if (isCompactHeight) 72.dp else 76.dp

    val availableContentWidth: Dp
        get() = if (useNavigationRail) windowWidth - navigationRailWidth else windowWidth

    val contentPaneSupportsTwoColumns: Boolean
        get() = availableContentWidth >= TWO_COLUMN_PANE_MIN_WIDTH_DP

    val typographyScale: Float
        get() = when (widthTier) {
            WindowWidthTier.COMPACT -> 1.0f
            WindowWidthTier.MEDIUM -> 1.04f
            WindowWidthTier.EXPANDED -> 1.08f
        }

    companion object {
        val MEDIUM_WIDTH_BREAKPOINT_DP: Dp = 600.dp
        val EXPANDED_WIDTH_BREAKPOINT_DP: Dp = 840.dp
        val MEDIUM_HEIGHT_BREAKPOINT_DP: Dp = 480.dp
        val EXPANDED_HEIGHT_BREAKPOINT_DP: Dp = 900.dp
        val HORIZONTAL_HERO_BREAKPOINT_DP: Dp = 720.dp
        val TWO_COLUMN_PANE_MIN_WIDTH_DP: Dp = 680.dp
        const val MODAL_SHEET_WIDTH_FRACTION: Float = 0.88f
        val MODAL_SHEET_MIN_WIDTH_DP: Dp = 640.dp
        val MODAL_SHEET_MAX_WIDTH_DP: Dp = 1200.dp

        val CompactDefault: AdaptiveWindowLayout = fromSize(
            width = 402.dp,
            height = 874.dp,
        )

        fun fromSize(
            width: Dp,
            height: Dp,
        ): AdaptiveWindowLayout {
            val widthTier = when {
                width >= EXPANDED_WIDTH_BREAKPOINT_DP -> WindowWidthTier.EXPANDED
                width >= MEDIUM_WIDTH_BREAKPOINT_DP -> WindowWidthTier.MEDIUM
                else -> WindowWidthTier.COMPACT
            }
            val heightTier = when {
                height >= EXPANDED_HEIGHT_BREAKPOINT_DP -> WindowHeightTier.EXPANDED
                height >= MEDIUM_HEIGHT_BREAKPOINT_DP -> WindowHeightTier.MEDIUM
                else -> WindowHeightTier.COMPACT
            }
            return AdaptiveWindowLayout(
                windowWidth = width,
                windowHeight = height,
                widthTier = widthTier,
                heightTier = heightTier,
            )
        }
    }
}

val LocalAdaptiveWindowLayout = staticCompositionLocalOf { AdaptiveWindowLayout.CompactDefault }

@Composable
fun ProvideAdaptiveWindowLayout(
    modifier: Modifier = Modifier.fillMaxSize(),
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier) {
        val adaptiveLayout = remember(maxWidth, maxHeight) {
            AdaptiveWindowLayout.fromSize(width = maxWidth, height = maxHeight)
        }
        val scaledTypography = appTypography(scale = adaptiveLayout.typographyScale)
        CompositionLocalProvider(LocalAdaptiveWindowLayout provides adaptiveLayout) {
            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme,
                typography = scaledTypography,
                shapes = MaterialTheme.shapes,
                content = content,
            )
        }
    }
}
