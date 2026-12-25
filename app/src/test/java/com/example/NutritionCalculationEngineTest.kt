package com.example

import com.example.domain.model.ActivityLevel
import com.example.domain.model.MealIngredientEstimate
import com.example.domain.model.NutritionGoalType
import com.example.domain.model.ServingUnit
import com.example.domain.nutrition.NutritionCalculationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculationEngineTest {

    @Test
    fun densityConversion_distinguishesOilMilkAndOats() {
        val oilGrams = NutritionCalculationEngine.convertToGrams(100.0, ServingUnit.ML, "cooking oil")
        val milkGrams = NutritionCalculationEngine.convertToGrams(100.0, ServingUnit.ML, "whole milk")
        val oatsGrams = NutritionCalculationEngine.convertToGrams(100.0, ServingUnit.ML, "rolled oats")

        assertEquals(92.0, oilGrams, 0.1)
        assertEquals(103.0, milkGrams, 0.1)
        assertEquals(41.0, oatsGrams, 0.1)
    }

    @Test
    fun householdUnits_convertProperly() {
        val idliGrams = NutritionCalculationEngine.convertToGrams(2.0, ServingUnit.PIECE, "idli")
        val tbspOil = NutritionCalculationEngine.convertToGrams(1.0, ServingUnit.TBSP, "ghee")
        val bowlDal = NutritionCalculationEngine.convertToGrams(1.0, ServingUnit.BOWL, "dal")

        assertEquals(90.0, idliGrams, 0.1)
        assertEquals(13.8, tbspOil, 0.2)
        assertEquals(183.6, bowlDal, 0.2)
    }

    @Test
    fun aggregateIngredients_preservesMissingVsZero() {
        val ingredients = listOf(
            MealIngredientEstimate(
                id = "1",
                name = "Test Rice",
                quantityGrams = 100.0,
                minPlausibleGrams = 90.0,
                maxPlausibleGrams = 110.0,
                caloriesPer100g = 130.0,
                proteinPer100g = 2.7,
                carbsPer100g = 28.0,
                fatPer100g = 0.0, // explicit zero
                fiberPer100g = null // missing
            )
        )
        val result = NutritionCalculationEngine.aggregateIngredients(ingredients)
        assertEquals(130.0, result.calories ?: -1.0, 0.01)
        assertNotNull(result.fatG)
        assertEquals(0.0, result.fatG ?: -1.0, 0.01)
        assertNull(result.fiberG)
    }

    @Test
    fun exerciseBurn_usesMetWeightAndDuration() {
        val burn = NutritionCalculationEngine.estimateExerciseBurnKcal(met = 9.8, weightKg = 70.0, durationMinutes = 30)
        assertEquals(343, burn)
        assertEquals(0, NutritionCalculationEngine.estimateExerciseBurnKcal(met = 8.0, weightKg = 70.0, durationMinutes = 0))
    }

    @Test
    fun safeTargets_enforceMinimumFloorsAndAdultAge() {
        val lowFemale = NutritionCalculationEngine.calculateSafeTargets(
            weightKg = 40.0,
            heightCm = 148,
            ageYears = 15, // clamped to 18 internally
            sex = "female",
            activityLevel = ActivityLevel.SEDENTARY,
            goalType = NutritionGoalType.LOSE_STEADY
        )
        assertEquals(18, lowFemale.ageYears)
        assertTrue(lowFemale.calorieTarget >= 1200)

        val lowMale = NutritionCalculationEngine.calculateSafeTargets(
            weightKg = 45.0,
            heightCm = 155,
            ageYears = 25,
            sex = "male",
            activityLevel = ActivityLevel.SEDENTARY,
            goalType = NutritionGoalType.LOSE_STEADY
        )
        assertTrue(lowMale.calorieTarget >= 1500)
    }
}
