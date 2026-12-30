package com.jhonnyb.recoveroo.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class PracticeStudioPalette(
    val wallTop: Color,
    val wallBottom: Color,
    val floorFill: Color,
    val baseboardStroke: Color,
    val windowSkyTop: Color,
    val windowSkyBottom: Color,
    val windowCelestialFill: Color,
    val windowCelestialGlow: Color,
    val windowStarColor: Color,
    val windowFrame: Color,
    val beamStart: Color,
    val beamMid: Color,
    val beamEnd: Color,
    val matFill: Color,
    val matStroke: Color,
    val dumbbellPlate: Color,
    val dumbbellBar: Color,
)

@Immutable
private data class StudioWindowAtmosphere(
    val windowSkyTop: Color,
    val windowSkyBottom: Color,
    val windowCelestialFill: Color,
    val windowCelestialGlow: Color,
    val windowStarColor: Color,
    val beamStart: Color,
    val beamMid: Color,
    val beamEnd: Color,
)

@Immutable
private data class StudioRoomSurfacePalette(
    val wallTop: Color,
    val wallBottom: Color,
    val floorFill: Color,
    val baseboardStroke: Color,
    val windowFrame: Color,
    val matFill: Color,
    val matStroke: Color,
    val dumbbellPlate: Color,
    val dumbbellBar: Color,
)

private val LightMeadowRoom = StudioRoomSurfacePalette(
    wallTop = Color(0xFFCBE7D7),
    wallBottom = Color(0xFFDCEFE4),
    floorFill = Color(0xFFBFE0CE),
    baseboardStroke = Color(0xFFA9D1BB),
    windowFrame = Color(0xFF9BC7AF),
    matFill = Color(0x29155539),
    matStroke = Color(0x3D155539),
    dumbbellPlate = Color(0xFF5A6E65),
    dumbbellBar = Color(0xFF788C83),
)

private val LightTerracottaRoom = StudioRoomSurfacePalette(
    wallTop = Color(0xFFF3D9CB),
    wallBottom = Color(0xFFF8E7DD),
    floorFill = Color(0xFFEAD0C1),
    baseboardStroke = Color(0xFFDCBDA9),
    windowFrame = Color(0xFFD6B4A2),
    matFill = Color(0x249B4024),
    matStroke = Color(0x389B4024),
    dumbbellPlate = Color(0xFF6D615B),
    dumbbellBar = Color(0xFF8B7E77),
)

private val LightCoastalRoom = StudioRoomSurfacePalette(
    wallTop = Color(0xFFCAE2F0),
    wallBottom = Color(0xFFDCECF5),
    floorFill = Color(0xFFBEDAE9),
    baseboardStroke = Color(0xFFA5C8DC),
    windowFrame = Color(0xFF9BC1D6),
    matFill = Color(0x26145168),
    matStroke = Color(0x3B145168),
    dumbbellPlate = Color(0xFF586B77),
    dumbbellBar = Color(0xFF768A97),
)

private val LightLavenderRoom = StudioRoomSurfacePalette(
    wallTop = Color(0xFFDDD8F2),
    wallBottom = Color(0xFFEAE7F7),
    floorFill = Color(0xFFD1CBEB),
    baseboardStroke = Color(0xFFBDB5DF),
    windowFrame = Color(0xFFB6AEDC),
    matFill = Color(0x24403A7C),
    matStroke = Color(0x38403A7C),
    dumbbellPlate = Color(0xFF636078),
    dumbbellBar = Color(0xFF827F97),
)

private val DarkMeadowRoom = StudioRoomSurfacePalette(
    wallTop = Color(0xFF28373B),
    wallBottom = Color(0xFF2F4044),
    floorFill = Color(0xFF222F34),
    baseboardStroke = Color(0xFF3A4E53),
    windowFrame = Color(0xFF547075),
    matFill = Color(0x2491EEC4),
    matStroke = Color(0x3891EEC4),
    dumbbellPlate = Color(0xFF7B8C98),
    dumbbellBar = Color(0xFF98A8B3),
)

private val DarkTerracottaRoom = StudioRoomSurfacePalette(
    wallTop = Color(0xFF3B3338),
    wallBottom = Color(0xFF433A40),
    floorFill = Color(0xFF302A30),
    baseboardStroke = Color(0xFF54474D),
    windowFrame = Color(0xFF6E5C64),
    matFill = Color(0x21F8B59B),
    matStroke = Color(0x36F8B59B),
    dumbbellPlate = Color(0xFF818494),
    dumbbellBar = Color(0xFF9CA0B0),
)

private val DarkCoastalRoom = StudioRoomSurfacePalette(
    wallTop = Color(0xFF263846),
    wallBottom = Color(0xFF2D4151),
    floorFill = Color(0xFF202F3B),
    baseboardStroke = Color(0xFF384F61),
    windowFrame = Color(0xFF52728B),
    matFill = Color(0x2195DCF4),
    matStroke = Color(0x3695DCF4),
    dumbbellPlate = Color(0xFF7B8E9E),
    dumbbellBar = Color(0xFF97AAB9),
)

private val DarkLavenderRoom = StudioRoomSurfacePalette(
    wallTop = Color(0xFF333349),
    wallBottom = Color(0xFF3B3B54),
    floorFill = Color(0xFF29293C),
    baseboardStroke = Color(0xFF494868),
    windowFrame = Color(0xFF64628D),
    matFill = Color(0x21C5BFFA),
    matStroke = Color(0x36C5BFFA),
    dumbbellPlate = Color(0xFF807F98),
    dumbbellBar = Color(0xFF9C9BB4),
)

private val LightMorningAtmosphere = StudioWindowAtmosphere(
    windowSkyTop = Color(0xFFFADBB0),
    windowSkyBottom = Color(0xFFFFF7E8),
    windowCelestialFill = Color(0xFFFFCE78),
    windowCelestialGlow = Color(0x6BFFE29E),
    windowStarColor = Color.Transparent,
    beamStart = Color(0xCCFFE3BC),
    beamMid = Color(0x70FFECD0),
    beamEnd = Color(0x00FFF2DB),
)

private val LightAfternoonAtmosphere = StudioWindowAtmosphere(
    windowSkyTop = Color(0xFFCDEAF9),
    windowSkyBottom = Color(0xFFFFFCEB),
    windowCelestialFill = Color(0xFFFFE999),
    windowCelestialGlow = Color(0x78FFF5C4),
    windowStarColor = Color.Transparent,
    beamStart = Color(0xD1FFFAD4),
    beamMid = Color(0x75FFFCE6),
    beamEnd = Color(0x00FFFDEB),
)

private val LightEveningAtmosphere = StudioWindowAtmosphere(
    windowSkyTop = Color(0xFF314368),
    windowSkyBottom = Color(0xFF5A6D94),
    windowCelestialFill = Color(0xFFF8F1D2),
    windowCelestialGlow = Color(0x52DCEBFF),
    windowStarColor = Color(0xE6FFF7DE),
    beamStart = Color(0x6EDBEAFF),
    beamMid = Color(0x36E4F0FF),
    beamEnd = Color(0x00EBF4FF),
)

private val DarkMorningAtmosphere = StudioWindowAtmosphere(
    windowSkyTop = Color(0xFF4C5E80),
    windowSkyBottom = Color(0xFF94777E),
    windowCelestialFill = Color(0xFFF8CE88),
    windowCelestialGlow = Color(0x52FCDCA0),
    windowStarColor = Color.Transparent,
    beamStart = Color(0x2EFFDCB5),
    beamMid = Color(0x16FFE4C4),
    beamEnd = Color(0x00FFEBD0),
)

private val DarkAfternoonAtmosphere = StudioWindowAtmosphere(
    windowSkyTop = Color(0xFF447194),
    windowSkyBottom = Color(0xFF6B93A8),
    windowCelestialFill = Color(0xFFFFEEA8),
    windowCelestialGlow = Color(0x52FFF4C2),
    windowStarColor = Color.Transparent,
    beamStart = Color(0x28FFF7D6),
    beamMid = Color(0x14FFF8DE),
    beamEnd = Color(0x00FFF9E6),
)

private val DarkEveningAtmosphere = StudioWindowAtmosphere(
    windowSkyTop = Color(0xFF1C2944),
    windowSkyBottom = Color(0xFF314368),
    windowCelestialFill = Color(0xFFF6EFC8),
    windowCelestialGlow = Color(0x47CFE3FF),
    windowStarColor = Color(0xE6FFF5D6),
    beamStart = Color(0x2AD6E8FF),
    beamMid = Color(0x14D6E8FF),
    beamEnd = Color(0x00D6E8FF),
)

private fun roomSurfaceFor(
    theme: AppColorTheme,
    isDark: Boolean,
): StudioRoomSurfacePalette = when (theme) {
    AppColorTheme.MEADOW -> if (isDark) DarkMeadowRoom else LightMeadowRoom
    AppColorTheme.TERRACOTTA -> if (isDark) DarkTerracottaRoom else LightTerracottaRoom
    AppColorTheme.COASTAL -> if (isDark) DarkCoastalRoom else LightCoastalRoom
    AppColorTheme.LAVENDER -> if (isDark) DarkLavenderRoom else LightLavenderRoom
}

private fun windowAtmosphereFor(
    timeOfDay: SkyTimeOfDay,
    isDark: Boolean,
): StudioWindowAtmosphere = when (timeOfDay) {
    SkyTimeOfDay.MORNING -> if (isDark) DarkMorningAtmosphere else LightMorningAtmosphere
    SkyTimeOfDay.AFTERNOON -> if (isDark) DarkAfternoonAtmosphere else LightAfternoonAtmosphere
    SkyTimeOfDay.EVENING -> if (isDark) DarkEveningAtmosphere else LightEveningAtmosphere
}

internal fun practiceStudioFor(
    theme: AppColorTheme,
    isDark: Boolean,
    timeOfDay: SkyTimeOfDay = SkyTimeOfDay.AFTERNOON,
): PracticeStudioPalette {
    val room = roomSurfaceFor(theme = theme, isDark = isDark)
    val atmosphere = windowAtmosphereFor(timeOfDay = timeOfDay, isDark = isDark)
    return PracticeStudioPalette(
        wallTop = room.wallTop,
        wallBottom = room.wallBottom,
        floorFill = room.floorFill,
        baseboardStroke = room.baseboardStroke,
        windowSkyTop = atmosphere.windowSkyTop,
        windowSkyBottom = atmosphere.windowSkyBottom,
        windowCelestialFill = atmosphere.windowCelestialFill,
        windowCelestialGlow = atmosphere.windowCelestialGlow,
        windowStarColor = atmosphere.windowStarColor,
        windowFrame = room.windowFrame,
        beamStart = atmosphere.beamStart,
        beamMid = atmosphere.beamMid,
        beamEnd = atmosphere.beamEnd,
        matFill = room.matFill,
        matStroke = room.matStroke,
        dumbbellPlate = room.dumbbellPlate,
        dumbbellBar = room.dumbbellBar,
    )
}
