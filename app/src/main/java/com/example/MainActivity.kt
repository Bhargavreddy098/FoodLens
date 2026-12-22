package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import com.example.core.firebase.configureAppCheck
import com.example.core.navigation.FoodLensRoutes
import com.example.di.AppContainer
import com.example.domain.model.ThemeMode
import com.example.feature.alternatives.AlternativesScreen
import com.example.feature.authentication.attemptAutoSignIn
import com.example.feature.comparison.ComparisonScreen
import com.example.feature.favorites.FavoritesScreen
import com.example.feature.history.HistoryScreen
import com.example.feature.home.FoodLensViewModel
import com.example.feature.home.HomeScreen
import com.example.feature.labelscanner.NutritionLabelScannerScreen
import com.example.feature.onboarding.OnboardingScreen
import com.example.feature.product.ProductResultScreen
import com.example.feature.profile.ProfileScreen
import com.example.feature.scanner.BarcodeScannerScreen
import com.example.feature.settings.AboutInfoScreen
import com.example.feature.settings.DietaryPreferencesScreen
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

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

private data class BottomNavDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val isCenterScan: Boolean = false
)

private val bottomDestinations = listOf(
    BottomNavDestination(FoodLensRoutes.HOME, R.string.nav_home, Icons.Outlined.Home, Icons.Rounded.Home),
    BottomNavDestination(FoodLensRoutes.HISTORY, R.string.nav_history, Icons.Outlined.History, Icons.Rounded.History),
    BottomNavDestination(FoodLensRoutes.SCAN, R.string.nav_scan, Icons.Outlined.QrCodeScanner, Icons.Outlined.QrCodeScanner, isCenterScan = true),
    BottomNavDestination(FoodLensRoutes.FAVORITES, R.string.nav_favorites, Icons.Outlined.FavoriteBorder, Icons.Rounded.Favorite),
    BottomNavDestination(FoodLensRoutes.PROFILE, R.string.nav_profile, Icons.Outlined.Person, Icons.Rounded.Person)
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

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val localHistory by viewModel.localHistory.collectAsStateWithLifecycle()
    val cloudHistory by viewModel.cloudHistory.collectAsStateWithLifecycle()
    val localFavorites by viewModel.localFavorites.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val productState by viewModel.productState.collectAsStateWithLifecycle()
    val isLoadingProduct by viewModel.isLoadingProduct.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val alternativesState by viewModel.alternativesState.collectAsStateWithLifecycle()
    val compareLeft by viewModel.compareLeft.collectAsStateWithLifecycle()
    val compareRight by viewModel.compareRight.collectAsStateWithLifecycle()
    val comparisonResult by viewModel.comparisonResult.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isSubmittingReport by viewModel.isSubmittingReport.collectAsStateWithLifecycle()

    val displayHistory = remember(localHistory, cloudHistory) {
        val merged = (localHistory + cloudHistory.orEmpty())
            .distinctBy { it.barcode }
            .sortedByDescending { it.scannedAtEpochMs }
        merged
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    val topLevelRoutes = remember { bottomDestinations.filter { !it.isCenterScan }.map { it.route }.toSet() }
    val showBottomBar = currentRoute in topLevelRoutes

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                androidx.compose.material3.Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 0.dp
                ) {
                    androidx.compose.foundation.layout.Column {
                        androidx.compose.material3.HorizontalDivider(
                            thickness = 0.5.dp,
                            color = com.example.core.designsystem.LocalFoodLensColors.current.subtleBorder
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            bottomDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (dest.isCenterScan) {
                                            navController.navigate(FoodLensRoutes.SCAN)
                                        } else {
                                            navController.navigate(dest.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("nav_${dest.route}"),
                                    icon = {
                                        if (dest.isCenterScan) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = dest.icon,
                                                    contentDescription = stringResource(dest.labelRes),
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.icon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    },
                                    label = if (dest.isCenterScan) null else {
                                        {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        }
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FoodLensRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(FoodLensRoutes.HOME) {
                Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    HomeScreen(
                        displayName = currentUserDisplayName,
                        photoUrl = currentUserPhotoUrl,
                        searchQuery = searchQuery,
                        searchState = searchState,
                        recentItems = displayHistory,
                        favoriteItems = localFavorites,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onScanClick = { navController.navigate(FoodLensRoutes.SCAN) },
                        onProductClick = { barcode -> navController.navigate(FoodLensRoutes.productDetail(barcode)) },
                        onCompareClick = { navController.navigate(FoodLensRoutes.COMPARE) },
                        onViewAllHistory = {
                            navController.navigate(FoodLensRoutes.HISTORY) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onViewAllFavorites = {
                            navController.navigate(FoodLensRoutes.FAVORITES) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onProfileClick = {
                            navController.navigate(FoodLensRoutes.PROFILE) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }

            composable(FoodLensRoutes.HISTORY) {
                Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    HistoryScreen(
                        items = displayHistory,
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
                        onSignedIn = onRefreshAuth,
                        onSignedOut = onRefreshAuth,
                        onThemeChange = viewModel::setThemeMode,
                        onLanguageChange = viewModel::setLanguage,
                        onOpenDietaryPrefs = { navController.navigate(FoodLensRoutes.DIETARY_PREFERENCES) },
                        onOpenAbout = { topic -> navController.navigate(FoodLensRoutes.aboutInfo(topic)) },
                        onDeleteAllData = { viewModel.deleteAccountAndData(onRefreshAuth) }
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
                    onClose = { navController.popBackStack() }
                )
            }

            composable(
                route = FoodLensRoutes.PRODUCT_DETAIL,
                arguments = listOf(navArgument("barcode") { type = NavType.StringType })
            ) { entry ->
                val barcode = entry.arguments?.getString("barcode").orEmpty()
                val isFavorite by viewModel.observeIsFavorite(barcode).collectAsStateWithLifecycle(initialValue = false)

                ProductResultScreen(
                    barcode = barcode,
                    isLoading = isLoadingProduct,
                    lookupResult = productState,
                    isFavorite = isFavorite,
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
                ComparisonScreen(
                    left = compareLeft,
                    right = compareRight,
                    result = comparisonResult,
                    recentItems = displayHistory,
                    onPickBarcode = { code, asLeft ->
                        viewModel.pickProductForComparison(code, asLeft)
                    },
                    onScanClick = { navController.navigate(FoodLensRoutes.SCAN) },
                    onClear = viewModel::clearComparison,
                    onBack = { navController.popBackStack() }
                )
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
    }
}
