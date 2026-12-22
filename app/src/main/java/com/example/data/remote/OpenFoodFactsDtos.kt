package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OffProductResponse(
    val code: String? = null,
    val status: Int? = null,
    @Json(name = "status_verbose") val statusVerbose: String? = null,
    val product: OffProductDto? = null
)

@JsonClass(generateAdapter = true)
data class OffSearchResponse(
    val count: Int? = null,
    val page: Int? = null,
    @Json(name = "page_size") val pageSize: Int? = null,
    val products: List<OffProductDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OffProductDto(
    val code: String? = null,
    @Json(name = "product_name") val productName: String? = null,
    @Json(name = "product_name_en") val productNameEn: String? = null,
    val brands: String? = null,
    @Json(name = "image_front_url") val imageFrontUrl: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    val quantity: String? = null,
    @Json(name = "product_quantity") val productQuantity: Any? = null,
    @Json(name = "product_quantity_unit") val productQuantityUnit: String? = null,
    @Json(name = "serving_size") val servingSize: String? = null,
    @Json(name = "serving_quantity") val servingQuantity: Any? = null,
    @Json(name = "serving_quantity_unit") val servingQuantityUnit: String? = null,
    val categories: String? = null,
    @Json(name = "categories_tags") val categoriesTags: List<String>? = null,
    @Json(name = "ingredients_text") val ingredientsText: String? = null,
    @Json(name = "ingredients_text_en") val ingredientsTextEn: String? = null,
    @Json(name = "ingredients_tags") val ingredientsTags: List<String>? = null,
    @Json(name = "allergens_tags") val allergensTags: List<String>? = null,
    @Json(name = "allergens_from_ingredients") val allergensFromIngredients: String? = null,
    @Json(name = "traces_tags") val tracesTags: List<String>? = null,
    @Json(name = "additives_tags") val additivesTags: List<String>? = null,
    @Json(name = "labels_tags") val labelsTags: List<String>? = null,
    @Json(name = "countries_tags") val countriesTags: List<String>? = null,
    @Json(name = "nutriscore_grade") val nutriscoreGrade: String? = null,
    @Json(name = "nova_group") val novaGroup: Any? = null,
    @Json(name = "last_modified_t") val lastModifiedT: Long? = null,
    val nutriments: Map<String, Any?>? = null
)
