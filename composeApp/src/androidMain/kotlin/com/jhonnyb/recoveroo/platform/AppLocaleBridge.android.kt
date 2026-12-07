package com.jhonnyb.recoveroo.platform

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import java.util.Locale

@Composable
actual fun ProvideAppLocale(
    appLanguage: AppLanguage,
    content: @Composable () -> Unit,
) {
    val baseConfiguration = LocalConfiguration.current
    val targetLocale = remember(appLanguage) {
        Locale.forLanguageTag(appLanguage.languageTag)
    }
    if (!Locale.getDefault().language.equals(targetLocale.language, ignoreCase = true)) {
        Locale.setDefault(targetLocale)
    }
    SideEffect {
        if (!Locale.getDefault().language.equals(targetLocale.language, ignoreCase = true)) {
            Locale.setDefault(targetLocale)
        }
    }
    val localizedConfiguration = remember(baseConfiguration, targetLocale) {
        Configuration(baseConfiguration).apply {
            setLocale(targetLocale)
        }
    }
    CompositionLocalProvider(LocalConfiguration provides localizedConfiguration) {
        key(appLanguage.languageTag) {
            content()
        }
    }
}
