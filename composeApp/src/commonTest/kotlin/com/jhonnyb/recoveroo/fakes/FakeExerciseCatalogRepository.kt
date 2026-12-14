package com.jhonnyb.recoveroo.fakes

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository

class FakeExerciseCatalogRepository(
    private val exercises: List<Exercise> = emptyList(),
) : ExerciseCatalogRepository {

    var seedInvocationCount: Int = 0
        private set

    override suspend fun getAllExercises(): List<Exercise> = exercises

    override suspend fun getExercisesByBodyArea(bodyArea: BodyArea): List<Exercise> =
        exercises.filter { it.bodyArea == bodyArea }

    override suspend fun searchExercises(query: String): List<Exercise> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return exercises
        return exercises.filter { it.name.contains(trimmed, ignoreCase = true) }
    }

    override suspend fun getExerciseById(id: String): Exercise? =
        exercises.firstOrNull { it.id == id }

    override suspend fun getExercisesByFamilyId(familyId: String): List<Exercise> =
        exercises
            .filter { it.familyId == familyId }
            .sortedWith(
                compareByDescending<Exercise> { it.isDefaultFamilyVariant }
                    .thenBy { it.name.lowercase() },
            )

    override suspend fun seedCatalogIfNeeded() {
        seedInvocationCount += 1
    }
}
