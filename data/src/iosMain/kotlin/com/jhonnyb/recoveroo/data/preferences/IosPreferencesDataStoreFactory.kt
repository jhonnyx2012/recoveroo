package com.jhonnyb.recoveroo.data.preferences

import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
fun createIosUserPreferencesRepository(): UserPreferencesRepository {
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
    return DataStoreUserPreferencesRepository(dataStore = dataStore)
}
