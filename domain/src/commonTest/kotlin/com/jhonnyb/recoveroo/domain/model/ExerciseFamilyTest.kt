package com.jhonnyb.recoveroo.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExerciseFamilyTest {

    @Test
    fun emptyCatalogProducesNoFamilies() {
        assertTrue(groupIntoExerciseFamilies(emptyList()).isEmpty())
    }

    @Test
    fun standaloneExercisesFormSingleVariantFamiliesWithDefaultFamilyIdEqualToExerciseId() {
        val catCow = sampleExercise(id = "ex-cat-cow", name = "Cat-Cow")
        val wristStretch = sampleExercise(
            id = "ex-wrist-extensor-stretch",
            name = "Wrist Extensor Stretch",
            bodyArea = BodyArea.ELBOW_WRIST_HAND,
        )

        assertEquals("ex-cat-cow", catCow.familyId)
        assertEquals(null, catCow.variantLabel)
        assertTrue(catCow.isDefaultFamilyVariant)

        val families = groupIntoExerciseFamilies(listOf(wristStretch, catCow))

        assertEquals(listOf("ex-cat-cow", "ex-wrist-extensor-stretch"), families.map { it.familyId })
        families.forEach { family ->
            assertFalse(family.hasMultipleVariants)
            assertEquals(1, family.variants.size)
            assertEquals(family.defaultVariant, family.variants.single())
        }
    }

    @Test
    fun multiVariantFamilySurfacesDefaultVariantFirstAndSortsRemainingAlphabetically() {
        val singleLegBridge = sampleExercise(
            id = "ex-single-leg-bridge",
            name = "Single-Leg Bridge",
            familyId = "fam-glute-bridge",
            variantLabel = "Single-Leg",
            isDefaultFamilyVariant = false,
        )
        val hamstringBridge = sampleExercise(
            id = "ex-hamstring-bridge",
            name = "Hamstring Bridge",
            familyId = "fam-glute-bridge",
            variantLabel = "Hamstring",
            isDefaultFamilyVariant = false,
        )
        val gluteBridge = sampleExercise(
            id = "ex-glute-bridge",
            name = "Glute Bridge",
            familyId = "fam-glute-bridge",
            variantLabel = "Standard",
            isDefaultFamilyVariant = true,
        )

        val families = groupIntoExerciseFamilies(
            listOf(singleLegBridge, hamstringBridge, gluteBridge),
        )

        assertEquals(1, families.size)
        val bridgeFamily = families.single()
        assertEquals("fam-glute-bridge", bridgeFamily.familyId)
        assertTrue(bridgeFamily.hasMultipleVariants)
        assertEquals(gluteBridge, bridgeFamily.defaultVariant)
        assertEquals(
            listOf("ex-glute-bridge", "ex-hamstring-bridge", "ex-single-leg-bridge"),
            bridgeFamily.variants.map { it.id },
        )
    }

    @Test
    fun blankFamilyIdFallsBackToExerciseIdAndMissingDefaultFlagSelectsFirstSortedVariant() {
        val blankFamilyExercise = sampleExercise(
            id = "ex-chin-tuck",
            name = "Chin Tuck",
            familyId = "   ",
        )
        val noDefaultVariantB = sampleExercise(
            id = "ex-calf-b",
            name = "Standing Calf Raise",
            familyId = "fam-calf-raise",
            variantLabel = "Standing",
            isDefaultFamilyVariant = false,
        )
        val noDefaultVariantA = sampleExercise(
            id = "ex-calf-a",
            name = "Bent-Knee Heel Raise",
            familyId = "fam-calf-raise",
            variantLabel = "Bent-Knee",
            isDefaultFamilyVariant = false,
        )

        val families = groupIntoExerciseFamilies(
            listOf(noDefaultVariantB, blankFamilyExercise, noDefaultVariantA),
        )

        assertEquals(listOf("fam-calf-raise", "ex-chin-tuck"), families.map { it.familyId })
        val calfFamily = families.first()
        assertEquals(noDefaultVariantA, calfFamily.defaultVariant)
        assertEquals(listOf("ex-calf-a", "ex-calf-b"), calfFamily.variants.map { it.id })
    }

    private fun sampleExercise(
        id: String,
        name: String,
        bodyArea: BodyArea = BodyArea.HIPS_GLUTES,
        familyId: String = id,
        variantLabel: String? = null,
        isDefaultFamilyVariant: Boolean = true,
    ): Exercise = Exercise(
        id = id,
        name = name,
        bodyArea = bodyArea,
        mediaKey = id,
        audioCueKey = "cue_$id",
        isBilateral = false,
        defaultMode = ExerciseExecutionMode.REPETITIONS,
        defaultRepetitions = 8,
        defaultSets = 1,
        defaultHoldSeconds = 2,
        defaultRepetitionPaceSeconds = 4.0f,
        cues = emptyList(),
        familyId = familyId,
        variantLabel = variantLabel,
        isDefaultFamilyVariant = isDefaultFamilyVariant,
    )
}
