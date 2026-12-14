package com.jhonnyb.recoveroo.presentation.picker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.PickedExerciseConfiguration
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import kotlin.math.roundToInt

class ExerciseLibraryPickerViewModel(
    private val exerciseCatalogRepository: ExerciseCatalogRepository,
    initialSelectedExerciseIds: List<String> = emptyList(),
    initialConfigurations: List<PickedExerciseConfiguration> = emptyList(),
    private val localizedTitleResolver: suspend (String) -> String? = { mediaKey ->
        ExerciseCopyCatalog.resolveOrNull(mediaKey)?.let { copy ->
            runCatching { getString(copy.title) }.getOrNull()
        }
    },
) : ViewModel() {

    private var allExercises: List<Exercise> = emptyList()
    private var localizedTitlesByExerciseId: Map<String, String> = emptyMap()
    private val configurationsByExerciseId: MutableMap<String, PickedExerciseConfiguration> =
        initialConfigurations.associateBy { it.exerciseId }.toMutableMap()

    private val mutableState = MutableStateFlow(
        ExerciseLibraryPickerState(
            selectedExerciseIds = initialSelectedExerciseIds.distinct(),
        ),
    )
    val state: StateFlow<ExerciseLibraryPickerState> = mutableState.asStateFlow()

    private val effectChannel = Channel<ExerciseLibraryPickerEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<ExerciseLibraryPickerEffect> = effectChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            allExercises = exerciseCatalogRepository.getAllExercises()
            localizedTitlesByExerciseId = allExercises.mapNotNull { exercise ->
                localizedTitleResolver(exercise.mediaKey)
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { resolved -> exercise.id to resolved }
            }.toMap()
            val validExerciseIds = allExercises.map { it.id }.toSet()
            mutableState.update { currentState ->
                val sanitizedSelection = currentState.selectedExerciseIds
                    .filter { it in validExerciseIds }
                currentState.copy(
                    isLoading = false,
                    selectedExerciseIds = sanitizedSelection,
                    exercises = buildVisibleExercises(
                        searchQuery = currentState.searchQuery,
                        selectedBodyArea = currentState.selectedBodyArea,
                        selectedExerciseIds = sanitizedSelection,
                    ),
                )
            }
        }
    }

    fun onIntent(intent: ExerciseLibraryPickerIntent) {
        when (intent) {
            is ExerciseLibraryPickerIntent.UpdateSearchQuery -> {
                updateFilters(
                    searchQuery = intent.query,
                    selectedBodyArea = mutableState.value.selectedBodyArea,
                )
            }

            is ExerciseLibraryPickerIntent.SelectBodyArea -> {
                updateFilters(
                    searchQuery = mutableState.value.searchQuery,
                    selectedBodyArea = intent.bodyArea,
                )
            }

            is ExerciseLibraryPickerIntent.ToggleExerciseSelection -> {
                handleToggleSelection(intent.exerciseId)
            }

            is ExerciseLibraryPickerIntent.OpenExercisePreview -> {
                handleOpenPreview(intent.exerciseId)
            }

            ExerciseLibraryPickerIntent.DismissExercisePreview -> {
                mutableState.update {
                    it.copy(
                        previewingExerciseDraft = null,
                        isPreviewingExerciseSelected = false,
                    )
                }
            }

            is ExerciseLibraryPickerIntent.AdjustPreviewRepetitions -> {
                updatePreviewDraft { draft ->
                    draft.copy(
                        targetRepetitions = (draft.targetRepetitions + intent.delta).coerceIn(
                            RoutineEditorState.MIN_REPETITIONS,
                            RoutineEditorState.MAX_REPETITIONS,
                        ),
                    )
                }
            }

            is ExerciseLibraryPickerIntent.AdjustPreviewSets -> {
                updatePreviewDraft { draft ->
                    draft.copy(
                        sets = (draft.sets + intent.delta).coerceIn(
                            RoutineEditorState.MIN_SETS,
                            RoutineEditorState.MAX_SETS,
                        ),
                    )
                }
            }

            is ExerciseLibraryPickerIntent.AdjustPreviewHoldSeconds -> {
                updatePreviewDraft { draft ->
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

            is ExerciseLibraryPickerIntent.AdjustPreviewRepetitionPaceSeconds -> {
                updatePreviewDraft { draft ->
                    draft.copy(
                        repetitionPaceSeconds = (draft.repetitionPaceSeconds + intent.delta).coerceIn(
                            RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                            RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
                        ),
                    )
                }
            }

            is ExerciseLibraryPickerIntent.UpdatePreviewPractitionerNote -> {
                updatePreviewDraft { draft -> draft.copy(practitionerNote = intent.note) }
            }

            ExerciseLibraryPickerIntent.SavePreviewDraft -> handleSavePreviewDraft()

            ExerciseLibraryPickerIntent.RemovePreviewExercise -> handleRemovePreviewExercise()

            ExerciseLibraryPickerIntent.ClearFilters -> {
                updateFilters(searchQuery = "", selectedBodyArea = null)
            }

            ExerciseLibraryPickerIntent.ConfirmSelection -> {
                val selectedIds = mutableState.value.selectedExerciseIds
                val configurations = selectedIds.mapNotNull { configurationsByExerciseId[it] }
                effectChannel.trySend(
                    ExerciseLibraryPickerEffect.ReturnSelection(
                        selectedExerciseIds = selectedIds,
                        configurations = configurations,
                    ),
                )
            }
        }
    }

    private fun updateFilters(
        searchQuery: String,
        selectedBodyArea: BodyArea?,
    ) {
        mutableState.update { currentState ->
            currentState.copy(
                searchQuery = searchQuery,
                selectedBodyArea = selectedBodyArea,
                exercises = buildVisibleExercises(
                    searchQuery = searchQuery,
                    selectedBodyArea = selectedBodyArea,
                    selectedExerciseIds = currentState.selectedExerciseIds,
                ),
            )
        }
    }

    private fun handleToggleSelection(exerciseId: String) {
        if (allExercises.none { it.id == exerciseId }) return
        mutableState.update { currentState ->
            val wasSelected = exerciseId in currentState.selectedExerciseIds
            val updatedSelection = if (wasSelected) {
                configurationsByExerciseId.remove(exerciseId)
                currentState.selectedExerciseIds.filterNot { it == exerciseId }
            } else {
                currentState.selectedExerciseIds + exerciseId
            }
            val updatedPreviewSelected = if (currentState.previewingExerciseDraft?.exerciseId == exerciseId) {
                !wasSelected
            } else {
                currentState.isPreviewingExerciseSelected
            }
            currentState.copy(
                selectedExerciseIds = updatedSelection,
                isPreviewingExerciseSelected = updatedPreviewSelected,
                exercises = buildVisibleExercises(
                    searchQuery = currentState.searchQuery,
                    selectedBodyArea = currentState.selectedBodyArea,
                    selectedExerciseIds = updatedSelection,
                ),
            )
        }
    }

    private fun handleOpenPreview(exerciseId: String) {
        val targetExercise = allExercises.firstOrNull { it.id == exerciseId } ?: return
        val existingConfig = configurationsByExerciseId[exerciseId]
        val defaultPace = targetExercise.defaultRepetitionPaceSeconds
            .roundToInt()
            .coerceIn(
                RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
            )
        mutableState.update { currentState ->
            currentState.copy(
                previewingExerciseDraft = ExerciseEditDraft(
                    itemId = targetExercise.id,
                    exerciseId = targetExercise.id,
                    name = targetExercise.name,
                    bodyArea = targetExercise.bodyArea,
                    isBilateral = targetExercise.isBilateral,
                    mode = targetExercise.defaultMode,
                    targetRepetitions = existingConfig?.targetRepetitions ?: targetExercise.defaultRepetitions,
                    sets = existingConfig?.sets ?: targetExercise.defaultSets,
                    holdSeconds = existingConfig?.holdSeconds ?: targetExercise.defaultHoldSeconds,
                    repetitionPaceSeconds = existingConfig?.repetitionPaceSeconds ?: defaultPace,
                    practitionerNote = existingConfig?.practitionerNote.orEmpty(),
                    mediaKey = targetExercise.mediaKey,
                    requiredEquipment = targetExercise.requiredEquipment,
                ),
                isPreviewingExerciseSelected = exerciseId in currentState.selectedExerciseIds,
            )
        }
    }

    private fun handleSavePreviewDraft() {
        val draft = mutableState.value.previewingExerciseDraft ?: return
        configurationsByExerciseId[draft.exerciseId] = PickedExerciseConfiguration(
            exerciseId = draft.exerciseId,
            targetRepetitions = draft.targetRepetitions,
            sets = draft.sets,
            holdSeconds = draft.holdSeconds,
            repetitionPaceSeconds = draft.repetitionPaceSeconds,
            practitionerNote = draft.practitionerNote.trim(),
        )
        mutableState.update { currentState ->
            val updatedSelection = if (draft.exerciseId in currentState.selectedExerciseIds) {
                currentState.selectedExerciseIds
            } else {
                currentState.selectedExerciseIds + draft.exerciseId
            }
            currentState.copy(
                selectedExerciseIds = updatedSelection,
                previewingExerciseDraft = null,
                isPreviewingExerciseSelected = false,
                exercises = buildVisibleExercises(
                    searchQuery = currentState.searchQuery,
                    selectedBodyArea = currentState.selectedBodyArea,
                    selectedExerciseIds = updatedSelection,
                ),
            )
        }
    }

    private fun handleRemovePreviewExercise() {
        val draft = mutableState.value.previewingExerciseDraft ?: return
        configurationsByExerciseId.remove(draft.exerciseId)
        mutableState.update { currentState ->
            val updatedSelection = currentState.selectedExerciseIds.filterNot { it == draft.exerciseId }
            currentState.copy(
                selectedExerciseIds = updatedSelection,
                previewingExerciseDraft = null,
                isPreviewingExerciseSelected = false,
                exercises = buildVisibleExercises(
                    searchQuery = currentState.searchQuery,
                    selectedBodyArea = currentState.selectedBodyArea,
                    selectedExerciseIds = updatedSelection,
                ),
            )
        }
    }

    private fun updatePreviewDraft(transform: (ExerciseEditDraft) -> ExerciseEditDraft) {
        mutableState.update { currentState ->
            val currentDraft = currentState.previewingExerciseDraft ?: return@update currentState
            currentState.copy(previewingExerciseDraft = transform(currentDraft))
        }
    }

    private fun buildVisibleExercises(
        searchQuery: String,
        selectedBodyArea: BodyArea?,
        selectedExerciseIds: List<String>,
    ): List<ExercisePickerItemUiModel> {
        val normalizedQuery = normalizeForSearch(searchQuery)
        val selectedIdSet = selectedExerciseIds.toSet()
        return allExercises
            .asSequence()
            .filter { exercise ->
                selectedBodyArea == null || exercise.bodyArea == selectedBodyArea
            }
            .filter { exercise ->
                if (normalizedQuery.isEmpty()) return@filter true
                val localizedTitle = localizedTitlesByExerciseId[exercise.id].orEmpty()
                normalizeForSearch(exercise.name).contains(normalizedQuery) ||
                    normalizeForSearch(localizedTitle).contains(normalizedQuery) ||
                    normalizeForSearch(exercise.bodyArea.searchableLabel()).contains(normalizedQuery)
            }
            .map { exercise ->
                exercise.toPickerItemUiModel(isSelected = exercise.id in selectedIdSet)
            }
            .toList()
    }

    private fun Exercise.toPickerItemUiModel(isSelected: Boolean): ExercisePickerItemUiModel {
        val customConfig = configurationsByExerciseId[id]
        return ExercisePickerItemUiModel(
            id = id,
            name = name,
            bodyArea = bodyArea,
            mediaKey = mediaKey,
            isBilateral = isBilateral,
            defaultMode = defaultMode,
            defaultRepetitions = customConfig?.targetRepetitions ?: defaultRepetitions,
            defaultSets = customConfig?.sets ?: defaultSets,
            defaultHoldSeconds = customConfig?.holdSeconds ?: defaultHoldSeconds,
            defaultRepetitionPaceSeconds = customConfig?.repetitionPaceSeconds?.toFloat()
                ?: defaultRepetitionPaceSeconds,
            requiredEquipment = requiredEquipment,
            isSelected = isSelected,
        )
    }

    private fun BodyArea.searchableLabel(): String = when (this) {
        BodyArea.LOWER_BACK -> "lower back espalda baja lumbar"
        BodyArea.HIPS_GLUTES -> "hips glutes cadera caderas gluteos"
        BodyArea.KNEES -> "knees rodilla rodillas"
        BodyArea.CALVES_ANKLES -> "calves ankles pantorrilla pantorrillas gemelos tobillo tobillos"
        BodyArea.CORE -> "core abdomen centro"
        BodyArea.UPPER_BACK_SHOULDERS -> "upper back shoulders espalda alta hombros"
        BodyArea.NECK -> "neck cuello cervical"
        BodyArea.ELBOW_WRIST_HAND -> "elbow wrist hand forearm codo muneca mano antebrazo"
    }

    private fun normalizeForSearch(raw: String): String {
        val trimmed = raw.trim().lowercase()
        if (trimmed.isEmpty()) return ""
        val builder = StringBuilder(trimmed.length)
        for (ch in trimmed) {
            builder.append(
                when (ch) {
                    'á', 'à', 'ä', 'â' -> 'a'
                    'é', 'è', 'ë', 'ê' -> 'e'
                    'í', 'ì', 'ï', 'î' -> 'i'
                    'ó', 'ò', 'ö', 'ô' -> 'o'
                    'ú', 'ù', 'ü', 'û' -> 'u'
                    'ñ' -> 'n'
                    else -> ch
                },
            )
        }
        return builder.toString()
    }
}
