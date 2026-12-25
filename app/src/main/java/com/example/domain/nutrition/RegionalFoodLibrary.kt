package com.example.domain.nutrition

import com.example.domain.model.RegionalFoodReference
import com.example.domain.model.ServingUnit

/**
 * Curated offline-ready regional food reference library spanning South Indian, North Indian,
 * East Asian, Mexican, Mediterranean, Middle Eastern, American, and homemade staples.
 * Values represent typical published USDA FoodData Central / IFCT averages per 100g.
 */
object RegionalFoodLibrary {

    val all: List<RegionalFoodReference> = listOf(
        // South Indian
        RegionalFoodReference("si_idli", "Idli (steamed)", "South Indian", "Breakfast", "Cooked", 156.0, 4.9, 32.0, 0.4, 2.0, 0.4, 220.0, ServingUnit.PIECE, 45.0, 1.0, "IFCT Ref"),
        RegionalFoodReference("si_dosa", "Plain Dosa", "South Indian", "Breakfast", "Cooked", 168.0, 3.9, 29.0, 3.7, 1.8, 0.5, 290.0, ServingUnit.PIECE, 100.0, 1.0, "IFCT Ref"),
        RegionalFoodReference("si_masala_dosa", "Masala Dosa", "South Indian", "Breakfast", "Prepared", 195.0, 4.1, 30.5, 6.2, 2.6, 1.1, 340.0, ServingUnit.PIECE, 165.0, 1.0, "IFCT Ref"),
        RegionalFoodReference("si_sambar", "Sambar (lentil & vegetable)", "South Indian", "Curry", "Cooked", 55.0, 2.6, 8.2, 1.3, 2.1, 1.6, 260.0, ServingUnit.BOWL, 200.0, 1.02, "IFCT Ref"),
        RegionalFoodReference("si_rasam", "Rasam", "South Indian", "Soup", "Cooked", 28.0, 0.8, 4.5, 0.7, 0.7, 0.9, 290.0, ServingUnit.BOWL, 180.0, 1.01, "IFCT Ref"),
        RegionalFoodReference("si_coconut_chutney", "Coconut Chutney", "South Indian", "Chutney", "Prepared", 162.0, 2.4, 6.8, 14.0, 3.8, 2.2, 310.0, ServingUnit.TBSP, 20.0, 1.04, "IFCT Ref"),
        RegionalFoodReference("si_pongal", "Ven Pongal", "South Indian", "Breakfast", "Cooked", 148.0, 4.1, 21.0, 5.2, 1.5, 0.3, 240.0, ServingUnit.BOWL, 220.0, 0.98, "IFCT Ref"),
        RegionalFoodReference("si_upma", "Rava Upma", "South Indian", "Breakfast", "Cooked", 136.0, 3.2, 21.5, 4.1, 1.8, 0.8, 285.0, ServingUnit.BOWL, 180.0, 0.9, "IFCT Ref"),

        // North Indian
        RegionalFoodReference("ni_chapati", "Chapati / Whole wheat roti", "North Indian", "Bread", "Cooked", 264.0, 8.8, 48.0, 3.8, 6.5, 1.0, 210.0, ServingUnit.PIECE, 40.0, 1.0, "IFCT Ref"),
        RegionalFoodReference("ni_dal_tadka", "Dal Tadka (yellow lentils)", "North Indian", "Curry", "Cooked", 118.0, 6.1, 15.2, 3.6, 3.9, 1.2, 320.0, ServingUnit.BOWL, 200.0, 1.02, "IFCT Ref"),
        RegionalFoodReference("ni_paneer_bhurji", "Paneer (fresh Indian cheese)", "North Indian", "Protein", "Raw", 265.0, 18.3, 3.4, 20.8, 0.0, 2.6, 22.0, ServingUnit.GRAM, 100.0, 1.0, "IFCT Ref"),
        RegionalFoodReference("ni_palak_paneer", "Palak Paneer", "North Indian", "Curry", "Cooked", 142.0, 7.6, 5.8, 10.1, 2.4, 1.3, 360.0, ServingUnit.BOWL, 200.0, 1.03, "IFCT Ref"),
        RegionalFoodReference("ni_chicken_biryani", "Chicken Biryani", "North Indian", "Rice", "Cooked", 174.0, 9.8, 21.2, 5.5, 1.2, 0.8, 390.0, ServingUnit.BOWL, 280.0, 0.88, "IFCT Ref"),
        RegionalFoodReference("ni_rajma", "Rajma Masala (kidney beans)", "North Indian", "Curry", "Cooked", 128.0, 5.9, 18.4, 3.4, 5.2, 1.5, 310.0, ServingUnit.BOWL, 200.0, 1.04, "IFCT Ref"),
        RegionalFoodReference("ni_chole", "Chole (chickpea curry)", "North Indian", "Curry", "Cooked", 145.0, 6.4, 20.5, 4.2, 5.4, 2.1, 345.0, ServingUnit.BOWL, 200.0, 1.04, "IFCT Ref"),
        RegionalFoodReference("ni_curd", "Plain Curd / Dahi", "North Indian", "Dairy", "Fresh", 61.0, 3.5, 4.7, 3.3, 0.0, 4.7, 46.0, ServingUnit.BOWL, 150.0, 1.05, "IFCT / USDA"),
        RegionalFoodReference("ni_ghee", "Desi Ghee", "North Indian", "Cooking Fat", "Clarified", 900.0, 0.0, 0.0, 99.8, 0.0, 0.0, 0.0, ServingUnit.TSP, 4.6, 0.92, "IFCT / USDA"),

        // Grains & Homemade Basics
        RegionalFoodReference("st_rice_cooked", "Steamed White Rice", "International", "Grain", "Cooked", 130.0, 2.7, 28.2, 0.3, 0.4, 0.1, 1.0, ServingUnit.BOWL, 158.0, 0.85, "USDA FDC"),
        RegionalFoodReference("st_brown_rice", "Cooked Brown Rice", "International", "Grain", "Cooked", 123.0, 2.7, 25.6, 1.0, 1.6, 0.2, 4.0, ServingUnit.BOWL, 165.0, 0.85, "USDA FDC"),
        RegionalFoodReference("st_oats_dry", "Rolled Oats (dry)", "International", "Breakfast", "Raw", 389.0, 16.9, 66.3, 6.9, 10.6, 0.9, 2.0, ServingUnit.GRAM, 50.0, 0.41, "USDA FDC"),
        RegionalFoodReference("st_milk_whole", "Whole Milk", "International", "Dairy", "Liquid", 61.0, 3.2, 4.8, 3.3, 0.0, 5.0, 43.0, ServingUnit.ML, 200.0, 1.03, "USDA FDC"),
        RegionalFoodReference("st_whey", "Whey Protein Isolate", "International", "Supplement", "Dry", 370.0, 80.0, 5.0, 2.0, 0.0, 2.0, 190.0, ServingUnit.GRAM, 30.0, 0.45, "USDA Ref"),
        RegionalFoodReference("st_almonds", "Almonds", "International", "Nuts", "Raw", 579.0, 21.2, 21.6, 49.9, 12.5, 4.4, 1.0, ServingUnit.GRAM, 15.0, 0.6, "USDA FDC"),
        RegionalFoodReference("st_walnuts", "Walnuts", "International", "Nuts", "Raw", 654.0, 15.2, 13.7, 65.2, 6.7, 2.6, 2.0, ServingUnit.GRAM, 15.0, 0.5, "USDA FDC"),
        RegionalFoodReference("st_dates", "Medjool Dates", "Middle Eastern", "Fruit", "Raw", 277.0, 1.8, 75.0, 0.2, 6.7, 66.5, 1.0, ServingUnit.PIECE, 24.0, 1.0, "USDA FDC"),
        RegionalFoodReference("st_egg", "Boiled Egg", "International", "Protein", "Cooked", 155.0, 12.6, 1.1, 10.6, 0.0, 1.1, 124.0, ServingUnit.PIECE, 50.0, 1.0, "USDA FDC"),
        RegionalFoodReference("st_chicken_grilled", "Grilled Chicken Breast", "International", "Protein", "Cooked", 165.0, 31.0, 0.0, 3.6, 0.0, 0.0, 74.0, ServingUnit.GRAM, 150.0, 1.0, "USDA FDC"),
        RegionalFoodReference("st_banana", "Banana", "International", "Fruit", "Raw", 89.0, 1.1, 22.8, 0.3, 2.6, 12.2, 1.0, ServingUnit.PIECE, 118.0, 1.0, "USDA FDC"),
        RegionalFoodReference("st_olive_oil", "Olive Oil", "Mediterranean", "Cooking Fat", "Raw", 884.0, 0.0, 0.0, 100.0, 0.0, 0.0, 2.0, ServingUnit.TBSP, 13.8, 0.92, "USDA FDC"),

        // Mexican, East Asian, Mediterranean, Middle Eastern, American
        RegionalFoodReference("mx_chicken_taco", "Soft Chicken Taco", "Mexican", "Meal", "Prepared", 218.0, 13.5, 22.0, 8.2, 2.8, 1.8, 410.0, ServingUnit.PIECE, 110.0, 1.0, "USDA FDC"),
        RegionalFoodReference("mx_guacamole", "Guacamole", "Mexican", "Dip", "Prepared", 157.0, 2.0, 8.5, 14.3, 6.7, 0.7, 290.0, ServingUnit.TBSP, 30.0, 1.02, "USDA FDC"),
        RegionalFoodReference("ea_tofu", "Firm Tofu", "East Asian", "Protein", "Cooked", 144.0, 15.8, 3.9, 8.7, 2.3, 0.7, 14.0, ServingUnit.GRAM, 120.0, 1.0, "USDA FDC"),
        RegionalFoodReference("ea_miso_soup", "Miso Soup", "East Asian", "Soup", "Cooked", 35.0, 2.4, 3.8, 1.2, 0.8, 1.0, 420.0, ServingUnit.BOWL, 240.0, 1.01, "USDA FDC"),
        RegionalFoodReference("ea_fried_rice", "Vegetable Fried Rice", "East Asian", "Rice", "Cooked", 163.0, 3.6, 25.4, 5.2, 1.4, 1.1, 380.0, ServingUnit.BOWL, 200.0, 0.84, "USDA FDC"),
        RegionalFoodReference("md_hummus", "Hummus", "Middle Eastern", "Dip", "Prepared", 166.0, 7.9, 14.3, 9.6, 6.0, 0.3, 379.0, ServingUnit.TBSP, 30.0, 1.05, "USDA FDC"),
        RegionalFoodReference("md_falafel", "Falafel", "Middle Eastern", "Protein", "Cooked", 333.0, 13.3, 31.8, 17.8, 4.9, 0.0, 294.0, ServingUnit.PIECE, 25.0, 1.0, "USDA FDC"),
        RegionalFoodReference("med_greek_yogurt", "Greek Yogurt (plain)", "Mediterranean", "Dairy", "Fresh", 73.0, 10.0, 3.6, 1.9, 0.0, 3.2, 36.0, ServingUnit.BOWL, 170.0, 1.05, "USDA FDC"),
        RegionalFoodReference("med_quinoa", "Cooked Quinoa", "Mediterranean", "Grain", "Cooked", 120.0, 4.4, 21.3, 1.9, 2.8, 0.9, 7.0, ServingUnit.BOWL, 185.0, 0.85, "USDA FDC"),
        RegionalFoodReference("us_avocado_toast", "Avocado Toast (whole grain)", "American", "Breakfast", "Prepared", 232.0, 6.4, 22.8, 13.6, 6.2, 2.4, 260.0, ServingUnit.PIECE, 125.0, 1.0, "USDA Ref"),
        RegionalFoodReference("us_salmon", "Baked Salmon", "American", "Protein", "Cooked", 206.0, 22.1, 0.0, 12.4, 0.0, 0.0, 61.0, ServingUnit.GRAM, 140.0, 1.0, "USDA FDC")
    )

    fun search(query: String, cuisineFilter: String? = null): List<RegionalFoodReference> {
        val q = query.trim().lowercase()
        return all.filter { ref ->
            val matchesCuisine = cuisineFilter == null || cuisineFilter == "All" ||
                ref.cuisine.equals(cuisineFilter, ignoreCase = true)
            val matchesQuery = q.isBlank() ||
                ref.name.lowercase().contains(q) ||
                ref.cuisine.lowercase().contains(q) ||
                ref.category.lowercase().contains(q)
            matchesCuisine && matchesQuery
        }
    }

    val cuisines: List<String> = listOf("All") + all.map { it.cuisine }.distinct()
}
