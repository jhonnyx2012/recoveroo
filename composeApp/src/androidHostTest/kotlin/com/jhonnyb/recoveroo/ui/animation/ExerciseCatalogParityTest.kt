package com.jhonnyb.recoveroo.ui.animation

import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogSeeder
import com.jhonnyb.recoveroo.data.seed.ExerciseSeedDto
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseCatalogParityTest {

    @Test
    fun bundledExercisesJsonMatchesChoreographyAndCopyCatalogsOneToOne() {
        val exercisesJsonFile = resolveExercisesJsonFile()
        assertTrue(
            exercisesJsonFile.exists(),
            "Expected exercises.json at ${exercisesJsonFile.absolutePath}",
        )

        val entries = ExerciseCatalogSeeder.defaultSeedJson.decodeFromString<List<ExerciseSeedDto>>(
            exercisesJsonFile.readText(),
        )
        val expectedMediaKeys = ExerciseChoreographyCatalog.allSpecs.map { it.mediaKey }.toSet()
        val seededMediaKeys = entries.map { it.mediaKey }
        val seededIds = entries.map { it.id }

        assertEquals(
            expectedMediaKeys.size,
            entries.size,
            "Expected ${expectedMediaKeys.size} exercises in exercises.json",
        )
        assertEquals(seededIds.size, seededIds.toSet().size, "Duplicate exercise id detected in exercises.json")
        assertEquals(seededMediaKeys.size, seededMediaKeys.toSet().size, "Duplicate mediaKey detected in exercises.json")
        assertEquals(expectedMediaKeys, seededMediaKeys.toSet(), "exercises.json mediaKeys drifted from ExerciseChoreographyCatalog")

        val validBodyAreas = BodyArea.entries.map { it.name }.toSet()
        val validModes = ExerciseExecutionMode.entries.map { it.name }.toSet()
        val validEquipment = ExerciseEquipment.entries.map { it.name }.toSet()

        entries.forEach { entry ->
            assertTrue(entry.bodyArea in validBodyAreas, "Invalid bodyArea '${entry.bodyArea}' on ${entry.id}")
            assertTrue(entry.defaultMode in validModes, "Invalid defaultMode '${entry.defaultMode}' on ${entry.id}")
            assertTrue(entry.defaultRepetitions > 0, "defaultRepetitions must be positive on ${entry.id}")
            assertTrue(entry.defaultSets > 0, "defaultSets must be positive on ${entry.id}")
            assertTrue(entry.defaultHoldSeconds > 0, "defaultHoldSeconds must be positive on ${entry.id}")
            assertTrue(entry.defaultRepetitionPaceSeconds > 0f, "defaultRepetitionPaceSeconds must be positive on ${entry.id}")
            assertTrue(entry.cues.isNotEmpty(), "cues must not be empty on ${entry.id}")
            assertTrue(!entry.familyId.isNullOrBlank(), "familyId must not be blank on ${entry.id}")
            assertEquals(
                entry.requiredEquipment.size,
                entry.requiredEquipment.toSet().size,
                "Duplicate requiredEquipment item on ${entry.id}",
            )
            entry.requiredEquipment.forEach { equipmentName ->
                assertTrue(
                    equipmentName in validEquipment,
                    "Invalid requiredEquipment '$equipmentName' on ${entry.id}",
                )
            }
            ExerciseCopyCatalog.resolve(entry.mediaKey)
        }

        val entriesByFamily = entries.groupBy { it.familyId!!.trim() }
        entriesByFamily.forEach { (familyId, members) ->
            val defaultCount = members.count { it.isDefaultFamilyVariant }
            assertEquals(
                1,
                defaultCount,
                "Expected exactly 1 default variant in family '$familyId', found $defaultCount",
            )
            if (members.size > 1) {
                members.forEach { member ->
                    assertTrue(
                        !member.variantLabel.isNullOrBlank(),
                        "Multi-variant family '$familyId' member '${member.id}' must define a non-blank variantLabel",
                    )
                    assertTrue(
                        resolveVariantLabelResource(member.variantLabel) != null,
                        "Variant label '${member.variantLabel}' on '${member.id}' must map to a localized resource in resolveVariantLabelResource",
                    )
                }
            }
        }

        assertEquals(
            setOf(
                "ex-glute-bridge",
                "ex-hamstring-bridge",
                "ex-single-leg-glute-bridge",
                "ex-marching-glute-bridge",
                "ex-banded-glute-bridge",
            ),
            entriesByFamily["fam-glute-bridge"]?.map { it.id }?.toSet(),
        )
        assertEquals(
            setOf(
                "ex-standing-calf-raise",
                "ex-soleus-heel-raise",
                "ex-single-leg-calf-raise",
                "ex-seated-soleus-raise",
                "ex-iso-calf-hold",
            ),
            entriesByFamily["fam-calf-raise"]?.map { it.id }?.toSet(),
        )
        assertEquals(
            setOf("ex-deadlift-hip-hinge", "ex-single-leg-hip-hinge", "ex-b-stance-rdl"),
            entriesByFamily["fam-hip-hinge"]?.map { it.id }?.toSet(),
        )

        // Full 200-exercise catalog coverage audit across all 8 BodyAreas and all 10 Equipment items
        assertEquals(200, entries.size, "Expected complete 200-exercise catalog")
        assertEquals(
            validBodyAreas,
            entries.map { it.bodyArea }.toSet(),
            "Every BodyArea must have active catalog exercises",
        )
        assertEquals(
            validEquipment,
            entries.flatMap { it.requiredEquipment }.toSet(),
            "Every ExerciseEquipment item must be covered by at least one catalog exercise",
        )
    }

    private fun resolveExercisesJsonFile(): File {
        val workingDirectory = File(System.getProperty("user.dir") ?: ".")
        val directPath = File(workingDirectory, "src/commonMain/composeResources/files/exercises.json")
        if (directPath.exists()) return directPath
        return File(workingDirectory, "composeApp/src/commonMain/composeResources/files/exercises.json")
    }
}
