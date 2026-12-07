package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_break_pill
import com.jhonnyb.recoveroo.generated.resources.settings_theme_dark
import com.jhonnyb.recoveroo.generated.resources.settings_theme_light
import com.jhonnyb.recoveroo.generated.resources.settings_theme_system
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private const val CHIP_COLOR_DURATION_MS = 200
private const val PRESSED_SCALE = 0.94f
private const val SELECTED_SCALE = 1.02f
private const val UNSELECTED_SCALE = 1.0f

@Composable
fun AnimatedSelectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 10.dp,
    horizontalPadding: Dp = 8.dp,
    verticalPadding: Dp = 7.dp,
) {
    val palette = LocalAppPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val backgroundColor by animateColorAsState(
        targetValue = if (selected) palette.primary else palette.surfaceVariant,
        animationSpec = tween(durationMillis = CHIP_COLOR_DURATION_MS),
        label = "chipBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.primary else palette.border,
        animationSpec = tween(durationMillis = CHIP_COLOR_DURATION_MS),
        label = "chipBorder",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) palette.onPrimary else palette.textPrimary,
        animationSpec = tween(durationMillis = CHIP_COLOR_DURATION_MS),
        label = "chipContent",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> PRESSED_SCALE
            selected -> SELECTED_SCALE
            else -> UNSELECTED_SCALE
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "chipScale",
    )

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .semantics { this.selected = selected }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AnimatedSegmentedControl(
    options: List<String>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 44.dp,
    activeColorForIndex: ((Int) -> Color)? = null,
    optionContentDescriptions: List<String>? = null,
) {
    if (options.isEmpty()) return
    val palette = LocalAppPalette.current
    val validSelectedIndex = selectedIndex?.takeIf { it in options.indices }
    var lastSelectedIndex by remember { mutableIntStateOf(validSelectedIndex ?: 0) }
    val hasSelection = validSelectedIndex != null
    if (validSelectedIndex != null) {
        lastSelectedIndex = validSelectedIndex
    }

    val animatedIndex by animateFloatAsState(
        targetValue = lastSelectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "segmentedIndicatorIndex",
    )
    val thumbAlpha by animateFloatAsState(
        targetValue = if (hasSelection) 1f else 0f,
        animationSpec = tween(durationMillis = CHIP_COLOR_DURATION_MS),
        label = "segmentedIndicatorAlpha",
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (hasSelection) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "segmentedIndicatorScale",
    )
    val targetPillColor = if (validSelectedIndex != null && activeColorForIndex != null) {
        activeColorForIndex(validSelectedIndex)
    } else {
        palette.primary
    }
    val pillColor by animateColorAsState(
        targetValue = targetPillColor,
        animationSpec = tween(durationMillis = CHIP_COLOR_DURATION_MS),
        label = "segmentedIndicatorColor",
    )

    val trackShape = RoundedCornerShape(14.dp)
    val thumbShape = RoundedCornerShape(11.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(trackShape)
            .background(palette.surfaceVariant)
            .border(1.dp, palette.border, trackShape)
            .padding(4.dp),
    ) {
        val density = LocalDensity.current
        val segmentWidth = maxWidth / options.size
        val segmentWidthPx = with(density) { segmentWidth.toPx() }

        Box(
            modifier = Modifier
                .width(segmentWidth)
                .fillMaxHeight()
                .graphicsLayer {
                    translationX = animatedIndex * segmentWidthPx
                    alpha = thumbAlpha
                    scaleX = thumbScale
                    scaleY = thumbScale
                }
                .clip(thumbShape)
                .background(pillColor),
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val isSelected = index == validSelectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) palette.onPrimary else palette.textMuted,
                    animationSpec = tween(durationMillis = CHIP_COLOR_DURATION_MS),
                    label = "segmentTextColor",
                )
                val interactionSource = remember { MutableInteractionSource() }
                val customDescription = optionContentDescriptions?.getOrNull(index)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(thumbShape)
                        .semantics {
                            this.selected = isSelected
                            if (customDescription != null) {
                                this.contentDescription = customDescription
                            }
                        }
                        .clickable(
                            enabled = enabled,
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.RadioButton,
                            onClick = { onSelect(index) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 150)
@Composable
private fun RecoverooSelectionChipsPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnimatedSelectionChip(
                        label = stringResource(Res.string.routine_editor_break_pill, 5),
                        selected = false,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedSelectionChip(
                        label = stringResource(Res.string.routine_editor_break_pill, 8),
                        selected = true,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedSelectionChip(
                        label = stringResource(Res.string.routine_editor_break_pill, 10),
                        selected = false,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
                AnimatedSegmentedControl(
                    options = listOf(
                        stringResource(Res.string.settings_theme_system),
                        stringResource(Res.string.settings_theme_light),
                        stringResource(Res.string.settings_theme_dark),
                    ),
                    selectedIndex = 0,
                    onSelect = {},
                )
            }
        }
    }
}
