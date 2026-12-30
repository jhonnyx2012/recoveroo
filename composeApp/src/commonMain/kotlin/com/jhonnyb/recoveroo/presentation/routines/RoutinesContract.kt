package com.jhonnyb.recoveroo.presentation.routines

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.RoutineOverview

@Immutable
data class RoutinesState(
    val isLoading: Boolean = true,
    val routines: List<RoutineOverview> = emptyList(),
)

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
