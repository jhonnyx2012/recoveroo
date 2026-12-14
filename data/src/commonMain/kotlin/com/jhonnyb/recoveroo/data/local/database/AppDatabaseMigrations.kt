package com.jhonnyb.recoveroo.data.local.database

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

internal val MIGRATION_2_3: Migration = object : Migration(startVersion = 2, endVersion = 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE exercises ADD COLUMN familyId TEXT NOT NULL DEFAULT ''")
        connection.execSQL("UPDATE exercises SET familyId = id WHERE familyId = ''")
        connection.execSQL("ALTER TABLE exercises ADD COLUMN variantLabel TEXT")
        connection.execSQL("ALTER TABLE exercises ADD COLUMN isDefaultFamilyVariant INTEGER NOT NULL DEFAULT 1")
        connection.execSQL("ALTER TABLE exercises ADD COLUMN requiredEquipmentJson TEXT NOT NULL DEFAULT '[]'")
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS index_exercises_familyId ON exercises (familyId)",
        )
    }
}
