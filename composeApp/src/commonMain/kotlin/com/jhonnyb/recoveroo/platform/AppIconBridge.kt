package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference

private const val ANDROID_ALIAS_PACKAGE_PREFIX = "com.jhonnyb.recoveroo"

internal const val ANDROID_MEADOW_LAUNCHER_ALIAS = "$ANDROID_ALIAS_PACKAGE_PREFIX.MainActivityMeadow"
internal const val ANDROID_TERRACOTTA_LAUNCHER_ALIAS = "$ANDROID_ALIAS_PACKAGE_PREFIX.MainActivityTerracotta"
internal const val ANDROID_COASTAL_LAUNCHER_ALIAS = "$ANDROID_ALIAS_PACKAGE_PREFIX.MainActivityCoastal"
internal const val ANDROID_LAVENDER_LAUNCHER_ALIAS = "$ANDROID_ALIAS_PACKAGE_PREFIX.MainActivityLavender"

internal val ALL_ANDROID_LAUNCHER_ALIASES: List<String> = listOf(
    ANDROID_MEADOW_LAUNCHER_ALIAS,
    ANDROID_TERRACOTTA_LAUNCHER_ALIAS,
    ANDROID_COASTAL_LAUNCHER_ALIAS,
    ANDROID_LAVENDER_LAUNCHER_ALIAS,
)

internal fun resolveAndroidLauncherAlias(colorThemePreference: ColorThemePreference): String =
    when (colorThemePreference) {
        ColorThemePreference.MEADOW -> ANDROID_MEADOW_LAUNCHER_ALIAS
        ColorThemePreference.TERRACOTTA -> ANDROID_TERRACOTTA_LAUNCHER_ALIAS
        ColorThemePreference.COASTAL -> ANDROID_COASTAL_LAUNCHER_ALIAS
        ColorThemePreference.LAVENDER -> ANDROID_LAVENDER_LAUNCHER_ALIAS
    }

internal fun resolveIosAlternateIconName(colorThemePreference: ColorThemePreference): String? =
    when (colorThemePreference) {
        ColorThemePreference.MEADOW -> null
        ColorThemePreference.TERRACOTTA -> "AppIconTerracotta"
        ColorThemePreference.COASTAL -> "AppIconCoastal"
        ColorThemePreference.LAVENDER -> "AppIconLavender"
    }

@Composable
expect fun SyncAppIconEffect(
    colorThemePreference: ColorThemePreference,
    isPreferencesLoaded: Boolean,
)
