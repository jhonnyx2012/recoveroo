package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.ui.theme.LivingSkyPalette
import com.jhonnyb.recoveroo.ui.theme.SkyTimeOfDay
import kotlin.math.PI
import kotlin.math.sin

private const val TWO_PI = (PI * 2.0).toFloat()
private const val CELESTIAL_FADE_END = 0.72f
private const val CLOUD_FADE_END = 0.85f
private const val HILL_BACK_EXPANDED_Y = 0.68f
private const val HILL_BACK_COLLAPSED_Y = 0.82f
private const val HILL_FRONT_EXPANDED_Y = 0.78f
private const val HILL_FRONT_COLLAPSED_Y = 0.90f
private const val HILL_AMP_EXPANDED = 0.062f
private const val HILL_AMP_COLLAPSED = 0.025f
private const val STAR_TWINKLE_CYCLES = 36f
private const val CLOUD_TOP_ALPHA_BOOST = 1.25f
private const val CLOUD_BOTTOM_ALPHA_FACTOR = 0.58f

private val StarCoords = listOf(
    Offset(0.14f, 0.24f),
    Offset(0.28f, 0.16f),
    Offset(0.44f, 0.28f),
    Offset(0.58f, 0.14f),
    Offset(0.68f, 0.30f),
    Offset(0.91f, 0.20f),
)

internal class LivingSkyScratchPaths {
    val archClip = Path()
    val backHill = Path()
    val frontHill = Path()
    val crescentMoon = Path()
    val cloud = Path()
}

internal fun DrawScope.drawLivingSkyDiorama(
    sky: LivingSkyPalette,
    timeOfDay: SkyTimeOfDay,
    skyBottomY: Float,
    archDepthPx: Float,
    collapse: Float,
    driftProgress: Float,
    paths: LivingSkyScratchPaths,
) {
    if (size.width <= 0f || skyBottomY <= 0f) return

    val width = size.width
    val edgeY = (skyBottomY - archDepthPx).coerceAtLeast(0f)
    val controlY = skyBottomY + archDepthPx

    paths.archClip.reset()
    paths.archClip.moveTo(0f, 0f)
    paths.archClip.lineTo(width, 0f)
    paths.archClip.lineTo(width, edgeY)
    paths.archClip.quadraticTo(width * 0.5f, controlY, 0f, edgeY)
    paths.archClip.close()

    clipPath(paths.archClip) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(sky.skyTop, sky.skyMid, sky.skyBottom),
                startY = 0f,
                endY = skyBottomY,
            ),
            size = Size(width, skyBottomY),
        )

        val celestialAlpha = (1f - collapse / CELESTIAL_FADE_END).coerceIn(0f, 1f)
        if (celestialAlpha > 0.01f) {
            if (timeOfDay == SkyTimeOfDay.EVENING) {
                drawEveningStars(sky = sky, skyBottomY = skyBottomY, driftProgress = driftProgress, alpha = celestialAlpha)
                drawCrescentMoon(sky = sky, skyBottomY = skyBottomY, alpha = celestialAlpha, paths = paths)
            } else {
                drawSunDisc(sky = sky, skyBottomY = skyBottomY, alpha = celestialAlpha)
            }
        }

        val cloudAlpha = (1f - collapse / CLOUD_FADE_END).coerceIn(0f, 1f)
        if (cloudAlpha > 0.01f) {
            drawDriftingClouds(
                sky = sky,
                skyBottomY = skyBottomY,
                driftProgress = driftProgress,
                alpha = cloudAlpha,
                paths = paths,
            )
        }

        drawRollingHills(
            sky = sky,
            skyBottomY = skyBottomY,
            collapse = collapse,
            paths = paths,
        )
    }
}

private fun DrawScope.drawSunDisc(
    sky: LivingSkyPalette,
    skyBottomY: Float,
    alpha: Float,
) {
    val isCompactWidth = size.width < 600.dp.toPx()
    val sunCenter = Offset(size.width * 0.82f, skyBottomY * 0.37f)
    val heightScale = (skyBottomY / 200.dp.toPx()).coerceIn(0.68f, 1f)
    val discRadius = (if (isCompactWidth) 16.dp else 22.dp).toPx() * heightScale
    val glowRatio = if (isCompactWidth) 1.60f else 1.68f
    drawCircle(
        color = sky.sunGlow.copy(alpha = sky.sunGlow.alpha * alpha * 0.56f),
        radius = discRadius * glowRatio,
        center = sunCenter,
    )
    drawCircle(
        color = sky.sunFill.copy(alpha = sky.sunFill.alpha * alpha),
        radius = discRadius,
        center = sunCenter,
    )
}

private fun DrawScope.drawCrescentMoon(
    sky: LivingSkyPalette,
    skyBottomY: Float,
    alpha: Float,
    paths: LivingSkyScratchPaths,
) {
    val isCompactWidth = size.width < 600.dp.toPx()
    val center = Offset(size.width * 0.82f, skyBottomY * 0.36f)
    val heightScale = (skyBottomY / 200.dp.toPx()).coerceIn(0.68f, 1f)
    val r = (if (isCompactWidth) 15.dp else 20.dp).toPx() * heightScale
    val glowRatio = if (isCompactWidth) 1.60f else 1.68f
    drawCircle(
        color = sky.sunGlow.copy(alpha = sky.sunGlow.alpha * alpha * 0.50f),
        radius = r * glowRatio,
        center = center,
    )
    paths.crescentMoon.reset()
    paths.crescentMoon.moveTo(center.x + r * 0.25f, center.y - r * 0.92f)
    paths.crescentMoon.cubicTo(
        center.x - r * 0.98f,
        center.y - r * 0.85f,
        center.x - r * 0.98f,
        center.y + r * 0.85f,
        center.x + r * 0.28f,
        center.y + r * 0.92f,
    )
    paths.crescentMoon.cubicTo(
        center.x - r * 0.35f,
        center.y + r * 0.52f,
        center.x - r * 0.35f,
        center.y - r * 0.52f,
        center.x + r * 0.25f,
        center.y - r * 0.92f,
    )
    paths.crescentMoon.close()
    drawPath(
        path = paths.crescentMoon,
        color = sky.sunFill.copy(alpha = sky.sunFill.alpha * alpha),
        style = Fill,
    )
}

private fun DrawScope.drawEveningStars(
    sky: LivingSkyPalette,
    skyBottomY: Float,
    driftProgress: Float,
    alpha: Float,
) {
    StarCoords.forEachIndexed { index, normalized ->
        val twinkle = 0.55f + 0.45f * sin(driftProgress * TWO_PI * STAR_TWINKLE_CYCLES + index * 1.3f)
        val radius = if (index % 2 == 0) 2.2.dp.toPx() else 1.5.dp.toPx()
        drawCircle(
            color = sky.starColor.copy(alpha = sky.starColor.alpha * alpha * twinkle),
            radius = radius,
            center = Offset(size.width * normalized.x, skyBottomY * normalized.y),
        )
    }
}

private fun DrawScope.drawDriftingClouds(
    sky: LivingSkyPalette,
    skyBottomY: Float,
    driftProgress: Float,
    alpha: Float,
    paths: LivingSkyScratchPaths,
) {
    val scaleFactor = (skyBottomY / 240.dp.toPx()).coerceIn(0.68f, 1.16f)
    val marginPx = 130.dp.toPx()
    val span = size.width + marginPx * 2f
    val cloudOneX = ((0.27f * span + driftProgress * span) % span) - marginPx
    val cloudTwoX = ((0.69f * span + driftProgress * span * 2f) % span) - marginPx
    val cloudThreeX = ((0.89f * span + driftProgress * span) % span) - marginPx

    drawCloudSilhouette(
        path = paths.cloud,
        center = Offset(cloudOneX, skyBottomY * 0.41f),
        width = 104.dp.toPx() * scaleFactor,
        color = sky.cloudFill.copy(alpha = (sky.cloudFill.alpha * alpha).coerceIn(0f, 1f)),
        mirrored = false,
    )
    drawCloudSilhouette(
        path = paths.cloud,
        center = Offset(cloudTwoX, skyBottomY * 0.30f),
        width = 88.dp.toPx() * scaleFactor,
        color = sky.cloudSoft.copy(alpha = (sky.cloudSoft.alpha * alpha).coerceIn(0f, 1f)),
        mirrored = true,
    )
    drawCloudSilhouette(
        path = paths.cloud,
        center = Offset(cloudThreeX, skyBottomY * 0.49f),
        width = 74.dp.toPx() * scaleFactor,
        color = sky.cloudSoft.copy(alpha = (sky.cloudSoft.alpha * alpha * 0.88f).coerceIn(0f, 1f)),
        mirrored = false,
    )
}

private fun DrawScope.drawCloudSilhouette(
    path: Path,
    center: Offset,
    width: Float,
    color: Color,
    mirrored: Boolean,
) {
    val height = width * 0.46f
    val bottom = center.y + height * 0.32f
    val top = bottom - height
    val dir = if (mirrored) -1f else 1f
    fun xAt(normalizedX: Float): Float = center.x + dir * normalizedX * width
    fun yAt(normalizedY: Float): Float = bottom - normalizedY * height

    path.reset()
    path.moveTo(xAt(-0.36f), bottom)
    // Left rounded shoulder rising into left puff
    path.cubicTo(
        xAt(-0.52f),
        bottom,
        xAt(-0.52f),
        yAt(0.46f),
        xAt(-0.34f),
        yAt(0.48f),
    )
    // Left puff crest into tall central crown
    path.cubicTo(
        xAt(-0.31f),
        yAt(0.86f),
        xAt(-0.08f),
        yAt(0.98f),
        xAt(0.06f),
        yAt(0.96f),
    )
    // Central crown into softer right puff
    path.cubicTo(
        xAt(0.22f),
        yAt(0.94f),
        xAt(0.30f),
        yAt(0.72f),
        xAt(0.31f),
        yAt(0.56f),
    )
    // Right puff curving smoothly down to flat base
    path.cubicTo(
        xAt(0.49f),
        yAt(0.55f),
        xAt(0.52f),
        bottom,
        xAt(0.35f),
        bottom,
    )
    path.close()

    val topColor = color.copy(alpha = (color.alpha * CLOUD_TOP_ALPHA_BOOST).coerceIn(0f, 1f))
    val bottomColor = color.copy(alpha = (color.alpha * CLOUD_BOTTOM_ALPHA_FACTOR).coerceIn(0f, 1f))
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bottomColor),
            startY = top,
            endY = bottom,
        ),
        style = Fill,
    )
}

private fun DrawScope.drawRollingHills(
    sky: LivingSkyPalette,
    skyBottomY: Float,
    collapse: Float,
    paths: LivingSkyScratchPaths,
) {
    val width = size.width
    val cx = width * 0.5f
    val backBaseY = skyBottomY * lerpSkyFloat(HILL_BACK_EXPANDED_Y, HILL_BACK_COLLAPSED_Y, collapse)
    val frontBaseY = skyBottomY * lerpSkyFloat(HILL_FRONT_EXPANDED_Y, HILL_FRONT_COLLAPSED_Y, collapse)
    val amp = skyBottomY * lerpSkyFloat(HILL_AMP_EXPANDED, HILL_AMP_COLLAPSED, collapse)

    paths.backHill.reset()
    paths.backHill.moveTo(0f, backBaseY + amp * 0.35f)
    paths.backHill.cubicTo(
        width * 0.20f,
        backBaseY - amp * 0.95f,
        width * 0.36f,
        backBaseY + amp * 0.58f,
        cx,
        backBaseY - amp * 0.45f,
    )
    paths.backHill.cubicTo(
        width * 0.68f,
        backBaseY - amp * 1.15f,
        width * 0.86f,
        backBaseY + amp * 0.45f,
        width,
        backBaseY - amp * 0.55f,
    )
    paths.backHill.lineTo(width, skyBottomY + 4f)
    paths.backHill.lineTo(0f, skyBottomY + 4f)
    paths.backHill.close()
    drawPath(path = paths.backHill, color = sky.hillBack, style = Fill)

    paths.frontHill.reset()
    paths.frontHill.moveTo(0f, frontBaseY + amp * 0.22f)
    paths.frontHill.cubicTo(
        width * 0.24f,
        frontBaseY - amp * 0.72f,
        width * 0.44f,
        frontBaseY + amp * 0.48f,
        cx + width * 0.04f,
        frontBaseY - amp * 0.26f,
    )
    paths.frontHill.cubicTo(
        width * 0.74f,
        frontBaseY - amp * 0.82f,
        width * 0.90f,
        frontBaseY + amp * 0.32f,
        width,
        frontBaseY - amp * 0.30f,
    )
    paths.frontHill.lineTo(width, skyBottomY + 4f)
    paths.frontHill.lineTo(0f, skyBottomY + 4f)
    paths.frontHill.close()
    drawPath(path = paths.frontHill, color = sky.hillFront, style = Fill)
}

private fun lerpSkyFloat(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction
