package com.jhonnyb.recoveroo.data.seed

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.jhonnyb.recoveroo.data.local.database.AppDatabase
import com.jhonnyb.recoveroo.data.repository.RoomExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExerciseCatalogSeederTest {

    private lateinit var database: AppDatabase

    @BeforeTest
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<AppDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun seedingPopulatesCatalogAndIdempotentReseedUpdatesWithoutDuplicatingRows() = runTest {
        var jsonReads = 0
        var activeJson = """
            [
              {
                "id": "ex-cat-cow",
                "name": "Cat-Cow",
                "bodyArea": "LOWER_BACK",
                "mediaKey": "cat_cow",
                "audioCueKey": "cue_cat_cow",
                "isBilateral": false,
                "defaultMode": "REPETITIONS",
                "defaultRepetitions": 5,
                "defaultSets": 2,
                "defaultHoldSeconds": 5,
                "defaultRepetitionPaceSeconds": 8.0,
                "cues": ["Move slowly with breath"]
              }
            ]
        """.trimIndent()

        val seeder = ExerciseCatalogSeeder(
            exerciseDao = database.exerciseDao(),
            jsonSource = ExerciseCatalogJsonSource {
                jsonReads += 1
                activeJson
            },
        )
        val repository = RoomExerciseCatalogRepository(
            exerciseDao = database.exerciseDao(),
            onSeedCatalog = { seeder.seedIfNeeded() },
        )

        repository.seedCatalogIfNeeded()
        repository.seedCatalogIfNeeded()
        assertEquals(1, jsonReads)
        assertEquals(1, database.exerciseDao().count())

        activeJson = """
            [
              {
                "id": "ex-cat-cow",
                "name": "Cat-Cow Gentle",
                "bodyArea": "LOWER_BACK",
                "mediaKey": "cat_cow",
                "audioCueKey": "cue_cat_cow",
                "isBilateral": false,
                "defaultMode": "REPETITIONS",
                "defaultRepetitions": 6,
                "defaultSets": 2,
                "defaultHoldSeconds": 5,
                "defaultRepetitionPaceSeconds": 8.0,
                "cues": ["Move slowly with breath", "Keep shoulders relaxed"]
              },
              {
                "id": "ex-bird-dog",
                "name": "Bird Dog",
                "bodyArea": "CORE",
                "mediaKey": "bird_dog",
                "audioCueKey": "cue_bird_dog",
                "isBilateral": true,
                "defaultMode": "REPETITIONS",
                "defaultRepetitions": 8,
                "defaultSets": 2,
                "defaultHoldSeconds": 3,
                "defaultRepetitionPaceSeconds": 5.5,
                "cues": ["Keep hips level"]
              }
            ]
        """.trimIndent()

        seeder.seedIfNeeded(force = true)

        assertEquals(2, database.exerciseDao().count())
        val updatedCatCow = repository.getExerciseById("ex-cat-cow")
        assertNotNull(updatedCatCow)
        assertEquals("Cat-Cow Gentle", updatedCatCow.name)
        assertEquals(6, updatedCatCow.defaultRepetitions)
        assertEquals(2, updatedCatCow.cues.size)
    }

    @Test
    fun blankCatalogJsonLeavesDatabaseEmptyWithoutThrowing() = runTest {
        val seeder = ExerciseCatalogSeeder(
            exerciseDao = database.exerciseDao(),
            jsonSource = ExerciseCatalogJsonSource { "   " },
        )

        seeder.seedIfNeeded()

        assertEquals(0, database.exerciseDao().count())
    }

    @Test
    fun seedingPopulatesMovementFamiliesMultiEquipmentAndGracefullyDefaultsMissingOrUnknownFields() = runTest {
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
                    "requiredEquipment": ["RESISTANCE_BAND", "FLOOR_MAT", "UNKNOWN_FUTURE_PROP"],
                    "cues": ["Press through heels"]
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
                    "requiredEquipment": ["FLOOR_MAT"],
                    "cues": ["Walk heels forward"]
                  },
                  {
                    "id": "ex-legacy-minimal",
                    "name": "Legacy Minimal",
                    "bodyArea": "LOWER_BACK",
                    "mediaKey": "legacy_minimal",
                    "audioCueKey": "cue_legacy_minimal",
                    "isBilateral": false,
                    "defaultMode": "REPETITIONS",
                    "defaultRepetitions": 8,
                    "defaultSets": 1,
                    "defaultHoldSeconds": 2,
                    "defaultRepetitionPaceSeconds": 4.0,
                    "cues": ["Breathe steadily"]
                  }
                ]
                """.trimIndent()
            },
        )
        val repository = RoomExerciseCatalogRepository(database.exerciseDao())

        seeder.seedIfNeeded()

        val bridge = repository.getExerciseById("ex-glute-bridge")
        assertNotNull(bridge)
        assertEquals("fam-glute-bridge", bridge.familyId)
        assertEquals("Standard", bridge.variantLabel)
        assertTrue(bridge.isDefaultFamilyVariant)
        assertEquals(
            listOf(ExerciseEquipment.FLOOR_MAT, ExerciseEquipment.RESISTANCE_BAND),
            bridge.requiredEquipment,
        )

        val hamstring = repository.getExerciseById("ex-hamstring-bridge")
        assertNotNull(hamstring)
        assertEquals("fam-glute-bridge", hamstring.familyId)
        assertEquals("Hamstring", hamstring.variantLabel)
        assertFalse(hamstring.isDefaultFamilyVariant)

        val legacyMinimal = repository.getExerciseById("ex-legacy-minimal")
        assertNotNull(legacyMinimal)
        assertEquals("ex-legacy-minimal", legacyMinimal.familyId)
        assertNull(legacyMinimal.variantLabel)
        assertTrue(legacyMinimal.isDefaultFamilyVariant)
        assertTrue(legacyMinimal.requiredEquipment.isEmpty())
    }
}
