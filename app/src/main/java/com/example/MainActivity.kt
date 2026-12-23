package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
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
import com.example.core.designsystem.FoodLensHaptics
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.FoodLensTheme
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.accessibleFocusRing
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.firebase.configureAppCheck
import com.example.core.navigation.FoodLensRoutes
import com.example.di.AppContainer
import com.example.domain.model.ThemeMode
import com.example.feature.alternatives.AlternativesScreen
import com.example.feature.authentication.attemptAutoSignIn
import com.example.feature.comparison.ComparisonScreen
import com.example.feature.discover.DiscoverScreen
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

private data class PillNavItem(
    val route: String,
    val contentDesc: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val pillNavItems = listOf(
    PillNavItem(FoodLensRoutes.HOME, "Home", Icons.Outlined.Home, Icons.Rounded.Home),
    PillNavItem(FoodLensRoutes.HISTORY, "Scanned foods", Icons.Outlined.Inventory2, Icons.Rounded.Inventory2),
    PillNavItem(FoodLensRoutes.COMPARE, "Compare foods", Icons.Outlined.CompareArrows, Icons.Outlined.CompareArrows),
    PillNavItem(FoodLensRoutes.PROFILE, "Settings", Icons.Outlined.Settings, Icons.Rounded.Settings)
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

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val localHistory by viewModel.localHistory.collectAsStateWithLifecycle()
    val cloudHistory by viewModel.cloudHistory.collectAsStateWithLifecycle()
    val localFavorites by viewModel.localFavorites.collectAsStateWithLifecycle()
    val cachedProducts by viewModel.cachedProducts.collectAsStateWithLifecycle()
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

    var directoryFilterKey by remember { mutableStateOf<String?>(null) }

    val toggleTheme: () -> Unit = {
        viewModel.setThemeMode(if (useDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    val displayHistory = remember(localHistory, cloudHistory) {
        (localHistory + cloudHistory.orEmpty())
            .distinctBy { it.barcode }
            .sortedByDescending { it.scannedAtEpochMs }
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    val showFloatingNav = currentRoute in setOf(
        FoodLensRoutes.HOME,
        FoodLensRoutes.HISTORY,
        FoodLensRoutes.PROFILE
    )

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
            val reducedMotion = rememberReducedMotion()
            NavHost(
                navController = navController,
                startDestination = FoodLensRoutes.HOME,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    if (reducedMotion) fadeIn(tween(0))
                    else fadeIn(tween(300, easing = FoodLensMotion.SpatialEasing)) +
                        slideInHorizontally(
                            animationSpec = tween(360, easing = FoodLensMotion.SpatialEasing),
                            initialOffsetX = { fullWidth -> fullWidth / 14 }
                        ) +
                        scaleIn(
                            animationSpec = tween(340, easing = FoodLensMotion.SpatialEasing),
                            initialScale = 0.985f
                        )
                },
                exitTransition = {
                    if (reducedMotion) fadeOut(tween(0))
                    else fadeOut(tween(220, easing = FoodLensMotion.SpatialEasing)) +
                        slideOutHorizontally(
                            animationSpec = tween(280, easing = FoodLensMotion.SpatialEasing),
                            targetOffsetX = { fullWidth -> -fullWidth / 18 }
                        ) +
                        scaleOut(
                            animationSpec = tween(260, easing = FoodLensMotion.SpatialEasing),
                            targetScale = 0.985f
                        )
                },
                popEnterTransition = {
                    if (reducedMotion) fadeIn(tween(0))
                    else fadeIn(tween(280, easing = FoodLensMotion.SpatialEasing)) +
                        slideInHorizontally(
                            animationSpec = tween(340, easing = FoodLensMotion.SpatialEasing),
                            initialOffsetX = { fullWidth -> -fullWidth / 18 }
                        ) +
                        scaleIn(
                            animationSpec = tween(320, easing = FoodLensMotion.SpatialEasing),
                            initialScale = 0.985f
                        )
                },
                popExitTransition = {
                    if (reducedMotion) fadeOut(tween(0))
                    else fadeOut(tween(220, easing = FoodLensMotion.SpatialEasing)) +
                        slideOutHorizontally(
                            animationSpec = tween(300, easing = FoodLensMotion.SpatialEasing),
                            targetOffsetX = { fullWidth -> fullWidth / 14 }
                        ) +
                        scaleOut(
                            animationSpec = tween(260, easing = FoodLensMotion.SpatialEasing),
                            targetScale = 0.985f
                        )
                }
            ) {
                composable(FoodLensRoutes.HOME) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        HomeScreen(
                            displayName = currentUserDisplayName,
                            photoUrl = currentUserPhotoUrl,
                            isDark = useDarkTheme,
                            onToggleTheme = toggleTheme,
                            searchQuery = searchQuery,
                            searchState = searchState,
                            recentItems = displayHistory,
                            favoriteItems = localFavorites,
                            cachedProducts = cachedProducts,
                            preferences = settings.dietaryPreferences,
                            homeStyle = settings.homeStyle,
                            onHomeStyleChange = viewModel::setHomeStyle,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onScanClick = { navController.navigate(FoodLensRoutes.SCAN) },
                            onProductClick = { barcode -> navController.navigate(FoodLensRoutes.productDetail(barcode)) },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onCompareClick = { navController.navigate(FoodLensRoutes.COMPARE) },
                            onCompareProduct = { product ->
                                viewModel.setCompareSlot(product, asLeft = compareLeft == null)
                                navController.navigate(FoodLensRoutes.COMPARE)
                            },
                            onOpenDiscover = { navController.navigate(FoodLensRoutes.DISCOVER) },
                            onViewAllHistory = {
                                directoryFilterKey = null
                                navController.navigate(FoodLensRoutes.HISTORY) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onViewAllFavorites = { navController.navigate(FoodLensRoutes.FAVORITES) },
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
                                navController.navigate(FoodLensRoutes.HISTORY) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenCompare = { navController.navigate(FoodLensRoutes.COMPARE) },
                            onOpenFavorites = { navController.navigate(FoodLensRoutes.FAVORITES) },
                            onOpenAllergies = { navController.navigate(FoodLensRoutes.DIETARY_PREFERENCES) },
                            onProfileClick = {
                                navController.navigate(FoodLensRoutes.PROFILE) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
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

            // Stitch Floating Pill Navigation Bar + Emerald Scan Button
            if (showFloatingNav) {
                FloatingPillBottomNav(
                    currentRoute = currentRoute,
                    onSelectRoute = { route ->
                        if (route == FoodLensRoutes.HISTORY) directoryFilterKey = null
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onScanClick = { navController.navigate(FoodLensRoutes.SCAN) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun FloatingPillBottomNav(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    val selectedIndex = pillNavItems.indexOfFirst { it.route == currentRoute }.coerceAtLeast(-1)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Double-Bezel Floating Island Capsule with spring-sliding active pill
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(60.dp),
            shape = CircleShape,
            color = semantic.traySurface.copy(alpha = if (semantic.isDark) 0.94f else 0.96f),
            border = BorderStroke(0.75.dp, semantic.subtleBorder),
            shadowElevation = if (semantic.isDark) 6.dp else 4.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (semantic.isDark) 0.92f else 0.98f),
                    border = BorderStroke(0.5.dp, semantic.hairline)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        val slotWidth = maxWidth / pillNavItems.size.toFloat()
                        if (selectedIndex >= 0) {
                            val indicatorOffset by animateDpAsState(
                                targetValue = slotWidth * selectedIndex,
                                animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.islandNavSpring(),
                                label = "navSlidingPillOffset"
                            )
                            Surface(
                                modifier = Modifier
                                    .offset(x = indicatorOffset)
                                    .width(slotWidth)
                                    .fillMaxHeight(),
                                shape = CircleShape,
                                color = if (semantic.isDark) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                },
                                border = BorderStroke(
                                    0.5.dp,
                                    MaterialTheme.colorScheme.secondary.copy(alpha = if (semantic.isDark) 0.35f else 0.16f)
                                )
                            ) {}
                        }

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            pillNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                val tabInteraction = remember { MutableInteractionSource() }
                                val iconScale by animateFloatAsState(
                                    targetValue = if (selected) 1.09f else 1f,
                                    animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.bouncyPopSpring(),
                                    label = "navIconScale_${item.route}"
                                )
                                val iconTint by animateColorAsState(
                                    targetValue = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        semantic.mutedText
                                    },
                                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                                    label = "navIconTint_${item.route}"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .pressScale(tabInteraction, pressedScale = 0.90f)
                                        .accessibleFocusRing(tabInteraction, CircleShape)
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = tabInteraction,
                                            indication = null
                                        ) {
                                            if (!selected) {
                                                FoodLensHaptics.tick(haptic)
                                            }
                                            onSelectRoute(item.route)
                                        }
                                        .testTag("nav_${item.route}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.icon,
                                        contentDescription = item.contentDesc,
                                        tint = iconTint,
                                        modifier = Modifier
                                            .size(21.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Detached Double-Bezel circular Scan button (calm, tactile, zero glowing halo)
        val scanInteraction = remember { MutableInteractionSource() }
        Surface(
            shape = CircleShape,
            color = semantic.traySurface.copy(alpha = if (semantic.isDark) 0.94f else 0.96f),
            border = BorderStroke(0.75.dp, semantic.subtleBorder),
            shadowElevation = if (semantic.isDark) 6.dp else 4.dp,
            modifier = Modifier
                .size(60.dp)
                .pressScale(scanInteraction, pressedScale = 0.90f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    onClick = {
                        FoodLensHaptics.confirm(haptic)
                        onScanClick()
                    },
                    interactionSource = scanInteraction,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxSize()
                        .accessibleFocusRing(scanInteraction, CircleShape, ringColor = MaterialTheme.colorScheme.secondary)
                        .testTag("nav_${FoodLensRoutes.SCAN}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = "Scan barcode",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
