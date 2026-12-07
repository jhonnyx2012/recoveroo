package com.jhonnyb.recoveroo.presentation.picker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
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

class ExerciseLibraryPickerViewModel(
    private val exerciseCatalogRepository: ExerciseCatalogRepository,
    initialSelectedExerciseIds: List<String> = emptyList(),
    private val localizedTitleResolver: suspend (String) -> String? = { mediaKey ->
        ExerciseCopyCatalog.resolveOrNull(mediaKey)?.let { copy ->
            runCatching { getString(copy.title) }.getOrNull()
        }
    },
) : ViewModel() {

    private var allExercises: List<Exercise> = emptyList()
    private var localizedTitlesByExerciseId: Map<String, String> = emptyMap()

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
                mutableState.update { it.copy(previewingExercise = null) }
            }

            ExerciseLibraryPickerIntent.ClearFilters -> {
                updateFilters(searchQuery = "", selectedBodyArea = null)
            }

            ExerciseLibraryPickerIntent.ConfirmSelection -> {
                effectChannel.trySend(
                    ExerciseLibraryPickerEffect.ReturnSelection(
                        selectedExerciseIds = mutableState.value.selectedExerciseIds,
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
            val updatedSelection = if (exerciseId in currentState.selectedExerciseIds) {
                currentState.selectedExerciseIds.filterNot { it == exerciseId }
            } else {
                currentState.selectedExerciseIds + exerciseId
            }
            val updatedPreview = currentState.previewingExercise?.let { preview ->
                if (preview.id == exerciseId) {
                    preview.copy(isSelected = exerciseId in updatedSelection)
                } else {
                    preview
                }
            }
            currentState.copy(
                selectedExerciseIds = updatedSelection,
                previewingExercise = updatedPreview,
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
        mutableState.update { currentState ->
            currentState.copy(
                previewingExercise = targetExercise.toPickerItemUiModel(
                    isSelected = exerciseId in currentState.selectedExerciseIds,
                ),
            )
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

    private fun Exercise.toPickerItemUiModel(isSelected: Boolean): ExercisePickerItemUiModel =
        ExercisePickerItemUiModel(
            id = id,
            name = name,
            bodyArea = bodyArea,
            mediaKey = mediaKey,
            isBilateral = isBilateral,
            defaultMode = defaultMode,
            defaultRepetitions = defaultRepetitions,
            defaultSets = defaultSets,
            defaultHoldSeconds = defaultHoldSeconds,
            defaultRepetitionPaceSeconds = defaultRepetitionPaceSeconds,
            requiredEquipment = ExerciseChoreographyCatalog.requiredEquipmentForMediaKeys(listOf(mediaKey)),
            isSelected = isSelected,
        )

    private fun BodyArea.searchableLabel(): String = when (this) {
        BodyArea.LOWER_BACK -> "lower back espalda baja lumbar"
        BodyArea.HIPS_GLUTES -> "hips glutes cadera caderas gluteos"
        BodyArea.KNEES -> "knees rodilla rodillas"
        BodyArea.CALVES_ANKLES -> "calves ankles pantorrilla pantorrillas gemelos tobillo tobillos"
        BodyArea.CORE -> "core abdomen centro"
        BodyArea.UPPER_BACK_SHOULDERS -> "upper back shoulders espalda alta hombros"
        BodyArea.NECK -> "neck cuello cervical"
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
