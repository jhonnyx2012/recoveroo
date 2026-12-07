package com.jhonnyb.recoveroo.data.preferences

import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDomainMask
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import platform.Foundation.preferredLanguages

@OptIn(ExperimentalForeignApi::class)
fun createIosUserPreferencesRepository(): UserPreferencesRepository {
    val initialDeviceLanguage = AppLanguage.fromLanguageTag(
        (NSLocale.preferredLanguages.firstOrNull() as? String) ?: NSLocale.currentLocale.languageCode,
    )
    val dataStore = createAppPreferencesDataStore(
        producePath = {
            val documentsDirectory = NSFileManager.defaultManager.URLForDirectory(
                directory = NSDocumentDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = true,
                error = null,
            )
            val basePath = requireNotNull(documentsDirectory?.path) {
                "Unable to resolve iOS NSDocumentDirectory for app preferences."
            }
            "$basePath/$APP_PREFERENCES_FILE_NAME"
        },
    )
    return DataStoreUserPreferencesRepository(
        dataStore = dataStore,
        defaultAppLanguageProvider = { initialDeviceLanguage },
    )
}
