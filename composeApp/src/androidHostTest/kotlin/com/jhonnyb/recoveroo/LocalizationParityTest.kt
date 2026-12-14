package com.jhonnyb.recoveroo

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocalizationParityTest {

    @Test
    fun modularResourceFilesMatchAcrossLocalesWithZeroDuplicateKeys() {
        val resourcesDir = resolveComposeResourcesDirectory()
        val englishFiles = listLocaleXmlFiles(File(resourcesDir, "values"))
        val spanishFiles = listLocaleXmlFiles(File(resourcesDir, "values-es"))

        assertTrue(englishFiles.isNotEmpty(), "Expected XML files under values/")
        assertEquals(
            englishFiles.map { it.name },
            spanishFiles.map { it.name },
            "English (values/) and Spanish (values-es/) must define identical modular XML filenames",
        )

        val englishParsed = parseLocaleResources(englishFiles)
        val spanishParsed = parseLocaleResources(spanishFiles)

        assertEquals(
            emptyList(),
            englishParsed.duplicateStringKeys,
            "Duplicate English <string> keys found across XML files: ${englishParsed.duplicateStringKeys}",
        )
        assertEquals(
            emptyList(),
            spanishParsed.duplicateStringKeys,
            "Duplicate Spanish <string> keys found across XML files: ${spanishParsed.duplicateStringKeys}",
        )
        assertEquals(
            emptyList(),
            englishParsed.duplicatePluralKeys,
            "Duplicate English <plurals> keys found across XML files: ${englishParsed.duplicatePluralKeys}",
        )
        assertEquals(
            emptyList(),
            spanishParsed.duplicatePluralKeys,
            "Duplicate Spanish <plurals> keys found across XML files: ${spanishParsed.duplicatePluralKeys}",
        )
    }

    @Test
    fun spanishStringsMatchEnglishKeysAndFormatSpecifiers() {
        val resourcesDir = resolveComposeResourcesDirectory()
        val englishResources = parseLocaleResources(listLocaleXmlFiles(File(resourcesDir, "values")))
        val spanishResources = parseLocaleResources(listLocaleXmlFiles(File(resourcesDir, "values-es")))

        val missingInSpanish = englishResources.strings.keys - spanishResources.strings.keys
        val extraInSpanish = spanishResources.strings.keys - englishResources.strings.keys
        assertEquals(emptySet(), missingInSpanish, "Missing Spanish <string> keys: $missingInSpanish")
        assertEquals(emptySet(), extraInSpanish, "Unexpected extra Spanish <string> keys: $extraInSpanish")

        val missingPlurals = englishResources.plurals.keys - spanishResources.plurals.keys
        val extraPlurals = spanishResources.plurals.keys - englishResources.plurals.keys
        assertEquals(emptySet(), missingPlurals, "Missing Spanish <plurals> keys: $missingPlurals")
        assertEquals(emptySet(), extraPlurals, "Unexpected extra Spanish <plurals> keys: $extraPlurals")

        englishResources.strings.forEach { (key, englishValue) ->
            val spanishValue = spanishResources.strings.getValue(key)
            assertFalse(englishValue.isBlank(), "English string '$key' must not be blank")
            assertFalse(spanishValue.isBlank(), "Spanish string '$key' must not be blank")
            assertNoLiteralBackslashEscapes(locale = "English", key = key, value = englishValue)
            assertNoLiteralBackslashEscapes(locale = "Spanish", key = key, value = spanishValue)
            assertEquals(
                extractFormatSpecifiers(englishValue),
                extractFormatSpecifiers(spanishValue),
                "Format specifiers mismatch for string '$key' (en='$englishValue', es='$spanishValue')",
            )
        }

        englishResources.plurals.forEach { (key, englishItems) ->
            val spanishItems = spanishResources.plurals.getValue(key)
            assertEquals(englishItems.keys, spanishItems.keys, "Plural quantities mismatch for '$key'")
            englishItems.forEach { (quantity, englishValue) ->
                val spanishValue = spanishItems.getValue(quantity)
                assertFalse(englishValue.isBlank(), "English plural '$key'[$quantity] must not be blank")
                assertFalse(spanishValue.isBlank(), "Spanish plural '$key'[$quantity] must not be blank")
                assertNoLiteralBackslashEscapes(locale = "English", key = "$key[$quantity]", value = englishValue)
                assertNoLiteralBackslashEscapes(locale = "Spanish", key = "$key[$quantity]", value = spanishValue)
                assertEquals(
                    extractFormatSpecifiers(englishValue),
                    extractFormatSpecifiers(spanishValue),
                    "Format specifiers mismatch for plural '$key'[$quantity]",
                )
            }
        }
    }

    @Test
    fun spokenExerciseSetupAndAudioCuesUseTtsSafeUnits() {
        val resourcesDir = resolveComposeResourcesDirectory()
        val locales = mapOf(
            "English" to parseLocaleResources(listLocaleXmlFiles(File(resourcesDir, "values"))),
            "Spanish" to parseLocaleResources(listLocaleXmlFiles(File(resourcesDir, "values-es"))),
        )

        locales.forEach { (locale, parsed) ->
            parsed.strings
                .filterKeys { isSpokenTtsKey(it) }
                .forEach { (key, value) ->
                    assertFalse(
                        value.contains('°'),
                        "$locale TTS string '$key' must spell out degrees/grados instead of '°': $value",
                    )
                    assertFalse(
                        NUMERIC_SLASH_RATIO_REGEX.containsMatchIn(value),
                        "$locale TTS string '$key' contains a numeric slash ratio (spell out naturally for speech): $value",
                    )
                    assertFalse(
                        ABBREVIATED_METRIC_UNIT_REGEX.containsMatchIn(value),
                        "$locale TTS string '$key' uses abbreviated cm/mm units (spell out centimeters/centímetros for speech): $value",
                    )
                }
        }
    }

    private fun isSpokenTtsKey(key: String): Boolean =
        key.startsWith("audio_cue_") ||
            (key.startsWith("exercise_") && key.endsWith("_setup"))

    private fun assertNoLiteralBackslashEscapes(locale: String, key: String, value: String) {
        assertFalse(
            value.contains("\\\"") || value.contains("\\'"),
            "$locale string '$key' contains a literal backslash escape (use plain apostrophes, typographic quotes, or &quot; in Compose Multiplatform resources): $value",
        )
    }

    private fun resolveComposeResourcesDirectory(): File {
        val candidates = listOf(
            File("src/commonMain/composeResources"),
            File("composeApp/src/commonMain/composeResources"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Unable to locate composeResources directory from ${File(".").absolutePath}")
    }

    private fun listLocaleXmlFiles(localeDir: File): List<File> {
        assertTrue(localeDir.isDirectory, "Expected locale directory at ${localeDir.absolutePath}")
        return localeDir
            .listFiles { file -> file.isFile && file.extension.equals("xml", ignoreCase = true) }
            ?.sortedBy { it.name }
            .orEmpty()
    }

    private fun parseLocaleResources(xmlFiles: List<File>): ParsedLocaleResources {
        val documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val strings = linkedMapOf<String, String>()
        val stringSources = linkedMapOf<String, String>()
        val duplicateStringKeys = mutableListOf<String>()

        val plurals = linkedMapOf<String, Map<String, String>>()
        val pluralSources = linkedMapOf<String, String>()
        val duplicatePluralKeys = mutableListOf<String>()

        xmlFiles.forEach { xmlFile ->
            val document = documentBuilder.parse(xmlFile)
            document.documentElement.normalize()

            val stringNodes = document.getElementsByTagName("string")
            for (index in 0 until stringNodes.length) {
                val node = stringNodes.item(index)
                val name = node.attributes?.getNamedItem("name")?.nodeValue ?: continue
                val existingFile = stringSources[name]
                if (existingFile != null) {
                    duplicateStringKeys += "$name ($existingFile & ${xmlFile.name})"
                } else {
                    stringSources[name] = xmlFile.name
                    strings[name] = node.textContent
                }
            }

            val pluralNodes = document.getElementsByTagName("plurals")
            for (index in 0 until pluralNodes.length) {
                val pluralNode = pluralNodes.item(index)
                val name = pluralNode.attributes?.getNamedItem("name")?.nodeValue ?: continue
                val items = linkedMapOf<String, String>()
                val childNodes = pluralNode.childNodes
                for (childIndex in 0 until childNodes.length) {
                    val child = childNodes.item(childIndex)
                    if (child.nodeName == "item") {
                        val quantity = child.attributes?.getNamedItem("quantity")?.nodeValue ?: continue
                        items[quantity] = child.textContent
                    }
                }
                val existingFile = pluralSources[name]
                if (existingFile != null) {
                    duplicatePluralKeys += "$name ($existingFile & ${xmlFile.name})"
                } else {
                    pluralSources[name] = xmlFile.name
                    plurals[name] = items
                }
            }
        }

        return ParsedLocaleResources(
            strings = strings,
            plurals = plurals,
            duplicateStringKeys = duplicateStringKeys,
            duplicatePluralKeys = duplicatePluralKeys,
        )
    }

    private fun extractFormatSpecifiers(value: String): Set<String> =
        FORMAT_SPECIFIER_REGEX.findAll(value).map { it.value }.toSet()

    private data class ParsedLocaleResources(
        val strings: Map<String, String>,
        val plurals: Map<String, Map<String, String>>,
        val duplicateStringKeys: List<String>,
        val duplicatePluralKeys: List<String>,
    )

    private companion object {
        val FORMAT_SPECIFIER_REGEX = Regex("""%\d+\$[dsf]""")
        val NUMERIC_SLASH_RATIO_REGEX = Regex("""\b\d+/\d+\b""")
        val ABBREVIATED_METRIC_UNIT_REGEX = Regex("""\b\d+\s*(cm|mm)\b""", RegexOption.IGNORE_CASE)
    }
}
