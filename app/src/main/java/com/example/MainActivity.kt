package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.FoodLensTheme
import com.example.core.designsystem.LocalFoodLensColors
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
                modifier = Modifier.padding(bottom = if (showFloatingNav) 76.dp else 0.dp)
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
                    else fadeIn(tween(240, easing = FoodLensMotion.StandardOutEasing)) +
                        slideInHorizontally(
                            animationSpec = tween(260, easing = FoodLensMotion.StandardOutEasing),
                            initialOffsetX = { fullWidth -> fullWidth / 12 }
                        )
                },
                exitTransition = {
                    if (reducedMotion) fadeOut(tween(0))
                    else fadeOut(tween(180)) +
                        slideOutHorizontally(
                            animationSpec = tween(220, easing = FoodLensMotion.StandardOutEasing),
                            targetOffsetX = { fullWidth -> -fullWidth / 16 }
                        )
                },
                popEnterTransition = {
                    if (reducedMotion) fadeIn(tween(0))
                    else fadeIn(tween(220, easing = FoodLensMotion.StandardOutEasing)) +
                        slideInHorizontally(
                            animationSpec = tween(240, easing = FoodLensMotion.StandardOutEasing),
                            initialOffsetX = { fullWidth -> -fullWidth / 16 }
                        )
                },
                popExitTransition = {
                    if (reducedMotion) fadeOut(tween(0))
                    else fadeOut(tween(180)) +
                        slideOutHorizontally(
                            animationSpec = tween(220, easing = FoodLensMotion.StandardOutEasing),
                            targetOffsetX = { fullWidth -> fullWidth / 12 }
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.5.dp, semantic.subtleBorder),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                pillNavItems.forEach { item ->
                    val selected = currentRoute == item.route
                    val tabInteraction = remember { MutableInteractionSource() }
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            androidx.compose.ui.graphics.Color.Transparent
                        },
                        animationSpec = if (reducedMotion) tween(0) else tween(220),
                        label = "navPillBg_${item.route}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.bouncyPopSpring(),
                        label = "navIconScale_${item.route}"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = if (reducedMotion) tween(0) else tween(200),
                        label = "navIconTint_${item.route}"
                    )
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .height(40.dp)
                            .pressScale(tabInteraction, pressedScale = 0.90f)
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable(
                                interactionSource = tabInteraction,
                                indication = null
                            ) {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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

        // Separate circular emerald Scan button with subtle breathing halo & tactile spring dip
        val scanInteraction = remember { MutableInteractionSource() }
        val haloTransition = rememberInfiniteTransition(label = "scanHalo")
        val haloScale by haloTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.24f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scanHaloScale"
        )
        val haloAlpha by haloTransition.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scanHaloAlpha"
        )
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!reducedMotion) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .graphicsLayer {
                            scaleX = haloScale
                            scaleY = haloScale
                            alpha = haloAlpha
                        }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                )
            }
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onScanClick()
                },
                interactionSource = scanInteraction,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(52.dp)
                    .pressScale(scanInteraction, pressedScale = 0.89f)
                    .testTag("nav_${FoodLensRoutes.SCAN}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = "Scan barcode",
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }
}
