package com.example

import com.example.core.utilities.NutritionLabelParser
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.NutrientFacts
import com.example.domain.model.NutrientLevel
import com.example.domain.model.NutritionBasis
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.nutrition.NutritionAnalysisEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionAnalysisEngineTest {

    @Test
    fun `salt and sodium conversions match standard 400mg per gram`() {
        assertEquals(400.0, NutritionAnalysisEngine.saltGramsToSodiumMg(1.0), 0.1)
        assertEquals(1.0, NutritionAnalysisEngine.sodiumMgToSaltGrams(400.0), 0.001)
    }

    @Test
    fun `beverage and solid food sugar thresholds differ properly`() {
        assertEquals(NutrientLevel.HIGH, NutritionAnalysisEngine.classifySugars(12.0, isBeverage = true))
        assertEquals(NutrientLevel.MEDIUM, NutritionAnalysisEngine.classifySugars(12.0, isBeverage = false))
        assertEquals(NutrientLevel.LOW, NutritionAnalysisEngine.classifySugars(2.0, isBeverage = true))
    }

    @Test
    fun `missing nutrients remain null and are never replaced with zero`() {
        val product = FoodProduct(
            barcode = "012345678905",
            name = "Plain Oats",
            nutritionPer100 = NutrientFacts(energyKcal = 370.0, fiberG = 10.0)
        )
        val analysis = NutritionAnalysisEngine.analyze(product, NutritionBasis.PER_100G_OR_ML)
        val sugarRow = analysis.nutrientRows.first { it.key == "sugars" }
        assertNull(sugarRow.value)
        assertNotNull(analysis.dataCompletenessNote)
    }

    @Test
    fun `serving size scaling calculates proportionally`() {
        val product = FoodProduct(
            barcode = "012345678905",
            name = "Granola",
            servingSizeText = "40g",
            servingSizeValue = 40.0,
            servingSizeUnit = "g",
            nutritionPer100 = NutrientFacts(energyKcal = 400.0, totalSugarsG = 15.0)
        )
        val (scaled, isCalc) = NutritionAnalysisEngine.resolveFactsForBasis(product, NutritionBasis.PER_SERVING)
        assertTrue(isCalc)
        assertEquals(160.0, scaled?.energyKcal ?: 0.0, 0.1)
        assertEquals(6.0, scaled?.totalSugarsG ?: 0.0, 0.1)
    }

    @Test
    fun `comparison marks solid vs beverage as not directly comparable`() {
        val solid = FoodProduct(barcode = "11111111", name = "Biscuit", isBeverage = false)
        val drink = FoodProduct(barcode = "22222222", name = "Juice", isBeverage = true)
        val cmp = NutritionAnalysisEngine.compare(solid, drink)
        assertFalse(cmp.comparable)
    }

    @Test
    fun `allergen conflict detects user selected allergens`() {
        val product = FoodProduct(
            barcode = "012345678905",
            name = "Peanut Bar",
            allergens = listOf("Peanuts", "Milk"),
            nutriScoreGrade = NutriScoreGrade.C
        )
        val conflicts = NutritionAnalysisEngine.findAllergenConflicts(product, setOf("peanuts", "soy"))
        assertEquals(listOf("peanuts"), conflicts)
    }

    @Test
    fun `OCR parser separates total sugars, added sugars, sodium, and salt`() {
        val sample = """
            Serving size: 30 g
            Energy 420 kcal
            Total fat 12g
            Saturated fat 3.5g
            Total sugars 18g
            Added sugars 11g
            Protein 7g
            Sodium 280mg
            Salt 0.7g
            Ingredients: Whole wheat flour, sugar, sunflower oil.
        """.trimIndent()
        val parsed = NutritionLabelParser.parse(sample)
        assertEquals(420.0, parsed.energyKcal.value ?: 0.0, 0.1)
        assertEquals(18.0, parsed.totalSugars.value ?: 0.0, 0.1)
        assertEquals(11.0, parsed.addedSugars.value ?: 0.0, 0.1)
        assertEquals(280.0, parsed.sodiumMg.value ?: 0.0, 0.1)
        assertEquals(0.7, parsed.saltG.value ?: 0.0, 0.01)
        assertTrue(parsed.ingredientsText?.contains("Whole wheat flour") == true)
    }

    @Test
    fun `rankAlternatives uses verified sugar delta and grade`() {
        val target = FoodProduct(
            barcode = "10000000",
            name = "Sweet Cereal",
            nutriScoreGrade = NutriScoreGrade.D,
            nutritionPer100 = NutrientFacts(totalSugarsG = 24.0, fiberG = 3.0)
        )
        val better = FoodProduct(
            barcode = "20000000",
            name = "Oat Cereal",
            nutriScoreGrade = NutriScoreGrade.A,
            nutritionPer100 = NutrientFacts(totalSugarsG = 6.0, fiberG = 9.0)
        )
        val ranked = NutritionAnalysisEngine.rankAlternatives(target, listOf(better), "Breakfast cereals")
        assertEquals(1, ranked.size)
        assertTrue(ranked.first().reasons.any { it.contains("18g less sugar") })
    }
}
