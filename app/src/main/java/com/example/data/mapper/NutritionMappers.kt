package com.example.data.mapper

import com.example.core.database.ExerciseLogEntity
import com.example.core.database.MealLogEntity
import com.example.core.database.SavedMealMemoryEntity
import com.example.core.database.WaterLogEntity
import com.example.core.database.WeightLogEntity
import com.example.domain.model.ExerciseLogRecord
import com.example.domain.model.MealIngredientEstimate
import com.example.domain.model.MealLogRecord
import com.example.domain.model.MealSlot
import com.example.domain.model.SavedMealMemory
import com.example.domain.model.ServingUnit
import com.example.domain.model.WaterLogRecord
import com.example.domain.model.WeightLogRecord
import org.json.JSONArray
import org.json.JSONObject

object NutritionJsonCodec {

    fun encodeIngredients(items: List<MealIngredientEstimate>): String {
        val arr = JSONArray()
        items.forEach { ing ->
            arr.put(JSONObject().apply {
                put("id", ing.id)
                put("name", ing.name)
                put("quantityGrams", ing.quantityGrams)
                put("minPlausibleGrams", ing.minPlausibleGrams)
                put("maxPlausibleGrams", ing.maxPlausibleGrams)
                put("unit", ing.unit.id)
                put("unitAmount", ing.unitAmount)
                put("cookingMethod", ing.cookingMethod ?: JSONObject.NULL)
                put("caloriesPer100g", ing.caloriesPer100g ?: JSONObject.NULL)
                put("proteinPer100g", ing.proteinPer100g ?: JSONObject.NULL)
                put("carbsPer100g", ing.carbsPer100g ?: JSONObject.NULL)
                put("fatPer100g", ing.fatPer100g ?: JSONObject.NULL)
                put("fiberPer100g", ing.fiberPer100g ?: JSONObject.NULL)
                put("sugarPer100g", ing.sugarPer100g ?: JSONObject.NULL)
                put("sodiumMgPer100g", ing.sodiumMgPer100g ?: JSONObject.NULL)
                put("sourceId", ing.sourceId)
                put("recognitionConfidence", ing.recognitionConfidence)
                put("uncertaintyNote", ing.uncertaintyNote ?: JSONObject.NULL)
            })
        }
        return arr.toString()
    }

    fun decodeIngredients(raw: String): List<MealIngredientEstimate> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                MealIngredientEstimate(
                    id = obj.optString("id", "ing_$idx"),
                    name = obj.optString("name", "Ingredient"),
                    quantityGrams = obj.optDouble("quantityGrams", 0.0),
                    minPlausibleGrams = obj.optDouble("minPlausibleGrams", 0.0),
                    maxPlausibleGrams = obj.optDouble("maxPlausibleGrams", 0.0),
                    unit = ServingUnit.fromId(obj.optString("unit")),
                    unitAmount = obj.optDouble("unitAmount", obj.optDouble("quantityGrams", 0.0)),
                    cookingMethod = obj.optNullableString("cookingMethod"),
                    caloriesPer100g = obj.optNullableDouble("caloriesPer100g"),
                    proteinPer100g = obj.optNullableDouble("proteinPer100g"),
                    carbsPer100g = obj.optNullableDouble("carbsPer100g"),
                    fatPer100g = obj.optNullableDouble("fatPer100g"),
                    fiberPer100g = obj.optNullableDouble("fiberPer100g"),
                    sugarPer100g = obj.optNullableDouble("sugarPer100g"),
                    sodiumMgPer100g = obj.optNullableDouble("sodiumMgPer100g"),
                    sourceId = obj.optString("sourceId", "reference_estimate"),
                    recognitionConfidence = obj.optDouble("recognitionConfidence", 0.7),
                    uncertaintyNote = obj.optNullableString("uncertaintyNote")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun JSONObject.optNullableDouble(key: String): Double? =
        if (!has(key) || isNull(key)) null else optDouble(key).takeIf { !it.isNaN() }

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
}

fun MealLogEntity.toDomain(): MealLogRecord = MealLogRecord(
    id = id,
    dateKey = dateKey,
    slot = MealSlot.fromId(slot),
    name = name,
    sourceType = sourceType,
    sourceRef = sourceRef,
    localImageUri = localImageUri,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG,
    fiberG = fiberG,
    sugarG = sugarG,
    sodiumMg = sodiumMg,
    minCaloriesEstimate = minCaloriesEstimate,
    maxCaloriesEstimate = maxCaloriesEstimate,
    uncertaintyNote = uncertaintyNote,
    ingredients = NutritionJsonCodec.decodeIngredients(ingredientsJson),
    isSynced = isSynced,
    loggedAtEpochMs = loggedAtEpochMs
)

fun MealLogRecord.toEntity(): MealLogEntity = MealLogEntity(
    id = id,
    dateKey = dateKey,
    slot = slot.id,
    name = name,
    sourceType = sourceType,
    sourceRef = sourceRef,
    localImageUri = localImageUri,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG,
    fiberG = fiberG,
    sugarG = sugarG,
    sodiumMg = sodiumMg,
    minCaloriesEstimate = minCaloriesEstimate,
    maxCaloriesEstimate = maxCaloriesEstimate,
    uncertaintyNote = uncertaintyNote,
    ingredientsJson = NutritionJsonCodec.encodeIngredients(ingredients),
    isSynced = isSynced,
    loggedAtEpochMs = loggedAtEpochMs
)

fun SavedMealMemoryEntity.toDomain(): SavedMealMemory = SavedMealMemory(
    id = id,
    name = name,
    cuisine = cuisine,
    cookingMethod = cookingMethod,
    servingSizeLabel = servingSizeLabel,
    ingredients = NutritionJsonCodec.decodeIngredients(ingredientsJson),
    totalCalories = totalCalories,
    totalProteinG = totalProteinG,
    totalCarbsG = totalCarbsG,
    totalFatG = totalFatG,
    localImageUri = localImageUri,
    useCount = useCount,
    lastUsedEpochMs = lastUsedEpochMs
)

fun SavedMealMemory.toEntity(): SavedMealMemoryEntity = SavedMealMemoryEntity(
    id = id,
    name = name,
    cuisine = cuisine,
    cookingMethod = cookingMethod,
    servingSizeLabel = servingSizeLabel,
    ingredientsJson = NutritionJsonCodec.encodeIngredients(ingredients),
    totalCalories = totalCalories,
    totalProteinG = totalProteinG,
    totalCarbsG = totalCarbsG,
    totalFatG = totalFatG,
    localImageUri = localImageUri,
    useCount = useCount,
    lastUsedEpochMs = lastUsedEpochMs
)

fun WaterLogEntity.toDomain(): WaterLogRecord = WaterLogRecord(id, dateKey, amountMl, loggedAtEpochMs)
fun WaterLogRecord.toEntity(): WaterLogEntity = WaterLogEntity(id, dateKey, amountMl, loggedAtEpochMs)

fun ExerciseLogEntity.toDomain(): ExerciseLogRecord = ExerciseLogRecord(
    id, dateKey, activityName, activityType, intensityLevel, durationMinutes, caloriesBurned, isManualOverride, loggedAtEpochMs
)
fun ExerciseLogRecord.toEntity(): ExerciseLogEntity = ExerciseLogEntity(
    id, dateKey, activityName, activityType, intensityLevel, durationMinutes, caloriesBurned, isManualOverride, loggedAtEpochMs
)

fun WeightLogEntity.toDomain(): WeightLogRecord = WeightLogRecord(id, dateKey, weightKg, note, loggedAtEpochMs)
fun WeightLogRecord.toEntity(): WeightLogEntity = WeightLogEntity(id, dateKey, weightKg, note, loggedAtEpochMs)
