package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import platform.UIKit.UIApplication
import platform.UIKit.alternateIconName
import platform.UIKit.setAlternateIconName
import platform.UIKit.supportsAlternateIcons

@Composable
actual fun SyncAppIconEffect(
    colorThemePreference: ColorThemePreference,
    isPreferencesLoaded: Boolean,
) {
    LaunchedEffect(colorThemePreference, isPreferencesLoaded) {
        if (!isPreferencesLoaded) return@LaunchedEffect
        val application = UIApplication.sharedApplication
        if (!application.supportsAlternateIcons) return@LaunchedEffect
        val targetIconName = resolveIosAlternateIconName(colorThemePreference)
        if (application.alternateIconName != targetIconName) {
            application.setAlternateIconName(
                alternateIconName = targetIconName,
                completionHandler = null,
            )
        }
    }
}
