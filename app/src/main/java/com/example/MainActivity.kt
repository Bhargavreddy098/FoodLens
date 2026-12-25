package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.designsystem.FoodLensTheme
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.firebase.configureAppCheck
import com.example.core.navigation.FoodLensRoutes
import com.example.di.AppContainer
import com.example.domain.model.ThemeMode
import com.example.feature.alternatives.AlternativesScreen
import com.example.feature.authentication.attemptAutoSignIn
import com.example.feature.capture.AiMealAnalysisScreen
import com.example.feature.capture.DescribeMealScreen
import com.example.feature.capture.MealCaptureBottomSheet
import com.example.feature.capture.QuickAddCaloriesScreen
import com.example.feature.capture.RegionalFoodSearchScreen
import com.example.feature.capture.SavedMealsMemoryScreen
import com.example.feature.comparison.ComparisonScreen
import com.example.feature.discover.DiscoverScreen
import com.example.feature.favorites.FavoritesScreen
import com.example.feature.history.HistoryScreen
import com.example.feature.home.FoodLensViewModel
import com.example.feature.home.NutritionViewModel
import com.example.feature.home.TodayDashboardScreen
import com.example.feature.insights.InsightsScreen
import com.example.feature.labelscanner.NutritionLabelScannerScreen
import com.example.feature.onboarding.OnboardingScreen
import com.example.feature.product.ProductResultScreen
import com.example.feature.profile.ProfileScreen
import com.example.feature.scanner.BarcodeScannerScreen
import com.example.feature.settings.AboutInfoScreen
import com.example.feature.settings.DietaryPreferencesScreen
import com.example.feature.settings.NutritionGoalsScreen
import com.example.feature.tracking.ExerciseLoggerScreen
import com.example.feature.tracking.WaterTrackerScreen
import com.example.feature.tracking.WeightLoggerScreen
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure Firebase App Check with launch intent before UI, ViewModels, or Firebase ops.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        val appContainer = AppContainer(applicationContext)

        setContent {
            FoodLensRoot(appContainer = appContainer)
        }
    }
}

private data class PillNavItem(
    val route: String,
    val contentDesc: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val leftNavItems = listOf(
    PillNavItem(FoodLensRoutes.HOME, "Today", Icons.Outlined.Home, Icons.Rounded.Home),
    PillNavItem(FoodLensRoutes.HISTORY, "History", Icons.Outlined.History, Icons.Rounded.History)
)

private val rightNavItems = listOf(
    PillNavItem(FoodLensRoutes.INSIGHTS, "Insights", Icons.Outlined.Insights, Icons.Rounded.Insights),
    PillNavItem(FoodLensRoutes.PROFILE, "Profile", Icons.Outlined.PersonOutline, Icons.Rounded.Person)
)

@Composable
private fun FoodLensRoot(appContainer: AppContainer) {
    val viewModel: FoodLensViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                FoodLensViewModel(
                    productRepo = appContainer.productRepository,
                    prefsStore = appContainer.preferencesDataStore,
                    firestoreRepo = appContainer.firestoreUserRepository,
                    geminiService = appContainer.geminiExplanationService
                )
            }
        }
    )

    val nutritionViewModel: NutritionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                NutritionViewModel(
                    nutritionRepo = appContainer.nutritionRepository,
                    prefsStore = appContainer.preferencesDataStore,
                    aiService = appContainer.adaptiveMealAiService
                )
            }
        }
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val useDarkTheme = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val context = LocalContext.current
    val firebaseAvailable = remember(context) { FirebaseApp.getApps(context).isNotEmpty() }
    var currentUser by remember {
        mutableStateOf(if (firebaseAvailable) runCatching { Firebase.auth.currentUser }.getOrNull() else null)
    }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    DisposableEffect(firebaseAvailable) {
        if (!firebaseAvailable) {
            return@DisposableEffect onDispose {}
        }
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                viewModel.attachCloudSyncIfSignedIn()
            } else {
                viewModel.clearCloudState()
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(firebaseAvailable) {
        if (!firebaseAvailable) return@LaunchedEffect
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
                viewModel.attachCloudSyncIfSignedIn()
            },
            onUnauthenticated = {},
            scope = scope
        )
    }

    FoodLensTheme(darkTheme = useDarkTheme) {
        if (!settings.onboardingCompleted) {
            OnboardingScreen(
                onFinished = { viewModel.completeOnboarding() },
                onSignedIn = {
                    currentUser = if (firebaseAvailable) runCatching { Firebase.auth.currentUser }.getOrNull() else null
                    if (currentUser != null) viewModel.attachCloudSyncIfSignedIn()
                    viewModel.completeOnboarding()
                }
            )
        } else {
            FoodLensMainApp(
                viewModel = viewModel,
                nutritionViewModel = nutritionViewModel,
                useDarkTheme = useDarkTheme,
                currentUserDisplayName = currentUser?.displayName,
                currentUserEmail = currentUser?.email,
                currentUserPhotoUrl = currentUser?.photoUrl?.toString(),
                isSignedIn = currentUser != null,
                onRefreshAuth = {
                    currentUser = if (firebaseAvailable) runCatching { Firebase.auth.currentUser }.getOrNull() else null
                    if (currentUser != null) viewModel.attachCloudSyncIfSignedIn()
                    else viewModel.clearCloudState()
                }
            )
        }
    }
}

@Composable
private fun FoodLensMainApp(
    viewModel: FoodLensViewModel,
    nutritionViewModel: NutritionViewModel,
    useDarkTheme: Boolean,
    currentUserDisplayName: String?,
    currentUserEmail: String?,
    currentUserPhotoUrl: String?,
    isSignedIn: Boolean,
    onRefreshAuth: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val localHistory by viewModel.localHistory.collectAsStateWithLifecycle()
    val cloudHistory by viewModel.cloudHistory.collectAsStateWithLifecycle()
    val localFavorites by viewModel.localFavorites.collectAsStateWithLifecycle()
    val cachedProducts by viewModel.cachedProducts.collectAsStateWithLifecycle()
    val productState by viewModel.productState.collectAsStateWithLifecycle()
    val isLoadingProduct by viewModel.isLoadingProduct.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val alternativesState by viewModel.alternativesState.collectAsStateWithLifecycle()
    val compareLeft by viewModel.compareLeft.collectAsStateWithLifecycle()
    val compareRight by viewModel.compareRight.collectAsStateWithLifecycle()
    val comparisonResult by viewModel.comparisonResult.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isSubmittingReport by viewModel.isSubmittingReport.collectAsStateWithLifecycle()

    // Nutrition tracking states
    val selectedDateKey by nutritionViewModel.selectedDateKey.collectAsStateWithLifecycle()
    val mealsForDate by nutritionViewModel.mealsForDate.collectAsStateWithLifecycle()
    val recentMeals90d by nutritionViewModel.recentMeals90d.collectAsStateWithLifecycle()
    val savedMemories by nutritionViewModel.savedMemories.collectAsStateWithLifecycle()
    val waterForDate by nutritionViewModel.waterForDate.collectAsStateWithLifecycle()
    val exerciseForDate by nutritionViewModel.exerciseForDate.collectAsStateWithLifecycle()
    val allWeights by nutritionViewModel.allWeights.collectAsStateWithLifecycle()
    val analysisState by nutritionViewModel.analysisState.collectAsStateWithLifecycle()
    val insightState by nutritionViewModel.insightState.collectAsStateWithLifecycle()
    val nutritionMessage by nutritionViewModel.statusMessage.collectAsStateWithLifecycle()
    val lastDeletedMeal by nutritionViewModel.lastDeletedMeal.collectAsStateWithLifecycle()

    var directoryFilterKey by remember { mutableStateOf<String?>(null) }
    var showCaptureSheet by remember { mutableStateOf(false) }

    val toggleTheme: () -> Unit = {
        viewModel.setThemeMode(if (useDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    val displayHistory = remember(localHistory, cloudHistory) {
        (localHistory + cloudHistory.orEmpty())
            .distinctBy { it.barcode }
            .sortedByDescending { it.scannedAtEpochMs }
    }

    // Launchers for AI meal photo capture & zero-permission Photo Picker
    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            navController.navigate(FoodLensRoutes.AI_MEAL_RESULT)
            scope.launch {
                val uriString = saveBitmapToCache(context, bitmap)
                nutritionViewModel.analyzeMealPhoto(bitmap, uriString)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            takePhotoLauncher.launch(null)
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Camera permission is needed to take a meal photo.")
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            navController.navigate(FoodLensRoutes.AI_MEAL_RESULT)
            scope.launch {
                val loaded = withContext(Dispatchers.IO) { decodeAndCacheUri(context, uri) }
                if (loaded != null) {
                    nutritionViewModel.analyzeMealPhoto(loaded.first, loaded.second)
                } else {
                    snackbarHostState.showSnackbar("Could not open the selected image.")
                }
            }
        }
    }

    val launchMealCamera: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            takePhotoLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val launchPhotoPicker: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    LaunchedEffect(nutritionMessage) {
        nutritionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            nutritionViewModel.consumeStatusMessage()
        }
    }

    LaunchedEffect(lastDeletedMeal) {
        lastDeletedMeal?.let { meal ->
            val result = snackbarHostState.showSnackbar(
                message = "Removed ${meal.name}",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                nutritionViewModel.undoDeleteMeal()
            } else {
                nutritionViewModel.clearLastDeletedMeal()
            }
        }
    }

    val navigateTopLevel: (String) -> Unit = { route ->
        if (route == FoodLensRoutes.HISTORY) directoryFilterKey = null
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showFloatingNav = currentRoute in setOf(
        FoodLensRoutes.HOME,
        FoodLensRoutes.HISTORY,
        FoodLensRoutes.INSIGHTS,
        FoodLensRoutes.PROFILE
    )

    val remainingFreeAiScans = (5 - settings.monthlyAiScansUsed).coerceAtLeast(0)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (showFloatingNav) 84.dp else 0.dp)
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = FoodLensRoutes.HOME,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(FoodLensRoutes.HOME) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        TodayDashboardScreen(
                            selectedDateKey = selectedDateKey,
                            targets = settings.nutritionTargets,
                            meals = mealsForDate,
                            waterLogs = waterForDate,
                            exerciseLogs = exerciseForDate,
                            latestWeight = allWeights.firstOrNull(),
                            recentBarcodeScans = displayHistory,
                            isDark = useDarkTheme,
                            onToggleTheme = toggleTheme,
                            onShiftDate = nutritionViewModel::shiftDate,
                            onOpenCapture = { showCaptureSheet = true },
                            onOpenWater = { navController.navigate(FoodLensRoutes.WATER) },
                            onQuickAddWater = { nutritionViewModel.logWater(250) },
                            onOpenExercise = { navController.navigate(FoodLensRoutes.EXERCISE) },
                            onOpenWeight = { navController.navigate(FoodLensRoutes.WEIGHT) },
                            onOpenGoals = { navController.navigate(FoodLensRoutes.NUTRITION_GOALS) },
                            onOpenBarcodeScanner = { navController.navigate(FoodLensRoutes.SCAN) },
                            onDeleteMeal = nutritionViewModel::deleteMeal,
                            onProductClick = { barcode -> navController.navigate(FoodLensRoutes.productDetail(barcode)) }
                        )
                    }
                }

                composable(FoodLensRoutes.INSIGHTS) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        InsightsScreen(
                            allRecentMeals = recentMeals90d,
                            weights = allWeights,
                            targets = settings.nutritionTargets,
                            aiInsightState = insightState,
                            onGenerateAiInsights = { meals, rangeLabel, daysInRange ->
                                nutritionViewModel.generateInsights(
                                    meals = meals,
                                    calorieTarget = settings.nutritionTargets.calorieTarget,
                                    proteinTargetG = settings.nutritionTargets.proteinTargetG,
                                    rangeLabel = rangeLabel,
                                    daysInRange = daysInRange
                                )
                            },
                            onOpenWeightLog = { navController.navigate(FoodLensRoutes.WEIGHT) }
                        )
                    }
                }

                composable(FoodLensRoutes.AI_MEAL_RESULT) {
                    AiMealAnalysisScreen(
                        analysisState = analysisState,
                        savedMemories = savedMemories,
                        defaultSlot = nutritionViewModel.suggestedMealSlot(),
                        onUpdateAnalysis = nutritionViewModel::updateAnalysis,
                        onApplyMemory = nutritionViewModel::applySavedMemory,
                        onConfirmLog = { analysis, slot, saveToMemory ->
                            nutritionViewModel.confirmLogMeal(analysis, slot, saveToMemory) {
                                navController.popBackStack(FoodLensRoutes.HOME, inclusive = false)
                            }
                        },
                        onBack = { navController.popBackStack() },
                        onRetryManual = {
                            navController.navigate(FoodLensRoutes.FOOD_SEARCH) {
                                popUpTo(FoodLensRoutes.AI_MEAL_RESULT) { inclusive = true }
                            }
                        }
                    )
                }

                composable(FoodLensRoutes.DESCRIBE_MEAL) {
                    DescribeMealScreen(
                        onAnalyzeDescription = { description ->
                            navController.navigate(FoodLensRoutes.AI_MEAL_RESULT) {
                                popUpTo(FoodLensRoutes.DESCRIBE_MEAL) { inclusive = true }
                            }
                            nutritionViewModel.analyzeMealDescription(description)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.FOOD_SEARCH) {
                    RegionalFoodSearchScreen(
                        defaultSlot = nutritionViewModel.suggestedMealSlot(),
                        onLogFoodRef = { ref, amount, unit, slot ->
                            nutritionViewModel.logFoodReference(ref, amount, unit, slot) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.QUICK_ADD) {
                    QuickAddCaloriesScreen(
                        defaultSlot = nutritionViewModel.suggestedMealSlot(),
                        onQuickAdd = { name, kcal, p, c, f, slot ->
                            nutritionViewModel.quickAddCalories(name, kcal, p, c, f, slot) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.SAVED_MEALS) {
                    SavedMealsMemoryScreen(
                        memories = savedMemories,
                        onLogMemory = { memory ->
                            nutritionViewModel.logSavedMemory(memory, nutritionViewModel.suggestedMealSlot()) {
                                navController.popBackStack()
                            }
                        },
                        onDeleteMemory = nutritionViewModel::deleteMemory,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.EXERCISE) {
                    ExerciseLoggerScreen(
                        weightKg = allWeights.firstOrNull()?.weightKg ?: settings.nutritionTargets.weightKg,
                        onLogExercise = { name, type, intensity, durationMin, burnedKcal, isManual ->
                            nutritionViewModel.logExercise(name, type, intensity, durationMin, burnedKcal, isManual) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.WATER) {
                    WaterTrackerScreen(
                        waterLogs = waterForDate,
                        targetMl = settings.nutritionTargets.waterTargetMl,
                        onAddWater = nutritionViewModel::logWater,
                        onDeleteWater = nutritionViewModel::deleteWater,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.WEIGHT) {
                    WeightLoggerScreen(
                        weights = allWeights,
                        targetWeightKg = settings.nutritionTargets.targetWeightKg,
                        onLogWeight = nutritionViewModel::logWeight,
                        onDeleteWeight = nutritionViewModel::deleteWeight,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.NUTRITION_GOALS) {
                    NutritionGoalsScreen(
                        initialTargets = settings.nutritionTargets,
                        monthlyAiScansUsed = settings.monthlyAiScansUsed,
                        onSaveTargets = { targets ->
                            nutritionViewModel.saveNutritionTargets(targets) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.DISCOVER) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        DiscoverScreen(
                            displayName = currentUserDisplayName,
                            photoUrl = currentUserPhotoUrl,
                            isDark = useDarkTheme,
                            onToggleTheme = toggleTheme,
                            recentItems = displayHistory,
                            cachedProducts = cachedProducts,
                            preferences = settings.dietaryPreferences,
                            onScanClick = { navController.navigate(FoodLensRoutes.SCAN) },
                            onProductClick = { barcode -> navController.navigate(FoodLensRoutes.productDetail(barcode)) },
                            onOpenDirectory = { filterKey ->
                                directoryFilterKey = filterKey
                                navigateTopLevel(FoodLensRoutes.HISTORY)
                            },
                            onOpenCompare = { navController.navigate(FoodLensRoutes.COMPARE) },
                            onOpenFavorites = { navController.navigate(FoodLensRoutes.FAVORITES) },
                            onOpenAllergies = { navController.navigate(FoodLensRoutes.DIETARY_PREFERENCES) },
                            onProfileClick = { navigateTopLevel(FoodLensRoutes.PROFILE) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(FoodLensRoutes.HISTORY) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        HistoryScreen(
                            items = displayHistory,
                            cachedProducts = cachedProducts,
                            preferences = settings.dietaryPreferences,
                            isDark = useDarkTheme,
                            onToggleTheme = toggleTheme,
                            initialFilterKey = directoryFilterKey,
                            onProductClick = { barcode -> navController.navigate(FoodLensRoutes.productDetail(barcode)) },
                            onDeleteItem = viewModel::deleteHistoryItem,
                            onClearAll = viewModel::clearAllHistory
                        )
                    }
                }

                composable(FoodLensRoutes.FAVORITES) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        FavoritesScreen(
                            items = localFavorites,
                            onProductClick = { barcode -> navController.navigate(FoodLensRoutes.productDetail(barcode)) },
                            onRemoveFavorite = { product -> viewModel.toggleFavorite(product, currentlyFavorite = true) }
                        )
                    }
                }

                composable(FoodLensRoutes.PROFILE) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        ProfileScreen(
                            isSignedIn = isSignedIn,
                            displayName = currentUserDisplayName,
                            email = currentUserEmail,
                            photoUrl = currentUserPhotoUrl,
                            settings = settings,
                            recentItems = displayHistory,
                            cachedProducts = cachedProducts,
                            isDark = useDarkTheme,
                            onToggleTheme = toggleTheme,
                            onSignedIn = onRefreshAuth,
                            onSignedOut = onRefreshAuth,
                            onThemeChange = viewModel::setThemeMode,
                            onLanguageChange = viewModel::setLanguage,
                            onUpdatePreferences = viewModel::saveDietaryPreferences,
                            onOpenDietaryPrefs = { navController.navigate(FoodLensRoutes.DIETARY_PREFERENCES) },
                            onOpenNutritionGoals = { navController.navigate(FoodLensRoutes.NUTRITION_GOALS) },
                            onOpenSavedMeals = { navController.navigate(FoodLensRoutes.SAVED_MEALS) },
                            onOpenAbout = { topic -> navController.navigate(FoodLensRoutes.aboutInfo(topic)) },
                            onDeleteAllData = {
                                nutritionViewModel.clearAllNutritionData()
                                viewModel.deleteAccountAndData(onRefreshAuth)
                            }
                        )
                    }
                }

                composable(FoodLensRoutes.SCAN) {
                    BarcodeScannerScreen(
                        onBarcodeDetected = { barcode ->
                            navController.navigate(FoodLensRoutes.productDetail(barcode)) {
                                popUpTo(FoodLensRoutes.SCAN) { inclusive = true }
                            }
                        },
                        onClose = { navController.popBackStack() },
                        onOpenLabelScanner = {
                            navController.navigate(FoodLensRoutes.labelScanner("manual")) {
                                popUpTo(FoodLensRoutes.SCAN) { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    route = FoodLensRoutes.PRODUCT_DETAIL,
                    arguments = listOf(navArgument("barcode") { type = NavType.StringType })
                ) { entry ->
                    val barcode = entry.arguments?.getString("barcode").orEmpty()
                    val isFavorite by viewModel.observeIsFavorite(barcode).collectAsStateWithLifecycle(initialValue = false)

                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        ProductResultScreen(
                            barcode = barcode,
                            isLoading = isLoadingProduct,
                            lookupResult = productState,
                            isFavorite = isFavorite,
                            isDark = useDarkTheme,
                            onToggleTheme = toggleTheme,
                            preferences = settings.dietaryPreferences,
                            aiState = aiState,
                            isSubmittingReport = isSubmittingReport,
                            onLoad = { force -> viewModel.lookupProduct(barcode, forceRefresh = force) },
                            onToggleFavorite = { product -> viewModel.toggleFavorite(product, isFavorite) },
                            onExplainWithAi = viewModel::explainCurrentProduct,
                            onScanAnother = {
                                navController.navigate(FoodLensRoutes.SCAN) {
                                    popUpTo(FoodLensRoutes.HOME)
                                }
                            },
                            onScanLabel = { code -> navController.navigate(FoodLensRoutes.labelScanner(code)) },
                            onCompare = { product ->
                                viewModel.setCompareSlot(product, asLeft = compareLeft == null)
                                navController.navigate(FoodLensRoutes.COMPARE)
                            },
                            onViewAlternatives = { code -> navController.navigate(FoodLensRoutes.alternatives(code)) },
                            onSubmitReport = viewModel::submitReport,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(
                    route = FoodLensRoutes.LABEL_SCANNER,
                    arguments = listOf(navArgument("barcode") { type = NavType.StringType })
                ) { entry ->
                    val barcode = entry.arguments?.getString("barcode").orEmpty()
                    NutritionLabelScannerScreen(
                        barcode = barcode,
                        onSaveProduct = { product ->
                            viewModel.saveCustomOcrProduct(product) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.COMPARE) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        ComparisonScreen(
                            left = compareLeft,
                            right = compareRight,
                            result = comparisonResult,
                            recentItems = displayHistory,
                            isDark = useDarkTheme,
                            onToggleTheme = toggleTheme,
                            onPickBarcode = { code, asLeft ->
                                viewModel.pickProductForComparison(code, asLeft)
                            },
                            onScanClick = { navController.navigate(FoodLensRoutes.SCAN) },
                            onClear = viewModel::clearComparison,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(
                    route = FoodLensRoutes.ALTERNATIVES,
                    arguments = listOf(navArgument("barcode") { type = NavType.StringType })
                ) { entry ->
                    val barcode = entry.arguments?.getString("barcode").orEmpty()
                    AlternativesScreen(
                        barcode = barcode,
                        state = alternativesState,
                        onLoad = { viewModel.loadAlternatives(barcode) },
                        onProductClick = { code -> navController.navigate(FoodLensRoutes.productDetail(code)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(FoodLensRoutes.DIETARY_PREFERENCES) {
                    DietaryPreferencesScreen(
                        initialPrefs = settings.dietaryPreferences,
                        onSave = viewModel::saveDietaryPreferences,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = FoodLensRoutes.ABOUT_INFO,
                    arguments = listOf(navArgument("topic") { type = NavType.StringType })
                ) { entry ->
                    AboutInfoScreen(
                        topic = entry.arguments?.getString("topic") ?: "privacy",
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // 5-destination minimalist monochrome floating nav bar: Today | History | + | Insights | Profile
            if (showFloatingNav) {
                CalAiFloatingBottomNav(
                    currentRoute = currentRoute,
                    onSelectRoute = navigateTopLevel,
                    onCaptureClick = { showCaptureSheet = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }
    }

    if (showCaptureSheet) {
        MealCaptureBottomSheet(
            remainingFreeAiScans = remainingFreeAiScans,
            onDismiss = { showCaptureSheet = false },
            onTakePhoto = launchMealCamera,
            onUploadPhoto = launchPhotoPicker,
            onScanBarcode = { navController.navigate(FoodLensRoutes.SCAN) },
            onDescribeMeal = { navController.navigate(FoodLensRoutes.DESCRIBE_MEAL) },
            onSearchFood = { navController.navigate(FoodLensRoutes.FOOD_SEARCH) },
            onQuickAdd = { navController.navigate(FoodLensRoutes.QUICK_ADD) },
            onSavedMeals = { navController.navigate(FoodLensRoutes.SAVED_MEALS) },
            onLogExercise = { navController.navigate(FoodLensRoutes.EXERCISE) },
            onLogWater = { nutritionViewModel.logWater(250) }
        )
    }
}

@Composable
private fun CalAiFloatingBottomNav(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    onCaptureClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .height(64.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.subtleBorder),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            leftNavItems.forEach { item ->
                NavTabItem(
                    item = item,
                    selected = currentRoute == item.route,
                    onClick = { onSelectRoute(item.route) }
                )
            }

            // Central food capture "+" action
            Surface(
                onClick = onCaptureClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("nav_capture_plus")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Log food or activity",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            rightNavItems.forEach { item ->
                NavTabItem(
                    item = item,
                    selected = currentRoute == item.route,
                    onClick = { onSelectRoute(item.route) }
                )
            }
        }
    }
}

@Composable
private fun NavTabItem(
    item: PillNavItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val semantic = LocalFoodLensColors.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (selected) semantic.surfaceLow else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag("nav_${item.route}"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.icon,
            contentDescription = item.contentDesc,
            tint = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

private suspend fun saveBitmapToCache(context: Context, bitmap: Bitmap): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "meal_photos").apply { mkdirs() }
            val file = File(dir, "meal_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            Uri.fromFile(file).toString()
        }.getOrNull()
    }

private fun decodeAndCacheUri(context: Context, uri: Uri): Pair<Bitmap, String>? =
    runCatching {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null
        }
        val dir = File(context.cacheDir, "meal_photos").apply { mkdirs() }
        val file = File(dir, "meal_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
        bitmap to Uri.fromFile(file).toString()
    }.getOrNull()
