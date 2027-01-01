package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.jhonnyb.recoveroo.ui.animation.LivingSkyScratchPaths
import com.jhonnyb.recoveroo.ui.animation.drawLivingSkyDiorama
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.SkyTimeOfDay
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier

private const val LIVING_SKY_DRIFT_CYCLE_MS = 220000

@Composable
internal fun rememberSkyDriftProgress(active: Boolean): State<Float> {
    if (!active) {
        return remember { mutableFloatStateOf(0f) }
    }
    val transition = rememberInfiniteTransition(label = "living-sky-drift")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = LIVING_SKY_DRIFT_CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "living-sky-drift-progress",
    )
}

@Composable
internal fun DioramaRooMat(
    isCompactLandscape: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    Box(
        modifier = modifier
            .width(if (isCompactLandscape) 86.dp else 122.dp)
            .height(if (isCompactLandscape) 8.dp else 10.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(palette.matFill),
    )
}

@Composable
fun WelcomeDioramaHeader(
    timeOfDay: SkyTimeOfDay,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val palette = LocalAppPalette.current
    val skyPalette = remember(palette, timeOfDay) { palette.livingSky(timeOfDay) }
    val scratchPaths = remember { LivingSkyScratchPaths() }
    val safeTop = WindowInsets.safeDrawing
        .only(WindowInsetsSides.Top)
        .asPaddingValues()
        .calculateTopPadding()

    val isCompactLandscape = adaptiveLayout.isCompactHeight
    val isTablet = !isCompactLandscape && adaptiveLayout.widthTier != WindowWidthTier.COMPACT
    val contentHeight = when {
        isCompactLandscape -> 68.dp
        isTablet -> 174.dp
        else -> 156.dp
    }
    val totalHeight = safeTop + contentHeight
    val archDepth = if (isCompactLandscape) 10.dp else 18.dp
    val rooWidth = when {
        isCompactLandscape -> 88.dp
        isTablet -> 186.dp
        else -> 168.dp
    }
    val rooHeight = when {
        isCompactLandscape -> 51.dp
        isTablet -> 109.dp
        else -> 98.dp
    }
    val rooBottomInset = if (isCompactLandscape) 7.dp else 15.dp

    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isActive = animate && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    val driftProgressState = rememberSkyDriftProgress(active = isActive)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLivingSkyDiorama(
                sky = skyPalette,
                timeOfDay = timeOfDay,
                skyBottomY = size.height,
                archDepthPx = archDepth.toPx(),
                collapse = 0f,
                driftProgress = driftProgressState.value,
                paths = scratchPaths,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = -rooBottomInset),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CompanionFigure(
                pose = CompanionPose.DioramaHero,
                animate = isActive,
                modifier = Modifier.size(width = rooWidth, height = rooHeight),
            )
            DioramaRooMat(
                isCompactLandscape = isCompactLandscape,
                modifier = Modifier.offset(y = (-4).dp),
            )
        }
    }
}

@Preview(widthDp = 412, heightDp = 176)
@Composable
private fun WelcomeDioramaHeaderPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            Surface(color = LocalAppPalette.current.canvas) {
                WelcomeDioramaHeader(
                    timeOfDay = SkyTimeOfDay.MORNING,
                    animate = false,
                )
            }
        }
    }
}
