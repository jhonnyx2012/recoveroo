package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import platform.Foundation.NSUserDefaults

private const val APPLE_LANGUAGES_KEY = "AppleLanguages"

@Composable
actual fun ProvideAppLocale(
    appLanguage: AppLanguage,
    content: @Composable () -> Unit,
) {
    val languageTag = appLanguage.languageTag
    val userDefaults = NSUserDefaults.standardUserDefaults
    val currentLanguages = userDefaults.objectForKey(APPLE_LANGUAGES_KEY) as? List<*>
    if (currentLanguages?.firstOrNull() != languageTag) {
        userDefaults.setObject(listOf(languageTag), forKey = APPLE_LANGUAGES_KEY)
    }
    key(languageTag) {
        content()
    }
}
