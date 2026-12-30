package com.jhonnyb.recoveroo.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
enum class AppColorTheme {
    MEADOW,
    TERRACOTTA,
    COASTAL,
    LAVENDER,
}

@Immutable
enum class SkyTimeOfDay {
    MORNING,
    AFTERNOON,
    EVENING,
}

@Immutable
data class HillColors(
    val back: Color,
    val front: Color,
)

@Immutable
data class LivingSkyPalette(
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val sunFill: Color,
    val sunGlow: Color,
    val cloudFill: Color,
    val cloudSoft: Color,
    val skyText: Color,
    val skySubtitle: Color,
    val starColor: Color,
    val hillBack: Color,
    val hillFront: Color,
)

@Immutable
data class AppPalette(
    val colorTheme: AppColorTheme = AppColorTheme.MEADOW,
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val primary: Color,
    val primarySoft: Color,
    val onPrimary: Color,
    val secondary: Color,
    val secondarySoft: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val textHint: Color,
    val figureBody: Color,
    val figureBack: Color,
    val figureOutline: Color,
    val figureShadow: Color,
    val matFill: Color,
    val plaqueEdge: Color,
    val primaryBright: Color,
    val primaryDeep: Color,
    val accentText: Color,
    val gold: Color,
    val cushionBg: Color,
    val cushionBorder: Color,
    val cushionText: Color,
    val secondaryPillBorder: Color,
    val secondaryPillLip: Color,
    val missedBg: Color,
    val missedBorder: Color,
    val missedInk: Color,
    val futureBorder: Color,
    val rooFur: Color,
    val rooCream: Color,
    val painLevelColors: List<Color>,
    val morningHills: HillColors,
    val afternoonHills: HillColors,
    val eveningHills: HillColors,
) {
    fun livingSky(timeOfDay: SkyTimeOfDay): LivingSkyPalette {
        val hills = when (timeOfDay) {
            SkyTimeOfDay.MORNING -> morningHills
            SkyTimeOfDay.AFTERNOON -> afternoonHills
            SkyTimeOfDay.EVENING -> eveningHills
        }
        return if (isDark) {
            darkLivingSky(timeOfDay = timeOfDay, hills = hills)
        } else {
            lightLivingSky(timeOfDay = timeOfDay, hills = hills)
        }
    }

    fun practiceStudio(timeOfDay: SkyTimeOfDay = SkyTimeOfDay.AFTERNOON): PracticeStudioPalette =
        practiceStudioFor(theme = colorTheme, isDark = isDark, timeOfDay = timeOfDay)

    fun painColorForScore(score: Int): Color =
        painLevelColors[(score - 1).coerceIn(0, painLevelColors.lastIndex)]
}

private fun lightLivingSky(
    timeOfDay: SkyTimeOfDay,
    hills: HillColors,
): LivingSkyPalette = when (timeOfDay) {
    SkyTimeOfDay.MORNING -> LivingSkyPalette(
        skyTop = Color(0xFFC9DBF0),
        skyMid = Color(0xFFE8EBF0),
        skyBottom = Color(0xFFFDE1C2),
        sunFill = Color(0xFFFFBD6E),
        sunGlow = Color(0x94FFBD6E),
        cloudFill = Color(0xE6FFFCF8),
        cloudSoft = Color(0x9EFFFCF8),
        skyText = Color(0xFF141B22),
        skySubtitle = Color(0xFF3A4A57),
        starColor = Color.White,
        hillBack = hills.back,
        hillFront = hills.front,
    )

    SkyTimeOfDay.AFTERNOON -> LivingSkyPalette(
        skyTop = Color(0xFF93CCF4),
        skyMid = Color(0xFFC8E7FC),
        skyBottom = Color(0xFFECF7FD),
        sunFill = Color(0xFFFFE07A),
        sunGlow = Color(0xADFFE07A),
        cloudFill = Color(0xF2FFFFFF),
        cloudSoft = Color(0xADFFFFFF),
        skyText = Color(0xFF111D26),
        skySubtitle = Color(0xFF30495A),
        starColor = Color.White,
        hillBack = hills.back,
        hillFront = hills.front,
    )

    SkyTimeOfDay.EVENING -> LivingSkyPalette(
        skyTop = Color(0xFF3C4D72),
        skyMid = Color(0xFF56648A),
        skyBottom = Color(0xFF7E7F9F),
        sunFill = Color(0xFFFFF2C4),
        sunGlow = Color(0x7AFFF2C4),
        cloudFill = Color(0x3DE8EEFF),
        cloudSoft = Color(0x24E8EEFF),
        skyText = Color.White,
        skySubtitle = Color(0xFFE6ECF8),
        starColor = Color(0xF5FFFCE8),
        hillBack = hills.back,
        hillFront = hills.front,
    )
}

private fun darkLivingSky(
    timeOfDay: SkyTimeOfDay,
    hills: HillColors,
): LivingSkyPalette = when (timeOfDay) {
    SkyTimeOfDay.MORNING -> LivingSkyPalette(
        skyTop = Color(0xFF3E5B84),
        skyMid = Color(0xFF827191),
        skyBottom = Color(0xFFD89E7E),
        sunFill = Color(0xFFFFE0A3),
        sunGlow = Color(0x8FFFE0A3),
        cloudFill = Color(0x5CFFF2E6),
        cloudSoft = Color(0x38FFF2E6),
        skyText = Color.White,
        skySubtitle = Color(0xFFF5EFEA),
        starColor = Color.White,
        hillBack = hills.back,
        hillFront = hills.front,
    )

    SkyTimeOfDay.AFTERNOON -> LivingSkyPalette(
        skyTop = Color(0xFF235B88),
        skyMid = Color(0xFF3C81AC),
        skyBottom = Color(0xFF6FAFD0),
        sunFill = Color(0xFFFFE58F),
        sunGlow = Color(0x7AFFE58F),
        cloudFill = Color(0x5CF6FCFF),
        cloudSoft = Color(0x38F6FCFF),
        skyText = Color.White,
        skySubtitle = Color(0xFFE6F4FC),
        starColor = Color.White,
        hillBack = hills.back,
        hillFront = hills.front,
    )

    SkyTimeOfDay.EVENING -> LivingSkyPalette(
        skyTop = Color(0xFF192338),
        skyMid = Color(0xFF24324E),
        skyBottom = Color(0xFF354462),
        sunFill = Color(0xFFFBEAC0),
        sunGlow = Color(0x5CFBEAC0),
        cloudFill = Color(0x24D2E0F5),
        cloudSoft = Color(0x14D2E0F5),
        skyText = Color.White,
        skySubtitle = Color(0xFFD6E0EE),
        starColor = Color(0xF5FFF9E0),
        hillBack = hills.back,
        hillFront = hills.front,
    )
}

private val LightPainColors = listOf(
    Color(0xFF1F7550),
    Color(0xFF47946A),
    Color(0xFFC98A1A),
    Color(0xFFD66A36),
    Color(0xFFC24136),
)

private val DarkPainColors = listOf(
    Color(0xFF4CC68C),
    Color(0xFF79D4A4),
    Color(0xFFF2C25E),
    Color(0xFFF09162),
    Color(0xFFE86E66),
)

private val LightMeadowPalette = AppPalette(
    colorTheme = AppColorTheme.MEADOW,
    isDark = false,
    canvas = Color(0xFFF5F6F2),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFECEEE7),
    border = Color(0xFFDCE2D8),
    primary = Color(0xFF1F7550),
    primarySoft = Color(0xFFDCF2E7),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFC85A38),
    secondarySoft = Color(0xFFFBE8E0),
    textPrimary = Color(0xFF141A17),
    textMuted = Color(0xFF424E48),
    textHint = Color(0xFF69756E),
    figureBody = Color(0xFF8A9696),
    figureBack = Color(0xFFB2BCBC),
    figureOutline = Color(0xFF738080),
    figureShadow = Color(0x1A1C2526),
    matFill = Color(0x38155539),
    plaqueEdge = Color(0xFFD2D9CC),
    primaryBright = Color(0xFF278C61),
    primaryDeep = Color(0xFF155539),
    accentText = Color(0xFF1A6B48),
    gold = Color(0xFFC68A18),
    cushionBg = Color(0xFFDCF2E7),
    cushionBorder = Color(0xFFB7DFC9),
    cushionText = Color(0xFF1A6B48),
    secondaryPillBorder = Color(0x611F7550),
    secondaryPillLip = Color(0xFF96CEB3),
    missedBg = Color(0xFFE4E8E0),
    missedBorder = Color(0xFFCFD6CA),
    missedInk = Color(0xFF6E7A73),
    futureBorder = Color(0xFFBDC6BC),
    rooFur = Color(0xFFD88A65),
    rooCream = Color(0xFFF8EAE0),
    painLevelColors = LightPainColors,
    morningHills = HillColors(back = Color(0xFF9CD3B6), front = Color(0xFF7AC19C)),
    afternoonHills = HillColors(back = Color(0xFF93D4AC), front = Color(0xFF6DBA8C)),
    eveningHills = HillColors(back = Color(0xFF5C8D7E), front = Color(0xFF457466)),
)

private val DarkMeadowPalette = AppPalette(
    colorTheme = AppColorTheme.MEADOW,
    isDark = true,
    canvas = Color(0xFF2D353C),
    surface = Color(0xFF3C464F),
    surfaceVariant = Color(0xFF303941),
    border = Color(0xFF4E5A65),
    primary = Color(0xFF217E56),
    primarySoft = Color(0xFF274E42),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFF0AC90),
    secondarySoft = Color(0xFF4A372F),
    textPrimary = Color(0xFFFFFFFF),
    textMuted = Color(0xFFDCE4E9),
    textHint = Color(0xFFA8B5BE),
    figureBody = Color(0xFFCFD7D7),
    figureBack = Color(0xFF869494),
    figureOutline = Color(0xFF556666),
    figureShadow = Color(0x38121A1B),
    matFill = Color(0x3391EEC4),
    plaqueEdge = Color(0xFF22292F),
    primaryBright = Color(0xFF2A9668),
    primaryDeep = Color(0xFF15563A),
    accentText = Color(0xFF91EEC4),
    gold = Color(0xFFFAD87A),
    cushionBg = Color(0xFF274E42),
    cushionBorder = Color(0xFF3E7563),
    cushionText = Color(0xFFFFFFFF),
    secondaryPillBorder = Color(0x6B91EEC4),
    secondaryPillLip = Color(0xFF17332A),
    missedBg = Color(0xFF333C44),
    missedBorder = Color(0xFF4A5661),
    missedInk = Color(0xFF9BA9B3),
    futureBorder = Color(0xFF5D6A75),
    rooFur = Color(0xFFDF9777),
    rooCream = Color(0xFFF4E1D4),
    painLevelColors = DarkPainColors,
    morningHills = HillColors(back = Color(0xFF3D7861), front = Color(0xFF2D604E)),
    afternoonHills = HillColors(back = Color(0xFF327055), front = Color(0xFF235943)),
    eveningHills = HillColors(back = Color(0xFF244A45), front = Color(0xFF1A3A38)),
)

private val LightTerracottaPalette = LightMeadowPalette.copy(
    colorTheme = AppColorTheme.TERRACOTTA,
    canvas = Color(0xFFF9F6F2),
    surfaceVariant = Color(0xFFF1ECE5),
    border = Color(0xFFE5DCD2),
    primary = Color(0xFFC85A38),
    primarySoft = Color(0xFFFBE8E0),
    textPrimary = Color(0xFF1E1A17),
    textMuted = Color(0xFF574C45),
    textHint = Color(0xFF7B7068),
    matFill = Color(0x389B4024),
    plaqueEdge = Color(0xFFDDD2C5),
    primaryBright = Color(0xFFDB6E4B),
    primaryDeep = Color(0xFF9B4024),
    accentText = Color(0xFFB24929),
    cushionBg = Color(0xFFFBE8E0),
    cushionBorder = Color(0xFFECC8B8),
    cushionText = Color(0xFFB24929),
    secondaryPillBorder = Color(0x61C85A38),
    secondaryPillLip = Color(0xFFE6B5A1),
    missedBg = Color(0xFFEBE4DB),
    missedBorder = Color(0xFFD8CEC2),
    missedInk = Color(0xFF7E726A),
    futureBorder = Color(0xFFC7BCB0),
    rooFur = Color(0xFFD4825D),
    morningHills = HillColors(back = Color(0xFFE5BFA4), front = Color(0xFFD49E7D)),
    afternoonHills = HillColors(back = Color(0xFFE4BA9A), front = Color(0xFFD19773)),
    eveningHills = HillColors(back = Color(0xFF9B7A77), front = Color(0xFF816160)),
)

private val DarkTerracottaPalette = DarkMeadowPalette.copy(
    colorTheme = AppColorTheme.TERRACOTTA,
    canvas = Color(0xFF2F3138),
    surface = Color(0xFF3E414B),
    surfaceVariant = Color(0xFF333640),
    border = Color(0xFF525664),
    primary = Color(0xFFD46442),
    primarySoft = Color(0xFF5A3D39),
    textMuted = Color(0xFFE0DFE6),
    textHint = Color(0xFFB0B2BE),
    matFill = Color(0x33F8B59B),
    plaqueEdge = Color(0xFF23252C),
    primaryBright = Color(0xFFE57957),
    primaryDeep = Color(0xFF9D4327),
    accentText = Color(0xFFF8B59B),
    cushionBg = Color(0xFF5A3D39),
    cushionBorder = Color(0xFF825B54),
    cushionText = Color(0xFFFFFFFF),
    secondaryPillBorder = Color(0x6BF8B59B),
    secondaryPillLip = Color(0xFF3B2623),
    missedBg = Color(0xFF363943),
    missedBorder = Color(0xFF4E5260),
    missedInk = Color(0xFFA0A2B0),
    futureBorder = Color(0xFF636775),
    morningHills = HillColors(back = Color(0xFF8B6155), front = Color(0xFF714B42)),
    afternoonHills = HillColors(back = Color(0xFF825749), front = Color(0xFF694338)),
    eveningHills = HillColors(back = Color(0xFF564147), front = Color(0xFF443238)),
)

private val LightCoastalPalette = LightMeadowPalette.copy(
    colorTheme = AppColorTheme.COASTAL,
    canvas = Color(0xFFF3F7F9),
    surfaceVariant = Color(0xFFE8EFF3),
    border = Color(0xFFD5E1E8),
    primary = Color(0xFF1E6F8E),
    primarySoft = Color(0xFFDCEFF7),
    textPrimary = Color(0xFF132028),
    textMuted = Color(0xFF425560),
    textHint = Color(0xFF667985),
    matFill = Color(0x38145168),
    plaqueEdge = Color(0xFFCBD9E2),
    primaryBright = Color(0xFF2986AA),
    primaryDeep = Color(0xFF145168),
    accentText = Color(0xFF19617D),
    cushionBg = Color(0xFFDCEFF7),
    cushionBorder = Color(0xFFB4D9EA),
    cushionText = Color(0xFF19617D),
    secondaryPillBorder = Color(0x611E6F8E),
    secondaryPillLip = Color(0xFF9BC9DF),
    missedBg = Color(0xFFE1EAF0),
    missedBorder = Color(0xFFCCD8E1),
    missedInk = Color(0xFF6A7D88),
    futureBorder = Color(0xFFB7C7D2),
    morningHills = HillColors(back = Color(0xFF9ECAE0), front = Color(0xFF79B1CE)),
    afternoonHills = HillColors(back = Color(0xFF94C5DF), front = Color(0xFF6DAACA)),
    eveningHills = HillColors(back = Color(0xFF5D83A0), front = Color(0xFF466A87)),
)

private val DarkCoastalPalette = DarkMeadowPalette.copy(
    colorTheme = AppColorTheme.COASTAL,
    canvas = Color(0xFF2A333C),
    surface = Color(0xFF384450),
    surfaceVariant = Color(0xFF2E3944),
    border = Color(0xFF4C5B6B),
    primary = Color(0xFF267E9F),
    primarySoft = Color(0xFF264E63),
    textMuted = Color(0xFFDCE6EE),
    textHint = Color(0xFFA3B4C2),
    matFill = Color(0x3395DCF4),
    plaqueEdge = Color(0xFF1E262E),
    primaryBright = Color(0xFF3396BA),
    primaryDeep = Color(0xFF185A73),
    accentText = Color(0xFF95DCF4),
    cushionBg = Color(0xFF264E63),
    cushionBorder = Color(0xFF407693),
    cushionText = Color(0xFFFFFFFF),
    secondaryPillBorder = Color(0x6B95DCF4),
    secondaryPillLip = Color(0xFF173342),
    missedBg = Color(0xFF313C47),
    missedBorder = Color(0xFF475665),
    missedInk = Color(0xFF97A8B6),
    futureBorder = Color(0xFF5D6E7E),
    morningHills = HillColors(back = Color(0xFF3D6D84), front = Color(0xFF2D586E)),
    afternoonHills = HillColors(back = Color(0xFF32667F), front = Color(0xFF225068)),
    eveningHills = HillColors(back = Color(0xFF25455A), front = Color(0xFF1B3649)),
)

private val LightLavenderPalette = LightMeadowPalette.copy(
    colorTheme = AppColorTheme.LAVENDER,
    canvas = Color(0xFFF6F5F9),
    surfaceVariant = Color(0xFFECEAF3),
    border = Color(0xFFDDD9EA),
    primary = Color(0xFF5952A5),
    primarySoft = Color(0xFFEAE8F9),
    textPrimary = Color(0xFF1A1826),
    textMuted = Color(0xFF4C4860),
    textHint = Color(0xFF726E87),
    matFill = Color(0x33403A7C),
    plaqueEdge = Color(0xFFD3CFE2),
    primaryBright = Color(0xFF6C64BC),
    primaryDeep = Color(0xFF403A7C),
    accentText = Color(0xFF4C4591),
    cushionBg = Color(0xFFEAE8F9),
    cushionBorder = Color(0xFFCAC5EB),
    cushionText = Color(0xFF4C4591),
    secondaryPillBorder = Color(0x615952A5),
    secondaryPillLip = Color(0xFFB9B2E5),
    missedBg = Color(0xFFE6E3F0),
    missedBorder = Color(0xFFD3CFE2),
    missedInk = Color(0xFF74708A),
    futureBorder = Color(0xFFC0BBD2),
    morningHills = HillColors(back = Color(0xFFBEB6E0), front = Color(0xFFA298D0)),
    afternoonHills = HillColors(back = Color(0xFFB9B1DE), front = Color(0xFF9B90CC)),
    eveningHills = HillColors(back = Color(0xFF766FA3), front = Color(0xFF5D568A)),
)

private val DarkLavenderPalette = DarkMeadowPalette.copy(
    colorTheme = AppColorTheme.LAVENDER,
    canvas = Color(0xFF2E2F3A),
    surface = Color(0xFF3D3E4C),
    surfaceVariant = Color(0xFF323340),
    border = Color(0xFF525366),
    primary = Color(0xFF6760B8),
    primarySoft = Color(0xFF3D3B68),
    textMuted = Color(0xFFE0DFF0),
    textHint = Color(0xFFAAA8BE),
    matFill = Color(0x33C5BFFA),
    plaqueEdge = Color(0xFF22232D),
    primaryBright = Color(0xFF7B74CE),
    primaryDeep = Color(0xFF48428A),
    accentText = Color(0xFFC5BFFA),
    cushionBg = Color(0xFF3D3B68),
    cushionBorder = Color(0xFF605D9B),
    cushionText = Color(0xFFFFFFFF),
    secondaryPillBorder = Color(0x6BC5BFFA),
    secondaryPillLip = Color(0xFF262445),
    missedBg = Color(0xFF353644),
    missedBorder = Color(0xFF4B4C5E),
    missedInk = Color(0xFF9E9DB4),
    futureBorder = Color(0xFF63647A),
    morningHills = HillColors(back = Color(0xFF5B5688), front = Color(0xFF484472)),
    afternoonHills = HillColors(back = Color(0xFF504C7A), front = Color(0xFF3E3A66)),
    eveningHills = HillColors(back = Color(0xFF3B385C), front = Color(0xFF2D2A4A)),
)

fun appPaletteFor(
    theme: AppColorTheme = AppColorTheme.MEADOW,
    darkTheme: Boolean = false,
): AppPalette = when (theme) {
    AppColorTheme.MEADOW -> if (darkTheme) DarkMeadowPalette else LightMeadowPalette
    AppColorTheme.TERRACOTTA -> if (darkTheme) DarkTerracottaPalette else LightTerracottaPalette
    AppColorTheme.COASTAL -> if (darkTheme) DarkCoastalPalette else LightCoastalPalette
    AppColorTheme.LAVENDER -> if (darkTheme) DarkLavenderPalette else LightLavenderPalette
}

val LightAppPalette: AppPalette = LightMeadowPalette
val DarkAppPalette: AppPalette = DarkMeadowPalette

val LocalAppPalette = staticCompositionLocalOf { LightAppPalette }
