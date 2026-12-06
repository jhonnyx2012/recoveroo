package com.jhonnyb.recoveroo.data.repository

import com.jhonnyb.recoveroo.data.local.dao.ExerciseDao
import com.jhonnyb.recoveroo.data.local.dao.RoutineDao
import com.jhonnyb.recoveroo.data.local.entity.RoutineEntity
import com.jhonnyb.recoveroo.data.local.entity.RoutineExerciseEntity
import com.jhonnyb.recoveroo.data.mapper.toDomain
import com.jhonnyb.recoveroo.data.mapper.toEntity
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class RoomRoutineRepository(
    private val routineDao: RoutineDao,
    private val exerciseDao: ExerciseDao,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : RoutineRepository {

    override fun getActiveRoutines(): Flow<List<RoutineWithExercises>> = combine(
        routineDao.getActiveRoutinesFlow(),
        routineDao.getAllRoutineExercisesFlow(),
    ) { routines, allRoutineExercises ->
        val exercisesByRoutineId = allRoutineExercises.groupBy { it.routineId }
        val exerciseIds = allRoutineExercises.map { it.exerciseId }.distinct()
        val exerciseMap = if (exerciseIds.isEmpty()) {
            emptyMap()
        } else {
            exerciseDao.getByIds(exerciseIds).associate { it.id to it.toDomain() }
        }
        routines.map { routineEntity ->
            buildRoutineWithExercises(
                routineEntity = routineEntity,
                routineExerciseEntities = exercisesByRoutineId[routineEntity.id].orEmpty(),
                exerciseMap = exerciseMap,
            )
        }
    }.distinctUntilChanged().flowOn(backgroundDispatcher)

    override fun getRoutineByIdFlow(routineId: String): Flow<RoutineWithExercises?> = combine(
        routineDao.getRoutineByIdFlow(routineId),
        routineDao.getRoutineExercisesFlow(routineId),
    ) { routineEntity, routineExerciseEntities ->
        routineEntity?.let { entity ->
            val exerciseIds = routineExerciseEntities.map { it.exerciseId }.distinct()
            val exerciseMap = if (exerciseIds.isEmpty()) {
                emptyMap()
            } else {
                exerciseDao.getByIds(exerciseIds).associate { it.id to it.toDomain() }
            }
            buildRoutineWithExercises(entity, routineExerciseEntities, exerciseMap)
        }
    }.distinctUntilChanged().flowOn(backgroundDispatcher)

    override suspend fun getRoutineById(routineId: String): RoutineWithExercises? =
        withContext(backgroundDispatcher) {
            val routineEntity = routineDao.getRoutineById(routineId) ?: return@withContext null
            val routineExerciseEntities = routineDao.getRoutineExercises(routineId)
            val exerciseIds = routineExerciseEntities.map { it.exerciseId }.distinct()
            val exerciseMap = if (exerciseIds.isEmpty()) {
                emptyMap()
            } else {
                exerciseDao.getByIds(exerciseIds).associate { it.id to it.toDomain() }
            }
            buildRoutineWithExercises(routineEntity, routineExerciseEntities, exerciseMap)
        }

    override suspend fun saveRoutine(
        routine: Routine,
        exercises: List<RoutineExercise>,
    ) {
        val normalizedExercises = exercises
            .sortedBy { it.orderIndex }
            .mapIndexed { index, item ->
                item.copy(
                    routineId = routine.id,
                    orderIndex = index,
                ).toEntity()
            }
        routineDao.saveRoutineWithExercises(
            routine = routine.toEntity(),
            exercises = normalizedExercises,
        )
    }

    override suspend fun archiveRoutine(routineId: String) {
        routineDao.archiveRoutine(routineId)
    }

    override suspend fun deleteRoutine(routineId: String) {
        routineDao.deleteRoutineById(routineId)
    }

    private fun buildRoutineWithExercises(
        routineEntity: RoutineEntity,
        routineExerciseEntities: List<RoutineExerciseEntity>,
        exerciseMap: Map<String, com.jhonnyb.recoveroo.domain.model.Exercise>,
    ): RoutineWithExercises {
        val details = routineExerciseEntities.mapNotNull { routineExerciseEntity ->
            val exercise = exerciseMap[routineExerciseEntity.exerciseId] ?: return@mapNotNull null
            RoutineExerciseDetail(
                routineExercise = routineExerciseEntity.toDomain(),
                exercise = exercise,
            )
        }
        return RoutineWithExercises(
            routine = routineEntity.toDomain(),
            exercises = details,
        )
    }
}
