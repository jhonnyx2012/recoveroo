package com.jhonnyb.recoveroo.fakes

import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeRoutineRepository(
    initialRoutines: List<RoutineWithExercises> = emptyList(),
    private val exercisesById: Map<String, Exercise> = emptyMap(),
    private val shouldFailOnWrite: Boolean = false,
) : RoutineRepository {

    private val routinesFlow = MutableStateFlow(initialRoutines)

    fun setRoutines(routines: List<RoutineWithExercises>) {
        routinesFlow.value = routines
    }

    override fun getActiveRoutines(): Flow<List<RoutineWithExercises>> =
        routinesFlow.map { routines -> routines.filterNot { it.routine.isArchived } }

    override fun getRoutineByIdFlow(routineId: String): Flow<RoutineWithExercises?> =
        routinesFlow.map { routines -> routines.firstOrNull { it.routine.id == routineId } }

    override suspend fun getRoutineById(routineId: String): RoutineWithExercises? =
        routinesFlow.value.firstOrNull { it.routine.id == routineId }

    override suspend fun saveRoutine(
        routine: Routine,
        exercises: List<RoutineExercise>,
    ) {
        if (shouldFailOnWrite) {
            error("Simulated routine save failure")
        }
        val existingDetailsByExerciseId = routinesFlow.value
            .flatMap { it.exercises }
            .associate { it.exercise.id to it.exercise }
        val details = exercises.sortedBy { it.orderIndex }.mapNotNull { routineExercise ->
            val exercise = exercisesById[routineExercise.exerciseId]
                ?: existingDetailsByExerciseId[routineExercise.exerciseId]
                ?: return@mapNotNull null
            RoutineExerciseDetail(
                routineExercise = routineExercise.copy(routineId = routine.id),
                exercise = exercise,
            )
        }
        val updated = RoutineWithExercises(routine = routine, exercises = details)
        val remaining = routinesFlow.value.filterNot { it.routine.id == routine.id }
        routinesFlow.value = remaining + updated
    }

    override suspend fun archiveRoutine(routineId: String) {
        if (shouldFailOnWrite) {
            error("Simulated routine archive failure")
        }
        routinesFlow.value = routinesFlow.value.map { item ->
            if (item.routine.id == routineId) {
                item.copy(routine = item.routine.copy(isArchived = true))
            } else {
                item
            }
        }
    }

    override suspend fun deleteRoutine(routineId: String) {
        if (shouldFailOnWrite) {
            error("Simulated routine delete failure")
        }
        routinesFlow.value = routinesFlow.value.filterNot { it.routine.id == routineId }
    }
}
