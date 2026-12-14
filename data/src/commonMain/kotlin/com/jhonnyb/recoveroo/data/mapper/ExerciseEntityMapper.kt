package com.jhonnyb.recoveroo.data.mapper

import com.jhonnyb.recoveroo.data.local.entity.ExerciseEntity
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import kotlinx.serialization.json.Json

private val exerciseFieldJsonSerializer = Json {
    ignoreUnknownKeys = true
}

internal fun ExerciseEntity.toDomain(): Exercise = Exercise(
    id = id,
    name = name,
    bodyArea = BodyArea.entries.firstOrNull { it.name == bodyArea } ?: BodyArea.LOWER_BACK,
    mediaKey = mediaKey,
    audioCueKey = audioCueKey,
    isBilateral = isBilateral,
    defaultMode = ExerciseExecutionMode.entries.firstOrNull { it.name == defaultMode }
        ?: ExerciseExecutionMode.REPETITIONS,
    defaultRepetitions = defaultRepetitions,
    defaultSets = defaultSets,
    defaultHoldSeconds = defaultHoldSeconds,
    defaultRepetitionPaceSeconds = defaultRepetitionPaceSeconds,
    cues = decodeCuesJson(cuesJson),
    familyId = familyId.trim().ifEmpty { id },
    variantLabel = variantLabel?.trim()?.takeIf { it.isNotEmpty() },
    isDefaultFamilyVariant = isDefaultFamilyVariant,
    requiredEquipment = decodeRequiredEquipmentJson(requiredEquipmentJson),
)

internal fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    id = id,
    name = name,
    bodyArea = bodyArea.name,
    mediaKey = mediaKey,
    audioCueKey = audioCueKey,
    isBilateral = isBilateral,
    defaultMode = defaultMode.name,
    defaultRepetitions = defaultRepetitions,
    defaultSets = defaultSets,
    defaultHoldSeconds = defaultHoldSeconds,
    defaultRepetitionPaceSeconds = defaultRepetitionPaceSeconds,
    cuesJson = exerciseFieldJsonSerializer.encodeToString(cues),
    familyId = familyId.trim().ifEmpty { id },
    variantLabel = variantLabel?.trim()?.takeIf { it.isNotEmpty() },
    isDefaultFamilyVariant = isDefaultFamilyVariant,
    requiredEquipmentJson = encodeRequiredEquipmentJson(requiredEquipment),
)

internal fun decodeCuesJson(rawJson: String): List<String> =
    runCatching { exerciseFieldJsonSerializer.decodeFromString<List<String>>(rawJson) }
        .getOrDefault(emptyList())

internal fun decodeRequiredEquipmentJson(rawJson: String): List<ExerciseEquipment> =
    runCatching { exerciseFieldJsonSerializer.decodeFromString<List<String>>(rawJson) }
        .getOrDefault(emptyList())
        .mapNotNull { rawName -> ExerciseEquipment.entries.firstOrNull { it.name == rawName } }
        .distinct()
        .sortedBy { it.ordinal }

internal fun encodeRequiredEquipmentJson(equipment: List<ExerciseEquipment>): String =
    exerciseFieldJsonSerializer.encodeToString(
        equipment
            .distinct()
            .sortedBy { it.ordinal }
            .map { it.name },
    )
