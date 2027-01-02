package com.jhonnyb.recoveroo.presentation.picker

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.PickedExerciseConfiguration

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
    val familyId: String = id,
    val variantCount: Int = 1,
    val selectedVariantCount: Int = if (isSelected) 1 else 0,
)

@Immutable
data class ExerciseLibraryPickerState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedBodyArea: BodyArea? = null,
    val showSelectedOnly: Boolean = false,
    val exercises: List<ExercisePickerItemUiModel> = emptyList(),
    val selectedExerciseIds: List<String> = emptyList(),
    val playingPreviewExerciseId: String? = null,
    val previewingExerciseDraft: ExerciseEditDraft? = null,
    val isPreviewingExerciseSelected: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val isDiscardConfirmationVisible: Boolean = false,
) {
    val selectedCount: Int
        get() = selectedExerciseIds.size

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() || selectedBodyArea != null || showSelectedOnly
}

sealed interface ExerciseLibraryPickerIntent {
    data class UpdateSearchQuery(val query: String) : ExerciseLibraryPickerIntent
    data class SelectBodyArea(val bodyArea: BodyArea?) : ExerciseLibraryPickerIntent
    data object ToggleSelectedOnlyFilter : ExerciseLibraryPickerIntent
    data class ToggleInlinePreview(val exerciseId: String) : ExerciseLibraryPickerIntent
    data class ToggleExerciseSelection(val exerciseId: String) : ExerciseLibraryPickerIntent
    data class OpenExercisePreview(val exerciseId: String) : ExerciseLibraryPickerIntent
    data object DismissExercisePreview : ExerciseLibraryPickerIntent
    data class SelectPreviewVariation(val exerciseId: String) : ExerciseLibraryPickerIntent
    data class AdjustPreviewRepetitions(val delta: Int) : ExerciseLibraryPickerIntent
    data class AdjustPreviewSets(val delta: Int) : ExerciseLibraryPickerIntent
    data class AdjustPreviewHoldSeconds(val delta: Int) : ExerciseLibraryPickerIntent
    data class AdjustPreviewRepetitionPaceSeconds(val delta: Int) : ExerciseLibraryPickerIntent
    data class UpdatePreviewPractitionerNote(val note: String) : ExerciseLibraryPickerIntent
    data class SpeakExercisePreviewCue(val text: String) : ExerciseLibraryPickerIntent
    data object StopExercisePreviewCue : ExerciseLibraryPickerIntent
    data object SavePreviewDraft : ExerciseLibraryPickerIntent
    data object RemovePreviewExercise : ExerciseLibraryPickerIntent
    data object ClearFilters : ExerciseLibraryPickerIntent
    data object RequestClose : ExerciseLibraryPickerIntent
    data object ConfirmDiscardChanges : ExerciseLibraryPickerIntent
    data object DismissDiscardConfirmation : ExerciseLibraryPickerIntent
    data object ConfirmSelection : ExerciseLibraryPickerIntent
}

sealed interface ExerciseLibraryPickerEffect {
    data class ReturnSelection(
        val selectedExerciseIds: List<String>,
        val configurations: List<PickedExerciseConfiguration> = emptyList(),
    ) : ExerciseLibraryPickerEffect

    data object DismissWithoutSaving : ExerciseLibraryPickerEffect
}
