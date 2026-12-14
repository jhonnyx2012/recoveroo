package com.jhonnyb.recoveroo.data.repository

import com.jhonnyb.recoveroo.data.local.dao.ExerciseDao
import com.jhonnyb.recoveroo.data.mapper.toDomain
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomExerciseCatalogRepository(
    private val exerciseDao: ExerciseDao,
    private val onSeedCatalog: suspend () -> Unit = {},
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ExerciseCatalogRepository {

    override suspend fun getAllExercises(): List<Exercise> = withContext(backgroundDispatcher) {
        exerciseDao.getAll().map { it.toDomain() }
    }

    override suspend fun getExercisesByBodyArea(bodyArea: BodyArea): List<Exercise> =
        withContext(backgroundDispatcher) {
            exerciseDao.getByBodyArea(bodyArea.name).map { it.toDomain() }
        }

    override suspend fun searchExercises(query: String): List<Exercise> =
        withContext(backgroundDispatcher) {
            val trimmedQuery = query.trim()
            val entities = if (trimmedQuery.isEmpty()) {
                exerciseDao.getAll()
            } else {
                exerciseDao.searchByName(trimmedQuery)
            }
            entities.map { it.toDomain() }
        }

    override suspend fun getExerciseById(id: String): Exercise? = withContext(backgroundDispatcher) {
        exerciseDao.getById(id)?.toDomain()
    }

    override suspend fun getExercisesByFamilyId(familyId: String): List<Exercise> =
        withContext(backgroundDispatcher) {
            val normalizedFamilyId = familyId.trim()
            if (normalizedFamilyId.isEmpty()) return@withContext emptyList()
            exerciseDao.getByFamilyId(normalizedFamilyId).map { it.toDomain() }
        }

    override suspend fun seedCatalogIfNeeded() {
        onSeedCatalog()
    }
}
