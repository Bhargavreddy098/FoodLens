package com.example.domain.nutrition

import com.example.domain.model.ActivityLevel
import com.example.domain.model.ExerciseLogRecord
import com.example.domain.model.MacroSnapshot
import com.example.domain.model.MealIngredientEstimate
import com.example.domain.model.MealLogRecord
import com.example.domain.model.NutritionGoalType
import com.example.domain.model.RegionalFoodReference
import com.example.domain.model.ServingUnit
import com.example.domain.model.UserNutritionTargets
import kotlin.math.roundToInt

/**
 * Deterministic nutrition calculation engine.
 * Keeps AI strictly for recognition/interpretation while computing authoritative totals,
 * ingredient-specific density conversions, exercise MET expenditure, and safe calorie targets here.
 */
object NutritionCalculationEngine {

    /** Ingredient-specific density in g/ml (avoids falsely assuming 1 ml == 1 g). */
    fun densityGPerMl(foodHint: String): Double {
        val lower = foodHint.lowercase()
        return when {
            "oil" in lower || "ghee" in lower -> 0.92
            "honey" in lower -> 1.42
            "maple" in lower || "syrup" in lower -> 1.33
            "milk" in lower -> 1.03
            "curd" in lower || "yogurt" in lower || "dahi" in lower -> 1.05
            "dal" in lower || "sambar" in lower || "rasam" in lower || "soup" in lower -> 1.02
            "rice" in lower && "cooked" in lower -> 0.85
            "rice" in lower -> 0.80
            "oat" in lower -> 0.41
            "flour" in lower || "atta" in lower -> 0.59
            "sugar" in lower -> 0.85
            "whey" in lower || "protein powder" in lower -> 0.45
            "peanut butter" in lower || "almond butter" in lower -> 1.09
            "butter" in lower -> 0.91
            else -> 1.0
        }
    }

    /** Convert household serving units to grams using ingredient-aware density or piece weights. */
    fun convertToGrams(
        amount: Double,
        unit: ServingUnit,
        foodHint: String = "",
        customUnitGrams: Double? = null
    ): Double {
        if (amount <= 0.0) return 0.0
        val density = densityGPerMl(foodHint)
        return when (unit) {
            ServingUnit.GRAM -> amount
            ServingUnit.ML -> amount * density
            ServingUnit.TSP -> amount * 5.0 * density
            ServingUnit.TBSP -> amount * 15.0 * density
            ServingUnit.CUP -> amount * 240.0 * density
            ServingUnit.BOWL -> amount * (customUnitGrams ?: (180.0 * density))
            ServingUnit.PIECE -> amount * (customUnitGrams ?: guessPieceWeightGrams(foodHint))
        }
    }

    private fun guessPieceWeightGrams(hint: String): Double {
        val lower = hint.lowercase()
        return when {
            "idli" in lower -> 45.0
            "dosa" in lower -> 100.0
            "chapati" in lower || "roti" in lower -> 40.0
            "naan" in lower -> 90.0
            "paratha" in lower -> 80.0
            "egg" in lower -> 50.0
            "banana" in lower -> 118.0
            "apple" in lower -> 182.0
            "date" in lower -> 24.0
            "almond" in lower -> 1.2
            "walnut" in lower -> 4.0
            "taco" in lower -> 95.0
            "slice" in lower && "bread" in lower -> 30.0
            else -> 60.0
        }
    }

    /** Aggregates nullable ingredient macros while preserving missing vs zero distinction. */
    fun aggregateIngredients(ingredients: List<MealIngredientEstimate>): MacroSnapshot {
        if (ingredients.isEmpty()) return MacroSnapshot()
        val macros = ingredients.map { it.calculatedMacros() }

        fun sumNullable(selector: (MacroSnapshot) -> Double?): Double? {
            val present = macros.mapNotNull(selector)
            return if (present.isEmpty()) null else present.sum()
        }

        return MacroSnapshot(
            calories = sumNullable { it.calories },
            proteinG = sumNullable { it.proteinG },
            carbsG = sumNullable { it.carbsG },
            fatG = sumNullable { it.fatG },
            fiberG = sumNullable { it.fiberG },
            sugarG = sumNullable { it.sugarG },
            sodiumMg = sumNullable { it.sodiumMg }
        )
    }

    fun sumRangeCalories(ingredients: List<MealIngredientEstimate>): Pair<Double?, Double?> {
        if (ingredients.isEmpty()) return null to null
        var minSum = 0.0
        var maxSum = 0.0
        var hasAny = false
        ingredients.forEach { ing ->
            val kcal100 = ing.caloriesPer100g ?: return@forEach
            hasAny = true
            minSum += kcal100 * (ing.minPlausibleGrams / 100.0)
            maxSum += kcal100 * (ing.maxPlausibleGrams / 100.0)
        }
        return if (hasAny) minSum to maxSum else null to null
    }

    /** Daily meal aggregation strictly keeping missing nutrients distinguishable when no entries have them. */
    fun aggregateMeals(meals: List<MealLogRecord>): MacroSnapshot {
        if (meals.isEmpty()) return MacroSnapshot(calories = 0.0, proteinG = 0.0, carbsG = 0.0, fatG = 0.0)

        fun sumOrNull(selector: (MealLogRecord) -> Double?): Double? {
            val values = meals.mapNotNull(selector)
            return if (values.isEmpty()) null else values.sum()
        }

        return MacroSnapshot(
            calories = meals.sumOf { it.calories },
            proteinG = sumOrNull { it.proteinG },
            carbsG = sumOrNull { it.carbsG },
            fatG = sumOrNull { it.fatG },
            fiberG = sumOrNull { it.fiberG },
            sugarG = sumOrNull { it.sugarG },
            sodiumMg = sumOrNull { it.sodiumMg }
        )
    }

    fun totalExerciseCalories(exercises: List<ExerciseLogRecord>): Int =
        exercises.sumOf { it.caloriesBurned }

    /** Standard MET-based energy expenditure: kcal = MET * weightKg * hours. */
    fun estimateExerciseBurnKcal(met: Double, weightKg: Double, durationMinutes: Int): Int {
        if (durationMinutes <= 0 || weightKg <= 0.0 || met <= 0.0) return 0
        val safeWeight = weightKg.coerceIn(30.0, 250.0)
        return (met * safeWeight * (durationMinutes / 60.0)).roundToInt().coerceAtLeast(1)
    }

    /**
     * Mifflin-St Jeor equation with safety guardrails preventing extreme calorie restriction.
     * Minimum floor: 1200 kcal (female), 1500 kcal (male), 1400 kcal (unspecified).
     */
    fun calculateSafeTargets(
        weightKg: Double,
        heightCm: Int,
        ageYears: Int,
        sex: String,
        activityLevel: ActivityLevel,
        goalType: NutritionGoalType
    ): UserNutritionTargets {
        val safeWeight = weightKg.coerceIn(35.0, 250.0)
        val safeHeight = heightCm.coerceIn(120, 230)
        val safeAge = ageYears.coerceIn(18, 100) // Safeguard: do not compute deficit plans for minors

        val bmrBase = 10.0 * safeWeight + 6.25 * safeHeight - 5.0 * safeAge
        val bmr = when (sex.lowercase()) {
            "male" -> bmrBase + 5.0
            "female" -> bmrBase - 161.0
            else -> bmrBase - 78.0
        }
        val tdee = bmr * activityLevel.factor
        val safetyFloor = when (sex.lowercase()) {
            "female" -> 1200
            "male" -> 1500
            else -> 1400
        }
        val rawCalories = (tdee + goalType.dailyDeltaKcal).roundToInt()
        val calorieTarget = rawCalories.coerceIn(safetyFloor, 5000)

        // Balanced macro split (~1.6 g/kg protein capped safely, ~28% fat, remainder carbs)
        val proteinG = (safeWeight * 1.6).roundToInt().coerceIn(50, (calorieTarget * 0.35 / 4).roundToInt())
        val fatG = ((calorieTarget * 0.28) / 9.0).roundToInt().coerceAtLeast(35)
        val remainingKcal = (calorieTarget - proteinG * 4 - fatG * 9).coerceAtLeast(200)
        val carbsG = (remainingKcal / 4.0).roundToInt()
        val fiberG = ((calorieTarget / 1000.0) * 14.0).roundToInt().coerceIn(20, 50)
        val waterMl = (safeWeight * 35.0).roundToInt().coerceIn(1800, 4500)

        return UserNutritionTargets(
            calorieTarget = calorieTarget,
            proteinTargetG = proteinG,
            carbsTargetG = carbsG,
            fatTargetG = fatG,
            fiberTargetG = fiberG,
            waterTargetMl = waterMl,
            weightKg = safeWeight,
            heightCm = safeHeight,
            ageYears = safeAge,
            sexForCalculation = sex,
            activityLevel = activityLevel,
            goalType = goalType
        )
    }

    fun ingredientFromReference(
        ref: RegionalFoodReference,
        amount: Double = 1.0,
        unit: ServingUnit = ref.defaultUnit
    ): MealIngredientEstimate {
        val grams = convertToGrams(
            amount = amount,
            unit = unit,
            foodHint = "${ref.name} ${ref.cookingState}",
            customUnitGrams = if (unit == ref.defaultUnit) ref.defaultUnitGrams else null
        )
        return MealIngredientEstimate(
            id = "ing_${ref.id}_${System.nanoTime()}",
            name = ref.name,
            quantityGrams = grams,
            minPlausibleGrams = grams * 0.9,
            maxPlausibleGrams = grams * 1.1,
            unit = unit,
            unitAmount = amount,
            cookingMethod = ref.cookingState,
            caloriesPer100g = ref.caloriesPer100g,
            proteinPer100g = ref.proteinPer100g,
            carbsPer100g = ref.carbsPer100g,
            fatPer100g = ref.fatPer100g,
            fiberPer100g = ref.fiberPer100g,
            sugarPer100g = ref.sugarPer100g,
            sodiumMgPer100g = ref.sodiumMgPer100g,
            sourceId = ref.sourceLabel,
            recognitionConfidence = 1.0,
            uncertaintyNote = null
        )
    }
}
