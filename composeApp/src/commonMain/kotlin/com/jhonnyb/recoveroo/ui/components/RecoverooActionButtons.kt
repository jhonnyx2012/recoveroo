package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_cancel
import com.jhonnyb.recoveroo.generated.resources.routine_editor_save_action
import com.jhonnyb.recoveroo.generated.resources.routines_edit_action
import com.jhonnyb.recoveroo.generated.resources.today_play_routine
import com.jhonnyb.recoveroo.generated.resources.today_repeat_routine
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

val StandardActionButtonHeight: Dp = 48.dp
val TopBarActionButtonHeight: Dp = 40.dp
private val TactilePillHeight: Dp = 56.dp
private val StandardButtonRadius: Dp = 14.dp
private val CompactButtonRadius: Dp = 12.dp
private val ActionPillShape = RoundedCornerShape(999.dp)

private const val PLAY_LEFT_X = 0.30f
private const val PLAY_RIGHT_X = 0.84f
private const val PLAY_TOP_Y = 0.16f
private const val PLAY_BOTTOM_Y = 0.84f
private const val PLUS_INSET = 0.16f
private const val PLUS_END = 0.84f
private const val CHECK_START_X = 0.16f
private const val CHECK_START_Y = 0.54f
private const val CHECK_MID_X = 0.42f
private const val CHECK_MID_Y = 0.78f
private const val CHECK_END_X = 0.86f
private const val CHECK_END_Y = 0.24f
private const val SECONDARY_BORDER_ALPHA = 0.35f
private const val DISABLED_DISC_ALPHA = 0.65f
private const val PRIMARY_DISC_ALPHA = 0.98f
private const val TOP_BAR_PILL_DISC_ENABLED_ALPHA = 0.96f
private const val TOP_BAR_PILL_DISC_DISABLED_ALPHA = 0.55f
private val TopBarPrimaryPillHeight: Dp = 44.dp

enum class ActionPillIcon {
    PLAY,
    PLUS,
    CHECK,
    ARROW_FORWARD,
    NONE,
}

@Composable
fun RecoverooActionPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ActionPillIcon = ActionPillIcon.NONE,
) {
    if (!enabled) {
        RecoverooSecondaryPillButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = false,
            icon = icon,
        )
        return
    }
    val palette = LocalAppPalette.current
    val faceGradient = remember(palette.primaryBright, palette.primary) {
        Brush.verticalGradient(listOf(palette.primaryBright, palette.primary))
    }

    Box(
        modifier = modifier
            .height(TactilePillHeight)
            .clip(ActionPillShape)
            .background(palette.primaryDeep)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(bottom = 3.5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(ActionPillShape)
                .background(faceGradient)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            ActionPillContent(
                text = text,
                icon = icon,
                discColor = Color.White.copy(alpha = PRIMARY_DISC_ALPHA),
                iconTint = palette.primary,
                textColor = palette.onPrimary,
            )
        }
    }
}

@Composable
fun RecoverooSecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ActionPillIcon = ActionPillIcon.NONE,
) {
    val palette = LocalAppPalette.current
    val contentColor = if (enabled) palette.accentText else palette.textMuted
    val containerColor = if (enabled) palette.primarySoft else palette.surfaceVariant
    val borderColor = if (enabled) palette.primary.copy(alpha = SECONDARY_BORDER_ALPHA) else palette.border
    val discColor = if (enabled) palette.surface else palette.surface.copy(alpha = DISABLED_DISC_ALPHA)

    Box(
        modifier = modifier
            .height(TactilePillHeight)
            .clip(ActionPillShape)
            .background(containerColor)
            .border(1.5.dp, borderColor, ActionPillShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        ActionPillContent(
            text = text,
            icon = icon,
            discColor = discColor,
            iconTint = contentColor,
            textColor = contentColor,
        )
    }
}

@Composable
private fun ActionPillContent(
    text: String,
    icon: ActionPillIcon,
    discColor: Color,
    iconTint: Color,
    textColor: Color,
) {
    val iconPath = remember { Path() }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != ActionPillIcon.NONE) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(discColor),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    when (icon) {
                        ActionPillIcon.PLAY -> {
                            iconPath.reset()
                            iconPath.moveTo(size.width * PLAY_LEFT_X, size.height * PLAY_TOP_Y)
                            iconPath.lineTo(size.width * PLAY_RIGHT_X, size.height * 0.5f)
                            iconPath.lineTo(size.width * PLAY_LEFT_X, size.height * PLAY_BOTTOM_Y)
                            iconPath.close()
                            drawPath(path = iconPath, color = iconTint, style = Fill)
                        }

                        ActionPillIcon.PLUS -> {
                            val stroke = 2.2.dp.toPx()
                            drawLine(
                                color = iconTint,
                                start = Offset(size.width * 0.5f, size.height * PLUS_INSET),
                                end = Offset(size.width * 0.5f, size.height * PLUS_END),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = iconTint,
                                start = Offset(size.width * PLUS_INSET, size.height * 0.5f),
                                end = Offset(size.width * PLUS_END, size.height * 0.5f),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round,
                            )
                        }

                        ActionPillIcon.CHECK -> {
                            iconPath.reset()
                            iconPath.moveTo(size.width * CHECK_START_X, size.height * CHECK_START_Y)
                            iconPath.lineTo(size.width * CHECK_MID_X, size.height * CHECK_MID_Y)
                            iconPath.lineTo(size.width * CHECK_END_X, size.height * CHECK_END_Y)
                            drawPath(
                                path = iconPath,
                                color = iconTint,
                                style = Stroke(
                                    width = 2.3.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }

                        ActionPillIcon.ARROW_FORWARD -> {
                            val stroke = 2.3.dp.toPx()
                            val midY = size.height * 0.5f
                            val leftX = size.width * 0.18f
                            val rightX = size.width * 0.80f
                            val headX = size.width * 0.56f
                            drawLine(
                                color = iconTint,
                                start = Offset(leftX, midY),
                                end = Offset(rightX, midY),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round,
                            )
                            iconPath.reset()
                            iconPath.moveTo(headX, size.height * 0.24f)
                            iconPath.lineTo(rightX, midY)
                            iconPath.lineTo(headX, size.height * 0.76f)
                            drawPath(
                                path = iconPath,
                                color = iconTint,
                                style = Stroke(
                                    width = stroke,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }

                        ActionPillIcon.NONE -> Unit
                    }
                }
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = if (icon != ActionPillIcon.NONE) 46.dp else 12.dp,
            ),
        )
    }
}

@Composable
fun RecoverooPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = StandardActionButtonHeight,
) {
    val palette = LocalAppPalette.current

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(StandardButtonRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
            disabledContainerColor = palette.surfaceVariant,
            disabledContentColor = palette.textMuted,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        modifier = modifier.height(height),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun RecoverooSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = StandardActionButtonHeight,
) {
    val palette = LocalAppPalette.current

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(StandardButtonRadius),
        border = BorderStroke(1.dp, palette.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = palette.surfaceVariant,
            contentColor = palette.textPrimary,
            disabledContainerColor = palette.surface,
            disabledContentColor = palette.textMuted,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        modifier = modifier.height(height),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun RecoverooDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = false,
    height: Dp = StandardActionButtonHeight,
) {
    val palette = LocalAppPalette.current

    if (filled) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(StandardButtonRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.secondary,
                contentColor = palette.onPrimary,
                disabledContainerColor = palette.surfaceVariant,
                disabledContentColor = palette.textMuted,
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            modifier = modifier.height(height),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(StandardButtonRadius),
            border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.45f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.secondarySoft,
                contentColor = palette.secondary,
                disabledContainerColor = palette.surface,
                disabledContentColor = palette.textMuted,
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            modifier = modifier.height(height),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RecoverooTopBarActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalAppPalette.current

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(CompactButtonRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
            disabledContainerColor = palette.surfaceVariant,
            disabledContentColor = palette.textMuted,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = modifier.height(TopBarActionButtonHeight),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun RecoverooTopBarPrimaryPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalAppPalette.current
    val faceGradient = remember(palette.primaryBright, palette.primary) {
        Brush.verticalGradient(listOf(palette.primaryBright, palette.primary))
    }
    val checkPath = remember { Path() }
    val lipColor = if (enabled) palette.primaryDeep else palette.border
    val discColor = Color.White.copy(
        alpha = if (enabled) TOP_BAR_PILL_DISC_ENABLED_ALPHA else TOP_BAR_PILL_DISC_DISABLED_ALPHA,
    )
    val iconTint = if (enabled) palette.primary else palette.textMuted
    val textColor = if (enabled) palette.onPrimary else palette.textMuted

    Box(
        modifier = modifier
            .height(TopBarPrimaryPillHeight)
            .clip(ActionPillShape)
            .background(lipColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(bottom = if (enabled) 3.dp else 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(ActionPillShape)
                .then(
                    if (enabled) {
                        Modifier.background(faceGradient)
                    } else {
                        Modifier.background(palette.surfaceVariant)
                    },
                )
                .padding(start = 6.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(discColor),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    checkPath.reset()
                    checkPath.moveTo(size.width * CHECK_START_X, size.height * CHECK_START_Y)
                    checkPath.lineTo(size.width * CHECK_MID_X, size.height * CHECK_MID_Y)
                    checkPath.lineTo(size.width * CHECK_END_X, size.height * CHECK_END_Y)
                    drawPath(
                        path = checkPath,
                        color = iconTint,
                        style = Stroke(
                            width = 2.3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun RecoverooGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = LocalAppPalette.current.textMuted,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(CompactButtonRadius),
        colors = ButtonDefaults.textButtonColors(
            contentColor = contentColor,
            disabledContentColor = LocalAppPalette.current.textMuted.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier.height(TopBarActionButtonHeight),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 360, heightDp = 380)
@Composable
private fun RecoverooActionButtonsPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RecoverooActionPillButton(
                    text = stringResource(Res.string.today_play_routine),
                    onClick = {},
                    icon = ActionPillIcon.PLAY,
                    modifier = Modifier.fillMaxWidth(),
                )
                RecoverooSecondaryPillButton(
                    text = stringResource(Res.string.today_repeat_routine),
                    onClick = {},
                    icon = ActionPillIcon.CHECK,
                    modifier = Modifier.fillMaxWidth(),
                )
                RecoverooSecondaryButton(
                    text = stringResource(Res.string.routines_edit_action),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                RecoverooDestructiveButton(
                    text = stringResource(Res.string.routine_editor_delete_action),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RecoverooTopBarActionButton(
                        text = stringResource(Res.string.routine_editor_save_action),
                        onClick = {},
                    )
                    RecoverooGhostButton(
                        text = stringResource(Res.string.routine_editor_delete_dialog_cancel),
                        onClick = {},
                    )
                }
            }
        }
    }
}
