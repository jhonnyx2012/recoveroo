package com.jhonnyb.recoveroo.domain.repository

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise

interface ExerciseCatalogRepository {
    suspend fun getAllExercises(): List<Exercise>

    suspend fun getExercisesByBodyArea(bodyArea: BodyArea): List<Exercise>

    suspend fun searchExercises(query: String): List<Exercise>

    suspend fun getExerciseById(id: String): Exercise?

    suspend fun getExercisesByFamilyId(familyId: String): List<Exercise>

    suspend fun seedCatalogIfNeeded()
}
