package com.example.domain.nutrition

import com.example.domain.model.AlternativeSuggestion
import com.example.domain.model.ComparisonMetric
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutrientFacts
import com.example.domain.model.NutrientLevel
import com.example.domain.model.NutrientRowAnalysis
import com.example.domain.model.NutritionAssessment
import com.example.domain.model.NutritionBasis
import com.example.domain.model.ProductComparisonResult
import com.example.domain.model.UserDietaryPreferences
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

/**
 * Deterministic nutrition analysis engine that runs completely independently of AI.
 *
 * Reference standard for Low / Medium / High nutrient traffic-light thresholds:
 * UK Food Standards Agency (FSA) Front-of-Pack Nutrition Labelling Guide (2016),
 * applied strictly per 100g (solid foods) or per 100ml (beverages).
 *
 * Rules:
 * - Never invents missing values or replaces nulls with zero.
 * - Keeps nutritional quality (Nutri-Score), processing (NOVA), and allergens separate.
 * - Never confuses sodium (mg) with salt (g) or total sugars with added sugars.
 */
object NutritionAnalysisEngine {

    const val SALT_TO_SODIUM_MG = 400.0 // 1 g salt ≈ 400 mg sodium (0.4 g sodium)
    const val SODIUM_MG_TO_SALT_G = 1.0 / 400.0

    fun saltGramsToSodiumMg(saltGrams: Double): Double =
        round(saltGrams * SALT_TO_SODIUM_MG * 10.0) / 10.0

    fun sodiumMgToSaltGrams(sodiumMg: Double): Double =
        round(sodiumMg * SODIUM_MG_TO_SALT_G * 1000.0) / 1000.0

    fun kjToKcal(kj: Double): Double =
        round((kj / 4.184) * 10.0) / 10.0

    /**
     * Classifies nutrient levels per 100g (solids) or 100ml (beverages) using UK FSA thresholds.
     */
    fun classifyFat(valueG: Double?, isBeverage: Boolean): NutrientLevel? {
        val v = valueG ?: return null
        return if (isBeverage) {
            when {
                v <= 1.5 -> NutrientLevel.LOW
                v <= 8.75 -> NutrientLevel.MEDIUM
                else -> NutrientLevel.HIGH
            }
        } else {
            when {
                v <= 3.0 -> NutrientLevel.LOW
                v <= 17.5 -> NutrientLevel.MEDIUM
                else -> NutrientLevel.HIGH
            }
        }
    }

    fun classifySaturatedFat(valueG: Double?, isBeverage: Boolean): NutrientLevel? {
        val v = valueG ?: return null
        return if (isBeverage) {
            when {
                v <= 0.75 -> NutrientLevel.LOW
                v <= 2.5 -> NutrientLevel.MEDIUM
                else -> NutrientLevel.HIGH
            }
        } else {
            when {
                v <= 1.5 -> NutrientLevel.LOW
                v <= 5.0 -> NutrientLevel.MEDIUM
                else -> NutrientLevel.HIGH
            }
        }
    }

    fun classifySugars(valueG: Double?, isBeverage: Boolean): NutrientLevel? {
        val v = valueG ?: return null
        return if (isBeverage) {
            when {
                v <= 2.5 -> NutrientLevel.LOW
                v <= 11.25 -> NutrientLevel.MEDIUM
                else -> NutrientLevel.HIGH
            }
        } else {
            when {
                v <= 5.0 -> NutrientLevel.LOW
                v <= 22.5 -> NutrientLevel.MEDIUM
                else -> NutrientLevel.HIGH
            }
        }
    }

    fun classifySalt(saltG: Double?, isBeverage: Boolean): NutrientLevel? {
        val v = saltG ?: return null
        return if (isBeverage) {
            when {
                v <= 0.15 -> NutrientLevel.LOW
                v <= 0.75 -> NutrientLevel.MEDIUM
                else -> NutrientLevel.HIGH
            }
        } else {
            when {
                v <= 0.3 -> NutrientLevel.LOW
                v <= 1.5 -> NutrientLevel.MEDIUM
                else -> NutrientLevel.HIGH
            }
        }
    }

    fun classifySodiumFromSaltThreshold(sodiumMg: Double?, isBeverage: Boolean): NutrientLevel? {
        val mg = sodiumMg ?: return null
        return classifySalt(sodiumMgToSaltGrams(mg), isBeverage)
    }

    fun classifyFiber(fiberG: Double?): NutrientLevel? {
        val v = fiberG ?: return null
        return when {
            v >= 6.0 -> NutrientLevel.HIGH
            v >= 3.0 -> NutrientLevel.MEDIUM
            else -> NutrientLevel.LOW
        }
    }

    fun classifyProtein(proteinG: Double?): NutrientLevel? {
        val v = proteinG ?: return null
        return when {
            v >= 12.0 -> NutrientLevel.HIGH
            v >= 6.0 -> NutrientLevel.MEDIUM
            else -> NutrientLevel.LOW
        }
    }

    fun scaleFacts(basePer100: NutrientFacts, multiplier: Double): NutrientFacts = NutrientFacts(
        energyKcal = basePer100.energyKcal?.let { roundTo(it * multiplier, 1) },
        totalFatG = basePer100.totalFatG?.let { roundTo(it * multiplier, 2) },
        saturatedFatG = basePer100.saturatedFatG?.let { roundTo(it * multiplier, 2) },
        carbohydratesG = basePer100.carbohydratesG?.let { roundTo(it * multiplier, 2) },
        totalSugarsG = basePer100.totalSugarsG?.let { roundTo(it * multiplier, 2) },
        addedSugarsG = basePer100.addedSugarsG?.let { roundTo(it * multiplier, 2) },
        fiberG = basePer100.fiberG?.let { roundTo(it * multiplier, 2) },
        proteinG = basePer100.proteinG?.let { roundTo(it * multiplier, 2) },
        sodiumMg = basePer100.sodiumMg?.let { roundTo(it * multiplier, 1) },
        saltG = basePer100.saltG?.let { roundTo(it * multiplier, 3) }
    )

    fun resolveFactsForBasis(product: FoodProduct, basis: NutritionBasis): Pair<NutrientFacts?, Boolean> {
        return when (basis) {
            NutritionBasis.PER_100G_OR_ML -> product.nutritionPer100 to false
            NutritionBasis.PER_SERVING -> {
                if (product.nutritionPerServing != null) {
                    product.nutritionPerServing to false
                } else {
                    val qty = product.servingSizeValue
                    val unit = product.servingSizeUnit?.lowercase(Locale.ROOT)
                    if (qty != null && qty > 0 && isCompatibleUnit(unit, product.isBeverage)) {
                        scaleFacts(product.nutritionPer100, qty / 100.0) to true
                    } else {
                        null to false
                    }
                }
            }
            NutritionBasis.ENTIRE_PACKAGE -> {
                val qty = product.packageSizeValue
                val unit = product.packageSizeUnit?.lowercase(Locale.ROOT)
                if (qty != null && qty > 0 && isCompatibleUnit(unit, product.isBeverage)) {
                    scaleFacts(product.nutritionPer100, qty / 100.0) to true
                } else {
                    null to false
                }
            }
        }
    }

    fun isCompatibleUnit(unit: String?, isBeverage: Boolean): Boolean {
        if (unit.isNullOrBlank()) return false
        return if (isBeverage) {
            unit == "ml" || unit == "l" || unit == "g"
        } else {
            unit == "g" || unit == "kg" || unit == "ml"
        }
    }

    fun analyze(
        product: FoodProduct,
        basis: NutritionBasis = NutritionBasis.PER_100G_OR_ML,
        preferences: UserDietaryPreferences = UserDietaryPreferences()
    ): NutritionAssessment {
        val (selectedFacts, isCalculated) = resolveFactsForBasis(product, basis)
        val per100 = product.nutritionPer100
        val showTrafficLight = basis == NutritionBasis.PER_100G_OR_ML

        val sodiumDisplayValue = selectedFacts?.sodiumMg
        val saltDisplayValue = selectedFacts?.saltG

        val rows = buildList {
            selectedFacts?.let { f ->
                add(
                    NutrientRowAnalysis(
                        key = "energy",
                        label = "Energy",
                        value = f.energyKcal,
                        unit = "kcal",
                        progressFraction = f.energyKcal?.let { (it / 600.0).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
                add(
                    NutrientRowAnalysis(
                        key = "fat",
                        label = "Total fat",
                        value = f.totalFatG,
                        unit = "g",
                        level = if (showTrafficLight) classifyFat(per100.totalFatG, product.isBeverage) else null,
                        referenceNote = if (showTrafficLight) "UK FSA ${product.baseUnitLabel} reference" else null,
                        progressFraction = f.totalFatG?.let { (it / 30.0).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
                add(
                    NutrientRowAnalysis(
                        key = "sat_fat",
                        label = "Saturated fat",
                        value = f.saturatedFatG,
                        unit = "g",
                        level = if (showTrafficLight) classifySaturatedFat(per100.saturatedFatG, product.isBeverage) else null,
                        referenceNote = if (showTrafficLight) "UK FSA ${product.baseUnitLabel} reference" else null,
                        progressFraction = f.saturatedFatG?.let { (it / 10.0).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
                add(
                    NutrientRowAnalysis(
                        key = "carbs",
                        label = "Carbohydrates",
                        value = f.carbohydratesG,
                        unit = "g",
                        progressFraction = f.carbohydratesG?.let { (it / 80.0).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
                add(
                    NutrientRowAnalysis(
                        key = "sugars",
                        label = "Total sugars",
                        value = f.totalSugarsG,
                        unit = "g",
                        level = if (showTrafficLight) classifySugars(per100.totalSugarsG, product.isBeverage) else null,
                        referenceNote = if (showTrafficLight) "UK FSA ${product.baseUnitLabel} reference" else null,
                        progressFraction = f.totalSugarsG?.let { (it / 30.0).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
                if (f.addedSugarsG != null) {
                    add(
                        NutrientRowAnalysis(
                            key = "added_sugars",
                            label = "Added sugars",
                            value = f.addedSugarsG,
                            unit = "g",
                            referenceNote = "Explicitly declared by source",
                            progressFraction = (f.addedSugarsG / 25.0).toFloat().coerceIn(0f, 1f),
                            calculatedFromSource = isCalculated
                        )
                    )
                }
                add(
                    NutrientRowAnalysis(
                        key = "fiber",
                        label = "Dietary fiber",
                        value = f.fiberG,
                        unit = "g",
                        level = if (showTrafficLight) classifyFiber(per100.fiberG) else null,
                        progressFraction = f.fiberG?.let { (it / 10.0).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
                add(
                    NutrientRowAnalysis(
                        key = "protein",
                        label = "Protein",
                        value = f.proteinG,
                        unit = "g",
                        level = if (showTrafficLight) classifyProtein(per100.proteinG) else null,
                        progressFraction = f.proteinG?.let { (it / 25.0).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
                add(
                    NutrientRowAnalysis(
                        key = "sodium",
                        label = "Sodium",
                        value = sodiumDisplayValue,
                        unit = "mg",
                        level = if (showTrafficLight) classifySodiumFromSaltThreshold(per100.sodiumMg, product.isBeverage) else null,
                        referenceNote = "Distinct from salt (1g salt ≈ 400mg sodium)",
                        progressFraction = sodiumDisplayValue?.let { (it / 1000.0).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
                add(
                    NutrientRowAnalysis(
                        key = "salt",
                        label = "Salt",
                        value = saltDisplayValue,
                        unit = "g",
                        level = if (showTrafficLight) classifySalt(per100.saltG, product.isBeverage) else null,
                        referenceNote = if (showTrafficLight) "UK FSA ${product.baseUnitLabel} reference" else null,
                        progressFraction = saltDisplayValue?.let { (it / 2.5).toFloat().coerceIn(0f, 1f) },
                        calculatedFromSource = isCalculated
                    )
                )
            }
        }

        val strengths = mutableListOf<String>()
        val concerns = mutableListOf<String>()

        classifySugars(per100.totalSugarsG, product.isBeverage)?.let {
            if (it == NutrientLevel.LOW) strengths.add("Low in total sugars (${formatNum(per100.totalSugarsG)}g per ${product.baseUnitLabel})")
            if (it == NutrientLevel.HIGH) concerns.add("High in total sugars (${formatNum(per100.totalSugarsG)}g per ${product.baseUnitLabel})")
        }
        classifySaturatedFat(per100.saturatedFatG, product.isBeverage)?.let {
            if (it == NutrientLevel.LOW) strengths.add("Low in saturated fat (${formatNum(per100.saturatedFatG)}g per ${product.baseUnitLabel})")
            if (it == NutrientLevel.HIGH) concerns.add("High in saturated fat (${formatNum(per100.saturatedFatG)}g per ${product.baseUnitLabel})")
        }
        val saltLevel = classifySalt(per100.saltG, product.isBeverage)
            ?: classifySodiumFromSaltThreshold(per100.sodiumMg, product.isBeverage)
        saltLevel?.let {
            if (it == NutrientLevel.LOW) strengths.add("Low in salt/sodium per ${product.baseUnitLabel}")
            if (it == NutrientLevel.HIGH) concerns.add("High in salt/sodium per ${product.baseUnitLabel}")
        }
        per100.fiberG?.let {
            if (it >= 6.0) strengths.add("High in dietary fiber (${formatNum(it)}g per ${product.baseUnitLabel})")
            else if (it >= 3.0) strengths.add("Source of dietary fiber (${formatNum(it)}g per ${product.baseUnitLabel})")
        }
        per100.proteinG?.let {
            if (it >= 12.0) strengths.add("Good source of protein (${formatNum(it)}g per ${product.baseUnitLabel})")
        }

        val missingFields = mutableListOf<String>()
        if (per100.energyKcal == null) missingFields.add("energy")
        if (per100.totalSugarsG == null) missingFields.add("total sugars")
        if (per100.saturatedFatG == null) missingFields.add("saturated fat")
        if (per100.sodiumMg == null && per100.saltG == null) missingFields.add("sodium/salt")
        if (per100.fiberG == null) missingFields.add("fiber")
        if (per100.proteinG == null) missingFields.add("protein")

        val dataCompletenessNote = if (missingFields.isNotEmpty()) {
            "Not reported by source: ${missingFields.joinToString(", ")}. Missing values are never replaced with zero."
        } else null

        val importantIngredients = product.ingredientsList.take(3).ifEmpty {
            product.ingredientsText
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?.take(3)
                ?: emptyList()
        }

        val servingConsideration = product.servingSizeText?.takeIf { it.isNotBlank() }?.let {
            "Listed serving size is $it. Actual intake depends on how much you consume."
        }

        val summary = buildString {
            if (product.nutriScoreGrade.name != "UNKNOWN") {
                append("${product.name} carries a published Nutri-Score ${product.nutriScoreGrade.name} (${product.nutriScoreGrade.description.lowercase(Locale.ROOT)}). ")
            } else {
                append("A published Nutri-Score grade is not currently available for ${product.name}. ")
            }
            when {
                strengths.isNotEmpty() && concerns.isNotEmpty() -> {
                    append("Notable strength: ${strengths.first().lowercase(Locale.ROOT)}. Main consideration: ${concerns.first().lowercase(Locale.ROOT)}.")
                }
                strengths.isNotEmpty() -> {
                    append("Notable strength: ${strengths.first().lowercase(Locale.ROOT)}.")
                }
                concerns.isNotEmpty() -> {
                    append("Main consideration: ${concerns.first().lowercase(Locale.ROOT)}.")
                }
                else -> append("Review the available nutrition facts and ingredients below for details.")
            }
        }

        val allergenConflicts = findAllergenConflicts(product, preferences.allergens)
        val (prefMatches, prefConflicts) = evaluatePreferences(product, preferences)

        val novaExplanation = when (product.novaGroup) {
            1 -> "Group 1 — Unprocessed or minimally processed foods such as fresh fruit, oats, milk, or plain rice."
            2 -> "Group 2 — Processed culinary ingredients such as oils, butter, sugar, or salt used in home cooking."
            3 -> "Group 3 — Processed foods made by combining Group 1 foods with salt, sugar, or oil (e.g., simple canned foods or cheese)."
            4 -> "Group 4 — Ultra-processed foods formulated with industrial ingredients, flavorings, emulsifiers, or colorants."
            else -> null
        }

        return NutritionAssessment(
            summary = summary,
            strengths = strengths,
            concerns = concerns,
            importantIngredients = importantIngredients,
            servingConsideration = servingConsideration,
            methodologyNote = "Nutri-Score is displayed verbatim from ${product.source.displayName}. Low/Medium/High indicators follow UK FSA front-of-pack thresholds (${if (product.isBeverage) "beverage per 100ml" else "solid food per 100g"}).",
            dataCompletenessNote = dataCompletenessNote,
            allergenConflicts = allergenConflicts,
            preferenceMatches = prefMatches,
            preferenceConflicts = prefConflicts,
            novaExplanation = novaExplanation,
            nutrientRows = rows
        )
    }

    fun findAllergenConflicts(product: FoodProduct, userAllergens: Set<String>): List<String> {
        if (userAllergens.isEmpty()) return emptyList()
        val combinedDeclared = (product.allergens + product.traces + listOfNotNull(product.ingredientsText))
            .joinToString(" ")
            .lowercase(Locale.ROOT)
        return userAllergens.filter { allergen ->
            val token = allergen.lowercase(Locale.ROOT).trim()
            token.isNotBlank() && combinedDeclared.contains(token)
        }.sorted()
    }

    private fun evaluatePreferences(
        product: FoodProduct,
        preferences: UserDietaryPreferences
    ): Pair<List<String>, List<String>> {
        val matches = mutableListOf<String>()
        val conflicts = mutableListOf<String>()
        val labelBlob = (product.labels + product.categories + product.allergens).joinToString(" ").lowercase(Locale.ROOT)
        val per100 = product.nutritionPer100

        preferences.dietaryPreferences.forEach { pref ->
            when (pref.lowercase(Locale.ROOT)) {
                "vegan" -> {
                    when {
                        labelBlob.contains("vegan") -> matches.add("Labeled vegan by source")
                        labelBlob.contains("milk") || labelBlob.contains("egg") -> conflicts.add("May contain animal-derived ingredients (verify label)")
                    }
                }
                "vegetarian" -> {
                    if (labelBlob.contains("vegetarian") || labelBlob.contains("vegan")) {
                        matches.add("Labeled vegetarian by source")
                    }
                }
                "gluten_avoidance" -> {
                    when {
                        labelBlob.contains("gluten-free") || labelBlob.contains("gluten free") -> matches.add("Source lists gluten-free label (confirm package)")
                        labelBlob.contains("wheat") || labelBlob.contains("barley") || labelBlob.contains("gluten") -> conflicts.add("Contains gluten/wheat reference")
                    }
                }
                "dairy_avoidance" -> {
                    if (labelBlob.contains("milk") || labelBlob.contains("dairy") || labelBlob.contains("lactose")) {
                        conflicts.add("Contains milk/dairy reference")
                    }
                }
            }
        }

        preferences.nutritionGoals.forEach { goal ->
            when (goal.lowercase(Locale.ROOT)) {
                "reduce_sugar" -> {
                    when (classifySugars(per100.totalSugarsG, product.isBeverage)) {
                        NutrientLevel.LOW -> matches.add("Aligns with lower sugar goal")
                        NutrientLevel.HIGH -> conflicts.add("High total sugar relative to goal")
                        else -> Unit
                    }
                }
                "reduce_sodium" -> {
                    val lvl = classifySalt(per100.saltG, product.isBeverage)
                        ?: classifySodiumFromSaltThreshold(per100.sodiumMg, product.isBeverage)
                    when (lvl) {
                        NutrientLevel.LOW -> matches.add("Aligns with lower sodium goal")
                        NutrientLevel.HIGH -> conflicts.add("High salt/sodium relative to goal")
                        else -> Unit
                    }
                }
                "higher_protein" -> {
                    if ((per100.proteinG ?: 0.0) >= 10.0) matches.add("Contains ${formatNum(per100.proteinG)}g protein per ${product.baseUnitLabel}")
                }
                "higher_fiber" -> {
                    if ((per100.fiberG ?: 0.0) >= 6.0) matches.add("High in dietary fiber (${formatNum(per100.fiberG)}g per ${product.baseUnitLabel})")
                }
            }
        }
        return matches to conflicts
    }

    /**
     * Ranks real comparable products from the same category using verified fields only.
     * Never fabricates products or deltas.
     */
    fun rankAlternatives(
        target: FoodProduct,
        candidates: List<FoodProduct>,
        matchedCategory: String
    ): List<AlternativeSuggestion> {
        val base = target.nutritionPer100
        return candidates
            .filter { it.barcode != target.barcode && it.name.isNotBlank() }
            .distinctBy { it.barcode }
            .mapNotNull { candidate ->
                val c = candidate.nutritionPer100
                val reasons = mutableListOf<String>()

                if (candidate.nutriScoreGrade.sortOrder < target.nutriScoreGrade.sortOrder) {
                    reasons.add("Higher Nutri-Score (${candidate.nutriScoreGrade.name} vs ${target.nutriScoreGrade.name})")
                }
                if (c.totalSugarsG != null && base.totalSugarsG != null && base.totalSugarsG - c.totalSugarsG >= 1.0) {
                    reasons.add("Contains ${formatNum(base.totalSugarsG - c.totalSugarsG)}g less sugar per ${target.baseUnitLabel}")
                }
                if (c.saturatedFatG != null && base.saturatedFatG != null && base.saturatedFatG - c.saturatedFatG >= 0.5) {
                    reasons.add("Contains ${formatNum(base.saturatedFatG - c.saturatedFatG)}g less saturated fat per ${target.baseUnitLabel}")
                }
                if (c.sodiumMg != null && base.sodiumMg != null && base.sodiumMg - c.sodiumMg >= 40.0) {
                    reasons.add("Contains ${formatNum(base.sodiumMg - c.sodiumMg)}mg less sodium per ${target.baseUnitLabel}")
                }
                if (c.fiberG != null && base.fiberG != null && c.fiberG - base.fiberG >= 1.0) {
                    reasons.add("Contains ${formatNum(c.fiberG - base.fiberG)}g more fiber per ${target.baseUnitLabel}")
                }
                if (c.proteinG != null && base.proteinG != null && c.proteinG - base.proteinG >= 2.0) {
                    reasons.add("Contains ${formatNum(c.proteinG - base.proteinG)}g more protein per ${target.baseUnitLabel}")
                }

                if (reasons.isEmpty()) return@mapNotNull null

                AlternativeSuggestion(
                    product = candidate,
                    reasons = reasons.take(3),
                    categoryMatched = matchedCategory
                )
            }
            .sortedWith(
                compareBy<AlternativeSuggestion> { it.product.nutriScoreGrade.sortOrder }
                    .thenByDescending { it.reasons.size }
                    .thenBy { it.product.nutritionPer100.totalSugarsG ?: Double.MAX_VALUE }
            )
            .take(10)
    }

    fun compare(left: FoodProduct, right: FoodProduct): ProductComparisonResult {
        val comparable = left.isBeverage == right.isBeverage
        val basisLabel = if (left.isBeverage && right.isBeverage) "Per 100ml" else "Per 100g"
        val l = left.nutritionPer100
        val r = right.nutritionPer100

        val metrics = listOf(
            ComparisonMetric("Energy", "kcal", l.energyKcal, r.energyKcal, lowerIsBetter = true),
            ComparisonMetric("Total sugars", "g", l.totalSugarsG, r.totalSugarsG, lowerIsBetter = true),
            ComparisonMetric("Saturated fat", "g", l.saturatedFatG, r.saturatedFatG, lowerIsBetter = true),
            ComparisonMetric("Sodium", "mg", l.sodiumMg, r.sodiumMg, lowerIsBetter = true),
            ComparisonMetric("Protein", "g", l.proteinG, r.proteinG, lowerIsBetter = false),
            ComparisonMetric("Dietary fiber", "g", l.fiberG, r.fiberG, lowerIsBetter = false),
            ComparisonMetric("Total fat", "g", l.totalFatG, r.totalFatG, lowerIsBetter = null)
        )

        val tradeoffs = mutableListOf<String>()
        if (!comparable) {
            tradeoffs.add("One item is a beverage and the other is a solid food — direct comparison may not be meaningful.")
        } else {
            if (l.totalSugarsG != null && r.totalSugarsG != null && abs(l.totalSugarsG - r.totalSugarsG) >= 1.0) {
                val lower = if (l.totalSugarsG < r.totalSugarsG) left.name else right.name
                tradeoffs.add("$lower has ${formatNum(abs(l.totalSugarsG - r.totalSugarsG))}g less sugar ($basisLabel).")
            }
            if (l.proteinG != null && r.proteinG != null && abs(l.proteinG - r.proteinG) >= 1.5) {
                val higher = if (l.proteinG > r.proteinG) left.name else right.name
                tradeoffs.add("$higher provides ${formatNum(abs(l.proteinG - r.proteinG))}g more protein ($basisLabel).")
            }
            if (l.sodiumMg != null && r.sodiumMg != null && abs(l.sodiumMg - r.sodiumMg) >= 50.0) {
                val lower = if (l.sodiumMg < r.sodiumMg) left.name else right.name
                tradeoffs.add("$lower has ${formatNum(abs(l.sodiumMg - r.sodiumMg))}mg less sodium ($basisLabel).")
            }
            if (l.fiberG != null && r.fiberG != null && abs(l.fiberG - r.fiberG) >= 1.0) {
                val higher = if (l.fiberG > r.fiberG) left.name else right.name
                tradeoffs.add("$higher provides ${formatNum(abs(l.fiberG - r.fiberG))}g more fiber ($basisLabel).")
            }
            if (tradeoffs.isEmpty()) {
                tradeoffs.add("Available nutrition values are similar or incomplete for one or both products.")
            }
        }

        return ProductComparisonResult(
            left = left,
            right = right,
            metrics = metrics,
            comparable = comparable,
            tradeoffs = tradeoffs,
            basisLabel = basisLabel
        )
    }

    fun formatNum(value: Double?): String {
        if (value == null) return "—"
        return if (value % 1.0 == 0.0) value.toInt().toString()
        else String.format(Locale.US, "%.1f", value)
    }

    /**
     * Transparent 0-100 FoodLens Quality Index estimate.
     * Anchored on the published Nutri-Score band when available and refined gently by
     * real reported NOVA processing group, additive count, and FSA nutrient signals.
     * Returns score = null when data is insufficient (never fabricates missing scores).
     */
    data class FoodLensScoreResult(
        val score: Int?,
        val tierLabel: String,
        val methodologyCaption: String,
        val anchoredOnNutriScore: Boolean
    )

    fun computeFoodLensScore(product: FoodProduct): FoodLensScoreResult {
        val n = product.nutritionPer100
        val reportedCount = listOf(
            n.energyKcal, n.totalFatG, n.saturatedFatG,
            n.totalSugarsG, n.fiberG, n.proteinG, n.saltG ?: n.sodiumMg
        ).count { it != null }

        val gradeAnchor: Int? = when (product.nutriScoreGrade) {
            com.example.domain.model.NutriScoreGrade.A -> 86
            com.example.domain.model.NutriScoreGrade.B -> 72
            com.example.domain.model.NutriScoreGrade.C -> 55
            com.example.domain.model.NutriScoreGrade.D -> 37
            com.example.domain.model.NutriScoreGrade.E -> 19
            com.example.domain.model.NutriScoreGrade.UNKNOWN -> null
        }

        if (gradeAnchor == null && reportedCount < 3) {
            return FoodLensScoreResult(
                score = null,
                tierLabel = "Not enough data",
                methodologyCaption = "At least 3 nutrition values or a published Nutri-Score are required to compute an estimate.",
                anchoredOnNutriScore = false
            )
        }

        var score = gradeAnchor ?: 58
        var minClamp = 6
        var maxClamp = 98

        if (gradeAnchor != null) {
            minClamp = (gradeAnchor - 9).coerceAtLeast(6)
            maxClamp = (gradeAnchor + 9).coerceAtMost(98)
        }

        // Gentle deterministic refinements from reported facts only
        when (product.novaGroup) {
            1 -> score += 4
            2 -> score += 1
            3 -> score -= 2
            4 -> score -= 6
        }

        val additiveCount = product.additives.size
        when {
            additiveCount >= 4 -> score -= 4
            additiveCount >= 2 -> score -= 2
        }

        if (classifySugars(n.totalSugarsG, product.isBeverage) == NutrientLevel.HIGH) score -= 6
        else if (classifySugars(n.totalSugarsG, product.isBeverage) == NutrientLevel.LOW && n.totalSugarsG != null) score += 3

        if (classifySaturatedFat(n.saturatedFatG, product.isBeverage) == NutrientLevel.HIGH) score -= 5
        else if (classifySaturatedFat(n.saturatedFatG, product.isBeverage) == NutrientLevel.LOW && n.saturatedFatG != null) score += 2

        val saltLvl = classifySalt(n.saltG, product.isBeverage)
            ?: classifySodiumFromSaltThreshold(n.sodiumMg, product.isBeverage)
        if (saltLvl == NutrientLevel.HIGH) score -= 5
        else if (saltLvl == NutrientLevel.LOW) score += 2

        n.fiberG?.let { if (it >= 6.0) score += 5 else if (it >= 3.0) score += 2 }
        n.proteinG?.let { if (it >= 12.0) score += 4 else if (it >= 6.0) score += 2 }

        val finalScore = score.coerceIn(minClamp, maxClamp)
        val tier = when {
            finalScore >= 80 -> "Excellent"
            finalScore >= 65 -> "Good"
            finalScore >= 50 -> "Moderate"
            finalScore >= 32 -> "Limit"
            else -> "Poor"
        }

        val caption = if (gradeAnchor != null) {
            "Transparent estimate anchored to Nutri-Score ${product.nutriScoreGrade.name}, NOVA & reported nutrients. Not medical advice."
        } else {
            "Transparent estimate from reported UK FSA nutrient thresholds & processing level. Not an official Nutri-Score."
        }

        return FoodLensScoreResult(
            score = finalScore,
            tierLabel = tier,
            methodologyCaption = caption,
            anchoredOnNutriScore = gradeAnchor != null
        )
    }

    private fun roundTo(value: Double, decimals: Int): Double {
        var factor = 1.0
        repeat(decimals) { factor *= 10.0 }
        return round(value * factor) / factor
    }
}
