package com.example.domain.nutrition

import com.example.domain.model.IngredientExplanation
import com.example.domain.model.IngredientItem
import java.util.Locale

/**
 * Curated evidence-based descriptions for common food ingredients and additives.
 * Neutral, factual tone: never labels ingredients as dangerous or toxic without evidence.
 */
object IngredientKnowledgeBase {

    private val entries: Map<String, IngredientExplanation> = mapOf(
        "water" to IngredientExplanation(
            title = "Water",
            whatItIs = "Plain water used as the base in drinks and foods.",
            whyUsed = "Keeps foods moist and blends flavors together.",
            considerations = "No calories or salt."
        ),
        "sugar" to IngredientExplanation(
            title = "Sugar",
            whatItIs = "Everyday table sugar from sugarcane or sugar beet.",
            whyUsed = "Adds sweetness, helps baking brown, and keeps food fresh longer.",
            considerations = "Adds calories and sweetness; watch the total sugar on the label."
        ),
        "palm oil" to IngredientExplanation(
            title = "Palm oil",
            whatItIs = "A vegetable oil made from palm fruit.",
            whyUsed = "Gives biscuits crunch and keeps spreads creamy.",
            considerations = "Higher in less-healthy fat than sunflower oil or olive oil."
        ),
        "sunflower oil" to IngredientExplanation(
            title = "Sunflower oil",
            whatItIs = "A cooking oil pressed from sunflower seeds.",
            whyUsed = "Used for baking, frying, and keeping foods soft.",
            considerations = "Lower in less-healthy fat than palm oil or butter."
        ),
        "whole wheat" to IngredientExplanation(
            title = "Whole wheat",
            whatItIs = "Wheat that keeps the whole grain intact.",
            whyUsed = "Main base for healthier breads, cereals, and biscuits.",
            considerations = "Has more fiber and nutrients than white flour."
        ),
        "refined wheat flour" to IngredientExplanation(
            title = "White flour (Maida)",
            whatItIs = "Wheat flour with the fiber-rich outer parts removed.",
            whyUsed = "Makes baked foods lighter, softer, and last longer.",
            considerations = "Less filling and lower in fiber than whole wheat."
        ),
        "salt" to IngredientExplanation(
            title = "Salt",
            whatItIs = "Everyday cooking salt made mostly of sodium.",
            whyUsed = "Boosts flavor and helps keep food fresh.",
            considerations = "Too much salt isn't great for blood pressure. 1g salt equals about 400mg sodium."
        ),
        "citric acid" to IngredientExplanation(
            title = "Citric acid",
            whatItIs = "A natural sour flavor found in lemons and oranges.",
            whyUsed = "Adds a tangy taste and keeps drinks fresh.",
            considerations = "Safe in food. Sipping very sour drinks often can wear on tooth enamel."
        ),
        "soy lecithin" to IngredientExplanation(
            title = "Soy lecithin",
            whatItIs = "A natural ingredient taken from soybeans.",
            whyUsed = "Helps oil and water stay mixed smoothly in chocolate and spreads.",
            considerations = "Used in tiny amounts. Check the label if you have a soy allergy."
        ),
        "ascorbic acid" to IngredientExplanation(
            title = "Vitamin C (Ascorbic acid)",
            whatItIs = "Plain Vitamin C used as a food helper.",
            whyUsed = "Stops food from turning brown and helps dough hold its shape.",
            considerations = "Safe and commonly used to keep food looking fresh."
        ),
        "carrageenan" to IngredientExplanation(
            title = "Seaweed thickener",
            whatItIs = "A smooth thickener made from red seaweed.",
            whyUsed = "Keeps milk drinks, plant milks, and desserts from separating.",
            considerations = "Safe to eat in normal food amounts."
        ),
        "maltodextrin" to IngredientExplanation(
            title = "Maltodextrin",
            whatItIs = "A mild starch made from corn, potato, rice, or wheat.",
            whyUsed = "Adds thickness or carries flavorings in snacks and mixes.",
            considerations = "Digests quickly and can raise blood sugar fast."
        ),
        "milk" to IngredientExplanation(
            title = "Milk & dairy",
            whatItIs = "Liquid milk or dried milk powder.",
            whyUsed = "Adds creaminess, protein, and calcium.",
            considerations = "Common allergy — check the package if you avoid dairy."
        ),
        "oat" to IngredientExplanation(
            title = "Oats",
            whatItIs = "A whole grain rich in heart-healthy fiber.",
            whyUsed = "Used in porridge, cereal, snack bars, and oat milk.",
            considerations = "Naturally gluten-free, though some packs may touch wheat during packing."
        ),
        "high fructose corn syrup" to IngredientExplanation(
            title = "Corn syrup sweetener",
            whatItIs = "A liquid sweetener made from corn.",
            whyUsed = "Sweetens drinks and keeps baked snacks soft.",
            considerations = "Counts as added sugar — best to limit."
        ),
        "sodium benzoate" to IngredientExplanation(
            title = "Freshness helper (Sodium benzoate)",
            whatItIs = "A common food keeper used in sauces and drinks.",
            whyUsed = "Stops mold and bacteria from spoiling food quickly.",
            considerations = "Allowed in strictly controlled tiny amounts."
        ),
        "yeast extract" to IngredientExplanation(
            title = "Yeast extract",
            whatItIs = "A savory seasoning made from baker's yeast.",
            whyUsed = "Gives chips, soups, and snacks a richer taste.",
            considerations = "Can add extra salt to the food."
        ),
        "cocoa" to IngredientExplanation(
            title = "Cocoa powder",
            whatItIs = "Ground roasted cocoa beans.",
            whyUsed = "Gives chocolate flavor and dark color.",
            considerations = "Naturally has a tiny amount of caffeine."
        ),
        "baking soda" to IngredientExplanation(
            title = "Baking soda",
            whatItIs = "A common kitchen powder used for baking.",
            whyUsed = "Helps cakes, breads, and biscuits rise and turn fluffy.",
            considerations = "Adds a very small amount of sodium."
        )
    )

    fun parseIngredients(rawList: List<String>, rawText: String?): List<IngredientItem> {
        val names = when {
            rawList.isNotEmpty() -> rawList
            !rawText.isNullOrBlank() -> rawText
                .split(Regex("[,;•]"))
                .map { it.trim().trimEnd('.') }
                .filter { it.length in 2..80 }
            else -> emptyList()
        }.distinctBy { it.lowercase(Locale.ROOT) }

        return names.map { name ->
            val key = name.lowercase(Locale.ROOT)
            val explanation = lookup(key)
            IngredientItem(
                name = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                normalizedKey = key,
                explanation = explanation
            )
        }
    }

    fun lookup(rawIngredient: String): IngredientExplanation? {
        val lower = rawIngredient.lowercase(Locale.ROOT)
        entries[lower]?.let { return it }
        return entries.entries.firstOrNull { (key, _) -> lower.contains(key) }?.value
    }

    private val eNumberRegex = Regex("""\be\s?\d{3,4}[a-z]?\b""", RegexOption.IGNORE_CASE)
    private val additiveHints = listOf(
        "emulsifier", "preservative", "stabilizer", "stabiliser", "thickener",
        "antioxidant", "colorant", "colourant", "sweetener", "flavouring", "flavoring",
        "acidity regulator", "raising agent", "lecithin", "benzoate", "sorbate",
        "nitrite", "carrageenan", "aspartame", "sucralose", "xanthan", "maltodextrin",
        "modified starch", "monosodium glutamate", "msg", "citric acid", "guar gum"
    )

    fun isLikelyAdditive(rawIngredient: String): Boolean {
        val lower = rawIngredient.lowercase(Locale.ROOT)
        return eNumberRegex.containsMatchIn(lower) || additiveHints.any { lower.contains(it) }
    }

    fun matchesDeclaredAllergen(rawIngredient: String, declaredAllergens: List<String>): Boolean {
        if (declaredAllergens.isEmpty()) return false
        val lower = rawIngredient.lowercase(Locale.ROOT)
        return declaredAllergens.any { allergen ->
            val token = allergen.lowercase(Locale.ROOT).trim()
            token.length >= 3 && lower.contains(token)
        }
    }
}
