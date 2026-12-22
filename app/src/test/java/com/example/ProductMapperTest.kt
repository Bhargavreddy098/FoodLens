package com.example

import com.example.data.mapper.ProductMapper
import com.example.data.remote.OffProductDto
import com.example.domain.nutrition.NutritionAnalysisEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductMapperTest {

    @Test
    fun `coconut oil with plant-based-foods-and-beverages umbrella tag is not a beverage`() {
        val dto = OffProductDto(
            code = "8901088050586",
            productName = "Parachute Coconut Oil",
            brands = "Parachute",
            categoriesTags = listOf(
                "en:plant-based-foods-and-beverages",
                "en:plant-based-foods",
                "en:fruit-based-foods-and-beverages",
                "en:fats",
                "en:vegetable-oils",
                "en:coconut-oils"
            ),
            productQuantityUnit = "ml",
            nutriscoreGrade = "unknown",
            novaGroup = 2,
            nutriments = null
        )

        val product = ProductMapper.mapOffProduct(dto)
        assertNotNull(product)
        assertFalse(product!!.isBeverage)
        assertEquals("100g", product.baseUnitLabel)
        assertNull(NutritionAnalysisEngine.computeFoodLensScore(product).score)
    }

    @Test
    fun `milk chocolate and steak are not misclassified as beverages`() {
        val choco = ProductMapper.mapOffProduct(
            OffProductDto(
                code = "1111111111111",
                productName = "Milk Chocolate Bar",
                categoriesTags = listOf("en:snacks", "en:milk-chocolates", "en:milk-chocolate")
            )
        )
        val steak = ProductMapper.mapOffProduct(
            OffProductDto(
                code = "2222222222222",
                productName = "Beef Steak",
                categoriesTags = listOf("en:meats", "en:beef-steaks")
            )
        )
        assertFalse(choco!!.isBeverage)
        assertFalse(steak!!.isBeverage)
    }

    @Test
    fun `explicit beverage categories including coconut water and low fat milk are beverages`() {
        val soda = ProductMapper.mapOffProduct(
            OffProductDto(
                code = "5449000000996",
                productName = "Cola",
                categoriesTags = listOf("en:beverages", "en:carbonated-drinks", "en:sodas")
            )
        )
        val coconutWater = ProductMapper.mapOffProduct(
            OffProductDto(
                code = "3333333333333",
                productName = "Coconut Water",
                categoriesTags = listOf("en:plant-based-foods-and-beverages", "en:coconut-water")
            )
        )
        val lowFatMilk = ProductMapper.mapOffProduct(
            OffProductDto(
                code = "4444444444444",
                productName = "Low Fat Milk",
                categoriesTags = listOf("en:dairies", "en:low-fat-milk")
            )
        )
        assertTrue(soda!!.isBeverage)
        assertTrue(coconutWater!!.isBeverage)
        assertTrue(lowFatMilk!!.isBeverage)
    }

    @Test
    fun `serving-only nutrition scales to per 100g when serving size has compatible unit`() {
        val dto = OffProductDto(
            code = "5555555555555",
            productName = "Serving Only Granola",
            servingSize = "50 g",
            servingQuantity = 50.0,
            servingQuantityUnit = "g",
            nutriscoreGrade = "unknown",
            nutriments = mapOf(
                "energy-kcal_serving" to 200.0,
                "fat_serving" to 5.0,
                "sugars_serving" to 8.0,
                "proteins_serving" to 4.0,
                "sodium_serving" to 0.1
            )
        )

        val product = ProductMapper.mapOffProduct(dto)!!
        assertEquals(400.0, product.nutritionPer100.energyKcal ?: 0.0, 0.1)
        assertEquals(10.0, product.nutritionPer100.totalFatG ?: 0.0, 0.1)
        assertEquals(16.0, product.nutritionPer100.totalSugarsG ?: 0.0, 0.1)
        assertEquals(8.0, product.nutritionPer100.proteinG ?: 0.0, 0.1)
        assertEquals(200.0, product.nutritionPer100.sodiumMg ?: 0.0, 0.1)
        assertNotNull(NutritionAnalysisEngine.computeFoodLensScore(product).score)
    }

    @Test
    fun `serving-only nutrition does not invent per 100g when serving unit is incompatible`() {
        val dto = OffProductDto(
            code = "6666666666666",
            productName = "Mystery Snack",
            servingSize = "1 bar",
            nutriscoreGrade = "unknown",
            nutriments = mapOf(
                "energy-kcal_serving" to 180.0,
                "fat_serving" to 6.0,
                "sugars_serving" to 9.0
            )
        )

        val product = ProductMapper.mapOffProduct(dto)!!
        assertNull(product.nutritionPer100.energyKcal)
        assertNull(product.nutritionPer100.totalFatG)
        assertNull(NutritionAnalysisEngine.computeFoodLensScore(product).score)
    }

    @Test
    fun `per 100g values take precedence over serving fallback`() {
        val dto = OffProductDto(
            code = "7777777777777",
            productName = "Dual Data Oat Bar",
            servingSize = "50 g",
            servingQuantity = 50.0,
            servingQuantityUnit = "g",
            nutriments = mapOf(
                "energy-kcal_100g" to 380.0,
                "energy-kcal_serving" to 210.0,
                "sugars_100g" to 12.0,
                "sugars_serving" to 9.0
            )
        )

        val product = ProductMapper.mapOffProduct(dto)!!
        assertEquals(380.0, product.nutritionPer100.energyKcal ?: 0.0, 0.1)
        assertEquals(12.0, product.nutritionPer100.totalSugarsG ?: 0.0, 0.1)
    }
}
