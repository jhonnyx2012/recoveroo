package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.ui.animation.COMPANION_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.COMPANION_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.animation.CompanionScratchPaths
import com.jhonnyb.recoveroo.ui.animation.DIORAMA_ROO_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.DIORAMA_ROO_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.animation.PRACTICE_STRETCH_ROO_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.PRACTICE_STRETCH_ROO_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.animation.PROGRESS_FLEX_ROO_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.PROGRESS_FLEX_ROO_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.animation.TODAY_COMPANION_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.TODAY_COMPANION_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.animation.drawCompanionScene
import com.jhonnyb.recoveroo.ui.animation.evaluateCompanionFrame
import com.jhonnyb.recoveroo.ui.animation.resolveCompanionColors
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlin.math.PI
import kotlin.math.min

private const val TWO_PI = (PI * 2.0).toFloat()
private const val PRACTICE_STRETCH_STATIC_PHASE_RADIANS = (PI * 2.0 * 0.72).toFloat()
private const val PROGRESS_FLEX_STATIC_PHASE_RADIANS = (PI * 2.0 * 0.58).toFloat()
private const val WELCOME_CYCLE_DURATION_MS = 2400
private const val TODAY_BREATHE_CYCLE_DURATION_MS = 4200
private const val DIORAMA_HERO_CYCLE_DURATION_MS = 5600
private const val PRACTICE_STRETCH_CYCLE_DURATION_MS = 7400
private const val PROGRESS_FLEX_CYCLE_DURATION_MS = 5000
private const val CELEBRATION_CYCLE_DURATION_MS = 1600
private const val EMPTY_CYCLE_DURATION_MS = 3200
private val DefaultFloorPropsAlphaProvider: () -> Float = { 1f }

enum class CompanionPose {
    Welcome,
    TodayCompanion,
    DioramaHero,
    PracticeStretch,
    ProgressFlex,
    Celebration,
    Empty,
}

@Composable
fun CompanionFigure(
    pose: CompanionPose,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    floorPropsAlphaProvider: () -> Float = DefaultFloorPropsAlphaProvider,
) {
    val palette = LocalAppPalette.current
    val colors = remember(palette, pose) { resolveCompanionColors(palette = palette, pose = pose) }
    val paths = remember { CompanionScratchPaths() }
    val phaseState = rememberCompanionPhaseState(pose = pose, animate = animate)

    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas

        val viewportWidth = when (pose) {
            CompanionPose.TodayCompanion -> TODAY_COMPANION_VIEWPORT_WIDTH
            CompanionPose.DioramaHero -> DIORAMA_ROO_VIEWPORT_WIDTH
            CompanionPose.PracticeStretch -> PRACTICE_STRETCH_ROO_VIEWPORT_WIDTH
            CompanionPose.ProgressFlex -> PROGRESS_FLEX_ROO_VIEWPORT_WIDTH
            else -> COMPANION_VIEWPORT_WIDTH
        }
        val viewportHeight = when (pose) {
            CompanionPose.TodayCompanion -> TODAY_COMPANION_VIEWPORT_HEIGHT
            CompanionPose.DioramaHero -> DIORAMA_ROO_VIEWPORT_HEIGHT
            CompanionPose.PracticeStretch -> PRACTICE_STRETCH_ROO_VIEWPORT_HEIGHT
            CompanionPose.ProgressFlex -> PROGRESS_FLEX_ROO_VIEWPORT_HEIGHT
            else -> COMPANION_VIEWPORT_HEIGHT
        }
        val uniformScale = min(size.width / viewportWidth, size.height / viewportHeight)
        val offsetX = (size.width - viewportWidth * uniformScale) * 0.5f
        val offsetY = if (
            pose == CompanionPose.DioramaHero ||
            pose == CompanionPose.PracticeStretch ||
            pose == CompanionPose.ProgressFlex
        ) {
            size.height - viewportHeight * uniformScale
        } else {
            (size.height - viewportHeight * uniformScale) * 0.5f
        }
        val phaseRadians = phaseState.value
        val floorPropsAlpha = floorPropsAlphaProvider()

        translate(left = offsetX, top = offsetY) {
            scale(scaleX = uniformScale, scaleY = uniformScale, pivot = Offset.Zero) {
                val frame = evaluateCompanionFrame(pose = pose, phaseRadians = phaseRadians)
                drawCompanionScene(
                    pose = pose,
                    frame = frame,
                    paths = paths,
                    colors = colors,
                    floorPropsAlpha = floorPropsAlpha,
                )
            }
        }
    }
}

@Composable
private fun rememberCompanionPhaseState(
    pose: CompanionPose,
    animate: Boolean,
): State<Float> {
    if (!animate) {
        val staticPhase = when (pose) {
            CompanionPose.PracticeStretch -> PRACTICE_STRETCH_STATIC_PHASE_RADIANS
            CompanionPose.ProgressFlex -> PROGRESS_FLEX_STATIC_PHASE_RADIANS
            else -> 0f
        }
        return remember(pose) { mutableFloatStateOf(staticPhase) }
    }
    val transition = rememberInfiniteTransition(label = "companion-cycle")
    val durationMillis = when (pose) {
        CompanionPose.Welcome -> WELCOME_CYCLE_DURATION_MS
        CompanionPose.TodayCompanion -> TODAY_BREATHE_CYCLE_DURATION_MS
        CompanionPose.DioramaHero -> DIORAMA_HERO_CYCLE_DURATION_MS
        CompanionPose.PracticeStretch -> PRACTICE_STRETCH_CYCLE_DURATION_MS
        CompanionPose.ProgressFlex -> PROGRESS_FLEX_CYCLE_DURATION_MS
        CompanionPose.Celebration -> CELEBRATION_CYCLE_DURATION_MS
        CompanionPose.Empty -> EMPTY_CYCLE_DURATION_MS
    }
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "companion-phase-radians",
    )
}

@Preview(showBackground = true)
@Composable
private fun CompanionFigurePreview() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CompanionFigureThemeShowcase(darkTheme = false)
        CompanionFigureThemeShowcase(darkTheme = true)
    }
}

@Composable
private fun CompanionFigureThemeShowcase(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface(
            color = LocalAppPalette.current.canvas,
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CompanionFigure(
                    pose = CompanionPose.DioramaHero,
                    modifier = Modifier.size(width = 124.dp, height = 84.dp),
                    animate = false,
                )
                CompanionFigure(
                    pose = CompanionPose.PracticeStretch,
                    modifier = Modifier.size(width = 160.dp, height = 84.dp),
                    animate = false,
                )
                CompanionFigure(
                    pose = CompanionPose.Celebration,
                    modifier = Modifier.size(width = 104.dp, height = 84.dp),
                    animate = false,
                )
            }
        }
    }
}
