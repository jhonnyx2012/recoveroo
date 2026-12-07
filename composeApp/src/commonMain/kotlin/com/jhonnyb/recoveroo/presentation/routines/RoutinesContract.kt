package com.jhonnyb.recoveroo.presentation.routines

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseSummary

@Immutable
data class RoutineListItemUiModel(
    val id: String,
    val name: String,
    val dailyTargetCount: Int,
    val exerciseCount: Int,
    val estimatedDurationMinutes: Int,
    val breakDurationSeconds: Int,
    val previewExerciseNames: List<String>,
    val previewExerciseMediaKeys: List<String> = emptyList(),
    val hiddenExerciseCount: Int,
    val exerciseSummaries: List<ExerciseSummary> = emptyList(),
    val requiredEquipment: List<ExerciseEquipment> = emptyList(),
) {
    val canStartSession: Boolean
        get() = exerciseCount > 0
}

@Immutable
data class RoutinesState(
    val isLoading: Boolean = true,
    val routines: List<RoutineListItemUiModel> = emptyList(),
) {
    val useRichCardPresentation: Boolean
        get() = routines.size in 1..2
}

sealed interface RoutinesIntent {
    data object CreateNewRoutine : RoutinesIntent
    data class EditRoutine(val routineId: String) : RoutinesIntent
    data class StartSession(val routineId: String) : RoutinesIntent
}

sealed interface RoutinesEffect {
    data object NavigateToCreateRoutine : RoutinesEffect
    data class NavigateToEditRoutine(val routineId: String) : RoutinesEffect
    data class NavigateToGuidedSession(val routineId: String) : RoutinesEffect
}
