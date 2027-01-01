package com.jhonnyb.recoveroo.platform

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference

@Composable
actual fun SyncAppIconEffect(
    colorThemePreference: ColorThemePreference,
    isPreferencesLoaded: Boolean,
) {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestColorTheme by rememberUpdatedState(colorThemePreference)
    val latestLoaded by rememberUpdatedState(isPreferencesLoaded)

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && latestLoaded) {
                applyAndroidLauncherAlias(
                    context = context,
                    colorThemePreference = latestColorTheme,
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

private fun applyAndroidLauncherAlias(
    context: Context,
    colorThemePreference: ColorThemePreference,
) {
    val packageManager = context.packageManager
    val packageName = context.packageName
    val targetAlias = resolveAndroidLauncherAlias(colorThemePreference)

    runCatching {
        val isAlreadyApplied = ALL_ANDROID_LAUNCHER_ALIASES.all { alias ->
            val state = packageManager.getComponentEnabledSetting(ComponentName(packageName, alias))
            val isDefaultEnabled = alias == ANDROID_MEADOW_LAUNCHER_ALIAS &&
                state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
            val isExplicitlyEnabled = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            if (alias == targetAlias) {
                isExplicitlyEnabled || isDefaultEnabled
            } else {
                !isExplicitlyEnabled && !isDefaultEnabled
            }
        }
        if (isAlreadyApplied) return

        // Enable target alias first so there is never a gap with zero launcher icons.
        packageManager.setComponentEnabledSetting(
            ComponentName(packageName, targetAlias),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
        ALL_ANDROID_LAUNCHER_ALIASES
            .filter { it != targetAlias }
            .forEach { alias ->
                packageManager.setComponentEnabledSetting(
                    ComponentName(packageName, alias),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
    }
}
