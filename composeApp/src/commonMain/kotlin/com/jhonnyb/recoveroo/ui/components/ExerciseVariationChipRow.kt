package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_variations_counter
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_variations_title
import com.jhonnyb.recoveroo.presentation.editor.ExerciseVariantOptionUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.STATIC_EXERCISE_PREVIEW_PROGRESS
import com.jhonnyb.recoveroo.ui.animation.localizedVariantLabel
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val VariantTileShape = RoundedCornerShape(14.dp)
private val VariantThumbShape = RoundedCornerShape(10.dp)
private val VariantTileMinWidth = 104.dp
private val VariantTileLipOffset = 2.5.dp

@Composable
fun ExerciseVariationChipRow(
    selectedExerciseId: String,
    variants: List<ExerciseVariantOptionUiModel>,
    onSelectVariant: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (variants.size <= 1) return
    val palette = LocalAppPalette.current
    val selectedIndex = variants.indexOfFirst { it.exerciseId == selectedExerciseId }.coerceAtLeast(0)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.edit_exercise_variations_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
            )
            Text(
                text = stringResource(
                    Res.string.edit_exercise_variations_counter,
                    selectedIndex + 1,
                    variants.size,
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.textMuted,
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val spacing = 8.dp
            val maxColumns = ((maxWidth + spacing) / (VariantTileMinWidth + spacing))
                .toInt()
                .coerceIn(2, 4)
            val columns = minOf(maxColumns, variants.size)
            val rows = remember(variants, columns) { variants.chunked(columns) }

            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                rows.forEach { rowVariants ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
                    ) {
                        rowVariants.forEach { variant ->
                            VisualVariantTile(
                                variant = variant,
                                isSelected = variant.exerciseId == selectedExerciseId,
                                onClick = { onSelectVariant(variant.exerciseId) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowVariants.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualVariantTile(
    variant: ExerciseVariantOptionUiModel,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val label = localizedVariantLabel(
        variantLabel = variant.variantLabel,
        mediaKey = variant.mediaKey,
        fallbackName = variant.fallbackName,
    )
    val lipColor = palette.secondaryPillLip

    Box(
        modifier = modifier
            .then(
                if (isSelected) {
                    Modifier.drawBehind {
                        val lipPx = VariantTileLipOffset.toPx()
                        val cornerPx = 14.dp.toPx()
                        drawRoundRect(
                            color = lipColor,
                            topLeft = Offset(0f, lipPx),
                            size = Size(size.width, size.height),
                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                        )
                    }
                } else {
                    Modifier
                },
            )
            .clip(VariantTileShape)
            .background(if (isSelected) palette.primarySoft else palette.surfaceVariant)
            .border(
                width = 1.5.dp,
                color = if (isSelected) palette.primary else palette.border,
                shape = VariantTileShape,
            )
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 7.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(VariantThumbShape)
                    .background(palette.surface)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) palette.cushionBorder else palette.border,
                        shape = VariantThumbShape,
                    ),
            ) {
                if (variant.mediaKey.isNotBlank()) {
                    ExerciseAnimationStage(
                        mediaKey = variant.mediaKey,
                        peakHoldRatio = 0.25f,
                        activeSide = ExerciseSide.LEFT,
                        cycleProgressProvider = { STATIC_EXERCISE_PREVIEW_PROGRESS },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 17.sp,
                ),
                color = if (isSelected) palette.accentText else palette.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(palette.primary),
                contentAlignment = Alignment.Center,
            ) {
                VariantCheckmarkIcon(color = palette.onPrimary)
            }
        }
    }
}

@Composable
private fun VariantCheckmarkIcon(color: Color) {
    val path = remember { Path() }
    Canvas(modifier = Modifier.size(10.dp)) {
        path.reset()
        path.moveTo(size.width * 0.15f, size.height * 0.52f)
        path.lineTo(size.width * 0.42f, size.height * 0.78f)
        path.lineTo(size.width * 0.86f, size.height * 0.24f)
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Preview(widthDp = 360, heightDp = 160)
@Composable
private fun ExerciseVariationChipRowPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ExerciseVariationChipRow(
                selectedExerciseId = "ex-glute-bridge",
                variants = listOf(
                    ExerciseVariantOptionUiModel(
                        exerciseId = "ex-glute-bridge",
                        mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                        fallbackName = "Glute Bridge",
                        variantLabel = "Standard",
                    ),
                    ExerciseVariantOptionUiModel(
                        exerciseId = "ex-hamstring-bridge",
                        mediaKey = ExerciseMediaKeys.HAMSTRING_BRIDGE,
                        fallbackName = "Hamstring Bridge",
                        variantLabel = "Hamstring",
                    ),
                ),
                onSelectVariant = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
