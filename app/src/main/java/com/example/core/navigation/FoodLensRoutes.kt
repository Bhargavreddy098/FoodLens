package com.example.core.navigation

object FoodLensRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val HISTORY = "history"
    const val SCAN = "scan"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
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
