package com.example.core.navigation

object FoodLensRoutes {
    // 5 primary destinations
    const val HOME = "home"           // Today dashboard
    const val HISTORY = "history"     // Diary / Scans history
    const val INSIGHTS = "insights"   // Analytics, weight progress, weekly AI insights
    const val PROFILE = "profile"     // Profile & settings

    // Capture & Adaptive Meal Intelligence
    const val SCAN = "scan"
    const val AI_MEAL_RESULT = "ai_meal_result"
    const val DESCRIBE_MEAL = "describe_meal"
    const val FOOD_SEARCH = "food_search"
    const val QUICK_ADD = "quick_add"
    const val SAVED_MEALS = "saved_meals"

    // Daily tracking loggers (Cal AI screenshot #1 & #2 style)
    const val EXERCISE = "exercise"
    const val WATER = "water"
    const val WEIGHT = "weight"
    const val NUTRITION_GOALS = "nutrition_goals"

    // Existing FoodLens barcode & label features preserved
    const val DISCOVER = "discover"
    const val FAVORITES = "favorites"
    const val PRODUCT_DETAIL = "product/{barcode}"
    const val LABEL_SCANNER = "label_scanner/{barcode}"
    const val COMPARE = "compare"
    const val ALTERNATIVES = "alternatives/{barcode}"
    const val DIETARY_PREFERENCES = "dietary_preferences"
    const val ABOUT_INFO = "about_info/{topic}"

    fun productDetail(barcode: String): String = "product/$barcode"
    fun labelScanner(barcode: String): String = "label_scanner/$barcode"
    fun alternatives(barcode: String): String = "alternatives/$barcode"
    fun aboutInfo(topic: String): String = "about_info/$topic"
}
