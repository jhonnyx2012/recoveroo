package com.jhonnyb.recoveroo.presentation.picker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseFamily
import com.jhonnyb.recoveroo.domain.model.groupIntoExerciseFamilies
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.ExerciseVariantOptionUiModel
import com.jhonnyb.recoveroo.presentation.editor.PickedExerciseConfiguration
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.resolveVariantLabelResource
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
    private val localizedVariantLabelResolver: suspend (String) -> String? = { rawLabel ->
        resolveVariantLabelResource(rawLabel)?.let { resource ->
            runCatching { getString(resource) }.getOrNull()
        } ?: rawLabel
    },
) : ViewModel() {

    private var allExercises: List<Exercise> = emptyList()
    private var exerciseFamilies: List<ExerciseFamily> = emptyList()
    private var localizedTitlesByExerciseId: Map<String, String> = emptyMap()
    private var localizedVariantLabelsByExerciseId: Map<String, String> = emptyMap()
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
            exerciseFamilies = groupIntoExerciseFamilies(allExercises)
            localizedTitlesByExerciseId = allExercises.mapNotNull { exercise ->
                localizedTitleResolver(exercise.mediaKey)
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { resolved -> exercise.id to resolved }
            }.toMap()
            localizedVariantLabelsByExerciseId = allExercises.mapNotNull { exercise ->
                val rawLabel = exercise.variantLabel?.trim()?.takeIf { it.isNotEmpty() }
                    ?: return@mapNotNull null
                localizedVariantLabelResolver(rawLabel)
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

            is ExerciseLibraryPickerIntent.SelectPreviewVariation -> {
                handleSelectPreviewVariation(intent.exerciseId)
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
        val draft = buildPreviewDraft(targetExercise = targetExercise, fallbackNote = "")
        mutableState.update { currentState ->
            currentState.copy(
                previewingExerciseDraft = draft,
                isPreviewingExerciseSelected = exerciseId in currentState.selectedExerciseIds,
            )
        }
    }

    private fun handleSelectPreviewVariation(targetExerciseId: String) {
        val currentDraft = mutableState.value.previewingExerciseDraft ?: return
        if (currentDraft.exerciseId == targetExerciseId) return
        val targetExercise = allExercises.firstOrNull {
            it.id == targetExerciseId && it.familyId == currentDraft.familyId
        } ?: return
        val updatedDraft = buildPreviewDraft(
            targetExercise = targetExercise,
            fallbackNote = currentDraft.practitionerNote,
        )
        mutableState.update { currentState ->
            currentState.copy(
                previewingExerciseDraft = updatedDraft,
                isPreviewingExerciseSelected = targetExerciseId in currentState.selectedExerciseIds,
            )
        }
    }

    private fun buildPreviewDraft(
        targetExercise: Exercise,
        fallbackNote: String,
    ): ExerciseEditDraft {
        val existingConfig = configurationsByExerciseId[targetExercise.id]
        val defaultPace = targetExercise.defaultRepetitionPaceSeconds
            .roundToInt()
            .coerceIn(
                RoutineEditorState.MIN_REPETITION_PACE_SECONDS,
                RoutineEditorState.MAX_REPETITION_PACE_SECONDS,
            )
        val familyVariants = exerciseFamilies
            .firstOrNull { it.familyId == targetExercise.familyId }
            ?.variants
            ?: listOf(targetExercise)
        return ExerciseEditDraft(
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
            practitionerNote = existingConfig?.practitionerNote ?: fallbackNote,
            mediaKey = targetExercise.mediaKey,
            familyId = targetExercise.familyId,
            requiredEquipment = targetExercise.requiredEquipment,
            availableVariants = familyVariants.map { variant ->
                ExerciseVariantOptionUiModel(
                    exerciseId = variant.id,
                    mediaKey = variant.mediaKey,
                    fallbackName = variant.name,
                    variantLabel = variant.variantLabel,
                )
            },
        )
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
        return exerciseFamilies.mapNotNull { family ->
            val areaVariants = if (selectedBodyArea == null) {
                family.variants
            } else {
                family.variants.filter { it.bodyArea == selectedBodyArea }
            }
            if (areaVariants.isEmpty()) return@mapNotNull null

            val matchingVariants = if (normalizedQuery.isEmpty()) {
                areaVariants
            } else {
                areaVariants.filter { variant ->
                    matchesExerciseText(variant, normalizedQuery) ||
                        normalizeForSearch(variant.bodyArea.searchableLabel()).contains(normalizedQuery)
                }
            }
            if (matchingVariants.isEmpty()) return@mapNotNull null

            val focusedExercise = if (normalizedQuery.isNotEmpty()) {
                val textMatches = matchingVariants.filter { variant ->
                    matchesExerciseText(variant, normalizedQuery)
                }
                val defaultMatchesText = matchesExerciseText(family.defaultVariant, normalizedQuery)
                textMatches.firstOrNull { !it.isDefaultFamilyVariant }
                    ?.takeIf { !defaultMatchesText }
                    ?: textMatches.firstOrNull()
                    ?: matchingVariants.firstOrNull { it.id in selectedIdSet }
                    ?: matchingVariants.first()
            } else {
                matchingVariants.firstOrNull { it.id in selectedIdSet }
                    ?: matchingVariants.firstOrNull { it.isDefaultFamilyVariant }
                    ?: matchingVariants.first()
            }

            val selectedVariantCount = family.variants.count { it.id in selectedIdSet }
            focusedExercise.toPickerItemUiModel(
                familyId = family.familyId,
                variantCount = family.variants.size,
                selectedVariantCount = selectedVariantCount,
            )
        }
    }

    private fun matchesExerciseText(
        exercise: Exercise,
        normalizedQuery: String,
    ): Boolean {
        val localizedTitle = localizedTitlesByExerciseId[exercise.id].orEmpty()
        val rawVariant = exercise.variantLabel.orEmpty()
        val localizedVariant = localizedVariantLabelsByExerciseId[exercise.id].orEmpty()
        return normalizeForSearch(exercise.name).contains(normalizedQuery) ||
            normalizeForSearch(localizedTitle).contains(normalizedQuery) ||
            normalizeForSearch(rawVariant).contains(normalizedQuery) ||
            normalizeForSearch(localizedVariant).contains(normalizedQuery)
    }

    private fun Exercise.toPickerItemUiModel(
        familyId: String,
        variantCount: Int,
        selectedVariantCount: Int,
    ): ExercisePickerItemUiModel {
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
            isSelected = selectedVariantCount > 0,
            familyId = familyId,
            variantCount = variantCount,
            selectedVariantCount = selectedVariantCount,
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
