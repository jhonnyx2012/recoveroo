package com.jhonnyb.recoveroo.presentation.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    private fun RoutineWithExercises.toListItemUiModel(): RoutineListItemUiModel =
        RoutineListItemUiModel(
            id = routine.id,
            name = routine.name,
            dailyTargetCount = routine.dailyTargetCount,
            exerciseCount = exercises.size,
            estimatedDurationMinutes = estimatedDurationMinutes,
            breakDurationSeconds = routine.breakDurationSeconds,
            previewExerciseNames = previewExerciseNames(),
            hiddenExerciseCount = hiddenPreviewExerciseCount(),
            requiredEquipment = ExerciseChoreographyCatalog.requiredEquipmentForMediaKeys(
                exercises.map { it.exercise.mediaKey },
            ),
        )
}
