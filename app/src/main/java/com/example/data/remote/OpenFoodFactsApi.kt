package com.example.data.remote

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit

interface OpenFoodFactsApi {

    @GET("api/v2/product/{barcode}.json")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String = DEFAULT_FIELDS
    ): OffProductResponse

    @GET("cgi/search.pl")
    suspend fun searchProducts(
        @Query("search_terms") query: String,
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 15,
        @Query("fields") fields: String = DEFAULT_FIELDS
    ): OffSearchResponse

    @GET("api/v2/search")
    suspend fun searchByCategory(
        @Query("categories_tags_en") categoryTag: String,
        @Query("sort_by") sortBy: String = "nutriscore_score",
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("fields") fields: String = DEFAULT_FIELDS
    ): OffSearchResponse

    companion object {
        const val BASE_URL = "https://world.openfoodfacts.org/"
        const val USER_AGENT = "FoodLens-Android/1.0 (https://world.openfoodfacts.org; support@foodlens.app)"

        const val DEFAULT_FIELDS =
            "code,product_name,product_name_en,brands,image_front_url,image_url," +
                "quantity,product_quantity,product_quantity_unit,serving_size,serving_quantity,serving_quantity_unit," +
                "categories,categories_tags,ingredients_text,ingredients_text_en,ingredients_tags," +
                "allergens_tags,allergens_from_ingredients,traces_tags,additives_tags," +
                "labels_tags,countries_tags,nutriscore_grade,nova_group,last_modified_t,nutriments"

        fun create(isDebug: Boolean = false): OpenFoodFactsApi {
            val userAgentInterceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            val logger = HttpLoggingInterceptor().apply {
                level = if (isDebug) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(userAgentInterceptor)
                .addInterceptor(logger)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(OpenFoodFactsApi::class.java)
        }
    }
}
