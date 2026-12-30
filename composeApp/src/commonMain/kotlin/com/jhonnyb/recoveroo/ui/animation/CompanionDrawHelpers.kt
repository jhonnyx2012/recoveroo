package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

internal const val COMPANION_VIEWPORT_WIDTH = 144f
internal const val COMPANION_VIEWPORT_HEIGHT = 116f
internal const val TODAY_COMPANION_VIEWPORT_WIDTH = 104f
internal const val TODAY_COMPANION_VIEWPORT_HEIGHT = 96f
internal const val DIORAMA_ROO_VIEWPORT_WIDTH = 156f
internal const val DIORAMA_ROO_VIEWPORT_HEIGHT = 91f

private const val CENTER_X = 72f
private const val TODAY_CENTER_X = 52f
private const val DIORAMA_CENTER_X = 78f
private const val DIORAMA_TOP_CROP_Y = 8f
private const val DIORAMA_BOTTOM_Y = 99f
private const val MAT_TOP_Y = 98f
private const val MAT_HEIGHT = 10f
private const val HALO_CENTER_Y = 62f

private val FeatureInk = Color(0xFF1E3335)

private val CollarStroke = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val DioramaCollarStroke = Stroke(width = 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val ArmStroke = Stroke(width = 8.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val DioramaArmStroke = Stroke(width = 9.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val MouthStroke = Stroke(width = 1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val EyeArcStroke = Stroke(width = 1.95f, cap = StrokeCap.Round, join = StrokeJoin.Round)

internal class CompanionScratchPaths {
    val torso = Path()
    val chest = Path()
    val collar = Path()
    val leftArm = Path()
    val rightArm = Path()
    val leftLeg = Path()
    val rightLeg = Path()
    val outerEar = Path()
    val innerEar = Path()
    val head = Path()
    val muzzle = Path()
    val nose = Path()
    val face = Path()
    val star = Path()
}

@Immutable
internal data class CompanionColorSet(
    val haloFill: Color,
    val matFill: Color,
    val matStroke: Color,
    val dumbbellPlate: Color,
    val dumbbellBar: Color,
    val furFill: Color,
    val creamFill: Color,
    val collarAccent: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
)

@Immutable
internal data class CompanionFrame(
    val phaseRadians: Float,
    val primaryWave: Float,
    val cosineWave: Float,
    val breath: Float,
    val lift: Float,
    val headTiltDegrees: Float,
    val earAnimLeftDegrees: Float,
    val earAnimRightDegrees: Float,
    val blinkClosed: Boolean,
    val leftShoulder: Offset,
    val leftElbow: Offset,
    val leftHand: Offset,
    val rightShoulder: Offset,
    val rightElbow: Offset,
    val rightHand: Offset,
)

internal fun resolveCompanionColors(
    palette: AppPalette,
    pose: CompanionPose,
): CompanionColorSet {
    val studio = palette.practiceStudio()
    val haloBase = if (pose == CompanionPose.Celebration) palette.secondarySoft else palette.primarySoft
    val haloAlpha = if (palette.isDark) 0.58f else 0.85f
    val isHeroOrPractice = pose == CompanionPose.DioramaHero || pose == CompanionPose.PracticeStretch
    val collarColor = if (isHeroOrPractice && palette.isDark) {
        palette.primaryBright
    } else {
        palette.primary
    }
    val matFillColor = if (pose == CompanionPose.PracticeStretch) studio.matFill else palette.matFill

    return CompanionColorSet(
        haloFill = haloBase.copy(alpha = haloAlpha),
        matFill = matFillColor,
        matStroke = studio.matStroke,
        dumbbellPlate = studio.dumbbellPlate,
        dumbbellBar = studio.dumbbellBar,
        furFill = palette.rooFur,
        creamFill = palette.rooCream,
        collarAccent = collarColor,
        accentPrimary = palette.primary,
        accentSecondary = palette.secondary,
    )
}

internal fun evaluateCompanionFrame(
    pose: CompanionPose,
    phaseRadians: Float,
): CompanionFrame {
    val primaryWave = sin(phaseRadians)
    val cosineWave = cos(phaseRadians)
    val breath = (1f - cosineWave) * 0.5f
    val hopWave = max(0f, primaryWave)
    val hop = if (pose == CompanionPose.Celebration) hopWave * hopWave * 6.8f else 0f
    val practiceReach = if (pose == CompanionPose.PracticeStretch) {
        evaluatePracticeStretchReach(phaseRadians)
    } else {
        0f
    }
    val lift = when (pose) {
        CompanionPose.DioramaHero,
        CompanionPose.PracticeStretch,
        -> 0f

        CompanionPose.TodayCompanion -> breath * 2.6f
        else -> hop + breath * 1.4f
    }

    val headTiltDegrees = when (pose) {
        CompanionPose.Welcome -> 4.0f + primaryWave * 2.2f
        CompanionPose.TodayCompanion -> primaryWave * 1.4f
        CompanionPose.DioramaHero -> primaryWave * 2.1f
        CompanionPose.PracticeStretch -> practiceReach * 34.0f
        CompanionPose.Celebration -> cosineWave * 4.5f
        CompanionPose.Empty -> -7.0f + primaryWave * 2.0f
    }

    val earAnimLeftDegrees = when (pose) {
        CompanionPose.Celebration -> -hopWave * 9.2f
        CompanionPose.Empty -> -8.6f + primaryWave * 2.8f
        CompanionPose.DioramaHero -> primaryWave * 2.0f
        CompanionPose.PracticeStretch -> practiceReach * 8.0f
        CompanionPose.Welcome,
        CompanionPose.TodayCompanion,
        -> primaryWave * 2.8f
    }

    val earAnimRightDegrees = when (pose) {
        CompanionPose.Celebration -> hopWave * 9.2f
        CompanionPose.Empty -> 6.3f + primaryWave * 2.8f
        CompanionPose.DioramaHero -> -primaryWave * 2.0f
        CompanionPose.PracticeStretch -> practiceReach * 8.0f
        CompanionPose.Welcome,
        CompanionPose.TodayCompanion,
        -> -primaryWave * 2.8f
    }

    val blinkCenter = if (pose == CompanionPose.DioramaHero) 4.0f else 4.7f
    val blinkHalfWindow = when (pose) {
        CompanionPose.TodayCompanion -> 0.16f
        CompanionPose.DioramaHero -> 0.14f
        else -> 0.22f
    }
    val blinkClosed = if (pose == CompanionPose.PracticeStretch) {
        isPracticeStretchHappyEyes(phaseRadians = phaseRadians, absReach = abs(practiceReach))
    } else {
        pose != CompanionPose.Celebration && abs(phaseRadians - blinkCenter) < blinkHalfWindow
    }

    val arms = evaluateCompanionArms(
        pose = pose,
        phaseRadians = phaseRadians,
        primaryWave = primaryWave,
        cosineWave = cosineWave,
        breath = breath,
        lift = lift,
    )

    return CompanionFrame(
        phaseRadians = phaseRadians,
        primaryWave = primaryWave,
        cosineWave = cosineWave,
        breath = breath,
        lift = lift,
        headTiltDegrees = headTiltDegrees,
        earAnimLeftDegrees = earAnimLeftDegrees,
        earAnimRightDegrees = earAnimRightDegrees,
        blinkClosed = blinkClosed,
        leftShoulder = arms.leftShoulder,
        leftElbow = arms.leftElbow,
        leftHand = arms.leftHand,
        rightShoulder = arms.rightShoulder,
        rightElbow = arms.rightElbow,
        rightHand = arms.rightHand,
    )
}

private data class ArmOffsets(
    val leftShoulder: Offset,
    val leftElbow: Offset,
    val leftHand: Offset,
    val rightShoulder: Offset,
    val rightElbow: Offset,
    val rightHand: Offset,
)

private fun evaluateCompanionArms(
    pose: CompanionPose,
    phaseRadians: Float,
    primaryWave: Float,
    cosineWave: Float,
    breath: Float,
    lift: Float,
): ArmOffsets = when (pose) {
    CompanionPose.Welcome -> {
        val wave = sin(phaseRadians * 2f)
        ArmOffsets(
            leftShoulder = Offset(CENTER_X - 19f, 78f - lift * 0.5f),
            leftElbow = Offset(CENTER_X - 28f, 88f),
            leftHand = Offset(CENTER_X - 20f, 95f),
            rightShoulder = Offset(CENTER_X + 19f, 74f - lift * 0.7f),
            rightElbow = Offset(CENTER_X + 36f, 68f - lift),
            rightHand = Offset(CENTER_X + 41f + wave * 5.5f, 47f - lift - wave * 2.5f),
        )
    }

    CompanionPose.TodayCompanion -> {
        val rise = breath * 5.0f
        ArmOffsets(
            leftShoulder = Offset(CENTER_X - 19f, 78f - lift * 0.5f),
            leftElbow = Offset(CENTER_X - 30f, 86f - rise * 0.5f),
            leftHand = Offset(CENTER_X - 18f, 92f - rise),
            rightShoulder = Offset(CENTER_X + 19f, 78f - lift * 0.5f),
            rightElbow = Offset(CENTER_X + 30f, 86f - rise * 0.5f),
            rightHand = Offset(CENTER_X + 18f, 92f - rise),
        )
    }

    CompanionPose.DioramaHero -> evaluateDioramaHeroArms(phaseRadians)

    CompanionPose.PracticeStretch -> ArmOffsets(
        leftShoulder = Offset.Zero,
        leftElbow = Offset.Zero,
        leftHand = Offset.Zero,
        rightShoulder = Offset.Zero,
        rightElbow = Offset.Zero,
        rightHand = Offset.Zero,
    )

    CompanionPose.Celebration -> {
        val sway = cosineWave * 3.0f
        ArmOffsets(
            leftShoulder = Offset(CENTER_X - 19f, 72f - lift),
            leftElbow = Offset(CENTER_X - 34f, 59f - lift),
            leftHand = Offset(CENTER_X - 37f - sway, 39f - lift),
            rightShoulder = Offset(CENTER_X + 19f, 72f - lift),
            rightElbow = Offset(CENTER_X + 34f, 59f - lift),
            rightHand = Offset(CENTER_X + 37f + sway, 39f - lift),
        )
    }

    CompanionPose.Empty -> ArmOffsets(
        leftShoulder = Offset(CENTER_X - 19f, 78f - lift * 0.5f),
        leftElbow = Offset(CENTER_X - 28f, 88f),
        leftHand = Offset(CENTER_X - 20f, 95f),
        rightShoulder = Offset(CENTER_X + 19f, 76f - lift * 0.5f),
        rightElbow = Offset(CENTER_X + 32f, 80f),
        rightHand = Offset(CENTER_X + 41f, 71f - primaryWave * 2.6f),
    )
}

private fun evaluateDioramaHeroArms(phaseRadians: Float): ArmOffsets {
    val waveLift = when {
        phaseRadians < 2.1f -> 1f
        phaseRadians < 2.9f -> 1f - smoothStep((phaseRadians - 2.1f) / 0.8f)
        phaseRadians < 4.7f -> 0f
        phaseRadians < 5.5f -> smoothStep((phaseRadians - 4.7f) / 0.8f)
        else -> 1f
    }
    val sway = sin(phaseRadians * 4f) * 4.2f * waveLift
    return ArmOffsets(
        leftShoulder = Offset(58.5f, 77f),
        leftElbow = Offset(49.5f, 87f),
        leftHand = Offset(58.5f, 94.7f),
        rightShoulder = Offset(97.5f, 77f - waveLift * 2f),
        rightElbow = Offset(lerpFloat(106.5f, 114f, waveLift), lerpFloat(87f, 70f, waveLift)),
        rightHand = Offset(
            lerpFloat(97.5f, 116f, waveLift) + sway,
            lerpFloat(94.7f, 47f, waveLift) - sway * 0.35f,
        ),
    )
}

private fun smoothStep(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

private fun lerpFloat(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction

internal fun DrawScope.drawCompanionScene(
    pose: CompanionPose,
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
    floorPropsAlpha: Float = 1f,
) {
    when (pose) {
        CompanionPose.TodayCompanion -> {
            drawCompactTodayCompanion(frame = frame, paths = paths, colors = colors)
        }

        CompanionPose.DioramaHero -> {
            drawDioramaHeroRoo(frame = frame, paths = paths, colors = colors)
        }

        CompanionPose.PracticeStretch -> {
            drawPracticeStretchRoo(
                frame = frame,
                floorPropsAlpha = floorPropsAlpha,
                paths = paths,
                colors = colors,
            )
        }

        else -> {
            drawBackdropAndMat(frame = frame, colors = colors)
            drawTorsoAndPaws(frame = frame, paths = paths, colors = colors)
            drawHead(pose = pose, frame = frame, paths = paths, colors = colors)
            drawContextualAccents(pose = pose, frame = frame, paths = paths, colors = colors)
        }
    }
}

private fun DrawScope.drawDioramaHeroRoo(
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    translate(top = -DIORAMA_TOP_CROP_Y) {
        paths.leftArm.reset()
        paths.leftArm.moveTo(frame.leftShoulder.x, frame.leftShoulder.y)
        paths.leftArm.quadraticTo(frame.leftElbow.x, frame.leftElbow.y, frame.leftHand.x, frame.leftHand.y)
        drawPath(path = paths.leftArm, color = colors.furFill, style = DioramaArmStroke)

        paths.rightArm.reset()
        paths.rightArm.moveTo(frame.rightShoulder.x, frame.rightShoulder.y)
        paths.rightArm.quadraticTo(frame.rightElbow.x, frame.rightElbow.y, frame.rightHand.x, frame.rightHand.y)
        drawPath(path = paths.rightArm, color = colors.furFill, style = DioramaArmStroke)

        paths.torso.reset()
        paths.torso.moveTo(58.5f, DIORAMA_BOTTOM_Y)
        paths.torso.cubicTo(54.5f, 76f, 63f, 63f, DIORAMA_CENTER_X, 63f)
        paths.torso.cubicTo(93f, 63f, 101.5f, 76f, 97.5f, DIORAMA_BOTTOM_Y)
        paths.torso.close()
        drawPath(path = paths.torso, color = colors.furFill, style = Fill)

        paths.chest.reset()
        paths.chest.moveTo(63.5f, DIORAMA_BOTTOM_Y)
        paths.chest.lineTo(63.5f, 90.5f)
        paths.chest.cubicTo(63.5f, 76.5f, 92.5f, 76.5f, 92.5f, 90.5f)
        paths.chest.lineTo(92.5f, DIORAMA_BOTTOM_Y)
        paths.chest.close()
        drawPath(path = paths.chest, color = colors.creamFill, style = Fill)

        paths.collar.reset()
        paths.collar.moveTo(65f, 68.5f)
        paths.collar.quadraticTo(DIORAMA_CENTER_X, 75.5f, 91f, 68.5f)
        drawPath(path = paths.collar, color = colors.collarAccent, style = DioramaCollarStroke)

        val neckPivot = Offset(DIORAMA_CENTER_X, 63f)
        rotate(degrees = frame.headTiltDegrees, pivot = neckPivot) {
            translate(left = DIORAMA_CENTER_X, top = 49f) {
                scale(scaleX = 1.16f, scaleY = 1.16f, pivot = Offset.Zero) {
                    drawHeadGeometry(pose = CompanionPose.DioramaHero, frame = frame, paths = paths, colors = colors)
                }
            }
        }
    }
}

private fun DrawScope.drawCompactTodayCompanion(
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    val breathLift = frame.breath * 2.2f
    val expand = frame.breath * 1.4f
    val haloRadius = 43f + frame.breath * 1.8f

    drawCircle(
        color = colors.haloFill,
        radius = haloRadius,
        center = Offset(TODAY_CENTER_X, 51f),
    )

    val topY = 66f - breathLift
    val bottomY = 93f
    paths.torso.reset()
    paths.torso.moveTo(TODAY_CENTER_X - 27f - expand, bottomY)
    paths.torso.cubicTo(TODAY_CENTER_X - 27f - expand, topY + 6f, TODAY_CENTER_X - 15f, topY, TODAY_CENTER_X, topY)
    paths.torso.cubicTo(TODAY_CENTER_X + 15f, topY, TODAY_CENTER_X + 27f + expand, topY + 6f, TODAY_CENTER_X + 27f + expand, bottomY)
    paths.torso.quadraticTo(TODAY_CENTER_X, bottomY + 4f, TODAY_CENTER_X - 27f - expand, bottomY)
    paths.torso.close()
    drawPath(path = paths.torso, color = colors.furFill, style = Fill)

    val chestTopY = 76f - breathLift * 0.4f
    paths.chest.reset()
    paths.chest.moveTo(TODAY_CENTER_X - 17f, bottomY)
    paths.chest.lineTo(TODAY_CENTER_X - 17f, chestTopY + 12f)
    paths.chest.cubicTo(TODAY_CENTER_X - 17f, chestTopY, TODAY_CENTER_X + 17f, chestTopY, TODAY_CENTER_X + 17f, chestTopY + 12f)
    paths.chest.lineTo(TODAY_CENTER_X + 17f, bottomY)
    paths.chest.quadraticTo(TODAY_CENTER_X, bottomY + 3f, TODAY_CENTER_X - 17f, bottomY)
    paths.chest.close()
    drawPath(path = paths.chest, color = colors.creamFill, style = Fill)

    paths.collar.reset()
    paths.collar.moveTo(TODAY_CENTER_X - 15f, topY + 5f)
    paths.collar.quadraticTo(TODAY_CENTER_X, topY + 13f, TODAY_CENTER_X + 15f, topY + 5f)
    drawPath(path = paths.collar, color = colors.collarAccent, style = CollarStroke)

    val neckPivot = Offset(TODAY_CENTER_X, 66f - breathLift)
    rotate(degrees = frame.headTiltDegrees, pivot = neckPivot) {
        translate(left = TODAY_CENTER_X, top = 49f - breathLift) {
            scale(scaleX = 1.38f, scaleY = 1.38f, pivot = Offset.Zero) {
                drawHeadGeometry(pose = CompanionPose.TodayCompanion, frame = frame, paths = paths, colors = colors)
            }
        }
    }
}

private fun DrawScope.drawBackdropAndMat(
    frame: CompanionFrame,
    colors: CompanionColorSet,
) {
    drawCircle(
        color = colors.haloFill,
        radius = 44f + frame.breath * 2.8f,
        center = Offset(CENTER_X, HALO_CENTER_Y),
    )

    drawRoundRect(
        color = colors.matFill,
        topLeft = Offset(CENTER_X - 56f, MAT_TOP_Y),
        size = Size(112f, MAT_HEIGHT),
        cornerRadius = CornerRadius(MAT_HEIGHT * 0.5f, MAT_HEIGHT * 0.5f),
    )
}

private fun DrawScope.drawTorsoAndPaws(
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    val topY = 62f - frame.lift
    val bottomY = MAT_TOP_Y
    val expand = frame.breath * 1.4f

    paths.torso.reset()
    paths.torso.moveTo(CENTER_X - 24f - expand, bottomY)
    paths.torso.cubicTo(CENTER_X - 24f - expand, topY + 8f, CENTER_X - 14f, topY, CENTER_X, topY)
    paths.torso.cubicTo(CENTER_X + 14f, topY, CENTER_X + 24f + expand, topY + 8f, CENTER_X + 24f + expand, bottomY)
    paths.torso.close()
    drawPath(path = paths.torso, color = colors.furFill, style = Fill)

    val chestTopY = 74f - frame.lift * 0.4f
    paths.chest.reset()
    paths.chest.moveTo(CENTER_X - 15.5f, bottomY)
    paths.chest.lineTo(CENTER_X - 15.5f, chestTopY + 14f)
    paths.chest.cubicTo(CENTER_X - 15.5f, chestTopY, CENTER_X + 15.5f, chestTopY, CENTER_X + 15.5f, chestTopY + 14f)
    paths.chest.lineTo(CENTER_X + 15.5f, bottomY)
    paths.chest.close()
    drawPath(path = paths.chest, color = colors.creamFill, style = Fill)

    paths.collar.reset()
    paths.collar.moveTo(CENTER_X - 13f, topY + 5f)
    paths.collar.quadraticTo(CENTER_X, topY + 12f, CENTER_X + 13f, topY + 5f)
    drawPath(path = paths.collar, color = colors.collarAccent, style = CollarStroke)

    paths.leftArm.reset()
    paths.leftArm.moveTo(frame.leftShoulder.x, frame.leftShoulder.y)
    paths.leftArm.quadraticTo(frame.leftElbow.x, frame.leftElbow.y, frame.leftHand.x, frame.leftHand.y)
    drawPath(path = paths.leftArm, color = colors.furFill, style = ArmStroke)

    paths.rightArm.reset()
    paths.rightArm.moveTo(frame.rightShoulder.x, frame.rightShoulder.y)
    paths.rightArm.quadraticTo(frame.rightElbow.x, frame.rightElbow.y, frame.rightHand.x, frame.rightHand.y)
    drawPath(path = paths.rightArm, color = colors.furFill, style = ArmStroke)
}

private fun DrawScope.drawHead(
    pose: CompanionPose,
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    val neckPivot = Offset(CENTER_X, 62f - frame.lift)
    rotate(degrees = frame.headTiltDegrees, pivot = neckPivot) {
        translate(left = CENTER_X, top = 62f - frame.lift - 14f) {
            scale(scaleX = 1.15f, scaleY = 1.15f, pivot = Offset.Zero) {
                drawHeadGeometry(pose = pose, frame = frame, paths = paths, colors = colors)
            }
        }
    }
}

internal fun DrawScope.drawHeadGeometry(
    pose: CompanionPose,
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    drawEar(offsetX = -9f, angleDegrees = -19.5f + frame.earAnimLeftDegrees, paths = paths, colors = colors)
    drawEar(offsetX = 9f, angleDegrees = 19.5f + frame.earAnimRightDegrees, paths = paths, colors = colors)

    paths.head.reset()
    paths.head.moveTo(0f, -15f)
    paths.head.cubicTo(13.5f, -15f, 16.2f, -5f, 13.8f, 4.8f)
    paths.head.cubicTo(12.2f, 12.8f, 6.8f, 16.5f, 0f, 16.5f)
    paths.head.cubicTo(-6.8f, 16.5f, -12.2f, 12.8f, -13.8f, 4.8f)
    paths.head.cubicTo(-16.2f, -5f, -13.5f, -15f, 0f, -15f)
    paths.head.close()
    drawPath(path = paths.head, color = colors.furFill, style = Fill)

    paths.muzzle.reset()
    paths.muzzle.moveTo(0f, -1f)
    paths.muzzle.cubicTo(7.8f, -1f, 10.2f, 5.5f, 8.4f, 11.6f)
    paths.muzzle.quadraticTo(0f, 16f, -8.4f, 11.6f)
    paths.muzzle.cubicTo(-10.2f, 5.5f, -7.8f, -1f, 0f, -1f)
    paths.muzzle.close()
    drawPath(path = paths.muzzle, color = colors.creamFill, style = Fill)

    drawFacialFeatures(pose = pose, frame = frame, paths = paths)
}

private fun DrawScope.drawEar(
    offsetX: Float,
    angleDegrees: Float,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    translate(left = offsetX, top = -10f) {
        rotate(degrees = angleDegrees, pivot = Offset.Zero) {
            paths.outerEar.reset()
            paths.outerEar.moveTo(-4.6f, 2f)
            paths.outerEar.cubicTo(-8.8f, -8f, -6.8f, -21f, 0f, -25f)
            paths.outerEar.cubicTo(6.8f, -21f, 8.8f, -8f, 4.6f, 2f)
            paths.outerEar.close()
            drawPath(path = paths.outerEar, color = colors.furFill, style = Fill)

            paths.innerEar.reset()
            paths.innerEar.moveTo(-2.3f, 0f)
            paths.innerEar.cubicTo(-5.0f, -7f, -3.6f, -15f, 0f, -18.5f)
            paths.innerEar.cubicTo(3.6f, -15f, 5.0f, -7f, 2.3f, 0f)
            paths.innerEar.close()
            drawPath(path = paths.innerEar, color = colors.creamFill, style = Fill)
        }
    }
}

private fun DrawScope.drawFacialFeatures(
    pose: CompanionPose,
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
) {
    paths.nose.reset()
    paths.nose.moveTo(-3.4f, 3.2f)
    paths.nose.quadraticTo(0f, 1.8f, 3.4f, 3.2f)
    paths.nose.quadraticTo(2.4f, 6.2f, 0f, 6.6f)
    paths.nose.quadraticTo(-2.4f, 6.2f, -3.4f, 3.2f)
    paths.nose.close()
    drawPath(path = paths.nose, color = FeatureInk, style = Fill)

    paths.face.reset()
    if (pose == CompanionPose.Celebration) {
        paths.face.moveTo(-4.4f, 9.2f)
        paths.face.quadraticTo(0f, 13.2f, 4.4f, 9.2f)
    } else {
        paths.face.moveTo(0f, 6.5f)
        paths.face.lineTo(0f, 8.7f)
        paths.face.moveTo(-3.5f, 9.2f)
        paths.face.quadraticTo(0f, 11.5f, 3.5f, 9.2f)
    }
    drawPath(path = paths.face, color = FeatureInk, style = MouthStroke)

    val eyeY = -2.8f
    paths.face.reset()
    when {
        pose == CompanionPose.Celebration -> {
            paths.face.moveTo(-10.5f, eyeY + 1.0f)
            paths.face.quadraticTo(-7.5f, eyeY - 3.1f, -4.5f, eyeY + 1.0f)
            paths.face.moveTo(4.5f, eyeY + 1.0f)
            paths.face.quadraticTo(7.5f, eyeY - 3.1f, 10.5f, eyeY + 1.0f)
            drawPath(path = paths.face, color = FeatureInk, style = EyeArcStroke)
        }

        pose == CompanionPose.PracticeStretch && frame.blinkClosed -> {
            paths.face.moveTo(-10.2f, eyeY + 0.8f)
            paths.face.quadraticTo(-7.5f, eyeY - 2.2f, -4.8f, eyeY + 0.8f)
            paths.face.moveTo(4.8f, eyeY + 0.8f)
            paths.face.quadraticTo(7.5f, eyeY - 2.2f, 10.2f, eyeY + 0.8f)
            drawPath(path = paths.face, color = FeatureInk, style = EyeArcStroke)
        }

        frame.blinkClosed -> {
            paths.face.moveTo(-9.8f, eyeY)
            paths.face.quadraticTo(-7.5f, eyeY + 1.5f, -5.2f, eyeY)
            paths.face.moveTo(5.2f, eyeY)
            paths.face.quadraticTo(7.5f, eyeY + 1.5f, 9.8f, eyeY)
            drawPath(path = paths.face, color = FeatureInk, style = EyeArcStroke)
        }

        else -> {
            drawCircle(color = FeatureInk, radius = 2.05f, center = Offset(-7.5f, eyeY))
            drawCircle(color = FeatureInk, radius = 2.05f, center = Offset(7.5f, eyeY))
            drawCircle(color = Color.White, radius = 0.72f, center = Offset(-6.8f, eyeY - 0.7f))
            drawCircle(color = Color.White, radius = 0.72f, center = Offset(8.2f, eyeY - 0.7f))
        }
    }
}

private fun DrawScope.drawContextualAccents(
    pose: CompanionPose,
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    when (pose) {
        CompanionPose.Celebration -> {
            drawFourPointStar(paths.star, Offset(16f, 22f - frame.primaryWave * 3f), 5.8f, colors.accentSecondary)
            drawFourPointStar(paths.star, Offset(128f, 20f + frame.cosineWave * 3f), 5.6f, colors.accentPrimary)
            drawCircle(colors.accentPrimary, 2.4f, Offset(38f, 11f + frame.cosineWave * 2f))
            drawCircle(colors.accentSecondary, 2.4f, Offset(106f, 10f - frame.primaryWave * 2f))
        }

        CompanionPose.Empty -> {
            drawFourPointStar(paths.star, Offset(118f, 48f - frame.primaryWave * 3f), 5.2f, colors.accentPrimary)
            drawCircle(colors.accentSecondary.copy(alpha = 0.75f), 2.0f, Offset(126f, 40f + frame.primaryWave * 2f))
        }

        CompanionPose.Welcome,
        CompanionPose.TodayCompanion,
        CompanionPose.DioramaHero,
        CompanionPose.PracticeStretch,
        -> Unit
    }
}

private fun DrawScope.drawFourPointStar(
    path: Path,
    center: Offset,
    radius: Float,
    color: Color,
) {
    path.reset()
    path.moveTo(center.x, center.y - radius)
    path.quadraticTo(center.x, center.y, center.x + radius, center.y)
    path.quadraticTo(center.x, center.y, center.x, center.y + radius)
    path.quadraticTo(center.x, center.y, center.x - radius, center.y)
    path.quadraticTo(center.x, center.y, center.x, center.y - radius)
    path.close()
    drawPath(path = path, color = color, style = Fill)
}
