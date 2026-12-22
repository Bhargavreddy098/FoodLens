package com.example.core.utilities

/**
 * Result of deterministic parsing from on-device ML Kit OCR text.
 * Every extracted numeric field includes an uncertainty flag so users manually
 * verify values before saving.
 */
data class ParsedLabelField(
    val value: Double?,
    val unit: String,
    val needsConfirmation: Boolean = true,
    val rawMatch: String? = null
)

data class ParsedNutritionLabel(
    val servingSize: String? = null,
    val energyKcal: ParsedLabelField = ParsedLabelField(null, "kcal", false),
    val totalFat: ParsedLabelField = ParsedLabelField(null, "g", false),
    val saturatedFat: ParsedLabelField = ParsedLabelField(null, "g", false),
    val carbohydrates: ParsedLabelField = ParsedLabelField(null, "g", false),
    val totalSugars: ParsedLabelField = ParsedLabelField(null, "g", false),
    val addedSugars: ParsedLabelField = ParsedLabelField(null, "g", false),
    val fiber: ParsedLabelField = ParsedLabelField(null, "g", false),
    val protein: ParsedLabelField = ParsedLabelField(null, "g", false),
    val sodiumMg: ParsedLabelField = ParsedLabelField(null, "mg", false),
    val saltG: ParsedLabelField = ParsedLabelField(null, "g", false),
    val ingredientsText: String? = null,
    val rawText: String = ""
)

object NutritionLabelParser {

    private val numberRegex = Regex("""(\d+(?:[.,]\d+)?)\s*(kcal|kj|mg|g|ml)?""", RegexOption.IGNORE_CASE)

    fun parse(rawText: String): ParsedNutritionLabel {
        if (rawText.isBlank()) return ParsedNutritionLabel(rawText = "")

        val lines = rawText
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val servingSize = findServingSize(lines)
        val ingredients = findIngredients(rawText)

        val energy = findNutrient(lines, listOf("energy", "calories", "kcal"), defaultUnit = "kcal") { value, unit ->
            if (unit.equals("kj", ignoreCase = true)) value / 4.184 else value
        }
        val fat = findNutrient(lines, listOf("total fat", "fat"), exclude = listOf("saturated", "trans"), defaultUnit = "g")
        val satFat = findNutrient(lines, listOf("saturated fat", "saturated fatty", "saturates"), defaultUnit = "g")
        val carbs = findNutrient(lines, listOf("total carbohydrate", "carbohydrates", "carbohydrate", "carbs"), defaultUnit = "g")
        val addedSugars = findNutrient(lines, listOf("added sugars", "added sugar", "includes added"), defaultUnit = "g")
        val totalSugars = findNutrient(
            lines,
            listOf("total sugars", "total sugar", "sugars", "sugar", "of which sugars"),
            exclude = listOf("added"),
            defaultUnit = "g"
        )
        val fiber = findNutrient(lines, listOf("dietary fiber", "dietary fibre", "fiber", "fibre"), defaultUnit = "g")
        val protein = findNutrient(lines, listOf("protein", "proteins"), defaultUnit = "g")
        val sodium = findNutrient(lines, listOf("sodium"), defaultUnit = "mg") { value, unit ->
            if (unit.equals("g", ignoreCase = true)) value * 1000.0 else value
        }
        val salt = findNutrient(lines, listOf("salt"), exclude = listOf("sodium"), defaultUnit = "g") { value, unit ->
            if (unit.equals("mg", ignoreCase = true)) value / 1000.0 else value
        }

        return ParsedNutritionLabel(
            servingSize = servingSize,
            energyKcal = energy,
            totalFat = fat,
            saturatedFat = satFat,
            carbohydrates = carbs,
            totalSugars = totalSugars,
            addedSugars = addedSugars,
            fiber = fiber,
            protein = protein,
            sodiumMg = sodium,
            saltG = salt,
            ingredientsText = ingredients,
            rawText = rawText
        )
    }

    private fun findServingSize(lines: List<String>): String? {
        val servingRegex = Regex("""serving\s*size[:\s]*([^\n]{1,40})""", RegexOption.IGNORE_CASE)
        for (line in lines) {
            servingRegex.find(line)?.let { return it.groupValues[1].trim() }
        }
        return null
    }

    private fun findIngredients(rawText: String): String? {
        val regex = Regex("""ingredients?\s*[:\-]\s*(.+?)(?=\n\s*(?:allergen|contains|nutrition|best before|storage|manufactured|net weight)|$)""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        return regex.find(rawText)?.groupValues?.get(1)
            ?.replace("\n", " ")
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            ?.takeIf { it.length >= 3 }
    }

    private fun findNutrient(
        lines: List<String>,
        keywords: List<String>,
        exclude: List<String> = emptyList(),
        defaultUnit: String,
        convert: (Double, String) -> Double = { v, _ -> v }
    ): ParsedLabelField {
        for (line in lines) {
            val lower = line.lowercase()
            if (exclude.any { it in lower }) continue
            val matchedKeyword = keywords.firstOrNull { it in lower } ?: continue
            val afterKeyword = lower.substringAfter(matchedKeyword, "")
            val match = numberRegex.find(afterKeyword) ?: numberRegex.find(lower) ?: continue
            val rawNumber = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: continue
            val unit = match.groupValues.getOrNull(2).orEmpty().ifBlank { defaultUnit }
            val converted = kotlin.math.round(convert(rawNumber, unit) * 100.0) / 100.0
            val explicitUnitPresent = match.groupValues.getOrNull(2).orEmpty().isNotBlank()
            return ParsedLabelField(
                value = converted,
                unit = defaultUnit,
                needsConfirmation = !explicitUnitPresent || rawNumber == 0.0 || matchedKeyword.length < 5,
                rawMatch = line
            )
        }
        return ParsedLabelField(value = null, unit = defaultUnit, needsConfirmation = false)
    }
}
