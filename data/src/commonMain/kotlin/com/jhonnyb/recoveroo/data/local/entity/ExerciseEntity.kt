package com.jhonnyb.recoveroo.data.local.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "exercises",
    indices = [
        Index(value = ["bodyArea"]),
        Index(value = ["familyId"]),
        Index(value = ["mediaKey"], unique = true),
    ],
)
data class ExerciseEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val bodyArea: String,
    val mediaKey: String,
    val audioCueKey: String,
    val isBilateral: Boolean,
    val defaultMode: String,
    val defaultRepetitions: Int,
    val defaultSets: Int,
    val defaultHoldSeconds: Int,
    val defaultRepetitionPaceSeconds: Float,
    val cuesJson: String,
    val familyId: String,
    val variantLabel: String?,
    val isDefaultFamilyVariant: Boolean,
    val requiredEquipmentJson: String,
)
