package com.jhonnyb.recoveroo.presentation.editor

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.GuidedExerciseItem
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.domain.model.aggregateRequiredEquipment
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

@Immutable
@Serializable
data class PickedExerciseConfiguration(
    val exerciseId: String,
    val targetRepetitions: Int,
    val sets: Int,
    val holdSeconds: Int,
    val repetitionPaceSeconds: Int,
    val practitionerNote: String = "",
)

@Immutable
@Serializable
data class PickedExercisesResult(
    val selectedExerciseIds: List<String> = emptyList(),
    val configurations: List<PickedExerciseConfiguration> = emptyList(),
)

private val PickedExerciseJson = Json { ignoreUnknownKeys = true }

fun encodePickedExerciseConfigurations(configurations: List<PickedExerciseConfiguration>): String =
    if (configurations.isEmpty()) "" else PickedExerciseJson.encodeToString(configurations)

fun decodePickedExerciseConfigurations(raw: String): List<PickedExerciseConfiguration> =
    if (raw.isBlank()) {
        emptyList()
    } else {
        runCatching { PickedExerciseJson.decodeFromString<List<PickedExerciseConfiguration>>(raw) }
            .getOrDefault(emptyList())
    }

fun encodePickedExercisesResult(result: PickedExercisesResult): String =
    PickedExerciseJson.encodeToString(result)

fun decodePickedExercisesResult(raw: String): PickedExercisesResult? =
    if (raw.isBlank()) {
        null
    } else {
        runCatching { PickedExerciseJson.decodeFromString<PickedExercisesResult>(raw) }.getOrNull()
    }

@Immutable
data class ExerciseVariantOptionUiModel(
    val exerciseId: String,
    val mediaKey: String,
    val fallbackName: String,
    val variantLabel: String?,
)

@Immutable
data class EditableRoutineExerciseUiModel(
    val id: String,
    val exerciseId: String,
    val name: String,
    val bodyArea: BodyArea,
    val isBilateral: Boolean,
    val mode: ExerciseExecutionMode,
    val targetRepetitions: Int,
    val sets: Int,
    val holdSeconds: Int,
    val repetitionPaceSeconds: Int,
    val practitionerNote: String = "",
    val mediaKey: String = "",
    val familyId: String = exerciseId,
    val requiredEquipment: List<ExerciseEquipment> = emptyList(),
) {
    val singleSideDurationSeconds: Int
        get() = when (mode) {
            ExerciseExecutionMode.TIMED_HOLD -> holdSeconds.coerceAtLeast(1)
            ExerciseExecutionMode.REPETITIONS ->
                (targetRepetitions.coerceAtLeast(1) * repetitionPaceSeconds.coerceAtLeast(1))
                    .coerceAtLeast(1)
        }

    val singleSetDurationSeconds: Int
        get() = if (isBilateral) {
            singleSideDurationSeconds * 2 + GuidedExerciseItem.SWITCH_SIDES_TRANSITION_SECONDS
        } else {
            singleSideDurationSeconds
        }

    fun totalDurationSeconds(betweenSetBreakSeconds: Int = 0): Int {
        val safeSets = sets.coerceAtLeast(1)
        val safeBreakSeconds = betweenSetBreakSeconds.coerceAtLeast(0)
        return singleSetDurationSeconds * safeSets + (safeSets - 1) * safeBreakSeconds
    }
}

@Immutable
data class ExerciseEditDraft(
    val itemId: String,
    val exerciseId: String,
    val name: String,
    val bodyArea: BodyArea,
    val isBilateral: Boolean,
    val mode: ExerciseExecutionMode,
    val targetRepetitions: Int,
    val sets: Int,
    val holdSeconds: Int,
    val repetitionPaceSeconds: Int,
    val practitionerNote: String,
    val mediaKey: String = "",
    val familyId: String = exerciseId,
    val requiredEquipment: List<ExerciseEquipment> = emptyList(),
    val availableVariants: List<ExerciseVariantOptionUiModel> = emptyList(),
) {
    fun estimatedDurationSeconds(betweenSetBreakSeconds: Int = RoutineEditorState.DEFAULT_BREAK_DURATION_SECONDS): Int {
        val singleSideSeconds = when (mode) {
            ExerciseExecutionMode.TIMED_HOLD -> holdSeconds.coerceAtLeast(1)
            ExerciseExecutionMode.REPETITIONS ->
                (targetRepetitions.coerceAtLeast(1) * repetitionPaceSeconds.coerceAtLeast(1))
                    .coerceAtLeast(1)
        }
        val singleSetSeconds = if (isBilateral) {
            singleSideSeconds * 2 + GuidedExerciseItem.SWITCH_SIDES_TRANSITION_SECONDS
        } else {
            singleSideSeconds
        }
        val safeSets = sets.coerceAtLeast(1)
        val safeBreakSeconds = betweenSetBreakSeconds.coerceAtLeast(0)
        return singleSetSeconds * safeSets + (safeSets - 1) * safeBreakSeconds
    }
}

@Immutable
data class RoutineEditorState(
    val isLoading: Boolean = true,
    val isNewRoutine: Boolean = true,
    val routineName: String = "",
    val dailyTargetCount: Int = DEFAULT_DAILY_TARGET_COUNT,
    val breakDurationSeconds: Int = DEFAULT_BREAK_DURATION_SECONDS,
    val exercises: List<EditableRoutineExerciseUiModel> = emptyList(),
    val editingExerciseDraft: ExerciseEditDraft? = null,
    val playingPreviewItemId: String? = null,
    val pendingRemoveExerciseId: String? = null,
    val hasUnsavedChanges: Boolean = false,
    val isDiscardConfirmationVisible: Boolean = false,
    val isDeleteConfirmationVisible: Boolean = false,
    val isSaving: Boolean = false,
) {
    val pendingRemoveExercise: EditableRoutineExerciseUiModel?
        get() = pendingRemoveExerciseId?.let { targetId ->
            exercises.firstOrNull { it.id == targetId }
        }

    val canSave: Boolean
        get() = !isSaving && exercises.isNotEmpty()

    val requiredEquipment: List<ExerciseEquipment>
        get() = aggregateRequiredEquipment(exercises.map { it.requiredEquipment })

    val estimatedDurationSeconds: Int
        get() {
            if (exercises.isEmpty()) return 0
            val safeBreakSeconds = breakDurationSeconds.coerceAtLeast(0)
            val initialBreakSeconds = RoutineWithExercises.initialBreakDurationSeconds(safeBreakSeconds)
            val subsequentBreaksSeconds = (exercises.size - 1).coerceAtLeast(0) * safeBreakSeconds
            return exercises.sumOf { it.totalDurationSeconds(safeBreakSeconds) } +
                initialBreakSeconds +
                subsequentBreaksSeconds
        }

    val estimatedDurationMinutes: Int
        get() {
            if (exercises.isEmpty()) return 0
            return ((estimatedDurationSeconds + SECONDS_PER_HALF_MINUTE) / SECONDS_PER_MINUTE)
                .coerceAtLeast(1)
        }

    companion object {
        private const val SECONDS_PER_MINUTE: Int = 60
        private const val SECONDS_PER_HALF_MINUTE: Int = 30
        const val MAX_ROUTINE_NAME_LENGTH: Int = 40
        const val DEFAULT_ROUTINE_NAME: String = "Daily Recovery"
        const val DEFAULT_DAILY_TARGET_COUNT: Int = 2
        const val DEFAULT_BREAK_DURATION_SECONDS: Int = 8
        val DAILY_GOAL_OPTIONS: List<Int> = listOf(1, 2, 3)
        val BREAK_DURATION_OPTIONS: List<Int> = listOf(8, 10, 15)

        fun resolveRoutineNameForSave(
            rawName: String,
            existingRoutineNames: Collection<String> = emptyList(),
            defaultRoutineName: String = DEFAULT_ROUTINE_NAME,
        ): String {
            val trimmed = rawName.trim()
            if (trimmed.isNotEmpty()) {
                return formatRoutineName(trimmed)
            }
            val baseDefaultName = defaultRoutineName.trim().ifEmpty { DEFAULT_ROUTINE_NAME }
            val normalizedExisting = existingRoutineNames
                .map { it.trim().lowercase() }
                .toSet()
            if (baseDefaultName.lowercase() !in normalizedExisting) {
                return baseDefaultName
            }
            var suffix = 2
            while ("$baseDefaultName $suffix".lowercase() in normalizedExisting) {
                suffix += 1
            }
            return "$baseDefaultName $suffix"
        }

        fun formatRoutineName(rawName: String): String {
            val clamped = rawName.take(MAX_ROUTINE_NAME_LENGTH)
            if (clamped.isEmpty()) return clamped
            val builder = StringBuilder(clamped.length)
            var capitalizeNext = true
            for (character in clamped) {
                if (capitalizeNext && character.isLetter()) {
                    builder.append(character.uppercaseChar())
                    capitalizeNext = false
                } else {
                    builder.append(character)
                    if (character == ' ' || character == '-' || character == '/') {
                        capitalizeNext = true
                    } else if (character.isLetterOrDigit()) {
                        capitalizeNext = false
                    }
                }
            }
            return builder.toString()
        }

        const val MIN_REPETITIONS: Int = 1
        const val MAX_REPETITIONS: Int = 50
        const val MIN_SETS: Int = 1
        const val MAX_SETS: Int = 10
        const val MIN_PEAK_HOLD_SECONDS: Int = 0
        const val MAX_PEAK_HOLD_SECONDS: Int = 60
        const val MIN_TIMED_HOLD_SECONDS: Int = 5
        const val MAX_TIMED_HOLD_SECONDS: Int = 180
        const val TIMED_HOLD_STEP_SECONDS: Int = 5
        const val MIN_REPETITION_PACE_SECONDS: Int = 2
        const val MAX_REPETITION_PACE_SECONDS: Int = 30
    }
}

sealed interface RoutineEditorIntent {
    data class UpdateName(val name: String) : RoutineEditorIntent
    data class SelectDailyGoal(val dailyTargetCount: Int) : RoutineEditorIntent
    data class SelectBreakDuration(val breakDurationSeconds: Int) : RoutineEditorIntent
    data object OpenExercisePicker : RoutineEditorIntent
    data class ApplyPickedExercises(
        val selectedExerciseIds: List<String>,
        val configurations: List<PickedExerciseConfiguration> = emptyList(),
    ) : RoutineEditorIntent
    data class ReorderExercise(val fromIndex: Int, val toIndex: Int) : RoutineEditorIntent
    data class ToggleExercisePreview(val itemId: String) : RoutineEditorIntent
    data class RequestRemoveExercise(val itemId: String) : RoutineEditorIntent
    data object DismissRemoveExerciseConfirmation : RoutineEditorIntent
    data object ConfirmRemoveExercise : RoutineEditorIntent
    data class OpenExerciseEditor(val itemId: String) : RoutineEditorIntent
    data object DismissExerciseEditor : RoutineEditorIntent
    data class SelectDraftVariation(val exerciseId: String) : RoutineEditorIntent
    data class AdjustDraftRepetitions(val delta: Int) : RoutineEditorIntent
    data class AdjustDraftSets(val delta: Int) : RoutineEditorIntent
    data class AdjustDraftHoldSeconds(val delta: Int) : RoutineEditorIntent
    data class AdjustDraftRepetitionPaceSeconds(val delta: Int) : RoutineEditorIntent
    data class UpdateDraftPractitionerNote(val note: String) : RoutineEditorIntent
    data class SpeakExercisePreviewCue(val text: String) : RoutineEditorIntent
    data object StopExercisePreviewCue : RoutineEditorIntent
    data object SaveExerciseDraft : RoutineEditorIntent
    data object RemoveEditingExercise : RoutineEditorIntent
    data class SaveRoutine(
        val defaultRoutineName: String = RoutineEditorState.DEFAULT_ROUTINE_NAME,
    ) : RoutineEditorIntent
    data object RequestDeleteRoutine : RoutineEditorIntent
    data object DismissDeleteConfirmation : RoutineEditorIntent
    data object ConfirmDeleteRoutine : RoutineEditorIntent
    data object DismissDiscardConfirmation : RoutineEditorIntent
    data object ConfirmDiscardChanges : RoutineEditorIntent
    data object NavigateBack : RoutineEditorIntent
}

sealed interface RoutineEditorEffect {
    data class OpenExerciseLibraryPicker(
        val selectedExerciseIds: List<String>,
        val initialConfigurations: List<PickedExerciseConfiguration> = emptyList(),
    ) : RoutineEditorEffect
    data object NavigateBack : RoutineEditorEffect
}

internal data class RoutineEditorBaselineSnapshot(
    val trimmedName: String = "",
    val dailyTargetCount: Int = RoutineEditorState.DEFAULT_DAILY_TARGET_COUNT,
    val breakDurationSeconds: Int = RoutineEditorState.DEFAULT_BREAK_DURATION_SECONDS,
    val exercises: List<EditableRoutineExerciseUiModel> = emptyList(),
)

internal fun RoutineExerciseDetail.toEditableUiModel(): EditableRoutineExerciseUiModel =
    EditableRoutineExerciseUiModel(
        id = routineExercise.id,
        exerciseId = exercise.id,
        name = exercise.name,
        bodyArea = exercise.bodyArea,
        isBilateral = exercise.isBilateral,
        mode = routineExercise.mode,
        targetRepetitions = routineExercise.targetRepetitions,
        sets = routineExercise.sets,
        holdSeconds = routineExercise.holdSeconds,
        repetitionPaceSeconds = effectiveRepetitionPaceSeconds
            .roundToInt()
            .coerceIn(
                RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
            ),
        practitionerNote = routineExercise.practitionerNote.orEmpty(),
        mediaKey = exercise.mediaKey,
        familyId = exercise.familyId,
        requiredEquipment = exercise.requiredEquipment,
    )

internal fun List<Exercise>.toVariantOptionUiModels(): List<ExerciseVariantOptionUiModel> =
    map { variant ->
        ExerciseVariantOptionUiModel(
            exerciseId = variant.id,
            mediaKey = variant.mediaKey,
            fallbackName = variant.name,
            variantLabel = variant.variantLabel,
        )
    }
