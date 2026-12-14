package com.jhonnyb.recoveroo.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Clock

class RoutineEditorViewModel(
    private val routineRepository: RoutineRepository,
    private val exerciseCatalogRepository: ExerciseCatalogRepository,
    private val routineId: String? = null,
    private val currentTimeMillisProvider: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : ViewModel() {

    private var existingCreatedAtEpochMilliseconds: Long? = null
    private var nextLocalExerciseCounter: Int = 0
    private val familyVariantsCache: MutableMap<String, List<Exercise>> = mutableMapOf()

    private val mutableState = MutableStateFlow(
        RoutineEditorState(
            isLoading = routineId != null,
            isNewRoutine = routineId == null,
        ),
    )
    val state: StateFlow<RoutineEditorState> = mutableState.asStateFlow()

    private val effectChannel = Channel<RoutineEditorEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<RoutineEditorEffect> = effectChannel.receiveAsFlow()

    init {
        if (routineId != null) {
            loadExistingRoutine(routineId)
        }
    }

    fun onIntent(intent: RoutineEditorIntent) {
        when (intent) {
            is RoutineEditorIntent.UpdateName -> {
                val clampedName = intent.name.take(RoutineEditorState.MAX_ROUTINE_NAME_LENGTH)
                mutableState.update { it.copy(routineName = clampedName) }
            }

            is RoutineEditorIntent.SelectDailyGoal -> {
                if (intent.dailyTargetCount in RoutineEditorState.DAILY_GOAL_OPTIONS) {
                    mutableState.update { it.copy(dailyTargetCount = intent.dailyTargetCount) }
                }
            }

            is RoutineEditorIntent.SelectBreakDuration -> {
                if (intent.breakDurationSeconds in RoutineEditorState.BREAK_DURATION_OPTIONS) {
                    mutableState.update { it.copy(breakDurationSeconds = intent.breakDurationSeconds) }
                }
            }

            RoutineEditorIntent.OpenExercisePicker -> {
                val currentExercises = mutableState.value.exercises
                val selectedIds = currentExercises.map { it.exerciseId }
                val initialConfigurations = currentExercises.map { item ->
                    PickedExerciseConfiguration(
                        exerciseId = item.exerciseId,
                        targetRepetitions = item.targetRepetitions,
                        sets = item.sets,
                        holdSeconds = item.holdSeconds,
                        repetitionPaceSeconds = item.repetitionPaceSeconds,
                        practitionerNote = item.practitionerNote,
                    )
                }
                effectChannel.trySend(
                    RoutineEditorEffect.OpenExerciseLibraryPicker(
                        selectedExerciseIds = selectedIds,
                        initialConfigurations = initialConfigurations,
                    ),
                )
            }

            is RoutineEditorIntent.ApplyPickedExercises -> {
                handleApplyPickedExercises(
                    selectedExerciseIds = intent.selectedExerciseIds,
                    configurations = intent.configurations,
                )
            }

            is RoutineEditorIntent.OpenExerciseEditor -> {
                handleOpenExerciseEditor(intent.itemId)
            }

            RoutineEditorIntent.DismissExerciseEditor -> {
                mutableState.update { it.copy(editingExerciseDraft = null) }
            }

            is RoutineEditorIntent.SelectDraftVariation -> {
                handleSelectDraftVariation(intent.exerciseId)
            }

            is RoutineEditorIntent.AdjustDraftRepetitions -> {
                updateDraft { draft ->
                    draft.copy(
                        targetRepetitions = (draft.targetRepetitions + intent.delta).coerceIn(
                            RoutineEditorState.MIN_REPETITIONS,
                            RoutineEditorState.MAX_REPETITIONS,
                        ),
                    )
                }
            }

            is RoutineEditorIntent.AdjustDraftSets -> {
                updateDraft { draft ->
                    draft.copy(
                        sets = (draft.sets + intent.delta).coerceIn(
                            RoutineEditorState.MIN_SETS,
                            RoutineEditorState.MAX_SETS,
                        ),
                    )
                }
            }

            is RoutineEditorIntent.AdjustDraftHoldSeconds -> {
                updateDraft { draft ->
                    val minHold = if (draft.mode == ExerciseExecutionMode.TIMED_HOLD) {
                        RoutineEditorState.MIN_TIMED_HOLD_SECONDS
                    } else {
                        RoutineEditorState.MIN_PEAK_HOLD_SECONDS
                    }
                    val maxHold = if (draft.mode == ExerciseExecutionMode.TIMED_HOLD) {
                        RoutineEditorState.MAX_TIMED_HOLD_SECONDS
                    } else {
                        RoutineEditorState.MAX_PEAK_HOLD_SECONDS
                    }
                    draft.copy(holdSeconds = (draft.holdSeconds + intent.delta).coerceIn(minHold, maxHold))
                }
            }

            is RoutineEditorIntent.AdjustDraftRepetitionPaceSeconds -> {
                updateDraft { draft ->
                    draft.copy(
                        repetitionPaceSeconds = (draft.repetitionPaceSeconds + intent.delta).coerceIn(
                            RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                            RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
                        ),
                    )
                }
            }

            is RoutineEditorIntent.UpdateDraftPractitionerNote -> {
                updateDraft { draft -> draft.copy(practitionerNote = intent.note) }
            }

            RoutineEditorIntent.SaveExerciseDraft -> handleSaveExerciseDraft()
            RoutineEditorIntent.RemoveEditingExercise -> handleRemoveEditingExercise()
            is RoutineEditorIntent.SaveRoutine -> handleSaveRoutine(intent.defaultRoutineName)

            RoutineEditorIntent.RequestDeleteRoutine -> {
                if (!mutableState.value.isNewRoutine) {
                    mutableState.update { it.copy(isDeleteConfirmationVisible = true) }
                }
            }

            RoutineEditorIntent.DismissDeleteConfirmation -> {
                mutableState.update { it.copy(isDeleteConfirmationVisible = false) }
            }

            RoutineEditorIntent.ConfirmDeleteRoutine -> handleConfirmDeleteRoutine()

            RoutineEditorIntent.NavigateBack -> {
                effectChannel.trySend(RoutineEditorEffect.NavigateBack)
            }
        }
    }

    private fun loadExistingRoutine(targetRoutineId: String) {
        viewModelScope.launch {
            val loaded = routineRepository.getRoutineById(targetRoutineId)
            if (loaded == null) {
                mutableState.update {
                    it.copy(isLoading = false, isNewRoutine = true)
                }
                return@launch
            }
            existingCreatedAtEpochMilliseconds = loaded.routine.createdAtEpochMilliseconds
            mutableState.update {
                it.copy(
                    isLoading = false,
                    isNewRoutine = false,
                    routineName = loaded.routine.name,
                    dailyTargetCount = loaded.routine.dailyTargetCount,
                    breakDurationSeconds = loaded.routine.breakDurationSeconds,
                    exercises = loaded.exercises.map { detail -> detail.toEditableUiModel() },
                )
            }
        }
    }

    private fun handleApplyPickedExercises(
        selectedExerciseIds: List<String>,
        configurations: List<PickedExerciseConfiguration>,
    ) {
        val distinctSelectedIds = selectedExerciseIds.distinct()
        val configByExerciseId = configurations.associateBy { it.exerciseId }
        val existingByExerciseId = mutableState.value.exercises.associateBy { it.exerciseId }
        val missingIds = distinctSelectedIds.filterNot { it in existingByExerciseId }

        if (missingIds.isEmpty()) {
            val reorderedExisting = distinctSelectedIds.mapNotNull { exerciseId ->
                existingByExerciseId[exerciseId]?.applyConfiguration(configByExerciseId[exerciseId])
            }
            mutableState.update { it.copy(exercises = reorderedExisting) }
            return
        }

        viewModelScope.launch {
            val catalogById = exerciseCatalogRepository.getAllExercises().associateBy { it.id }
            mutableState.update { currentState ->
                val currentByExerciseId = currentState.exercises.associateBy { it.exerciseId }
                val updatedList = distinctSelectedIds.mapNotNull { exerciseId ->
                    val configuration = configByExerciseId[exerciseId]
                    val baseModel = currentByExerciseId[exerciseId]
                        ?: catalogById[exerciseId]?.toNewEditableUiModel()
                    baseModel?.applyConfiguration(configuration)
                }
                currentState.copy(exercises = updatedList)
            }
        }
    }

    private fun EditableRoutineExerciseUiModel.applyConfiguration(
        configuration: PickedExerciseConfiguration?,
    ): EditableRoutineExerciseUiModel {
        if (configuration == null) return this
        val minHold = if (mode == ExerciseExecutionMode.TIMED_HOLD) {
            RoutineEditorState.MIN_TIMED_HOLD_SECONDS
        } else {
            RoutineEditorState.MIN_PEAK_HOLD_SECONDS
        }
        val maxHold = if (mode == ExerciseExecutionMode.TIMED_HOLD) {
            RoutineEditorState.MAX_TIMED_HOLD_SECONDS
        } else {
            RoutineEditorState.MAX_PEAK_HOLD_SECONDS
        }
        return copy(
            targetRepetitions = configuration.targetRepetitions.coerceIn(
                RoutineEditorState.MIN_REPETITIONS,
                RoutineEditorState.MAX_REPETITIONS,
            ),
            sets = configuration.sets.coerceIn(
                RoutineEditorState.MIN_SETS,
                RoutineEditorState.MAX_SETS,
            ),
            holdSeconds = configuration.holdSeconds.coerceIn(minHold, maxHold),
            repetitionPaceSeconds = configuration.repetitionPaceSeconds.coerceIn(
                RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
            ),
            practitionerNote = configuration.practitionerNote.trim(),
        )
    }

    private fun handleOpenExerciseEditor(itemId: String) {
        val target = mutableState.value.exercises.firstOrNull { it.id == itemId } ?: return
        val cachedVariants = familyVariantsCache[target.familyId].orEmpty()
        mutableState.update {
            it.copy(
                editingExerciseDraft = ExerciseEditDraft(
                    itemId = target.id,
                    exerciseId = target.exerciseId,
                    name = target.name,
                    bodyArea = target.bodyArea,
                    isBilateral = target.isBilateral,
                    mode = target.mode,
                    targetRepetitions = target.targetRepetitions,
                    sets = target.sets,
                    holdSeconds = target.holdSeconds,
                    repetitionPaceSeconds = target.repetitionPaceSeconds,
                    practitionerNote = target.practitionerNote,
                    mediaKey = target.mediaKey,
                    familyId = target.familyId,
                    requiredEquipment = target.requiredEquipment,
                    availableVariants = cachedVariants.toVariantOptionUiModels(),
                ),
            )
        }
        if (target.familyId !in familyVariantsCache) {
            viewModelScope.launch {
                val loadedVariants = exerciseCatalogRepository.getExercisesByFamilyId(target.familyId)
                familyVariantsCache[target.familyId] = loadedVariants
                val optionModels = loadedVariants.toVariantOptionUiModels()
                mutableState.update { currentState ->
                    val currentDraft = currentState.editingExerciseDraft
                    if (currentDraft != null && currentDraft.itemId == target.id && currentDraft.familyId == target.familyId) {
                        currentState.copy(
                            editingExerciseDraft = currentDraft.copy(availableVariants = optionModels),
                        )
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    private fun handleSelectDraftVariation(targetExerciseId: String) {
        val currentDraft = mutableState.value.editingExerciseDraft ?: return
        if (currentDraft.exerciseId == targetExerciseId) return
        val targetExercise = familyVariantsCache[currentDraft.familyId]
            ?.firstOrNull { it.id == targetExerciseId }
            ?: return

        val modeChanged = targetExercise.defaultMode != currentDraft.mode
        val defaultPace = targetExercise.defaultRepetitionPaceSeconds
            .roundToInt()
            .coerceIn(
                RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
            )
        val minHold = if (targetExercise.defaultMode == ExerciseExecutionMode.TIMED_HOLD) {
            RoutineEditorState.MIN_TIMED_HOLD_SECONDS
        } else {
            RoutineEditorState.MIN_PEAK_HOLD_SECONDS
        }
        val maxHold = if (targetExercise.defaultMode == ExerciseExecutionMode.TIMED_HOLD) {
            RoutineEditorState.MAX_TIMED_HOLD_SECONDS
        } else {
            RoutineEditorState.MAX_PEAK_HOLD_SECONDS
        }

        mutableState.update { currentState ->
            val draft = currentState.editingExerciseDraft ?: return@update currentState
            if (draft.itemId != currentDraft.itemId) return@update currentState
            currentState.copy(
                editingExerciseDraft = draft.copy(
                    exerciseId = targetExercise.id,
                    name = targetExercise.name,
                    bodyArea = targetExercise.bodyArea,
                    isBilateral = targetExercise.isBilateral,
                    mode = targetExercise.defaultMode,
                    targetRepetitions = if (modeChanged) {
                        targetExercise.defaultRepetitions.coerceIn(
                            RoutineEditorState.MIN_REPETITIONS,
                            RoutineEditorState.MAX_REPETITIONS,
                        )
                    } else {
                        draft.targetRepetitions
                    },
                    sets = if (modeChanged) {
                        targetExercise.defaultSets.coerceIn(
                            RoutineEditorState.MIN_SETS,
                            RoutineEditorState.MAX_SETS,
                        )
                    } else {
                        draft.sets
                    },
                    holdSeconds = if (modeChanged) {
                        targetExercise.defaultHoldSeconds.coerceIn(minHold, maxHold)
                    } else {
                        draft.holdSeconds.coerceIn(minHold, maxHold)
                    },
                    repetitionPaceSeconds = if (modeChanged) {
                        defaultPace
                    } else {
                        draft.repetitionPaceSeconds
                    },
                    mediaKey = targetExercise.mediaKey,
                    requiredEquipment = targetExercise.requiredEquipment,
                ),
            )
        }
    }

    private fun handleSaveExerciseDraft() {
        val draft = mutableState.value.editingExerciseDraft ?: return
        mutableState.update { currentState ->
            val updatedExercises = currentState.exercises.map { item ->
                if (item.id == draft.itemId) {
                    item.copy(
                        exerciseId = draft.exerciseId,
                        name = draft.name,
                        bodyArea = draft.bodyArea,
                        isBilateral = draft.isBilateral,
                        mode = draft.mode,
                        targetRepetitions = draft.targetRepetitions,
                        sets = draft.sets,
                        holdSeconds = draft.holdSeconds,
                        repetitionPaceSeconds = draft.repetitionPaceSeconds,
                        practitionerNote = draft.practitionerNote.trim(),
                        mediaKey = draft.mediaKey,
                        familyId = draft.familyId,
                        requiredEquipment = draft.requiredEquipment,
                    )
                } else {
                    item
                }
            }
            currentState.copy(
                exercises = updatedExercises,
                editingExerciseDraft = null,
            )
        }
    }

    private fun handleRemoveEditingExercise() {
        val draft = mutableState.value.editingExerciseDraft ?: return
        mutableState.update { currentState ->
            currentState.copy(
                exercises = currentState.exercises.filterNot { it.id == draft.itemId },
                editingExerciseDraft = null,
            )
        }
    }

    private fun handleSaveRoutine(defaultRoutineName: String) {
        val snapshot = mutableState.value
        if (!snapshot.canSave) return

        val nowMilliseconds = currentTimeMillisProvider()
        val resolvedRoutineId = routineId ?: "routine-$nowMilliseconds"
        val routineExercises = snapshot.exercises.mapIndexed { index, item ->
            RoutineExercise(
                id = item.id,
                routineId = resolvedRoutineId,
                exerciseId = item.exerciseId,
                orderIndex = index,
                mode = item.mode,
                targetRepetitions = item.targetRepetitions,
                holdSeconds = item.holdSeconds,
                sets = item.sets,
                repetitionPaceSeconds = item.repetitionPaceSeconds.toFloat(),
                practitionerNote = item.practitionerNote.trim().ifEmpty { null },
            )
        }

        mutableState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val saved = try {
                val existingNames = routineRepository.getActiveRoutines()
                    .first()
                    .filter { it.routine.id != resolvedRoutineId }
                    .map { it.routine.name }
                val finalName = RoutineEditorState.resolveRoutineNameForSave(
                    rawName = snapshot.routineName,
                    existingRoutineNames = existingNames,
                    defaultRoutineName = defaultRoutineName,
                )
                val routine = Routine(
                    id = resolvedRoutineId,
                    name = finalName,
                    dailyTargetCount = snapshot.dailyTargetCount,
                    breakDurationSeconds = snapshot.breakDurationSeconds,
                    createdAtEpochMilliseconds = existingCreatedAtEpochMilliseconds ?: nowMilliseconds,
                    isArchived = false,
                )
                routineRepository.saveRoutine(routine = routine, exercises = routineExercises)
                true
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                false
            }
            mutableState.update { it.copy(isSaving = false) }
            if (saved) {
                effectChannel.trySend(RoutineEditorEffect.NavigateBack)
            }
        }
    }

    private fun handleConfirmDeleteRoutine() {
        val targetRoutineId = routineId ?: return
        mutableState.update { it.copy(isDeleteConfirmationVisible = false, isSaving = true) }
        viewModelScope.launch {
            val archived = try {
                routineRepository.archiveRoutine(targetRoutineId)
                true
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                false
            }
            mutableState.update { it.copy(isSaving = false) }
            if (archived) {
                effectChannel.trySend(RoutineEditorEffect.NavigateBack)
            }
        }
    }

    private fun updateDraft(transform: (ExerciseEditDraft) -> ExerciseEditDraft) {
        mutableState.update { currentState ->
            val currentDraft = currentState.editingExerciseDraft ?: return@update currentState
            currentState.copy(editingExerciseDraft = transform(currentDraft))
        }
    }

    private fun RoutineExerciseDetail.toEditableUiModel(): EditableRoutineExerciseUiModel =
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

    private fun Exercise.toNewEditableUiModel(): EditableRoutineExerciseUiModel {
        nextLocalExerciseCounter += 1
        return EditableRoutineExerciseUiModel(
            id = "re-${currentTimeMillisProvider()}-$nextLocalExerciseCounter-$id",
            exerciseId = id,
            name = name,
            bodyArea = bodyArea,
            isBilateral = isBilateral,
            mode = defaultMode,
            targetRepetitions = defaultRepetitions,
            sets = defaultSets,
            holdSeconds = defaultHoldSeconds,
            repetitionPaceSeconds = defaultRepetitionPaceSeconds
                .roundToInt()
                .coerceIn(
                    RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                    RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
                ),
            mediaKey = mediaKey,
            familyId = familyId,
            requiredEquipment = requiredEquipment,
        )
    }

    private fun List<Exercise>.toVariantOptionUiModels(): List<ExerciseVariantOptionUiModel> =
        map { variant ->
            ExerciseVariantOptionUiModel(
                exerciseId = variant.id,
                mediaKey = variant.mediaKey,
                fallbackName = variant.name,
                variantLabel = variant.variantLabel,
            )
        }
}
