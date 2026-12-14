package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.equipment_chair_or_bench
import com.jhonnyb.recoveroo.generated.resources.equipment_dowel_or_cane
import com.jhonnyb.recoveroo.generated.resources.equipment_dumbbells
import com.jhonnyb.recoveroo.generated.resources.equipment_floor_mat
import com.jhonnyb.recoveroo.generated.resources.equipment_foam_roller
import com.jhonnyb.recoveroo.generated.resources.equipment_mobility_ball
import com.jhonnyb.recoveroo.generated.resources.equipment_needs_label
import com.jhonnyb.recoveroo.generated.resources.equipment_resistance_band
import com.jhonnyb.recoveroo.generated.resources.equipment_step_or_stairs
import com.jhonnyb.recoveroo.generated.resources.equipment_towel_or_strap
import com.jhonnyb.recoveroo.generated.resources.equipment_wall
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

fun ExerciseEquipment.labelResource(): StringResource = when (this) {
    ExerciseEquipment.FLOOR_MAT -> Res.string.equipment_floor_mat
    ExerciseEquipment.CHAIR_OR_BENCH -> Res.string.equipment_chair_or_bench
    ExerciseEquipment.WALL -> Res.string.equipment_wall
    ExerciseEquipment.MOBILITY_BALL -> Res.string.equipment_mobility_ball
    ExerciseEquipment.DUMBBELLS -> Res.string.equipment_dumbbells
    ExerciseEquipment.RESISTANCE_BAND -> Res.string.equipment_resistance_band
    ExerciseEquipment.FOAM_ROLLER -> Res.string.equipment_foam_roller
    ExerciseEquipment.TOWEL_OR_STRAP -> Res.string.equipment_towel_or_strap
    ExerciseEquipment.STEP_OR_STAIRS -> Res.string.equipment_step_or_stairs
    ExerciseEquipment.DOWEL_OR_CANE -> Res.string.equipment_dowel_or_cane
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutineEquipmentRow(
    equipment: List<ExerciseEquipment>,
    modifier: Modifier = Modifier,
) {
    if (equipment.isEmpty()) return
    val palette = LocalAppPalette.current

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.equipment_needs_label),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.textMuted,
        )
        equipment.forEach { item ->
            Text(
                text = stringResource(item.labelResource()),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(palette.surfaceVariant)
                    .border(1.dp, palette.border, RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 72)
@Composable
private fun RoutineEquipmentRowPreview() {
    AppTheme {
        RoutineEquipmentRow(
            equipment = listOf(
                ExerciseEquipment.FLOOR_MAT,
                ExerciseEquipment.CHAIR_OR_BENCH,
                ExerciseEquipment.WALL,
            ),
            modifier = Modifier.padding(12.dp),
        )
    }
}
