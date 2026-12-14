package com.jhonnyb.recoveroo.ui.theme

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.body_area_calves_ankles
import com.jhonnyb.recoveroo.generated.resources.body_area_core
import com.jhonnyb.recoveroo.generated.resources.body_area_elbow_wrist_hand
import com.jhonnyb.recoveroo.generated.resources.body_area_hips_glutes
import com.jhonnyb.recoveroo.generated.resources.body_area_knees
import com.jhonnyb.recoveroo.generated.resources.body_area_lower_back
import com.jhonnyb.recoveroo.generated.resources.body_area_neck
import com.jhonnyb.recoveroo.generated.resources.body_area_upper_back_shoulders
import org.jetbrains.compose.resources.StringResource

fun BodyArea.labelResource(): StringResource = when (this) {
    BodyArea.LOWER_BACK -> Res.string.body_area_lower_back
    BodyArea.HIPS_GLUTES -> Res.string.body_area_hips_glutes
    BodyArea.KNEES -> Res.string.body_area_knees
    BodyArea.CALVES_ANKLES -> Res.string.body_area_calves_ankles
    BodyArea.CORE -> Res.string.body_area_core
    BodyArea.UPPER_BACK_SHOULDERS -> Res.string.body_area_upper_back_shoulders
    BodyArea.NECK -> Res.string.body_area_neck
    BodyArea.ELBOW_WRIST_HAND -> Res.string.body_area_elbow_wrist_hand
}
