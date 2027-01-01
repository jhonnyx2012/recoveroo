package com.jhonnyb.recoveroo.platform

import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppIconBridgeTest {

    @Test
    fun everyColorThemeMapsToUniqueRegisteredAndroidLauncherAlias() {
        val resolvedAliases = ColorThemePreference.entries.map(::resolveAndroidLauncherAlias)

        assertEquals(ColorThemePreference.entries.size, resolvedAliases.toSet().size)
        assertEquals(ALL_ANDROID_LAUNCHER_ALIASES.toSet(), resolvedAliases.toSet())
        assertEquals(ANDROID_MEADOW_LAUNCHER_ALIAS, resolveAndroidLauncherAlias(ColorThemePreference.MEADOW))
        assertEquals(ANDROID_TERRACOTTA_LAUNCHER_ALIAS, resolveAndroidLauncherAlias(ColorThemePreference.TERRACOTTA))
        assertEquals(ANDROID_COASTAL_LAUNCHER_ALIAS, resolveAndroidLauncherAlias(ColorThemePreference.COASTAL))
        assertEquals(ANDROID_LAVENDER_LAUNCHER_ALIAS, resolveAndroidLauncherAlias(ColorThemePreference.LAVENDER))
    }

    @Test
    fun meadowUsesPrimaryIosIconAndAlternateThemesMapToUniqueSetNames() {
        assertNull(resolveIosAlternateIconName(ColorThemePreference.MEADOW))

        val alternateNames = ColorThemePreference.entries
            .filter { it != ColorThemePreference.MEADOW }
            .map { theme ->
                val iconName = resolveIosAlternateIconName(theme)
                assertNotNull(iconName)
                assertTrue(iconName.startsWith("AppIcon"))
                iconName
            }

        assertEquals(ColorThemePreference.entries.size - 1, alternateNames.toSet().size)
        assertEquals("AppIconTerracotta", resolveIosAlternateIconName(ColorThemePreference.TERRACOTTA))
        assertEquals("AppIconCoastal", resolveIosAlternateIconName(ColorThemePreference.COASTAL))
        assertEquals("AppIconLavender", resolveIosAlternateIconName(ColorThemePreference.LAVENDER))
    }
}
