package com.jhonnyb.recoveroo.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Clock

class RoutineEditorViewModel(
    private val routineRepository: RoutineRepository,
    private val exerciseCatalogRepository: ExerciseCatalogRepository,
    private val routineId: String? = null,
    private val userPreferencesRepository: UserPreferencesRepository? = null,
    private val audioCueService: AudioCueService? = null,
    private val currentTimeMillisProvider: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private var existingCreatedAtEpochMilliseconds: Long? = null
    private var nextLocalExerciseCounter: Int = 0
    private val familyVariantsCache: MutableMap<String, List<Exercise>> = mutableMapOf()
    private var baselineSnapshot: RoutineEditorBaselineSnapshot = RoutineEditorBaselineSnapshot()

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
                updateEditorState { it.copy(routineName = clampedName) }
            }

            is RoutineEditorIntent.SelectDailyGoal -> {
                if (intent.dailyTargetCount in RoutineEditorState.DAILY_GOAL_OPTIONS) {
                    updateEditorState { it.copy(dailyTargetCount = intent.dailyTargetCount) }
                }
            }

            is RoutineEditorIntent.SelectBreakDuration -> {
                if (intent.breakDurationSeconds in RoutineEditorState.BREAK_DURATION_OPTIONS) {
                    updateEditorState { it.copy(breakDurationSeconds = intent.breakDurationSeconds) }
                }
            }

            RoutineEditorIntent.OpenExercisePicker -> {
                mutableState.update { it.copy(playingPreviewItemId = null) }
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

            is RoutineEditorIntent.ReorderExercise -> {
                handleReorderExercise(fromIndex = intent.fromIndex, toIndex = intent.toIndex)
            }

            is RoutineEditorIntent.ToggleExercisePreview -> {
                handleToggleExercisePreview(intent.itemId)
            }

            is RoutineEditorIntent.RequestRemoveExercise -> {
                if (mutableState.value.exercises.any { it.id == intent.itemId }) {
                    mutableState.update {
                        it.copy(pendingRemoveExerciseId = intent.itemId, playingPreviewItemId = null)
                    }
                }
            }

            RoutineEditorIntent.DismissRemoveExerciseConfirmation -> {
                mutableState.update { it.copy(pendingRemoveExerciseId = null) }
            }

            RoutineEditorIntent.ConfirmRemoveExercise -> {
                val targetId = mutableState.value.pendingRemoveExerciseId
                if (targetId != null) {
                    handleRemoveExercise(targetId)
                }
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

            is RoutineEditorIntent.SpeakExercisePreviewCue -> handleSpeakExercisePreviewCue(intent.text)

            RoutineEditorIntent.StopExercisePreviewCue -> {
                audioCueService?.stopVoicePreview()
            }

            RoutineEditorIntent.SaveExerciseDraft -> {
                audioCueService?.stopVoicePreview()
                handleSaveExerciseDraft()
            }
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

            RoutineEditorIntent.DismissDiscardConfirmation -> {
                mutableState.update { it.copy(isDiscardConfirmationVisible = false) }
            }

            RoutineEditorIntent.ConfirmDiscardChanges -> {
                mutableState.update {
                    it.copy(isDiscardConfirmationVisible = false, playingPreviewItemId = null)
                }
                effectChannel.trySend(RoutineEditorEffect.NavigateBack)
            }

            RoutineEditorIntent.NavigateBack -> {
                val current = mutableState.value
                if (current.isSaving) return
                if (current.hasUnsavedChanges) {
                    mutableState.update {
                        it.copy(isDiscardConfirmationVisible = true, playingPreviewItemId = null)
                    }
                } else {
                    effectChannel.trySend(RoutineEditorEffect.NavigateBack)
                }
            }
        }
    }

    private fun handleSpeakExercisePreviewCue(text: String) {
        val service = audioCueService ?: return
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val preferences = userPreferencesRepository?.preferences?.firstOrNull()
            service.setPreferredLanguageTag(preferences?.appLanguage?.languageTag)
            service.previewVoice(
                voiceId = preferences?.selectedVoiceId,
                sampleText = trimmed,
            )
        }
    }

    override fun onCleared() {
        audioCueService?.stopVoicePreview()
        super.onCleared()
    }

    private fun loadExistingRoutine(targetRoutineId: String) {
        viewModelScope.launch(backgroundDispatcher) { ExerciseChoreographyCatalog.warmUp() }
        viewModelScope.launch {
            val loaded = routineRepository.getRoutineById(targetRoutineId)
            if (loaded == null) {
                baselineSnapshot = RoutineEditorBaselineSnapshot()
                mutableState.update {
                    it.copy(isLoading = false, isNewRoutine = true, hasUnsavedChanges = false)
                }
                return@launch
            }
            existingCreatedAtEpochMilliseconds = loaded.routine.createdAtEpochMilliseconds
            val loadedExercises = loaded.exercises.map { detail -> detail.toEditableUiModel() }
            baselineSnapshot = RoutineEditorBaselineSnapshot(
                trimmedName = loaded.routine.name.trim(),
                dailyTargetCount = loaded.routine.dailyTargetCount,
                breakDurationSeconds = loaded.routine.breakDurationSeconds,
                exercises = loadedExercises,
            )
            mutableState.update {
                it.copy(
                    isLoading = false,
                    isNewRoutine = false,
                    routineName = loaded.routine.name,
                    dailyTargetCount = loaded.routine.dailyTargetCount,
                    breakDurationSeconds = loaded.routine.breakDurationSeconds,
                    exercises = loadedExercises,
                    hasUnsavedChanges = false,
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
            updateEditorState { currentState ->
                val validPlayingId = currentState.playingPreviewItemId
                    ?.takeIf { playingId -> reorderedExisting.any { it.id == playingId } }
                currentState.copy(
                    exercises = reorderedExisting,
                    playingPreviewItemId = validPlayingId,
                )
            }
            return
        }

        viewModelScope.launch {
            val catalogById = exerciseCatalogRepository.getAllExercises().associateBy { it.id }
            updateEditorState { currentState ->
                val currentByExerciseId = currentState.exercises.associateBy { it.exerciseId }
                val updatedList = distinctSelectedIds.mapNotNull { exerciseId ->
                    val configuration = configByExerciseId[exerciseId]
                    val baseModel = currentByExerciseId[exerciseId]
                        ?: catalogById[exerciseId]?.toNewEditableUiModel()
                    baseModel?.applyConfiguration(configuration)
                }
                val validPlayingId = currentState.playingPreviewItemId
                    ?.takeIf { playingId -> updatedList.any { it.id == playingId } }
                currentState.copy(
                    exercises = updatedList,
                    playingPreviewItemId = validPlayingId,
                )
            }
        }
    }

    private fun handleReorderExercise(fromIndex: Int, toIndex: Int) {
        updateEditorState { currentState ->
            val currentList = currentState.exercises
            if (fromIndex !in currentList.indices || toIndex !in currentList.indices || fromIndex == toIndex) {
                return@updateEditorState currentState
            }
            val reordered = currentList.toMutableList()
            val movedItem = reordered.removeAt(fromIndex)
            reordered.add(toIndex, movedItem)
            currentState.copy(exercises = reordered)
        }
    }

    private fun handleToggleExercisePreview(itemId: String) {
        mutableState.update { currentState ->
            if (currentState.exercises.none { it.id == itemId }) return@update currentState
            val nextPlayingId = if (currentState.playingPreviewItemId == itemId) null else itemId
            currentState.copy(playingPreviewItemId = nextPlayingId)
        }
    }

    private fun handleRemoveExercise(itemId: String) {
        updateEditorState { currentState ->
            val remaining = currentState.exercises.filterNot { it.id == itemId }
            if (remaining.size == currentState.exercises.size) return@updateEditorState currentState
            val validPlayingId = currentState.playingPreviewItemId
                ?.takeIf { playingId -> remaining.any { it.id == playingId } }
            val validEditingDraft = currentState.editingExerciseDraft
                ?.takeIf { draft -> draft.itemId != itemId }
            currentState.copy(
                exercises = remaining,
                playingPreviewItemId = validPlayingId,
                pendingRemoveExerciseId = null,
                editingExerciseDraft = validEditingDraft,
            )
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
                playingPreviewItemId = null,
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
        updateEditorState { currentState ->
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
        updateEditorState { currentState ->
            val remaining = currentState.exercises.filterNot { it.id == draft.itemId }
            val validPlayingId = currentState.playingPreviewItemId
                ?.takeIf { playingId -> remaining.any { it.id == playingId } }
            currentState.copy(
                exercises = remaining,
                editingExerciseDraft = null,
                playingPreviewItemId = validPlayingId,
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
            if (saved) {
                baselineSnapshot = mutableState.value.toBaselineSnapshot()
                mutableState.update { it.copy(isSaving = false, hasUnsavedChanges = false) }
                effectChannel.trySend(RoutineEditorEffect.NavigateBack)
            } else {
                mutableState.update { it.copy(isSaving = false) }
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

    private fun updateEditorState(transform: (RoutineEditorState) -> RoutineEditorState) {
        mutableState.update { currentState ->
            val nextState = transform(currentState)
            nextState.copy(hasUnsavedChanges = nextState.toBaselineSnapshot() != baselineSnapshot)
        }
    }

    private fun RoutineEditorState.toBaselineSnapshot(): RoutineEditorBaselineSnapshot =
        RoutineEditorBaselineSnapshot(
            trimmedName = routineName.trim(),
            dailyTargetCount = dailyTargetCount,
            breakDurationSeconds = breakDurationSeconds,
            exercises = exercises,
        )

    private fun updateDraft(transform: (ExerciseEditDraft) -> ExerciseEditDraft) {
        mutableState.update { currentState ->
            val currentDraft = currentState.editingExerciseDraft ?: return@update currentState
            currentState.copy(editingExerciseDraft = transform(currentDraft))
        }
    }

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
}
