package com.example.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MealSlot(val id: String, val label: String) {
    BREAKFAST("breakfast", "Breakfast"),
    LUNCH("lunch", "Lunch"),
    DINNER("dinner", "Dinner"),
    SNACK("snack", "Snacks");

    companion object {
        fun fromId(raw: String?): MealSlot =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: LUNCH
    }
}

enum class ServingUnit(val id: String, val label: String, val shortLabel: String) {
    GRAM("g", "Grams", "g"),
    ML("ml", "Milliliters", "ml"),
    BOWL("bowl", "Bowl (katori)", "bowl"),
    CUP("cup", "Cup", "cup"),
    TBSP("tbsp", "Tablespoon", "tbsp"),
    TSP("tsp", "Teaspoon", "tsp"),
    PIECE("piece", "Piece", "pc");

    companion object {
        fun fromId(raw: String?): ServingUnit =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: GRAM
    }
}

/**
 * Core nutrition snapshot for an item or logged meal.
 * Nullable fields explicitly distinguish MISSING data from ZERO values.
 */
data class MacroSnapshot(
    val calories: Double? = null,
    val proteinG: Double? = null,
    val carbsG: Double? = null,
    val fatG: Double? = null,
    val fiberG: Double? = null,
    val sugarG: Double? = null,
    val sodiumMg: Double? = null
)

data class MealIngredientEstimate(
    val id: String,
    val name: String,
    val quantityGrams: Double,
    val minPlausibleGrams: Double,
    val maxPlausibleGrams: Double,
    val unit: ServingUnit = ServingUnit.GRAM,
    val unitAmount: Double = quantityGrams,
    val cookingMethod: String? = null,
    val caloriesPer100g: Double? = null,
    val proteinPer100g: Double? = null,
    val carbsPer100g: Double? = null,
    val fatPer100g: Double? = null,
    val fiberPer100g: Double? = null,
    val sugarPer100g: Double? = null,
    val sodiumMgPer100g: Double? = null,
    val sourceId: String = "reference_estimate",
    val recognitionConfidence: Double = 0.72,
    val uncertaintyNote: String? = null
) {
    fun calculatedMacros(): MacroSnapshot {
        val factor = quantityGrams / 100.0
        return MacroSnapshot(
            calories = caloriesPer100g?.let { it * factor },
            proteinG = proteinPer100g?.let { it * factor },
            carbsG = carbsPer100g?.let { it * factor },
            fatG = fatPer100g?.let { it * factor },
            fiberG = fiberPer100g?.let { it * factor },
            sugarG = sugarPer100g?.let { it * factor },
            sodiumMg = sodiumMgPer100g?.let { it * factor }
        )
    }
}

data class ClarificationQuestion(
    val id: String,
    val itemId: String?,
    val question: String,
    val options: List<String>,
    val selectedOption: String? = null,
    val impactDescription: String = ""
)

data class AdaptiveMealAnalysis(
    val analysisId: String,
    val mealName: String,
    val detectedCuisine: String? = null,
    val cookingMethod: String? = null,
    val localImageUri: String? = null,
    val ingredients: List<MealIngredientEstimate>,
    val clarifications: List<ClarificationQuestion> = emptyList(),
    val matchedMemoryId: String? = null,
    val matchedMemoryName: String? = null,
    val recognitionConfidence: Double = 0.7,
    val portionUncertaintyNote: String? = null,
    val modelVersion: String = "gemini-4-hydrogen",
    val nutritionDbVersion: String = "foodlens-regional-v1",
    val analyzedAtEpochMs: Long = System.currentTimeMillis()
)

data class MealLogRecord(
    val id: String,
    val dateKey: String, // yyyy-MM-dd in user's local timezone
    val slot: MealSlot,
    val name: String,
    val sourceType: String, // "ai_photo", "nl_text", "barcode", "database", "quick_add", "saved_memory", "recipe"
    val sourceRef: String? = null,
    val localImageUri: String? = null,
    val calories: Double,
    val proteinG: Double? = null,
    val carbsG: Double? = null,
    val fatG: Double? = null,
    val fiberG: Double? = null,
    val sugarG: Double? = null,
    val sodiumMg: Double? = null,
    val minCaloriesEstimate: Double? = null,
    val maxCaloriesEstimate: Double? = null,
    val uncertaintyNote: String? = null,
    val ingredients: List<MealIngredientEstimate> = emptyList(),
    val isSynced: Boolean = false,
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

data class SavedMealMemory(
    val id: String,
    val name: String,
    val cuisine: String? = null,
    val cookingMethod: String? = null,
    val servingSizeLabel: String = "1 serving",
    val ingredients: List<MealIngredientEstimate>,
    val totalCalories: Double,
    val totalProteinG: Double?,
    val totalCarbsG: Double?,
    val totalFatG: Double?,
    val localImageUri: String? = null,
    val useCount: Int = 1,
    val lastUsedEpochMs: Long = System.currentTimeMillis()
)

data class WaterLogRecord(
    val id: String,
    val dateKey: String,
    val amountMl: Int,
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

data class ExerciseLogRecord(
    val id: String,
    val dateKey: String,
    val activityName: String,
    val activityType: String, // "run", "walk", "cycle", "strength", "yoga", "hiit", "custom"
    val intensityLevel: String, // "Low", "Medium", "High"
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val isManualOverride: Boolean = false,
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

data class WeightLogRecord(
    val id: String,
    val dateKey: String,
    val weightKg: Double,
    val note: String? = null,
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

enum class ActivityLevel(val id: String, val label: String, val description: String, val factor: Double) {
    SEDENTARY("sedentary", "Mostly seated", "Desk work with light daily movement", 1.2),
    LIGHT("light", "Lightly active", "Light walks or workouts 1–3 days/week", 1.375),
    MODERATE("moderate", "Moderately active", "Exercise 3–5 days/week", 1.55),
    ACTIVE("active", "Very active", "Hard training 6–7 days/week", 1.725);

    companion object {
        fun fromId(raw: String?): ActivityLevel =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: LIGHT
    }
}

enum class NutritionGoalType(val id: String, val label: String, val description: String, val dailyDeltaKcal: Int) {
    LOSE_STEADY("lose_steady", "Steady fat loss", "Gentle sustainable deficit (~0.4 kg/week)", -400),
    MAINTAIN("maintain", "Maintain weight", "Keep energy balanced and build consistency", 0),
    GAIN_LEAN("gain_lean", "Build muscle", "Modest surplus paired with strength training", 250);

    companion object {
        fun fromId(raw: String?): NutritionGoalType =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: MAINTAIN
    }
}

data class UserNutritionTargets(
    val calorieTarget: Int = 2000,
    val proteinTargetG: Int = 120,
    val carbsTargetG: Int = 220,
    val fatTargetG: Int = 65,
    val fiberTargetG: Int = 30,
    val waterTargetMl: Int = 2500,
    val weightKg: Double = 70.0,
    val targetWeightKg: Double = 68.0,
    val heightCm: Int = 172,
    val ageYears: Int = 28,
    val sexForCalculation: String = "unspecified", // "female", "male", "unspecified"
    val activityLevel: ActivityLevel = ActivityLevel.LIGHT,
    val goalType: NutritionGoalType = NutritionGoalType.MAINTAIN,
    val useMetric: Boolean = true,
    val isManualOverride: Boolean = false
)

data class RegionalFoodReference(
    val id: String,
    val name: String,
    val cuisine: String,
    val category: String,
    val cookingState: String, // "Cooked", "Raw", "Prepared"
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double?,
    val sugarPer100g: Double?,
    val sodiumMgPer100g: Double?,
    val defaultUnit: ServingUnit,
    val defaultUnitGrams: Double,
    val densityGPerMl: Double = 1.0,
    val sourceLabel: String = "USDA / IFCT Reference"
)

data class AiNutritionInsightReport(
    val headline: String,
    val observations: List<String>,
    val suggestions: List<String>,
    val dataCoverageNote: String,
    val generatedAtEpochMs: Long = System.currentTimeMillis()
)

fun todayDateKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun dateKeyFromEpoch(epochMs: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(epochMs))

fun shiftDateKey(dateKey: String, deltaDays: Int): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val date = runCatching { sdf.parse(dateKey) }.getOrNull() ?: Date()
    val cal = java.util.Calendar.getInstance().apply {
        time = date
        add(java.util.Calendar.DAY_OF_YEAR, deltaDays)
    }
    return sdf.format(cal.time)
}

fun formatFriendlyDateKey(dateKey: String): String {
    val today = todayDateKey()
    if (dateKey == today) return "Today"
    if (dateKey == shiftDateKey(today, -1)) return "Yesterday"
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val out = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    val date = runCatching { sdf.parse(dateKey) }.getOrNull() ?: return dateKey
    return out.format(date)
}
