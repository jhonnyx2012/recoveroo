package com.jhonnyb.recoveroo.data.local.database

import androidx.room3.Room
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
fun createIosAppDatabase(): AppDatabase {
    val documentsDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    val basePath = requireNotNull(documentsDirectory?.path) {
        "Unable to resolve iOS NSDocumentDirectory for app database."
    }
    return buildAppDatabase(
        Room.databaseBuilder<AppDatabase>(
            name = "$basePath/$APP_DATABASE_FILE_NAME",
        ),
    )
}
