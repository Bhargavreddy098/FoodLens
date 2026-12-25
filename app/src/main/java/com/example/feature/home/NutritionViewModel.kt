package com.example.feature.home

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.UiState
import com.example.data.local.AppPreferencesDataStore
import com.example.data.remote.AdaptiveMealAiService
import com.example.data.repository.NutritionRepository
import com.example.domain.model.AdaptiveMealAnalysis
import com.example.domain.model.AiNutritionInsightReport
import com.example.domain.model.ExerciseLogRecord
import com.example.domain.model.MealLogRecord
import com.example.domain.model.MealSlot
import com.example.domain.model.RegionalFoodReference
import com.example.domain.model.SavedMealMemory
import com.example.domain.model.ServingUnit
import com.example.domain.model.UserNutritionTargets
import com.example.domain.model.WaterLogRecord
import com.example.domain.model.WeightLogRecord
import com.example.domain.model.shiftDateKey
import com.example.domain.model.todayDateKey
import com.example.domain.nutrition.NutritionCalculationEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

/**
 * Coordinates daily nutrition tracking, Adaptive Meal Intelligence analysis,
 * Personal Meal Memory, hydration, exercise, weight, and grounded AI insights.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModel(
    private val nutritionRepo: NutritionRepository,
    private val prefsStore: AppPreferencesDataStore,
    private val aiService: AdaptiveMealAiService
) : ViewModel() {

    private val _selectedDateKey = MutableStateFlow(todayDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    val mealsForDate: StateFlow<List<MealLogRecord>> = _selectedDateKey
        .flatMapLatest { nutritionRepo.observeMealsForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentMeals90d: StateFlow<List<MealLogRecord>> =
        nutritionRepo.observeMealsInRange(
            startDateKey = shiftDateKey(todayDateKey(), -89),
            endDateKey = todayDateKey()
        ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val savedMemories: StateFlow<List<SavedMealMemory>> =
        nutritionRepo.observeSavedMemories()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val waterForDate: StateFlow<List<WaterLogRecord>> = _selectedDateKey
        .flatMapLatest { nutritionRepo.observeWaterForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val exerciseForDate: StateFlow<List<ExerciseLogRecord>> = _selectedDateKey
        .flatMapLatest { nutritionRepo.observeExerciseForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allWeights: StateFlow<List<WeightLogRecord>> =
        nutritionRepo.observeAllWeights()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _analysisState = MutableStateFlow<UiState<AdaptiveMealAnalysis>>(UiState.Idle)
    val analysisState: StateFlow<UiState<AdaptiveMealAnalysis>> = _analysisState.asStateFlow()

    private val _insightState = MutableStateFlow<UiState<AiNutritionInsightReport>>(UiState.Idle)
    val insightState: StateFlow<UiState<AiNutritionInsightReport>> = _insightState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _lastDeletedMeal = MutableStateFlow<MealLogRecord?>(null)
    val lastDeletedMeal: StateFlow<MealLogRecord?> = _lastDeletedMeal.asStateFlow()

    fun suggestedMealSlot(): MealSlot {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..10 -> MealSlot.BREAKFAST
            in 11..15 -> MealSlot.LUNCH
            in 16..17 -> MealSlot.SNACK
            in 18..22 -> MealSlot.DINNER
            else -> MealSlot.SNACK
        }
    }

    fun shiftDate(deltaDays: Int) {
        val next = shiftDateKey(_selectedDateKey.value, deltaDays)
        val today = todayDateKey()
        _selectedDateKey.value = if (next > today) today else next
    }

    fun analyzeMealPhoto(bitmap: Bitmap, localImageUri: String?) {
        _analysisState.value = UiState.Loading
        viewModelScope.launch {
            val result = aiService.analyzeMealPhoto(
                bitmap = bitmap,
                localImageUri = localImageUri,
                savedMemories = savedMemories.value
            )
            result.fold(
                onSuccess = { analysis ->
                    _analysisState.value = UiState.Success(analysis)
                    prefsStore.incrementMonthlyAiScans()
                },
                onFailure = { error ->
                    _analysisState.value = UiState.Error(
                        error.message ?: "Could not analyze meal photo. Please try again or log manually."
                    )
                }
            )
        }
    }

    fun analyzeMealDescription(description: String) {
        if (description.trim().length < 3) return
        _analysisState.value = UiState.Loading
        viewModelScope.launch {
            val result = aiService.analyzeMealDescription(
                description = description.trim(),
                savedMemories = savedMemories.value
            )
            result.fold(
                onSuccess = { analysis ->
                    _analysisState.value = UiState.Success(analysis)
                    prefsStore.incrementMonthlyAiScans()
                },
                onFailure = { error ->
                    _analysisState.value = UiState.Error(
                        error.message ?: "Could not analyze meal description. Please try again or search foods."
                    )
                }
            )
        }
    }

    fun updateAnalysis(updated: AdaptiveMealAnalysis) {
        _analysisState.value = UiState.Success(updated)
    }

    fun applySavedMemory(memory: SavedMealMemory) {
        val current = (_analysisState.value as? UiState.Success)?.data
        val updated = AdaptiveMealAnalysis(
            analysisId = current?.analysisId ?: "mem_${UUID.randomUUID().toString().take(8)}",
            mealName = memory.name,
            detectedCuisine = memory.cuisine ?: current?.detectedCuisine,
            cookingMethod = memory.cookingMethod ?: current?.cookingMethod,
            localImageUri = current?.localImageUri ?: memory.localImageUri,
            ingredients = memory.ingredients,
            clarifications = emptyList(),
            matchedMemoryId = null,
            matchedMemoryName = memory.name,
            recognitionConfidence = 1.0,
            portionUncertaintyNote = "Using your previously confirmed meal memory quantities.",
            modelVersion = "Personal Meal Memory"
        )
        _analysisState.value = UiState.Success(updated)
    }

    fun confirmLogMeal(
        analysis: AdaptiveMealAnalysis,
        slot: MealSlot,
        saveToMemory: Boolean,
        onLogged: () -> Unit
    ) {
        viewModelScope.launch {
            val totals = NutritionCalculationEngine.aggregateIngredients(analysis.ingredients)
            val range = NutritionCalculationEngine.sumRangeCalories(analysis.ingredients)
            val mealRecord = MealLogRecord(
                id = "meal_${UUID.randomUUID().toString().take(12)}",
                dateKey = _selectedDateKey.value,
                slot = slot,
                name = analysis.mealName,
                sourceType = if (analysis.localImageUri != null) "ai_photo" else "nl_text",
                sourceRef = analysis.analysisId,
                localImageUri = analysis.localImageUri,
                calories = totals.calories ?: 0.0,
                proteinG = totals.proteinG,
                carbsG = totals.carbsG,
                fatG = totals.fatG,
                fiberG = totals.fiberG,
                sugarG = totals.sugarG,
                sodiumMg = totals.sodiumMg,
                minCaloriesEstimate = range.first,
                maxCaloriesEstimate = range.second,
                uncertaintyNote = analysis.portionUncertaintyNote,
                ingredients = analysis.ingredients
            )
            nutritionRepo.saveMeal(mealRecord)

            if (saveToMemory) {
                val memory = SavedMealMemory(
                    id = "mem_${UUID.randomUUID().toString().take(10)}",
                    name = analysis.mealName,
                    cuisine = analysis.detectedCuisine,
                    cookingMethod = analysis.cookingMethod,
                    ingredients = analysis.ingredients,
                    totalCalories = totals.calories ?: 0.0,
                    totalProteinG = totals.proteinG,
                    totalCarbsG = totals.carbsG,
                    totalFatG = totals.fatG,
                    localImageUri = analysis.localImageUri
                )
                nutritionRepo.saveMemory(memory)
            }

            _statusMessage.value = if (saveToMemory) {
                "Logged ${analysis.mealName} & saved to meal memory"
            } else {
                "Logged ${analysis.mealName}"
            }
            _analysisState.value = UiState.Idle
            onLogged()
        }
    }

    fun logFoodReference(
        ref: RegionalFoodReference,
        amount: Double,
        unit: ServingUnit,
        slot: MealSlot,
        onLogged: () -> Unit
    ) {
        viewModelScope.launch {
            val ing = NutritionCalculationEngine.ingredientFromReference(ref, amount, unit)
            val macros = ing.calculatedMacros()
            nutritionRepo.saveMeal(
                MealLogRecord(
                    id = "meal_${UUID.randomUUID().toString().take(12)}",
                    dateKey = _selectedDateKey.value,
                    slot = slot,
                    name = ref.name,
                    sourceType = "database",
                    sourceRef = ref.id,
                    calories = macros.calories ?: 0.0,
                    proteinG = macros.proteinG,
                    carbsG = macros.carbsG,
                    fatG = macros.fatG,
                    fiberG = macros.fiberG,
                    sugarG = macros.sugarG,
                    sodiumMg = macros.sodiumMg,
                    ingredients = listOf(ing)
                )
            )
            _statusMessage.value = "Logged ${ref.name}"
            onLogged()
        }
    }

    fun quickAddCalories(
        name: String,
        calories: Double,
        protein: Double?,
        carbs: Double?,
        fat: Double?,
        slot: MealSlot,
        onLogged: () -> Unit
    ) {
        viewModelScope.launch {
            nutritionRepo.saveMeal(
                MealLogRecord(
                    id = "meal_${UUID.randomUUID().toString().take(12)}",
                    dateKey = _selectedDateKey.value,
                    slot = slot,
                    name = name,
                    sourceType = "quick_add",
                    calories = calories,
                    proteinG = protein,
                    carbsG = carbs,
                    fatG = fat
                )
            )
            _statusMessage.value = "Added $name (${calories.toInt()} cal)"
            onLogged()
        }
    }

    fun logSavedMemory(memory: SavedMealMemory, slot: MealSlot, onLogged: () -> Unit) {
        viewModelScope.launch {
            nutritionRepo.saveMeal(
                MealLogRecord(
                    id = "meal_${UUID.randomUUID().toString().take(12)}",
                    dateKey = _selectedDateKey.value,
                    slot = slot,
                    name = memory.name,
                    sourceType = "saved_memory",
                    sourceRef = memory.id,
                    localImageUri = memory.localImageUri,
                    calories = memory.totalCalories,
                    proteinG = memory.totalProteinG,
                    carbsG = memory.totalCarbsG,
                    fatG = memory.totalFatG,
                    ingredients = memory.ingredients
                )
            )
            nutritionRepo.saveMemory(
                memory.copy(
                    useCount = memory.useCount + 1,
                    lastUsedEpochMs = System.currentTimeMillis()
                )
            )
            _statusMessage.value = "Logged ${memory.name}"
            onLogged()
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            nutritionRepo.deleteMemory(id)
            _statusMessage.value = "Removed saved meal"
        }
    }

    fun deleteMeal(meal: MealLogRecord) {
        viewModelScope.launch {
            _lastDeletedMeal.value = meal
            nutritionRepo.deleteMeal(meal.id)
        }
    }

    fun undoDeleteMeal() {
        val meal = _lastDeletedMeal.value ?: return
        viewModelScope.launch {
            nutritionRepo.saveMeal(meal)
            _lastDeletedMeal.value = null
            _statusMessage.value = "Restored ${meal.name}"
        }
    }

    fun clearLastDeletedMeal() {
        _lastDeletedMeal.value = null
    }

    fun logWater(amountMl: Int) {
        viewModelScope.launch {
            nutritionRepo.logWater(
                WaterLogRecord(
                    id = "wtr_${UUID.randomUUID().toString().take(10)}",
                    dateKey = _selectedDateKey.value,
                    amountMl = amountMl
                )
            )
            _statusMessage.value = "Added +${amountMl}ml water"
        }
    }

    fun deleteWater(id: String) {
        viewModelScope.launch {
            nutritionRepo.deleteWater(id)
        }
    }

    fun logExercise(
        activityName: String,
        activityType: String,
        intensity: String,
        durationMin: Int,
        burnedKcal: Int,
        isManualOverride: Boolean,
        onLogged: () -> Unit
    ) {
        viewModelScope.launch {
            nutritionRepo.logExercise(
                ExerciseLogRecord(
                    id = "ex_${UUID.randomUUID().toString().take(10)}",
                    dateKey = _selectedDateKey.value,
                    activityName = activityName,
                    activityType = activityType,
                    intensityLevel = intensity,
                    durationMinutes = durationMin,
                    caloriesBurned = burnedKcal,
                    isManualOverride = isManualOverride
                )
            )
            _statusMessage.value = "Logged $activityName ($burnedKcal cal burned)"
            onLogged()
        }
    }

    fun deleteExercise(id: String) {
        viewModelScope.launch {
            nutritionRepo.deleteExercise(id)
        }
    }

    fun logWeight(weightKg: Double, note: String?) {
        viewModelScope.launch {
            nutritionRepo.logWeight(
                WeightLogRecord(
                    id = "wt_${UUID.randomUUID().toString().take(10)}",
                    dateKey = _selectedDateKey.value,
                    weightKg = weightKg,
                    note = note
                )
            )
            _statusMessage.value = "Weight saved"
        }
    }

    fun deleteWeight(id: String) {
        viewModelScope.launch {
            nutritionRepo.deleteWeight(id)
        }
    }

    fun generateInsights(
        meals: List<MealLogRecord>,
        calorieTarget: Int,
        proteinTargetG: Int,
        rangeLabel: String,
        daysInRange: Int
    ) {
        _insightState.value = UiState.Loading
        viewModelScope.launch {
            val result = aiService.generateInsights(
                meals = meals,
                calorieTarget = calorieTarget,
                proteinTargetG = proteinTargetG,
                rangeLabel = rangeLabel,
                daysInRange = daysInRange
            )
            _insightState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Could not generate insights right now.") }
            )
        }
    }

    fun saveNutritionTargets(targets: UserNutritionTargets, onSaved: () -> Unit) {
        viewModelScope.launch {
            prefsStore.saveNutritionTargets(targets)
            _statusMessage.value = "Nutrition goals saved"
            onSaved()
        }
    }

    fun clearAllNutritionData() {
        viewModelScope.launch {
            nutritionRepo.clearAllNutritionData()
            _analysisState.value = UiState.Idle
            _insightState.value = UiState.Idle
        }
    }

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }
}
