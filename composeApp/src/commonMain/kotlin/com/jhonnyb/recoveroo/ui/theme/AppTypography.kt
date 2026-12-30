package com.jhonnyb.recoveroo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.nunito_black
import com.jhonnyb.recoveroo.generated.resources.nunito_bold
import com.jhonnyb.recoveroo.generated.resources.nunito_extrabold
import com.jhonnyb.recoveroo.generated.resources.nunito_medium
import com.jhonnyb.recoveroo.generated.resources.nunito_regular
import com.jhonnyb.recoveroo.generated.resources.nunito_semibold
import org.jetbrains.compose.resources.Font

@Composable
fun appFontFamily(): FontFamily = FontFamily(
    Font(Res.font.nunito_regular, FontWeight.Normal),
    Font(Res.font.nunito_medium, FontWeight.Medium),
    Font(Res.font.nunito_semibold, FontWeight.SemiBold),
    Font(Res.font.nunito_bold, FontWeight.Bold),
    Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(Res.font.nunito_black, FontWeight.Black),
)

@Composable
fun appTypography(scale: Float = 1f): Typography {
    val nunito = appFontFamily()
    val clampedScale = scale.coerceIn(1f, 1.15f)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (44f * clampedScale).sp,
            lineHeight = (50f * clampedScale).sp,
            fontFeatureSettings = "tnum",
        ),
        headlineLarge = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (28f * clampedScale).sp,
            lineHeight = (34f * clampedScale).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (24f * clampedScale).sp,
            lineHeight = (30f * clampedScale).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (20f * clampedScale).sp,
            lineHeight = (26f * clampedScale).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.Bold,
            fontSize = (17f * clampedScale).sp,
            lineHeight = (23f * clampedScale).sp,
            fontFeatureSettings = "tnum",
        ),
        bodyLarge = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * clampedScale).sp,
            lineHeight = (23f * clampedScale).sp,
            fontFeatureSettings = "tnum",
        ),
        bodyMedium = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * clampedScale).sp,
            lineHeight = (20f * clampedScale).sp,
            fontFeatureSettings = "tnum",
        ),
        labelLarge = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (16f * clampedScale).sp,
            lineHeight = (20f * clampedScale).sp,
            fontFeatureSettings = "tnum",
        ),
        labelMedium = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.Bold,
            fontSize = (14f * clampedScale).sp,
            lineHeight = (18f * clampedScale).sp,
            fontFeatureSettings = "tnum",
        ),
        labelSmall = TextStyle(
            fontFamily = nunito,
            fontWeight = FontWeight.Bold,
            fontSize = (12f * clampedScale).sp,
            lineHeight = (16f * clampedScale).sp,
            fontFeatureSettings = "tnum",
        ),
    )
}
