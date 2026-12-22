package com.example.domain.model

enum class NutriScoreGrade(val label: String, val description: String) {
    A("A", "More favorable nutritional profile"),
    B("B", "Favorable nutritional profile"),
    C("C", "Intermediate nutritional profile"),
    D("D", "Less favorable nutritional profile"),
    E("E", "Least favorable nutritional profile"),
    UNKNOWN("—", "Nutrition grade unavailable");

    val sortOrder: Int
        get() = when (this) {
            A -> 1
            B -> 2
            C -> 3
            D -> 4
            E -> 5
            UNKNOWN -> 6
        }

    companion object {
        fun fromRaw(raw: String?): NutriScoreGrade = when (raw?.trim()?.lowercase()) {
            "a" -> A
            "b" -> B
            "c" -> C
            "d" -> D
            "e" -> E
            else -> UNKNOWN
        }
    }
}

enum class ProductSource(val id: String, val displayName: String) {
    OPEN_FOOD_FACTS("open_food_facts", "Open Food Facts"),
    USER_OCR("user_ocr", "On-device label scan (private)");

    companion object {
        fun fromId(id: String?): ProductSource =
            entries.firstOrNull { it.id == id } ?: OPEN_FOOD_FACTS
    }
}

enum class NutritionBasis {
    PER_100G_OR_ML,
    PER_SERVING,
    ENTIRE_PACKAGE
}

enum class NutrientLevel(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

data class NutrientFacts(
    val energyKcal: Double? = null,
    val totalFatG: Double? = null,
    val saturatedFatG: Double? = null,
    val carbohydratesG: Double? = null,
    val totalSugarsG: Double? = null,
    val addedSugarsG: Double? = null,
    val fiberG: Double? = null,
    val proteinG: Double? = null,
    val sodiumMg: Double? = null,
    val saltG: Double? = null
)

data class NutrientRowAnalysis(
    val key: String,
    val label: String,
    val value: Double?,
    val unit: String,
    val level: NutrientLevel? = null,
    val referenceNote: String? = null,
    val progressFraction: Float? = null,
    val calculatedFromSource: Boolean = false
)

data class IngredientItem(
    val name: String,
    val normalizedKey: String,
    val explanation: IngredientExplanation? = null
)

data class IngredientExplanation(
    val title: String,
    val whatItIs: String,
    val whyUsed: String,
    val considerations: String
)

data class FoodProduct(
    val barcode: String,
    val name: String,
    val brand: String? = null,
    val imageUrl: String? = null,
    val quantityText: String? = null,
    val packageSizeValue: Double? = null,
    val packageSizeUnit: String? = null,
    val servingSizeText: String? = null,
    val servingSizeValue: Double? = null,
    val servingSizeUnit: String? = null,
    val isBeverage: Boolean = false,
    val categories: List<String> = emptyList(),
    val categoryTags: List<String> = emptyList(),
    val ingredientsText: String? = null,
    val ingredientsList: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val traces: List<String> = emptyList(),
    val allergensKnown: Boolean = false,
    val additives: List<String> = emptyList(),
    val labels: List<String> = emptyList(),
    val countries: List<String> = emptyList(),
    val nutriScoreGrade: NutriScoreGrade = NutriScoreGrade.UNKNOWN,
    val novaGroup: Int? = null,
    val nutritionPer100: NutrientFacts = NutrientFacts(),
    val nutritionPerServing: NutrientFacts? = null,
    val source: ProductSource = ProductSource.OPEN_FOOD_FACTS,
    val sourceUrl: String? = null,
    val lastUpdatedEpochMs: Long? = null,
    val cachedAtEpochMs: Long = System.currentTimeMillis()
) {
    val baseUnitLabel: String get() = if (isBeverage) "100ml" else "100g"
}

data class NutritionAssessment(
    val summary: String,
    val strengths: List<String>,
    val concerns: List<String>,
    val importantIngredients: List<String>,
    val servingConsideration: String?,
    val methodologyNote: String,
    val dataCompletenessNote: String?,
    val allergenConflicts: List<String>,
    val preferenceMatches: List<String>,
    val preferenceConflicts: List<String>,
    val novaExplanation: String?,
    val nutrientRows: List<NutrientRowAnalysis>
)

data class AiProductExplanation(
    val summary: String = "",
    val strengths: List<String> = emptyList(),
    val considerations: List<String> = emptyList(),
    val ingredientExplanations: List<AiIngredientExplanation> = emptyList(),
    val limitations: List<String> = emptyList(),
    val isFromCache: Boolean = false
)

data class AiIngredientExplanation(
    val ingredient: String,
    val explanation: String
)

data class AlternativeSuggestion(
    val product: FoodProduct,
    val reasons: List<String>,
    val categoryMatched: String
)

data class ComparisonMetric(
    val label: String,
    val unit: String,
    val leftValue: Double?,
    val rightValue: Double?,
    val lowerIsBetter: Boolean?
)

data class ProductComparisonResult(
    val left: FoodProduct,
    val right: FoodProduct,
    val metrics: List<ComparisonMetric>,
    val comparable: Boolean,
    val tradeoffs: List<String>,
    val basisLabel: String
)

data class UserDietaryPreferences(
    val dietaryPreferences: Set<String> = emptySet(),
    val allergens: Set<String> = emptySet(),
    val nutritionGoals: Set<String> = emptySet()
)

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System default"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी (Hindi)"),
    TELUGU("te", "తెలుగు (Telugu)");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class ScanHistoryItem(
    val id: String,
    val barcode: String,
    val productName: String,
    val brand: String?,
    val imageUrl: String?,
    val nutriScoreGrade: NutriScoreGrade,
    val categories: List<String>,
    val dataSource: String,
    val scannedAtEpochMs: Long
)

data class FavoriteItem(
    val barcode: String,
    val productName: String,
    val brand: String?,
    val imageUrl: String?,
    val nutriScoreGrade: NutriScoreGrade,
    val addedAtEpochMs: Long
)
