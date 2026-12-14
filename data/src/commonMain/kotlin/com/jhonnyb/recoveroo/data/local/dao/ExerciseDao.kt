package com.jhonnyb.recoveroo.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.jhonnyb.recoveroo.data.local.entity.ExerciseEntity

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    suspend fun getAll(): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE bodyArea = :bodyArea ORDER BY name ASC")
    suspend fun getByBodyArea(bodyArea: String): List<ExerciseEntity>

    @Query(
        """
        SELECT * FROM exercises
        WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%'
        ORDER BY name ASC
        """,
    )
    suspend fun searchByName(query: String): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ExerciseEntity?

    @Query("SELECT * FROM exercises WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<ExerciseEntity>

    @Query(
        """
        SELECT * FROM exercises
        WHERE familyId = :familyId
        ORDER BY isDefaultFamilyVariant DESC, name ASC
        """,
    )
    suspend fun getByFamilyId(familyId: String): List<ExerciseEntity>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(exercises: List<ExerciseEntity>): List<Long>

    @Update
    suspend fun updateAll(exercises: List<ExerciseEntity>)

    @Transaction
    suspend fun upsertAll(exercises: List<ExerciseEntity>) {
        if (exercises.isEmpty()) return
        val insertResults = insertAllIgnore(exercises)
        val existingToUpdate = exercises.filterIndexed { index, _ -> insertResults[index] == -1L }
        if (existingToUpdate.isNotEmpty()) {
            updateAll(existingToUpdate)
        }
    }
}
