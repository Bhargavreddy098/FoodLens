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
            whatItIs = "Primary liquid base used across beverages and prepared foods.",
            whyUsed = "Provides hydration, texture, and carries flavors or dissolved ingredients.",
            considerations = "No calories or sodium unless minerals are added."
        ),
        "sugar" to IngredientExplanation(
            title = "Sugar",
            whatItIs = "Refined sucrose (typically from sugarcane or sugar beet).",
            whyUsed = "Adds sweetness, browning, volume, and helps preserve shelf life.",
            considerations = "Contributes free sugars and calories; check total sugars per serving against daily intake goals."
        ),
        "palm oil" to IngredientExplanation(
            title = "Palm oil",
            whatItIs = "Vegetable oil derived from the fruit of the oil palm tree.",
            whyUsed = "Semi-solid at room temperature, giving crispness to biscuits and creamy texture to spreads.",
            considerations = "Higher in saturated fat (~50%) than sunflower or rapeseed oil. Often evaluated for sustainability certifications."
        ),
        "sunflower oil" to IngredientExplanation(
            title = "Sunflower oil",
            whatItIs = "Plant-based oil pressed from sunflower seeds.",
            whyUsed = "Used for frying, baking, and keeping textures moist.",
            considerations = "Lower in saturated fat than palm oil or butter; still energy-dense as all oils are."
        ),
        "whole wheat" to IngredientExplanation(
            title = "Whole wheat / wholegrain",
            whatItIs = "Wheat grain containing bran, germ, and endosperm.",
            whyUsed = "Forms the structural base of breads, cereals, and biscuits.",
            considerations = "Retains more dietary fiber and micronutrients than refined white flour."
        ),
        "refined wheat flour" to IngredientExplanation(
            title = "Refined wheat flour (Maida)",
            whatItIs = "Wheat flour milled with the bran and germ removed.",
            whyUsed = "Produces lighter, softer baked goods and longer shelf stability.",
            considerations = "Contains less fiber than whole-grain flour and is digested more rapidly."
        ),
        "salt" to IngredientExplanation(
            title = "Salt (Sodium chloride)",
            whatItIs = "Mineral compound composed of ~40% sodium and ~60% chloride.",
            whyUsed = "Enhances flavor, controls fermentation, and helps preserve food.",
            considerations = "1g of salt equals roughly 400mg of sodium. Monitoring salt helps manage daily sodium intake."
        ),
        "citric acid" to IngredientExplanation(
            title = "Citric acid (E330)",
            whatItIs = "Organic acid naturally abundant in citrus fruits; commercially produced by fermentation.",
            whyUsed = "Adjusts acidity, adds tartness, and acts as a mild preservative.",
            considerations = "Generally recognized as safe; high acidity in drinks can affect tooth enamel with frequent sipping."
        ),
        "soy lecithin" to IngredientExplanation(
            title = "Soy lecithin (E322)",
            whatItIs = "Fat-like emulsifier extracted from soybeans.",
            whyUsed = "Helps oil and water mix smoothly, common in chocolate and baked goods.",
            considerations = "Used in very small amounts. Those with severe soy allergies should verify refinement status on the label."
        ),
        "ascorbic acid" to IngredientExplanation(
            title = "Ascorbic acid (E300 / Vitamin C)",
            whatItIs = "Vitamin C used as a food ingredient.",
            whyUsed = "Prevents browning/oxidation and improves dough stability.",
            considerations = "Acts as an antioxidant preservative; safe at standard food levels."
        ),
        "carrageenan" to IngredientExplanation(
            title = "Carrageenan (E407)",
            whatItIs = "Thickening and gelling extract derived from red seaweed.",
            whyUsed = "Stabilizes dairy drinks, plant milks, and desserts to prevent separation.",
            considerations = "Approved by major food safety authorities within permitted levels."
        ),
        "maltodextrin" to IngredientExplanation(
            title = "Maltodextrin",
            whatItIs = "Processed starch derivative made from corn, potato, rice, or wheat.",
            whyUsed = "Adds body, texture, or acts as a carrier for flavorings and sweeteners.",
            considerations = "Easily digested carbohydrate with a high glycemic index."
        ),
        "milk" to IngredientExplanation(
            title = "Milk / Dairy solids",
            whatItIs = "Dairy liquid or dried milk components (lactose, casein, whey).",
            whyUsed = "Contributes protein, calcium, creaminess, and browning.",
            considerations = "Common allergen (milk/lactose). Check allergen declaration if avoiding dairy."
        ),
        "oat" to IngredientExplanation(
            title = "Oats",
            whatItIs = "Whole cereal grain naturally rich in soluble beta-glucan fiber.",
            whyUsed = "Base ingredient in porridges, cereals, granola bars, and oat drinks.",
            considerations = "Naturally gluten-free, though cross-contact can occur unless certified gluten-free."
        ),
        "high fructose corn syrup" to IngredientExplanation(
            title = "High-fructose corn syrup",
            whatItIs = "Liquid sweetener derived from corn starch containing glucose and fructose.",
            whyUsed = "Provides sweetness and moisture retention at low cost.",
            considerations = "Functions similarly to table sugar as a free sugar source."
        ),
        "sodium benzoate" to IngredientExplanation(
            title = "Sodium benzoate (E211)",
            whatItIs = "Salt of benzoic acid used as a preservative.",
            whyUsed = "Inhibits mold, yeast, and bacteria in acidic drinks and sauces.",
            considerations = "Regulated with strict maximum usage limits across food safety agencies."
        ),
        "yeast extract" to IngredientExplanation(
            title = "Yeast extract",
            whatItIs = "Concentrated savory extract from baker's yeast.",
            whyUsed = "Adds umami flavor to snacks, soups, and broths.",
            considerations = "Contains naturally occurring glutamates and can contribute sodium."
        ),
        "cocoa" to IngredientExplanation(
            title = "Cocoa powder / solids",
            whatItIs = "Ground roasted cacao beans with varying levels of cocoa butter.",
            whyUsed = "Provides chocolate flavor, color, and mild bitterness.",
            considerations = "Naturally contains small amounts of caffeine and theobromine."
        ),
        "baking soda" to IngredientExplanation(
            title = "Sodium bicarbonate (Baking soda / E500)",
            whatItIs = "Alkaline leavening agent.",
            whyUsed = "Helps baked goods rise when combined with acidic ingredients.",
            considerations = "Contributes a small amount of sodium."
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
