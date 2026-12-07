package com.jhonnyb.recoveroo.presentation.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseSummary
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RoutinesViewModel(
    private val routineRepository: RoutineRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow(RoutinesState())
    val state: StateFlow<RoutinesState> = mutableState.asStateFlow()

    private val effectChannel = Channel<RoutinesEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<RoutinesEffect> = effectChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            routineRepository.getActiveRoutines().collect { activeRoutines ->
                mutableState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        routines = activeRoutines.map { it.toListItemUiModel() },
                    )
                }
            }
        }
    }

    fun onIntent(intent: RoutinesIntent) {
        when (intent) {
            RoutinesIntent.CreateNewRoutine -> {
                effectChannel.trySend(RoutinesEffect.NavigateToCreateRoutine)
            }

            is RoutinesIntent.EditRoutine -> {
                if (mutableState.value.routines.any { it.id == intent.routineId }) {
                    effectChannel.trySend(
                        RoutinesEffect.NavigateToEditRoutine(routineId = intent.routineId),
                    )
                }
            }

            is RoutinesIntent.StartSession -> {
                val targetRoutine = mutableState.value.routines.firstOrNull {
                    it.id == intent.routineId
                }
                if (targetRoutine != null && targetRoutine.canStartSession) {
                    effectChannel.trySend(
                        RoutinesEffect.NavigateToGuidedSession(routineId = intent.routineId),
                    )
                }
            }
        }
    }

    private fun RoutineWithExercises.toListItemUiModel(): RoutineListItemUiModel {
        val previewNames = previewExerciseNames()
        return RoutineListItemUiModel(
            id = routine.id,
            name = routine.name,
            dailyTargetCount = routine.dailyTargetCount,
            exerciseCount = exercises.size,
            estimatedDurationMinutes = estimatedDurationMinutes,
            breakDurationSeconds = routine.breakDurationSeconds,
            previewExerciseNames = previewNames,
            previewExerciseMediaKeys = exercises.take(previewNames.size)
                .map { it.exercise.mediaKey },
            hiddenExerciseCount = hiddenPreviewExerciseCount(),
            exerciseSummaries = exercises.mapIndexed { index, detail ->
                val routineExercise = detail.routineExercise
                val targetValue = when (routineExercise.mode) {
                    ExerciseExecutionMode.TIMED_HOLD -> routineExercise.holdSeconds
                    ExerciseExecutionMode.REPETITIONS -> routineExercise.targetRepetitions
                }
                ExerciseSummary(
                    orderNumber = index + 1,
                    title = detail.exercise.name,
                    targetDescription = formatTargetDescription(detail),
                    mediaKey = detail.exercise.mediaKey,
                    mode = routineExercise.mode,
                    isBilateral = detail.exercise.isBilateral,
                    targetValue = targetValue,
                    sets = routineExercise.sets,
                )
            },
            requiredEquipment = ExerciseChoreographyCatalog.requiredEquipmentForMediaKeys(
                exercises.map { it.exercise.mediaKey },
            ),
        )
    }

    private fun formatTargetDescription(detail: RoutineExerciseDetail): String {
        val routineExercise = detail.routineExercise
        val baseLabel = when (routineExercise.mode) {
            ExerciseExecutionMode.TIMED_HOLD -> if (detail.exercise.isBilateral) {
                "${routineExercise.holdSeconds}s / side"
            } else {
                "${routineExercise.holdSeconds} sec"
            }

            ExerciseExecutionMode.REPETITIONS -> if (detail.exercise.isBilateral) {
                "${routineExercise.targetRepetitions} / side"
            } else {
                "${routineExercise.targetRepetitions} reps"
            }
        }
        return if (routineExercise.sets > 1) {
            "$baseLabel · ${routineExercise.sets} sets"
        } else {
            baseLabel
        }
    }
}
