package com.jhonnyb.recoveroo.presentation.picker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseFamily
import com.jhonnyb.recoveroo.domain.model.groupIntoExerciseFamilies
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import com.jhonnyb.recoveroo.domain.service.AudioCueService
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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import kotlin.math.roundToInt

class ExerciseLibraryPickerViewModel(
    private val exerciseCatalogRepository: ExerciseCatalogRepository,
    initialSelectedExerciseIds: List<String> = emptyList(),
    initialConfigurations: List<PickedExerciseConfiguration> = emptyList(),
    private val userPreferencesRepository: UserPreferencesRepository? = null,
    private val audioCueService: AudioCueService? = null,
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
    private var baselineSelectionIds: List<String> = emptyList()
    private var baselineConfigurationsById: Map<String, PickedExerciseConfiguration> = emptyMap()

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
                baselineSelectionIds = sanitizedSelection
                baselineConfigurationsById = sanitizedSelection
                    .mapNotNull { id -> configurationsByExerciseId[id]?.let { id to it } }
                    .toMap()
                currentState.copy(
                    isLoading = false,
                    selectedExerciseIds = sanitizedSelection,
                    hasUnsavedChanges = false,
                    exercises = buildVisibleExercises(
                        searchQuery = currentState.searchQuery,
                        selectedBodyArea = currentState.selectedBodyArea,
                        showSelectedOnly = currentState.showSelectedOnly,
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
                    showSelectedOnly = mutableState.value.showSelectedOnly,
                )
            }

            is ExerciseLibraryPickerIntent.SelectBodyArea -> {
                updateFilters(
                    searchQuery = mutableState.value.searchQuery,
                    selectedBodyArea = intent.bodyArea,
                    showSelectedOnly = false,
                )
            }

            ExerciseLibraryPickerIntent.ToggleSelectedOnlyFilter -> {
                val currentState = mutableState.value
                val nextShowSelectedOnly = !currentState.showSelectedOnly && currentState.selectedExerciseIds.isNotEmpty()
                updateFilters(
                    searchQuery = currentState.searchQuery,
                    selectedBodyArea = if (nextShowSelectedOnly) null else currentState.selectedBodyArea,
                    showSelectedOnly = nextShowSelectedOnly,
                )
            }

            is ExerciseLibraryPickerIntent.ToggleInlinePreview -> {
                mutableState.update { currentState ->
                    val nextPlayingId = if (currentState.playingPreviewExerciseId == intent.exerciseId) {
                        null
                    } else {
                        intent.exerciseId
                    }
                    currentState.copy(playingPreviewExerciseId = nextPlayingId)
                }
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

            is ExerciseLibraryPickerIntent.SpeakExercisePreviewCue -> handleSpeakExercisePreviewCue(intent.text)

            ExerciseLibraryPickerIntent.StopExercisePreviewCue -> {
                audioCueService?.stopVoicePreview()
            }

            ExerciseLibraryPickerIntent.SavePreviewDraft -> {
                audioCueService?.stopVoicePreview()
                handleSavePreviewDraft()
            }

            ExerciseLibraryPickerIntent.RemovePreviewExercise -> handleRemovePreviewExercise()

            ExerciseLibraryPickerIntent.ClearFilters -> {
                updateFilters(searchQuery = "", selectedBodyArea = null, showSelectedOnly = false)
            }

            ExerciseLibraryPickerIntent.RequestClose -> {
                if (mutableState.value.hasUnsavedChanges) {
                    mutableState.update { it.copy(isDiscardConfirmationVisible = true) }
                } else {
                    effectChannel.trySend(ExerciseLibraryPickerEffect.DismissWithoutSaving)
                }
            }

            ExerciseLibraryPickerIntent.ConfirmDiscardChanges -> {
                mutableState.update { it.copy(isDiscardConfirmationVisible = false) }
                effectChannel.trySend(ExerciseLibraryPickerEffect.DismissWithoutSaving)
            }

            ExerciseLibraryPickerIntent.DismissDiscardConfirmation -> {
                mutableState.update { it.copy(isDiscardConfirmationVisible = false) }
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

    private fun updateFilters(
        searchQuery: String,
        selectedBodyArea: BodyArea?,
        showSelectedOnly: Boolean,
    ) {
        mutableState.update { currentState ->
            val visibleExercises = buildVisibleExercises(
                searchQuery = searchQuery,
                selectedBodyArea = selectedBodyArea,
                showSelectedOnly = showSelectedOnly,
                selectedExerciseIds = currentState.selectedExerciseIds,
            )
            val playingStillVisible = currentState.playingPreviewExerciseId?.let { playingId ->
                visibleExercises.any { it.id == playingId }
            } ?: false
            currentState.copy(
                searchQuery = searchQuery,
                selectedBodyArea = selectedBodyArea,
                showSelectedOnly = showSelectedOnly,
                playingPreviewExerciseId = if (playingStillVisible) currentState.playingPreviewExerciseId else null,
                exercises = visibleExercises,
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
            val updatedShowSelectedOnly = currentState.showSelectedOnly && updatedSelection.isNotEmpty()
            currentState.copy(
                selectedExerciseIds = updatedSelection,
                showSelectedOnly = updatedShowSelectedOnly,
                isPreviewingExerciseSelected = updatedPreviewSelected,
                hasUnsavedChanges = computeHasUnsavedChanges(updatedSelection),
                exercises = buildVisibleExercises(
                    searchQuery = currentState.searchQuery,
                    selectedBodyArea = currentState.selectedBodyArea,
                    showSelectedOnly = updatedShowSelectedOnly,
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
                playingPreviewExerciseId = null,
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
                hasUnsavedChanges = computeHasUnsavedChanges(updatedSelection),
                exercises = buildVisibleExercises(
                    searchQuery = currentState.searchQuery,
                    selectedBodyArea = currentState.selectedBodyArea,
                    showSelectedOnly = currentState.showSelectedOnly,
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
            val updatedShowSelectedOnly = currentState.showSelectedOnly && updatedSelection.isNotEmpty()
            currentState.copy(
                selectedExerciseIds = updatedSelection,
                showSelectedOnly = updatedShowSelectedOnly,
                previewingExerciseDraft = null,
                isPreviewingExerciseSelected = false,
                hasUnsavedChanges = computeHasUnsavedChanges(updatedSelection),
                exercises = buildVisibleExercises(
                    searchQuery = currentState.searchQuery,
                    selectedBodyArea = currentState.selectedBodyArea,
                    showSelectedOnly = updatedShowSelectedOnly,
                    selectedExerciseIds = updatedSelection,
                ),
            )
        }
    }

    private fun computeHasUnsavedChanges(currentSelectionIds: List<String>): Boolean {
        if (currentSelectionIds != baselineSelectionIds) return true
        val currentConfigs = currentSelectionIds
            .mapNotNull { id -> configurationsByExerciseId[id]?.let { id to it } }
            .toMap()
        return currentConfigs != baselineConfigurationsById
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
        showSelectedOnly: Boolean,
        selectedExerciseIds: List<String>,
    ): List<ExercisePickerItemUiModel> {
        val normalizedQuery = ExerciseCatalogSearchEngine.normalize(searchQuery)
        val queryTokens = ExerciseCatalogSearchEngine.tokenize(normalizedQuery)
        val selectedIdSet = selectedExerciseIds.toSet()

        val rankedFamilies = exerciseFamilies.mapNotNull { family ->
            val areaVariants = if (selectedBodyArea == null) {
                family.variants
            } else {
                family.variants.filter { it.bodyArea == selectedBodyArea }
            }
            if (areaVariants.isEmpty()) return@mapNotNull null

            val selectedVariantCount = family.variants.count { it.id in selectedIdSet }
            if (showSelectedOnly && selectedVariantCount == 0) return@mapNotNull null

            if (queryTokens.isEmpty()) {
                val focusedExercise = areaVariants.firstOrNull { it.id in selectedIdSet }
                    ?: areaVariants.firstOrNull { it.isDefaultFamilyVariant }
                    ?: areaVariants.first()
                return@mapNotNull RankedPickerCandidate(
                    score = 0,
                    sortKey = localizedSortKey(focusedExercise),
                    item = focusedExercise.toPickerItemUiModel(
                        familyId = family.familyId,
                        variantCount = family.variants.size,
                        selectedVariantCount = selectedVariantCount,
                    ),
                )
            }

            val scoredVariants = areaVariants.mapNotNull { variant ->
                val match = ExerciseCatalogSearchEngine.evaluate(
                    exercise = variant,
                    localizedTitle = localizedTitlesByExerciseId[variant.id].orEmpty(),
                    localizedVariantLabel = localizedVariantLabelsByExerciseId[variant.id].orEmpty(),
                    normalizedQuery = normalizedQuery,
                    queryTokens = queryTokens,
                ) ?: return@mapNotNull null
                variant to match
            }
            if (scoredVariants.isEmpty()) return@mapNotNull null

            val defaultMatch = scoredVariants.firstOrNull { (variant, _) -> variant.isDefaultFamilyVariant }?.second
            val textMatches = scoredVariants.filter { (_, match) -> match.matchedTextField }
            val focusedPair = textMatches
                .filter { (variant, _) -> !variant.isDefaultFamilyVariant }
                .maxByOrNull { (_, match) -> match.score }
                ?.takeIf { (_, match) ->
                    defaultMatch == null || !defaultMatch.matchedTextField || match.score > defaultMatch.score
                }
                ?: textMatches.maxByOrNull { (_, match) -> match.score }
                ?: scoredVariants.firstOrNull { (variant, _) -> variant.id in selectedIdSet }
                ?: scoredVariants.maxByOrNull { (_, match) -> match.score }
                ?: scoredVariants.first()

            val bestScore = scoredVariants.maxOf { (_, match) -> match.score }
            val focusedExercise = focusedPair.first
            RankedPickerCandidate(
                score = bestScore,
                sortKey = localizedSortKey(focusedExercise),
                item = focusedExercise.toPickerItemUiModel(
                    familyId = family.familyId,
                    variantCount = family.variants.size,
                    selectedVariantCount = selectedVariantCount,
                ),
            )
        }

        return rankedFamilies
            .sortedWith(
                compareByDescending<RankedPickerCandidate> { it.score }
                    .thenBy { it.sortKey }
                    .thenBy { it.item.familyId },
            )
            .map { it.item }
    }

    private fun localizedSortKey(exercise: Exercise): String =
        ExerciseCatalogSearchEngine.normalize(
            localizedTitlesByExerciseId[exercise.id] ?: exercise.name,
        )

    private data class RankedPickerCandidate(
        val score: Int,
        val sortKey: String,
        val item: ExercisePickerItemUiModel,
    )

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
}
