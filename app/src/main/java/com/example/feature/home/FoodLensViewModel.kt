package com.example.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.UiState
import com.example.data.local.AppPreferencesDataStore
import com.example.data.local.LocalAppSettings
import com.example.data.remote.FirestoreUserRepository
import com.example.data.remote.GeminiExplanationService
import com.example.data.repository.ProductLookupResult
import com.example.data.repository.ProductRepository
import com.example.domain.model.AiProductExplanation
import com.example.domain.model.AlternativeSuggestion
import com.example.domain.model.AppLanguage
import com.example.domain.model.FavoriteItem
import com.example.domain.model.FoodProduct
import com.example.domain.model.NutriScoreGrade
import com.example.domain.model.ProductComparisonResult
import com.example.domain.model.ScanHistoryItem
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserDietaryPreferences
import com.example.domain.nutrition.NutritionAnalysisEngine
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class FoodLensViewModel(
    private val productRepo: ProductRepository,
    private val prefsStore: AppPreferencesDataStore,
    private val firestoreRepo: FirestoreUserRepository,
    private val geminiService: GeminiExplanationService
) : ViewModel() {

    val settings: StateFlow<LocalAppSettings> = prefsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalAppSettings())

    val localHistory: StateFlow<List<ScanHistoryItem>> = productRepo.localHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val localFavorites: StateFlow<List<FavoriteItem>> = productRepo.localFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cachedProducts: StateFlow<Map<String, FoodProduct>> = productRepo.cachedProductsByBarcode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val _cloudHistory = MutableStateFlow<List<ScanHistoryItem>?>(null)
    val cloudHistory: StateFlow<List<ScanHistoryItem>?> = _cloudHistory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<UiState<List<FoodProduct>>>(UiState.Idle)
    val searchState: StateFlow<UiState<List<FoodProduct>>> = _searchState.asStateFlow()

    private val _productState = MutableStateFlow<ProductLookupResult?>(null)
    val productState: StateFlow<ProductLookupResult?> = _productState.asStateFlow()

    private val _isLoadingProduct = MutableStateFlow(false)
    val isLoadingProduct: StateFlow<Boolean> = _isLoadingProduct.asStateFlow()

    private val _aiState = MutableStateFlow<UiState<AiProductExplanation>>(UiState.Idle)
    val aiState: StateFlow<UiState<AiProductExplanation>> = _aiState.asStateFlow()

    private val _alternativesState = MutableStateFlow<UiState<List<AlternativeSuggestion>>>(UiState.Idle)
    val alternativesState: StateFlow<UiState<List<AlternativeSuggestion>>> = _alternativesState.asStateFlow()

    private val _compareLeft = MutableStateFlow<FoodProduct?>(null)
    val compareLeft: StateFlow<FoodProduct?> = _compareLeft.asStateFlow()

    private val _compareRight = MutableStateFlow<FoodProduct?>(null)
    val compareRight: StateFlow<FoodProduct?> = _compareRight.asStateFlow()

    private val _comparisonResult = MutableStateFlow<ProductComparisonResult?>(null)
    val comparisonResult: StateFlow<ProductComparisonResult?> = _comparisonResult.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isSubmittingReport = MutableStateFlow(false)
    val isSubmittingReport: StateFlow<Boolean> = _isSubmittingReport.asStateFlow()

    private var cloudSyncJob: Job? = null

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(400L)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.trim().length < 2) {
                        _searchState.value = UiState.Idle
                    } else {
                        performSearch(query)
                    }
                }
        }
    }

    private fun currentFirebaseUserOrNull() =
        runCatching { Firebase.auth.currentUser }.getOrNull()

    fun attachCloudSyncIfSignedIn() {
        val user = currentFirebaseUserOrNull() ?: return
        cloudSyncJob?.cancel()
        cloudSyncJob = viewModelScope.launch {
            val s = prefsStore.settingsFlow.first()
            firestoreRepo.ensureUserProfile(
                displayName = user.displayName ?: "FoodLens Member",
                preferredLanguage = s.language.code,
                country = s.country,
                theme = s.themeMode.id
            )
            firestoreRepo.observeScanHistory(50L)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                }
                .collect { items ->
                    _cloudHistory.value = items
                }
        }
    }

    fun clearCloudState() {
        cloudSyncJob?.cancel()
        cloudSyncJob = null
        _cloudHistory.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private suspend fun performSearch(query: String) {
        _searchState.value = UiState.Loading
        productRepo.searchProducts(query)
            .onSuccess { list -> _searchState.value = UiState.Success(list) }
            .onFailure { err -> _searchState.value = UiState.Error(err.message ?: "Search failed.") }
    }

    fun lookupProduct(barcode: String, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isLoadingProduct.value = true
            _aiState.value = UiState.Idle
            val res = productRepo.lookupBarcode(barcode, forceRefresh = forceRefresh, recordInHistory = true)
            _productState.value = res
            _isLoadingProduct.value = false
        }
    }

    fun explainCurrentProduct(product: FoodProduct) {
        viewModelScope.launch {
            _aiState.value = UiState.Loading
            val lang = settings.value.language.code
            geminiService.explainProduct(product, lang)
                .onSuccess { exp -> _aiState.value = UiState.Success(exp) }
                .onFailure { err ->
                    _aiState.value = UiState.Error(
                        err.localizedMessage ?: "Couldn't load a simpler summary right now."
                    )
                }
        }
    }

    fun loadAlternatives(barcode: String) {
        viewModelScope.launch {
            _alternativesState.value = UiState.Loading
            val targetResult = productRepo.lookupBarcode(barcode, recordInHistory = false)
            val target = (targetResult as? ProductLookupResult.Found)?.product
            if (target == null) {
                _alternativesState.value = UiState.Error("Load a product first to search comparable alternatives.")
                return@launch
            }
            productRepo.findAlternatives(target)
                .onSuccess { list -> _alternativesState.value = UiState.Success(list) }
                .onFailure { err -> _alternativesState.value = UiState.Error(err.message ?: "Failed to load alternatives.") }
        }
    }

    fun setCompareSlot(product: FoodProduct, asLeft: Boolean? = null) {
        when {
            asLeft == true -> _compareLeft.value = product
            asLeft == false -> _compareRight.value = product
            _compareLeft.value == null -> _compareLeft.value = product
            _compareLeft.value?.barcode == product.barcode -> Unit
            else -> _compareRight.value = product
        }
        recomputeComparison()
    }

    fun pickProductForComparison(barcode: String, asLeft: Boolean) {
        viewModelScope.launch {
            when (val res = productRepo.lookupBarcode(barcode, recordInHistory = false)) {
                is ProductLookupResult.Found -> setCompareSlot(res.product, asLeft = asLeft)
                is ProductLookupResult.NotFound -> _actionMessage.value = "Product details not available for comparison."
                is ProductLookupResult.NetworkError -> _actionMessage.value = res.message
            }
        }
    }

    fun clearComparison() {
        _compareLeft.value = null
        _compareRight.value = null
        _comparisonResult.value = null
    }

    private fun recomputeComparison() {
        val l = _compareLeft.value
        val r = _compareRight.value
        _comparisonResult.value = if (l != null && r != null) NutritionAnalysisEngine.compare(l, r) else null
    }

    fun toggleFavorite(product: FoodProduct, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            productRepo.toggleFavorite(product, !currentlyFavorite)
        }
    }

    fun observeIsFavorite(barcode: String) = productRepo.observeIsFavorite(barcode)

    fun saveCustomOcrProduct(product: FoodProduct, onSaved: () -> Unit) {
        viewModelScope.launch {
            productRepo.saveCustomOcrProduct(product)
            _productState.value = ProductLookupResult.Found(product, fromCache = true)
            _actionMessage.value = "Saved on your phone."
            onSaved()
        }
    }

    fun deleteHistoryItem(barcode: String) {
        viewModelScope.launch {
            productRepo.deleteHistoryItem(barcode)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            productRepo.clearAllHistory()
            _actionMessage.value = "Scan history cleared."
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefsStore.setOnboardingCompleted(true) }
    }

    fun setHomeStyle(style: String) {
        viewModelScope.launch { prefsStore.setHomeStyle(style) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsStore.setThemeMode(mode)
            currentFirebaseUserOrNull()?.let { user ->
                val s = settings.value
                firestoreRepo.ensureUserProfile(
                    displayName = user.displayName ?: "FoodLens Member",
                    preferredLanguage = s.language.code,
                    country = s.country,
                    theme = mode.id
                )
            }
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefsStore.setLanguage(lang)
            currentFirebaseUserOrNull()?.let { user ->
                val s = settings.value
                firestoreRepo.ensureUserProfile(
                    displayName = user.displayName ?: "FoodLens Member",
                    preferredLanguage = lang.code,
                    country = s.country,
                    theme = s.themeMode.id
                )
            }
        }
    }

    fun saveDietaryPreferences(prefs: UserDietaryPreferences) {
        viewModelScope.launch {
            prefsStore.updateDietaryPreferences(
                dietary = prefs.dietaryPreferences,
                allergens = prefs.allergens,
                goals = prefs.nutritionGoals
            )
            if (currentFirebaseUserOrNull() != null) {
                firestoreRepo.saveDietaryPreferences(prefs)
                    .onSuccess { _actionMessage.value = "Preferences saved and backed up." }
                    .onFailure { _actionMessage.value = "Saved on your phone. Backup failed." }
            } else {
                _actionMessage.value = "Preferences saved on this phone."
            }
        }
    }

    fun submitReport(barcode: String, reason: String) {
        viewModelScope.launch {
            if (currentFirebaseUserOrNull() == null) {
                _actionMessage.value = "Sign in on Profile to report a mistake."
                return@launch
            }
            _isSubmittingReport.value = true
            firestoreRepo.submitProductReport(barcode, reason)
                .onSuccess { _actionMessage.value = "Thanks! Your report was sent." }
                .onFailure { err -> _actionMessage.value = err.message ?: "Couldn't send your report." }
            _isSubmittingReport.value = false
        }
    }

    fun deleteAccountAndData(onDone: () -> Unit) {
        viewModelScope.launch {
            firestoreRepo.deleteAllUserData()
            productRepo.clearLocalCaches()
            prefsStore.clearAll()
            _cloudHistory.value = null
            _actionMessage.value = "All your data has been cleared."
            onDone()
        }
    }

    fun consumeMessage() {
        _actionMessage.value = null
    }

    fun filterHistory(
        items: List<ScanHistoryItem>,
        query: String,
        gradeFilter: NutriScoreGrade?
    ): List<ScanHistoryItem> {
        return items.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.productName.contains(query, ignoreCase = true) ||
                item.brand.orEmpty().contains(query, ignoreCase = true) ||
                item.barcode.contains(query)
            val matchesGrade = gradeFilter == null || item.nutriScoreGrade == gradeFilter
            matchesQuery && matchesGrade
        }
    }
}
