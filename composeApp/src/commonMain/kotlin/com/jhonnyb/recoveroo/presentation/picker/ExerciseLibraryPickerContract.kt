package com.jhonnyb.recoveroo.presentation.picker

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode

@Immutable
data class ExercisePickerItemUiModel(
    val id: String,
    val name: String,
    val bodyArea: BodyArea,
    val mediaKey: String,
    val isBilateral: Boolean,
    val defaultMode: ExerciseExecutionMode,
    val defaultRepetitions: Int,
    val defaultSets: Int,
    val defaultHoldSeconds: Int,
    val defaultRepetitionPaceSeconds: Float = 5.0f,
    val requiredEquipment: List<ExerciseEquipment> = emptyList(),
    val isSelected: Boolean,
)

@Immutable
data class ExerciseLibraryPickerState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedBodyArea: BodyArea? = null,
    val exercises: List<ExercisePickerItemUiModel> = emptyList(),
    val selectedExerciseIds: List<String> = emptyList(),
    val previewingExercise: ExercisePickerItemUiModel? = null,
) {
    val selectedCount: Int
        get() = selectedExerciseIds.size

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() || selectedBodyArea != null
}

sealed interface ExerciseLibraryPickerIntent {
    data class UpdateSearchQuery(val query: String) : ExerciseLibraryPickerIntent
    data class SelectBodyArea(val bodyArea: BodyArea?) : ExerciseLibraryPickerIntent
    data class ToggleExerciseSelection(val exerciseId: String) : ExerciseLibraryPickerIntent
    data class OpenExercisePreview(val exerciseId: String) : ExerciseLibraryPickerIntent
    data object DismissExercisePreview : ExerciseLibraryPickerIntent
    data object ClearFilters : ExerciseLibraryPickerIntent
    data object ConfirmSelection : ExerciseLibraryPickerIntent
}

sealed interface ExerciseLibraryPickerEffect {
    data class ReturnSelection(val selectedExerciseIds: List<String>) : ExerciseLibraryPickerEffect
}
