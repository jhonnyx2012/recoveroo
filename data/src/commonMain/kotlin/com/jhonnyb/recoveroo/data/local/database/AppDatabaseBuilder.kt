package com.jhonnyb.recoveroo.data.local.database

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal const val APP_DATABASE_FILE_NAME: String = "recoveroo.db"

internal fun buildAppDatabase(
    builder: RoomDatabase.Builder<AppDatabase>,
): AppDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .addMigrations(MIGRATION_2_3)
    .fallbackToDestructiveMigration(dropAllTables = true)
    .build()
