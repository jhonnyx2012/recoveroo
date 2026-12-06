package com.jhonnyb.recoveroo.navigation

import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.navigation_progress
import com.jhonnyb.recoveroo.generated.resources.navigation_routines
import com.jhonnyb.recoveroo.generated.resources.navigation_settings
import com.jhonnyb.recoveroo.generated.resources.navigation_today
import org.jetbrains.compose.resources.StringResource

enum class TopLevelDestination(val labelResource: StringResource) {
    TODAY(Res.string.navigation_today),
    ROUTINES(Res.string.navigation_routines),
    PROGRESS(Res.string.navigation_progress),
    SETTINGS(Res.string.navigation_settings),
}
