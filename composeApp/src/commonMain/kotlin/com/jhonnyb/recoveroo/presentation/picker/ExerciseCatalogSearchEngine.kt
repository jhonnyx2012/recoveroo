package com.jhonnyb.recoveroo.presentation.picker

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import kotlin.math.abs
import kotlin.math.min

internal data class ExerciseSearchMatch(
    val score: Int,
    val matchedTextField: Boolean,
)

internal object ExerciseCatalogSearchEngine {

    private const val SCORE_EXACT_TITLE = 1000
    private const val SCORE_PREFIX_TITLE = 600
    private const val SCORE_CONTAINS_TITLE = 350
    private const val SCORE_TITLE_EXACT_TOKEN = 120
    private const val SCORE_TITLE_PREFIX_TOKEN = 90
    private const val SCORE_TITLE_SUBSTRING_TOKEN = 60
    private const val SCORE_VARIANT_TOKEN = 75
    private const val SCORE_METADATA_TOKEN = 45
    private const val SCORE_TITLE_FUZZY_ONE = 35
    private const val SCORE_TITLE_FUZZY_TWO = 20
    private const val SCORE_VARIANT_FUZZY = 25
    private const val SCORE_METADATA_FUZZY = 15

    fun normalize(raw: String): String {
        val trimmed = raw.trim().lowercase()
        if (trimmed.isEmpty()) return ""
        val builder = StringBuilder(trimmed.length)
        var lastWasSpace = true
        for (ch in trimmed) {
            if (ch == '\'' || ch == '\u2019') continue
            val mapped = when (ch) {
                'á', 'à', 'ä', 'â' -> 'a'
                'é', 'è', 'ë', 'ê' -> 'e'
                'í', 'ì', 'ï', 'î' -> 'i'
                'ó', 'ò', 'ö', 'ô' -> 'o'
                'ú', 'ù', 'ü', 'û' -> 'u'
                'ñ' -> 'n'
                else -> ch
            }
            if (mapped.isLetterOrDigit()) {
                builder.append(mapped)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                builder.append(' ')
                lastWasSpace = true
            }
        }
        return builder.toString().trim()
    }

    fun tokenize(normalized: String): List<String> =
        if (normalized.isEmpty()) emptyList() else normalized.split(' ').filter { it.isNotEmpty() }

    fun evaluate(
        exercise: Exercise,
        localizedTitle: String,
        localizedVariantLabel: String,
        normalizedQuery: String,
        queryTokens: List<String>,
    ): ExerciseSearchMatch? {
        if (queryTokens.isEmpty()) return ExerciseSearchMatch(score = 0, matchedTextField = false)

        val titleStrings = buildList {
            val normLocalized = normalize(localizedTitle)
            if (normLocalized.isNotEmpty()) add(normLocalized)
            val normCanonical = normalize(exercise.name)
            if (normCanonical.isNotEmpty() && normCanonical != normLocalized) add(normCanonical)
        }
        val titleTokens = titleStrings.flatMap(::tokenize)

        val variantStrings = buildList {
            val normLocalizedVar = normalize(localizedVariantLabel)
            if (normLocalizedVar.isNotEmpty()) add(normLocalizedVar)
            val normRawVar = normalize(exercise.variantLabel.orEmpty())
            if (normRawVar.isNotEmpty() && normRawVar != normLocalizedVar) add(normRawVar)
        }
        val variantTokens = variantStrings.flatMap(::tokenize)

        val metadataTokens = buildMetadataTokens(exercise)

        var totalScore = 0
        var matchedTextField = false

        for (title in titleStrings) {
            when {
                title == normalizedQuery -> {
                    totalScore += SCORE_EXACT_TITLE
                    matchedTextField = true
                }

                title.startsWith(normalizedQuery) -> {
                    totalScore += SCORE_PREFIX_TITLE
                    matchedTextField = true
                }

                title.contains(normalizedQuery) -> {
                    totalScore += SCORE_CONTAINS_TITLE
                    matchedTextField = true
                }
            }
        }

        for (token in queryTokens) {
            val titleScore = scoreTokenAgainstField(
                queryToken = token,
                fieldTokens = titleTokens,
                exactScore = SCORE_TITLE_EXACT_TOKEN,
                prefixScore = SCORE_TITLE_PREFIX_TOKEN,
                substringScore = SCORE_TITLE_SUBSTRING_TOKEN,
                fuzzyOneScore = SCORE_TITLE_FUZZY_ONE,
                fuzzyTwoScore = SCORE_TITLE_FUZZY_TWO,
            )
            val variantScore = scoreTokenAgainstField(
                queryToken = token,
                fieldTokens = variantTokens,
                exactScore = SCORE_VARIANT_TOKEN,
                prefixScore = SCORE_VARIANT_TOKEN - 10,
                substringScore = SCORE_VARIANT_TOKEN - 20,
                fuzzyOneScore = SCORE_VARIANT_FUZZY,
                fuzzyTwoScore = SCORE_VARIANT_FUZZY - 8,
            )
            val metadataScore = scoreTokenAgainstField(
                queryToken = token,
                fieldTokens = metadataTokens,
                exactScore = SCORE_METADATA_TOKEN,
                prefixScore = SCORE_METADATA_TOKEN - 8,
                substringScore = 0,
                fuzzyOneScore = SCORE_METADATA_FUZZY,
                fuzzyTwoScore = SCORE_METADATA_FUZZY - 5,
            )

            val bestTokenScore = maxOf(titleScore, variantScore, metadataScore)
            if (bestTokenScore <= 0) return null
            if (titleScore > 0 || variantScore > 0) {
                matchedTextField = true
            }
            totalScore += bestTokenScore
        }

        return ExerciseSearchMatch(
            score = totalScore,
            matchedTextField = matchedTextField,
        )
    }

    private fun scoreTokenAgainstField(
        queryToken: String,
        fieldTokens: List<String>,
        exactScore: Int,
        prefixScore: Int,
        substringScore: Int,
        fuzzyOneScore: Int,
        fuzzyTwoScore: Int,
    ): Int {
        if (fieldTokens.isEmpty()) return 0
        var best = 0
        val maxFuzzyDistance = when {
            queryToken.length >= 7 -> 2
            queryToken.length >= 4 -> 1
            else -> 0
        }
        for (candidate in fieldTokens) {
            if (candidate == queryToken) return exactScore
            if (candidate.startsWith(queryToken)) {
                best = maxOf(best, prefixScore)
                continue
            }
            if (substringScore > 0 && queryToken.length >= 3 && candidate.contains(queryToken)) {
                best = maxOf(best, substringScore)
                continue
            }
            if (maxFuzzyDistance > 0 && candidate.length >= 4 && abs(candidate.length - queryToken.length) <= maxFuzzyDistance) {
                val dist = damerauLevenshteinDistance(queryToken, candidate, maxFuzzyDistance)
                if (dist == 1) {
                    best = maxOf(best, fuzzyOneScore)
                } else if (dist == 2 && maxFuzzyDistance >= 2) {
                    best = maxOf(best, fuzzyTwoScore)
                }
            }
        }
        return best
    }

    internal fun damerauLevenshteinDistance(
        source: String,
        target: String,
        maxDistance: Int,
    ): Int {
        val m = source.length
        val n = target.length
        if (abs(m - n) > maxDistance) return maxDistance + 1
        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            var rowMin = Int.MAX_VALUE
            for (j in 1..n) {
                val cost = if (source[i - 1] == target[j - 1]) 0 else 1
                var value = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost,
                )
                if (
                    i > 1 && j > 1 &&
                    source[i - 1] == target[j - 2] &&
                    source[i - 2] == target[j - 1]
                ) {
                    value = min(value, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = value
                if (value < rowMin) rowMin = value
            }
            if (rowMin > maxDistance) return maxDistance + 1
        }
        return dp[m][n]
    }

    private fun buildMetadataTokens(exercise: Exercise): List<String> = buildList {
        addAll(tokenize(exercise.bodyArea.searchableKeywords()))
        if (exercise.requiredEquipment.isEmpty()) {
            addAll(tokenize("bodyweight none sin equipo"))
        } else {
            for (equipment in exercise.requiredEquipment) {
                addAll(tokenize(equipment.searchableKeywords()))
            }
        }
    }

    private fun BodyArea.searchableKeywords(): String = when (this) {
        BodyArea.LOWER_BACK ->
            "lower back lumbar spine sciatica sciatic espalda baja lumbar columna ciatica"

        BodyArea.HIPS_GLUTES ->
            "hip hips glute glutes butt piriformis flexor pelvis pelvic cadera caderas gluteo gluteos piriforme pelvis"

        BodyArea.KNEES ->
            "knee knees quad quads patella hamstring hamstrings thigh rodilla rodillas cuadriceps rotula isquiotibiales muslo"

        BodyArea.CALVES_ANKLES ->
            "calf calves ankle ankles heel achilles soleus plantar foot arch shin pantorrilla pantorrillas gemelo gemelos tobillo tobillos talon aquiles soleo plantar pie"

        BodyArea.CORE ->
            "core abs abdomen abdominal trunk stability plank centro tronco estabilidad plancha"

        BodyArea.UPPER_BACK_SHOULDERS ->
            "upper back shoulder shoulders thoracic scapula rotator cuff posture chest espalda alta hombro hombros toracica escapula omoplato manguito rotador postura"

        BodyArea.NECK ->
            "neck cervical trapezius trap scalene head cuello cervical trapecio escaleno cabeza"

        BodyArea.ELBOW_WRIST_HAND ->
            "elbow wrist hand forearm grip carpal tennis golfers codo muneca mano antebrazo agarre carpiano tenista"
    }

    private fun ExerciseEquipment.searchableKeywords(): String = when (this) {
        ExerciseEquipment.FLOOR_MAT -> "mat floor colchoneta tapete piso suelo"
        ExerciseEquipment.CHAIR_OR_BENCH -> "chair bench seated silla banco sentado"
        ExerciseEquipment.WALL -> "wall pared muro"
        ExerciseEquipment.MOBILITY_BALL -> "ball lacrosse massage pelota bola masaje"
        ExerciseEquipment.DUMBBELLS -> "dumbbell dumbbells weight weights mancuerna mancuernas peso pesas"
        ExerciseEquipment.RESISTANCE_BAND -> "band resistance loop mini banda elastica liga resistencia"
        ExerciseEquipment.FOAM_ROLLER -> "roller foam rodillo espuma"
        ExerciseEquipment.TOWEL_OR_STRAP -> "towel strap belt toalla cinta correa"
        ExerciseEquipment.STEP_OR_STAIRS -> "step stairs box escalon escalera grada"
        ExerciseEquipment.DOWEL_OR_CANE -> "dowel cane stick broomstick baston palo"
    }
}
