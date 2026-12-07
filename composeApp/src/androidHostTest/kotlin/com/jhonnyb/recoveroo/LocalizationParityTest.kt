package com.jhonnyb.recoveroo

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocalizationParityTest {

    @Test
    fun spanishStringsMatchEnglishKeysAndFormatSpecifiers() {
        val resourcesDir = resolveComposeResourcesDirectory()
        val englishFile = File(resourcesDir, "values/strings.xml")
        val spanishFile = File(resourcesDir, "values-es/strings.xml")

        assertTrue(englishFile.isFile, "Expected English strings.xml at ${englishFile.absolutePath}")
        assertTrue(spanishFile.isFile, "Expected Spanish strings.xml at ${spanishFile.absolutePath}")

        val englishResources = parseStringResources(englishFile)
        val spanishResources = parseStringResources(spanishFile)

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
            assertFalse(
                englishValue.contains("\\\"") || englishValue.contains("\\'"),
                "English string '$key' contains a literal backslash escape (use typographic quotes or &quot; in Compose Multiplatform resources): $englishValue",
            )
            assertFalse(
                spanishValue.contains("\\\"") || spanishValue.contains("\\'"),
                "Spanish string '$key' contains a literal backslash escape (use typographic quotes or &quot; in Compose Multiplatform resources): $spanishValue",
            )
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
                assertFalse(spanishValue.isBlank(), "Spanish plural '$key'[$quantity] must not be blank")
                assertEquals(
                    extractFormatSpecifiers(englishValue),
                    extractFormatSpecifiers(spanishValue),
                    "Format specifiers mismatch for plural '$key'[$quantity]",
                )
            }
        }
    }

    private fun resolveComposeResourcesDirectory(): File {
        val candidates = listOf(
            File("src/commonMain/composeResources"),
            File("composeApp/src/commonMain/composeResources"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Unable to locate composeResources directory from ${File(".").absolutePath}")
    }

    private fun parseStringResources(xmlFile: File): ParsedStringResources {
        val document = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(xmlFile)
        document.documentElement.normalize()

        val strings = linkedMapOf<String, String>()
        val stringNodes = document.getElementsByTagName("string")
        for (index in 0 until stringNodes.length) {
            val node = stringNodes.item(index)
            val name = node.attributes?.getNamedItem("name")?.nodeValue ?: continue
            strings[name] = node.textContent
        }

        val plurals = linkedMapOf<String, Map<String, String>>()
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
            plurals[name] = items
        }

        return ParsedStringResources(strings = strings, plurals = plurals)
    }

    private fun extractFormatSpecifiers(value: String): Set<String> =
        FORMAT_SPECIFIER_REGEX.findAll(value).map { it.value }.toSet()

    private data class ParsedStringResources(
        val strings: Map<String, String>,
        val plurals: Map<String, Map<String, String>>,
    )

    private companion object {
        val FORMAT_SPECIFIER_REGEX = Regex("""%\d+\$[dsf]""")
    }
}
