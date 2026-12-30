package com.jhonnyb.recoveroo.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PracticeStudioPaletteTest {

    @Test
    fun windowAtmosphereChangesAcrossMorningAfternoonAndEveningInBothModes() {
        for (darkTheme in listOf(false, true)) {
            val palette = appPaletteFor(theme = AppColorTheme.MEADOW, darkTheme = darkTheme)
            val morning = palette.practiceStudio(SkyTimeOfDay.MORNING)
            val afternoon = palette.practiceStudio(SkyTimeOfDay.AFTERNOON)
            val evening = palette.practiceStudio(SkyTimeOfDay.EVENING)

            assertNotEquals(morning.windowSkyTop, afternoon.windowSkyTop)
            assertNotEquals(afternoon.windowSkyTop, evening.windowSkyTop)
            assertNotEquals(morning.beamStart, evening.beamStart)
            assertEquals(0f, morning.windowStarColor.alpha)
            assertEquals(0f, afternoon.windowStarColor.alpha)
            assertTrue(evening.windowStarColor.alpha > 0.5f)
            assertEquals(morning.wallTop, evening.wallTop)
        }
    }

    @Test
    fun allFourThemesExposeDistinctRoomWalls() {
        val lightWalls = AppColorTheme.entries.map { theme ->
            appPaletteFor(theme = theme, darkTheme = false).practiceStudio(SkyTimeOfDay.AFTERNOON).wallTop
        }
        assertEquals(AppColorTheme.entries.size, lightWalls.distinct().size)
    }
}
