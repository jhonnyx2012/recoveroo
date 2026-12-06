package com.jhonnyb.recoveroo.data.seed

import com.jhonnyb.recoveroo.data.local.dao.ExerciseDao
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class ExerciseCatalogSeeder(
    private val exerciseDao: ExerciseDao,
    private val jsonSource: ExerciseCatalogJsonSource,
    private val json: Json = defaultSeedJson,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val seedMutex = Mutex()
    private var hasSeededInProcess: Boolean = false

    suspend fun seedIfNeeded(force: Boolean = false) {
        seedMutex.withLock {
            if (hasSeededInProcess && !force) return
            val entities = withContext(ioDispatcher) {
                val rawJson = jsonSource.readExercisesJson().trim()
                if (rawJson.isEmpty()) return@withContext emptyList()
                val seedItems = json.decodeFromString<List<ExerciseSeedDto>>(rawJson)
                seedItems.map { it.toEntity() }
            }
            if (entities.isEmpty()) return
            exerciseDao.upsertAll(entities)
            hasSeededInProcess = true
        }
    }

    companion object {
        val defaultSeedJson: Json = Json {
            ignoreUnknownKeys = true
        }
    }
}
