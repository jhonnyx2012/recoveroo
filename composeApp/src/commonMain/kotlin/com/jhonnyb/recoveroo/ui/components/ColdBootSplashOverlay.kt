package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.app_name
import com.jhonnyb.recoveroo.generated.resources.splash_slogan
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppColorTheme
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.sin

private const val ENTRANCE_DURATION_MS = 480
private const val BREATHING_CYCLE_DURATION_MS = 1_300
private const val BREATHING_DOT_COUNT = 3
private const val BREATHING_PHASE_STEP_RADIANS = 1.05f
private const val HALF = 0.5f

/**
 * Process-scoped cold-boot gate so the branded splash overlay displays only on a cold start
 * and never replays on warm resume, rotation, or activity recreation.
 */
internal object ColdBootSplashTracker {
    private var hasCompletedInProcess: Boolean = false

    fun shouldShowColdBootSplash(): Boolean = !hasCompletedInProcess

    fun markCompleted() {
        hasCompletedInProcess = true
    }

    internal fun resetForTesting() {
        hasCompletedInProcess = false
    }
}

@Immutable
private data class SplashBackdropPalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val horizonBack: Color,
    val horizonBackAlpha: Float,
    val horizonFront: Color,
    val titleColor: Color,
    val sloganColor: Color,
    val dotColor: Color,
)

@Immutable
private data class SplashLayoutSpec(
    val isLandscapeCompact: Boolean,
    val rooSize: Dp,
    val titleFontSize: TextUnit,
    val sloganFontSize: TextUnit,
    val horizonHeight: Dp,
    val bottomContentInset: Dp,
    val contentSpacing: Dp,
)

private class SplashHorizonPaths {
    val backHill = Path()
    val frontHill = Path()
}

@Composable
fun ColdBootSplashOverlay(
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val splashPalette = remember(palette.colorTheme, palette.isDark) {
        splashBackdropFor(palette)
    }
    val layoutSpec = remember(adaptiveLayout) {
        resolveSplashLayoutSpec(adaptiveLayout)
    }
    val backgroundBrush = remember(splashPalette) {
        Brush.verticalGradient(
            colors = listOf(splashPalette.backgroundTop, splashPalette.backgroundBottom),
        )
    }

    val isInspection = LocalInspectionMode.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isAnimationActive = !isInspection && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    val entranceProgress = remember { Animatable(if (isInspection) 1f else 0f) }
    LaunchedEffect(isInspection) {
        if (!isInspection) {
            entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = ENTRANCE_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = backgroundBrush),
    ) {
        SplashHorizonBackdrop(
            splashPalette = splashPalette,
            horizonHeight = layoutSpec.horizonHeight,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(
                    start = if (layoutSpec.isLandscapeCompact) 36.dp else 32.dp,
                    end = if (layoutSpec.isLandscapeCompact) 36.dp else 32.dp,
                    top = 20.dp,
                    bottom = layoutSpec.bottomContentInset,
                ),
            contentAlignment = Alignment.Center,
        ) {
            SplashBrandContent(
                layoutSpec = layoutSpec,
                splashPalette = splashPalette,
                entranceProgressProvider = { entranceProgress.value },
                animateDots = isAnimationActive,
            )
        }
    }
}

@Suppress("MagicNumber")
@Composable
private fun SplashHorizonBackdrop(
    splashPalette: SplashBackdropPalette,
    horizonHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val paths = remember { SplashHorizonPaths() }
    Canvas(modifier = modifier.height(horizonHeight)) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        paths.backHill.reset()
        paths.backHill.moveTo(0f, h * 0.34f)
        paths.backHill.quadraticTo(w * HALF, h * 0.03f, w, h * 0.34f)
        paths.backHill.lineTo(w, h)
        paths.backHill.lineTo(0f, h)
        paths.backHill.close()
        drawPath(
            path = paths.backHill,
            color = splashPalette.horizonBack.copy(alpha = splashPalette.horizonBackAlpha),
            style = Fill,
        )

        paths.frontHill.reset()
        paths.frontHill.moveTo(0f, h * 0.47f)
        paths.frontHill.quadraticTo(w * HALF, h * 0.17f, w, h * 0.47f)
        paths.frontHill.lineTo(w, h)
        paths.frontHill.lineTo(0f, h)
        paths.frontHill.close()
        drawPath(
            path = paths.frontHill,
            color = splashPalette.horizonFront,
            style = Fill,
        )
    }
}

@Composable
private fun SplashBrandContent(
    layoutSpec: SplashLayoutSpec,
    splashPalette: SplashBackdropPalette,
    entranceProgressProvider: () -> Float,
    animateDots: Boolean,
) {
    val riseOffsetPx = with(LocalDensity.current) { 14.dp.toPx() }
    val heroModifier = Modifier.graphicsLayer {
        val progress = entranceProgressProvider()
        alpha = progress
        translationY = (1f - progress) * riseOffsetPx
        val scale = 0.96f + 0.04f * progress
        scaleX = scale
        scaleY = scale
    }
    val textModifier = Modifier.graphicsLayer {
        val progress = entranceProgressProvider()
        alpha = progress
        translationY = (1f - progress) * (riseOffsetPx * 0.72f)
    }

    if (layoutSpec.isLandscapeCompact) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(layoutSpec.contentSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompanionFigure(
                pose = CompanionPose.Welcome,
                modifier = heroModifier.size(layoutSpec.rooSize),
            )
            SplashWordmarkBlock(
                layoutSpec = layoutSpec,
                splashPalette = splashPalette,
                horizontalAlignment = Alignment.Start,
                textAlign = TextAlign.Start,
                animateDots = animateDots,
                modifier = textModifier,
            )
        }
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layoutSpec.contentSpacing),
        ) {
            CompanionFigure(
                pose = CompanionPose.Welcome,
                modifier = heroModifier.size(layoutSpec.rooSize),
            )
            SplashWordmarkBlock(
                layoutSpec = layoutSpec,
                splashPalette = splashPalette,
                horizontalAlignment = Alignment.CenterHorizontally,
                textAlign = TextAlign.Center,
                animateDots = animateDots,
                modifier = textModifier,
            )
        }
    }
}

@Composable
private fun SplashWordmarkBlock(
    layoutSpec: SplashLayoutSpec,
    splashPalette: SplashBackdropPalette,
    horizontalAlignment: Alignment.Horizontal,
    textAlign: TextAlign,
    animateDots: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = layoutSpec.titleFontSize,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.6).sp,
            ),
            color = splashPalette.titleColor,
            textAlign = textAlign,
        )
        Text(
            text = stringResource(Res.string.splash_slogan),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = layoutSpec.sloganFontSize,
                fontWeight = FontWeight.Bold,
            ),
            color = splashPalette.sloganColor,
            textAlign = textAlign,
        )
        SplashBreathingDots(
            color = splashPalette.dotColor,
            animate = animateDots,
            modifier = Modifier.padding(top = if (layoutSpec.isLandscapeCompact) 6.dp else 12.dp),
        )
    }
}

@Composable
private fun SplashBreathingDots(
    color: Color,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val phaseProvider: () -> Float = if (animate) {
        val transition = rememberInfiniteTransition(label = "splash_breathing_dots")
        val phaseState = transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = BREATHING_CYCLE_DURATION_MS),
                repeatMode = RepeatMode.Restart,
            ),
            label = "splash_dot_phase",
        )
        ({ phaseState.value })
    } else {
        ({ 0f })
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(BREATHING_DOT_COUNT) { index ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer {
                        val wave = (sin(phaseProvider() - index * BREATHING_PHASE_STEP_RADIANS) + 1f) * HALF
                        alpha = 0.35f + 0.65f * wave
                        val dotScale = 0.90f + 0.22f * wave
                        scaleX = dotScale
                        scaleY = dotScale
                    }
                    .background(color = color, shape = CircleShape),
            )
        }
    }
}

private fun resolveSplashLayoutSpec(adaptiveLayout: AdaptiveWindowLayout): SplashLayoutSpec = when {
    adaptiveLayout.isCompactHeight -> SplashLayoutSpec(
        isLandscapeCompact = true,
        rooSize = 142.dp,
        titleFontSize = 30.sp,
        sloganFontSize = 15.sp,
        horizonHeight = 76.dp,
        bottomContentInset = 54.dp,
        contentSpacing = 24.dp,
    )

    adaptiveLayout.widthTier != WindowWidthTier.COMPACT -> SplashLayoutSpec(
        isLandscapeCompact = false,
        rooSize = 196.dp,
        titleFontSize = 38.sp,
        sloganFontSize = 18.sp,
        horizonHeight = 168.dp,
        bottomContentInset = 112.dp,
        contentSpacing = 14.dp,
    )

    else -> SplashLayoutSpec(
        isLandscapeCompact = false,
        rooSize = 168.dp,
        titleFontSize = 34.sp,
        sloganFontSize = 16.sp,
        horizonHeight = 156.dp,
        bottomContentInset = 104.dp,
        contentSpacing = 14.dp,
    )
}

@Suppress("MagicNumber")
private fun splashBackdropFor(palette: AppPalette): SplashBackdropPalette = when (palette.colorTheme) {
    AppColorTheme.MEADOW -> if (palette.isDark) {
        SplashBackdropPalette(
            backgroundTop = Color(0xFF16382C),
            backgroundBottom = Color(0xFF1F4B3C),
            horizonBack = Color(0xFF2A6B54),
            horizonBackAlpha = 0.36f,
            horizonFront = Color(0xFF15563A),
            titleColor = Color.White,
            sloganColor = Color(0xFFD6EFE3),
            dotColor = palette.accentText,
        )
    } else {
        SplashBackdropPalette(
            backgroundTop = Color.White,
            backgroundBottom = palette.canvas,
            horizonBack = Color(0xFFA5DCC0),
            horizonBackAlpha = 0.42f,
            horizonFront = palette.primary,
            titleColor = palette.primary,
            sloganColor = palette.textMuted,
            dotColor = palette.primaryBright,
        )
    }

    AppColorTheme.TERRACOTTA -> if (palette.isDark) {
        SplashBackdropPalette(
            backgroundTop = Color(0xFF3E231D),
            backgroundBottom = Color(0xFF522F26),
            horizonBack = Color(0xFF7A4234),
            horizonBackAlpha = 0.36f,
            horizonFront = Color(0xFF9D4327),
            titleColor = Color.White,
            sloganColor = Color(0xFFF5DFD7),
            dotColor = palette.accentText,
        )
    } else {
        SplashBackdropPalette(
            backgroundTop = Color.White,
            backgroundBottom = palette.canvas,
            horizonBack = Color(0xFFEBC3B0),
            horizonBackAlpha = 0.42f,
            horizonFront = palette.primary,
            titleColor = palette.primary,
            sloganColor = palette.textMuted,
            dotColor = palette.primaryBright,
        )
    }

    AppColorTheme.COASTAL -> if (palette.isDark) {
        SplashBackdropPalette(
            backgroundTop = Color(0xFF143342),
            backgroundBottom = Color(0xFF1C4558),
            horizonBack = Color(0xFF26617A),
            horizonBackAlpha = 0.36f,
            horizonFront = Color(0xFF185A73),
            titleColor = Color.White,
            sloganColor = Color(0xFFD6ECF5),
            dotColor = palette.accentText,
        )
    } else {
        SplashBackdropPalette(
            backgroundTop = Color.White,
            backgroundBottom = palette.canvas,
            horizonBack = Color(0xFF9FD0E6),
            horizonBackAlpha = 0.42f,
            horizonFront = palette.primary,
            titleColor = palette.primary,
            sloganColor = palette.textMuted,
            dotColor = palette.primaryBright,
        )
    }

    AppColorTheme.LAVENDER -> if (palette.isDark) {
        SplashBackdropPalette(
            backgroundTop = Color(0xFF262447),
            backgroundBottom = Color(0xFF33305E),
            horizonBack = Color(0xFF4B4685),
            horizonBackAlpha = 0.36f,
            horizonFront = Color(0xFF48428A),
            titleColor = Color.White,
            sloganColor = Color(0xFFE2E0F7),
            dotColor = palette.accentText,
        )
    } else {
        SplashBackdropPalette(
            backgroundTop = Color.White,
            backgroundBottom = palette.canvas,
            horizonBack = Color(0xFFC3BCE8),
            horizonBackAlpha = 0.42f,
            horizonFront = palette.primary,
            titleColor = palette.primary,
            sloganColor = palette.textMuted,
            dotColor = palette.primaryBright,
        )
    }
}

@Preview(widthDp = 402, heightDp = 874)
@Composable
private fun ColdBootSplashOverlayPreview() {
    AppTheme {
        ColdBootSplashOverlay()
    }
}
