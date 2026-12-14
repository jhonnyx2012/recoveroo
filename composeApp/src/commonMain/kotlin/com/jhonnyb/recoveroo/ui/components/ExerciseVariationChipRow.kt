package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_variation_label
import com.jhonnyb.recoveroo.presentation.editor.ExerciseVariantOptionUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.localizedVariantLabel
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseVariationChipRow(
    selectedExerciseId: String,
    variants: List<ExerciseVariantOptionUiModel>,
    onSelectVariant: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (variants.size <= 1) return
    val palette = LocalAppPalette.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.edit_exercise_variation_label),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = palette.textPrimary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            variants.forEach { variant ->
                AnimatedSelectionChip(
                    label = localizedVariantLabel(
                        variantLabel = variant.variantLabel,
                        mediaKey = variant.mediaKey,
                        fallbackName = variant.fallbackName,
                    ),
                    selected = variant.exerciseId == selectedExerciseId,
                    onClick = { onSelectVariant(variant.exerciseId) },
                    cornerRadius = 12.dp,
                    horizontalPadding = 14.dp,
                    verticalPadding = 8.dp,
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 110)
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
