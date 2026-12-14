package com.jhonnyb.recoveroo.data.local.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.jhonnyb.recoveroo.data.repository.RoomExerciseCatalogRepository
import com.jhonnyb.recoveroo.data.repository.RoomRoutineRepository
import com.jhonnyb.recoveroo.data.repository.RoomSessionLogRepository
import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogJsonSource
import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogSeeder
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppDatabaseMigrationTest {

    private var tempDatabaseFile: File? = null
    private var migratedDatabase: AppDatabase? = null

    @AfterTest
    fun tearDown() {
        migratedDatabase?.close()
        migratedDatabase = null
        tempDatabaseFile?.let { dbFile ->
            dbFile.delete()
            File("${dbFile.path}-wal").delete()
            File("${dbFile.path}-shm").delete()
        }
        tempDatabaseFile = null
    }

    @Test
    fun migrationFromV2ToV3PreservesUserDataBackfillsFamilyDefaultsAndSupportsInPlaceReseed() = runTest {
        val dbFile = Files.createTempFile("recoveroo-v2-migration-", ".db").toFile()
        tempDatabaseFile = dbFile

        seedVersion2DatabaseOnDisk(dbFile.absolutePath)

        // Open without fallbackToDestructiveMigration so Room3 validates the exact v3 schema.
        val database = Room.databaseBuilder<AppDatabase>(name = dbFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .addMigrations(MIGRATION_2_3)
            .build()
        migratedDatabase = database

        val exerciseRepository = RoomExerciseCatalogRepository(database.exerciseDao())
        val routineRepository = RoomRoutineRepository(database.routineDao(), database.exerciseDao())
        val sessionLogRepository = RoomSessionLogRepository(database.sessionLogDao())

        // 1. Migrated exercises preserve v2 fields and backfill v3 defaults safely
        val migratedBridge = exerciseRepository.getExerciseById("ex-glute-bridge")
        assertNotNull(migratedBridge)
        assertEquals("ex-glute-bridge", migratedBridge.familyId)
        assertNull(migratedBridge.variantLabel)
        assertTrue(migratedBridge.isDefaultFamilyVariant)
        assertTrue(migratedBridge.requiredEquipment.isEmpty())

        val migratedHamstring = exerciseRepository.getExerciseById("ex-hamstring-bridge")
        assertNotNull(migratedHamstring)
        assertEquals("ex-hamstring-bridge", migratedHamstring.familyId)
        assertNull(migratedHamstring.variantLabel)
        assertTrue(migratedHamstring.isDefaultFamilyVariant)
        assertTrue(migratedHamstring.requiredEquipment.isEmpty())

        // 2. Existing user routine, exercises, and session history survive migration untouched
        val preservedRoutine = routineRepository.getRoutineById("routine-hip")
        assertNotNull(preservedRoutine)
        assertEquals("Hip Recovery", preservedRoutine.routine.name)
        assertEquals(
            listOf("ex-glute-bridge", "ex-hamstring-bridge"),
            preservedRoutine.exercises.map { it.exercise.id },
        )
        assertEquals("Drive gently through heels", preservedRoutine.exercises[0].routineExercise.practitionerNote)

        val preservedSessions = sessionLogRepository.getRecentSessions(limit = 10).first()
        assertEquals(1, preservedSessions.size)
        assertEquals("session-1", preservedSessions.single().id)
        assertEquals(2, preservedSessions.single().painScore)
        assertEquals(FeelingTag.GOOD, preservedSessions.single().feelingTag)
        assertEquals("Felt steady", preservedSessions.single().notes)
        assertEquals(1, database.sessionLogDao().getExerciseLogsForSession("session-1").size)

        // 3. Re-seeding after migration upgrades starter exercises in place without violating FKs
        val seeder = ExerciseCatalogSeeder(
            exerciseDao = database.exerciseDao(),
            jsonSource = ExerciseCatalogJsonSource {
                """
                [
                  {
                    "id": "ex-glute-bridge",
                    "name": "Glute Bridge",
                    "bodyArea": "HIPS_GLUTES",
                    "mediaKey": "glute_bridge",
                    "audioCueKey": "cue_glute_bridge",
                    "isBilateral": false,
                    "defaultMode": "REPETITIONS",
                    "defaultRepetitions": 6,
                    "defaultSets": 1,
                    "defaultHoldSeconds": 3,
                    "defaultRepetitionPaceSeconds": 6.0,
                    "familyId": "fam-glute-bridge",
                    "variantLabel": "Standard",
                    "isDefaultFamilyVariant": true,
                    "requiredEquipment": ["FLOOR_MAT"],
                    "cues": ["Press gently through your heels."]
                  },
                  {
                    "id": "ex-hamstring-bridge",
                    "name": "Hamstring Bridge",
                    "bodyArea": "HIPS_GLUTES",
                    "mediaKey": "hamstring_bridge",
                    "audioCueKey": "cue_hamstring_bridge",
                    "isBilateral": false,
                    "defaultMode": "REPETITIONS",
                    "defaultRepetitions": 5,
                    "defaultSets": 1,
                    "defaultHoldSeconds": 3,
                    "defaultRepetitionPaceSeconds": 6.0,
                    "familyId": "fam-glute-bridge",
                    "variantLabel": "Hamstring",
                    "isDefaultFamilyVariant": false,
                    "requiredEquipment": ["FLOOR_MAT", "FOAM_ROLLER"],
                    "cues": ["Walk heels slightly farther forward."]
                  }
                ]
                """.trimIndent()
            },
        )
        seeder.seedIfNeeded(force = true)

        val bridgeFamily = exerciseRepository.getExercisesByFamilyId("fam-glute-bridge")
        assertEquals(listOf("ex-glute-bridge", "ex-hamstring-bridge"), bridgeFamily.map { it.id })
        assertEquals("Standard", bridgeFamily[0].variantLabel)
        assertTrue(bridgeFamily[0].isDefaultFamilyVariant)
        assertEquals("Hamstring", bridgeFamily[1].variantLabel)
        assertFalse(bridgeFamily[1].isDefaultFamilyVariant)

        val upgradedRoutine = routineRepository.getRoutineById("routine-hip")
        assertNotNull(upgradedRoutine)
        assertEquals(
            listOf(ExerciseEquipment.FLOOR_MAT, ExerciseEquipment.FOAM_ROLLER),
            upgradedRoutine.requiredEquipment,
        )
        assertEquals(1, sessionLogRepository.getRecentSessions(limit = 10).first().size)
    }

    private fun seedVersion2DatabaseOnDisk(databasePath: String) {
        val connection = BundledSQLiteDriver().open(databasePath)
        try {
            connection.execSQL("PRAGMA foreign_keys = ON")
            connection.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `exercises` (
                    `id` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `bodyArea` TEXT NOT NULL,
                    `mediaKey` TEXT NOT NULL,
                    `audioCueKey` TEXT NOT NULL,
                    `isBilateral` INTEGER NOT NULL,
                    `defaultMode` TEXT NOT NULL,
                    `defaultRepetitions` INTEGER NOT NULL,
                    `defaultSets` INTEGER NOT NULL,
                    `defaultHoldSeconds` INTEGER NOT NULL,
                    `defaultRepetitionPaceSeconds` REAL NOT NULL,
                    `cuesJson` TEXT NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent(),
            )
            connection.execSQL("CREATE INDEX IF NOT EXISTS `index_exercises_bodyArea` ON `exercises` (`bodyArea`)")
            connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_exercises_mediaKey` ON `exercises` (`mediaKey`)")

            connection.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `routines` (
                    `id` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `dailyTargetCount` INTEGER NOT NULL,
                    `breakDurationSeconds` INTEGER NOT NULL,
                    `createdAtEpochMilliseconds` INTEGER NOT NULL,
                    `isArchived` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent(),
            )
            connection.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `routine_exercises` (
                    `id` TEXT NOT NULL,
                    `routineId` TEXT NOT NULL,
                    `exerciseId` TEXT NOT NULL,
                    `orderIndex` INTEGER NOT NULL,
                    `mode` TEXT NOT NULL,
                    `targetRepetitions` INTEGER NOT NULL,
                    `holdSeconds` INTEGER NOT NULL,
                    `sets` INTEGER NOT NULL,
                    `repetitionPaceSeconds` REAL,
                    `practitionerNote` TEXT,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`routineId`) REFERENCES `routines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent(),
            )
            connection.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_routine_exercises_routineId_orderIndex` ON `routine_exercises` (`routineId`, `orderIndex`)",
            )
            connection.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_routine_exercises_exerciseId` ON `routine_exercises` (`exerciseId`)",
            )
            connection.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `session_logs` (
                    `id` TEXT NOT NULL,
                    `routineId` TEXT NOT NULL,
                    `startedAtEpochMilliseconds` INTEGER NOT NULL,
                    `completedAtEpochMilliseconds` INTEGER NOT NULL,
                    `totalDurationSeconds` INTEGER NOT NULL,
                    `completedExercises` INTEGER NOT NULL,
                    `totalExercises` INTEGER NOT NULL,
                    `painScore` INTEGER,
                    `feelingTag` TEXT,
                    `notes` TEXT,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`routineId`) REFERENCES `routines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            connection.execSQL("CREATE INDEX IF NOT EXISTS `index_session_logs_routineId` ON `session_logs` (`routineId`)")
            connection.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_logs_completedAtEpochMilliseconds` ON `session_logs` (`completedAtEpochMilliseconds`)",
            )
            connection.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `session_exercise_logs` (
                    `id` TEXT NOT NULL,
                    `sessionLogId` TEXT NOT NULL,
                    `exerciseId` TEXT NOT NULL,
                    `completedSets` INTEGER NOT NULL,
                    `completedRepetitionsOrSeconds` INTEGER NOT NULL,
                    `skipped` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`sessionLogId`) REFERENCES `session_logs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent(),
            )
            connection.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_exercise_logs_sessionLogId` ON `session_exercise_logs` (`sessionLogId`)",
            )
            connection.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_session_exercise_logs_exerciseId` ON `session_exercise_logs` (`exerciseId`)",
            )

            connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)")
            connection.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES (42, '7ca2360d990d7643be07a791e44d19f4')",
            )
            connection.execSQL("PRAGMA user_version = 2")

            connection.execSQL(
                """
                INSERT INTO `exercises` VALUES (
                    'ex-glute-bridge', 'Glute Bridge', 'HIPS_GLUTES', 'glute_bridge', 'cue_glute_bridge',
                    0, 'REPETITIONS', 6, 1, 3, 6.0, '["Press through heels"]'
                )
                """.trimIndent(),
            )
            connection.execSQL(
                """
                INSERT INTO `exercises` VALUES (
                    'ex-hamstring-bridge', 'Hamstring Bridge', 'HIPS_GLUTES', 'hamstring_bridge', 'cue_hamstring_bridge',
                    0, 'REPETITIONS', 5, 1, 3, 6.0, '["Walk heels forward"]'
                )
                """.trimIndent(),
            )
            connection.execSQL(
                """
                INSERT INTO `routines` VALUES ('routine-hip', 'Hip Recovery', 2, 8, 1700000000000, 0)
                """.trimIndent(),
            )
            connection.execSQL(
                """
                INSERT INTO `routine_exercises` VALUES (
                    're-1', 'routine-hip', 'ex-glute-bridge', 0, 'REPETITIONS', 8, 3, 2, 6.0, 'Drive gently through heels'
                )
                """.trimIndent(),
            )
            connection.execSQL(
                """
                INSERT INTO `routine_exercises` VALUES (
                    're-2', 'routine-hip', 'ex-hamstring-bridge', 1, 'REPETITIONS', 6, 3, 1, NULL, NULL
                )
                """.trimIndent(),
            )
            connection.execSQL(
                """
                INSERT INTO `session_logs` VALUES (
                    'session-1', 'routine-hip', 1700000100000, 1700000400000, 300, 2, 2, 2, 'GOOD', 'Felt steady'
                )
                """.trimIndent(),
            )
            connection.execSQL(
                """
                INSERT INTO `session_exercise_logs` VALUES ('sel-1', 'session-1', 'ex-glute-bridge', 2, 8, 0)
                """.trimIndent(),
            )
        } finally {
            connection.close()
        }
    }
}
