package com.jhonnyb.recoveroo.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppDestination {
    @Serializable
    data object Welcome : AppDestination

    @Serializable
    data object MainTabs : AppDestination

    @Serializable
    data class RoutineEditor(val routineIdentifier: String? = null) : AppDestination

    @Serializable
    data class ExerciseLibraryPicker(
        val selectedExerciseIds: List<String> = emptyList(),
        val initialConfigurationsJson: String = "",
    ) : AppDestination

    @Serializable
    data class GuidedSessionPlayer(val routineIdentifier: String) : AppDestination

    @Serializable
    data class PostSessionCheckIn(
        val sessionIdentifier: String,
        val routineName: String,
    ) : AppDestination
}
