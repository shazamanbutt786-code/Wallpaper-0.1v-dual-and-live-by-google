package com.example.ui

import android.app.Activity
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ads.AdMobManager
import com.example.auth.AuthScreen
import com.example.auth.AuthSessionState
import com.example.auth.GoogleSignInButton
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.UserRepository
import com.example.data.WallpaperCatalog
import com.example.model.UiState
import com.example.model.WallpaperCategory
import com.example.model.WallpaperItem
import com.example.model.WallpaperKind
import com.example.ui.components.UnlockItemDialog
import com.example.ui.screens.DetailPreviewScreen
import com.example.ui.screens.DualAndLiveScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GuestProfileScreen
import com.example.ui.screens.ProfileWalletScreen
import com.example.ui.screens.StudioEditorScreen
import com.example.viewmodel.EditorViewModel
import com.example.viewmodel.GalleryFeedData
import com.example.viewmodel.GalleryViewModel
import com.example.viewmodel.WalletViewModel
import com.example.wallpaper.WallpaperApplier
import com.example.wallpaper.WallpaperBitmapRenderer
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_EXPLORE = "explore"
const val ROUTE_DUAL_LIVE = "dual_live"
const val ROUTE_STUDIO = "studio"
const val ROUTE_PROFILE = "profile"
const val ROUTE_DETAIL = "detail/{wallpaperId}"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelDestinations = listOf(
    NavDestination(ROUTE_EXPLORE, R.string.nav_explore, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
    NavDestination(ROUTE_DUAL_LIVE, R.string.nav_dual_live, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_dual_live"),
    NavDestination(ROUTE_STUDIO, R.string.nav_studio, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_studio"),
    NavDestination(ROUTE_PROFILE, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun AppContent(
    windowSizeClass: WindowSizeClass,
    adMobManager: AdMobManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(false) }
    var isCheckingAutoSignIn by remember { mutableStateOf(Firebase.auth.currentUser == null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            currentUser = firebaseUser
            if (firebaseUser != null) {
                isGuestMode = false
                isCheckingAutoSignIn = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null && !isGuestMode) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isGuestMode = false
                    isCheckingAutoSignIn = false
                    currentUser = Firebase.auth.currentUser
                },
                onUnauthenticated = {
                    isCheckingAutoSignIn = false
                },
                scope = scope
            )
        } else {
            isCheckingAutoSignIn = false
        }
    }

    val sessionState = when {
        currentUser != null -> AuthSessionState.Authenticated(currentUser!!)
        isGuestMode -> AuthSessionState.Guest
        isCheckingAutoSignIn -> AuthSessionState.Checking
        else -> AuthSessionState.SignedOut
    }

    when (sessionState) {
        AuthSessionState.Checking -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        AuthSessionState.SignedOut -> {
            AuthScreen(
                onAuthSuccess = {
                    isGuestMode = false
                    isCheckingAutoSignIn = false
                    currentUser = Firebase.auth.currentUser
                },
                onContinueAsGuest = {
                    isCheckingAutoSignIn = false
                    isGuestMode = true
                }
            )
        }

        AuthSessionState.Guest -> {
            GuestShell(
                windowSizeClass = windowSizeClass,
                adMobManager = adMobManager,
                onAuthSuccess = {
                    isGuestMode = false
                    isCheckingAutoSignIn = false
                    currentUser = Firebase.auth.currentUser
                },
                onExitGuest = {
                    isGuestMode = false
                }
            )
        }

        is AuthSessionState.Authenticated -> {
            val user = sessionState.user
            key(user.uid) {
                AuthenticatedShell(
                    user = user,
                    windowSizeClass = windowSizeClass,
                    adMobManager = adMobManager,
                    onSignOutClick = {
                        signOut(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = {
                                isGuestMode = false
                                isCheckingAutoSignIn = false
                                currentUser = null
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun AdaptiveNavScaffold(
    windowSizeClass: WindowSizeClass,
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    content: @Composable (Modifier, Int) -> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isDetailRoute = currentRoute?.startsWith("detail/") == true

    val useRail = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact
    val gridColumns = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Expanded -> 4
        WindowWidthSizeClass.Medium -> 3
        else -> 2
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (useRail && !isDetailRoute) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                TopLevelDestinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationRailItem(
                        selected = selected,
                        onClick = { navigateTopLevel(dest.route) },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = stringResource(dest.labelRes)
                            )
                        },
                        label = { Text(stringResource(dest.labelRes)) },
                        modifier = Modifier.testTag(dest.testTag)
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && !isDetailRoute) {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            val topSafeModifier = if (isDetailRoute) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars)
            }
            content(topSafeModifier, gridColumns)
        }
    }
}

@Composable
private fun GuestShell(
    windowSizeClass: WindowSizeClass,
    adMobManager: AdMobManager,
    onAuthSuccess: () -> Unit,
    onExitGuest: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    val editorViewModel: EditorViewModel = viewModel(
        key = "editor_guest",
        factory = viewModelFactory {
            initializer { EditorViewModel(null, adMobManager, null) }
        }
    )

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(editorViewModel) {
        editorViewModel.events.collect { snackbarHostState.showSnackbar(it) }
    }

    var selectedKind by remember { mutableStateOf(WallpaperKind.ALL) }
    var selectedCategory by remember { mutableStateOf(WallpaperCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var guestFavorites by remember { mutableStateOf(emptySet<String>()) }
    var isGuestBusy by remember { mutableStateOf(false) }
    var signInRequiredItem by remember { mutableStateOf<WallpaperItem?>(null) }

    val filteredItems = remember(selectedKind, selectedCategory, searchQuery) {
        val queryClean = searchQuery.trim().lowercase()
        WallpaperCatalog.items.filter { item ->
            val kindMatches = selectedKind == WallpaperKind.ALL || item.kind == selectedKind
            val categoryMatches = selectedCategory == WallpaperCategory.ALL || item.category == selectedCategory
            val queryMatches = queryClean.isEmpty() ||
                item.title.lowercase().contains(queryClean) ||
                item.subtitle.lowercase().contains(queryClean) ||
                item.tags.any { it.contains(queryClean) }
            kindMatches && categoryMatches && queryMatches
        }
    }

    val guestFeed = remember(filteredItems, guestFavorites, selectedKind, selectedCategory, searchQuery) {
        GalleryFeedData(
            profile = null,
            items = filteredItems,
            favoriteIds = guestFavorites,
            unlockedIds = emptySet(),
            selectedKind = selectedKind,
            selectedCategory = selectedCategory,
            searchQuery = searchQuery
        )
    }

    val editorState by editorViewModel.editorState.collectAsStateWithLifecycle()
    val isExporting by editorViewModel.isExporting.collectAsStateWithLifecycle()

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    AdaptiveNavScaffold(
        windowSizeClass = windowSizeClass,
        navController = navController,
        snackbarHostState = snackbarHostState
    ) { topSafeModifier, gridColumns ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_EXPLORE,
            enterTransition = { fadeIn(tween(180)) },
            exitTransition = { fadeOut(tween(140)) },
            popEnterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(140)) },
            modifier = topSafeModifier
        ) {
            composable(ROUTE_EXPLORE) {
                ExploreScreen(
                    feed = guestFeed,
                    gridColumns = gridColumns,
                    onSelectKind = { selectedKind = it },
                    onSelectCategory = { selectedCategory = it },
                    onSearchChange = { searchQuery = it },
                    onWallpaperClick = { item -> navController.navigate("detail/${item.id}") },
                    onEditClick = { item ->
                        editorViewModel.loadWallpaper(item.id)
                        navigateTopLevel(ROUTE_STUDIO)
                    },
                    onFavoriteToggle = { item, currentlyFav ->
                        guestFavorites = if (currentlyFav) {
                            guestFavorites - item.id
                        } else {
                            guestFavorites + item.id
                        }
                    },
                    onOpenStudio = { navigateTopLevel(ROUTE_STUDIO) },
                    onOpenWallet = { navigateTopLevel(ROUTE_PROFILE) }
                )
            }

            composable(ROUTE_DUAL_LIVE) {
                DualAndLiveScreen(
                    feed = guestFeed,
                    isWideLayout = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact,
                    onPreviewItem = { item -> navController.navigate("detail/${item.id}") },
                    onApplyDual = { item ->
                        if (!isGuestBusy) {
                            scope.launch {
                                isGuestBusy = true
                                val lockArt = item.dualLockArtSource ?: item.artSource
                                val res = WallpaperApplier.applyDualPair(context, item.artSource, lockArt)
                                isGuestBusy = false
                                res.onSuccess { msg ->
                                    snackbarHostState.showSnackbar(msg)
                                    activity?.let { adMobManager.maybeShowInterstitial(it) }
                                }.onFailure {
                                    snackbarHostState.showSnackbar(it.localizedMessage ?: "Failed to apply dual wallpaper.")
                                }
                            }
                        }
                    },
                    onLaunchLive = { item ->
                        val preset = item.livePreset ?: return@DualAndLiveScreen
                        scope.launch {
                            WallpaperApplier.launchLiveWallpaperPicker(context, preset)
                                .onSuccess { snackbarHostState.showSnackbar(it) }
                                .onFailure { snackbarHostState.showSnackbar(it.localizedMessage ?: "Live picker unavailable.") }
                        }
                    },
                    onUnlockRequest = { item -> signInRequiredItem = item },
                    onOpenWallet = { navigateTopLevel(ROUTE_PROFILE) }
                )
            }

            composable(ROUTE_STUDIO) {
                StudioEditorScreen(
                    state = editorState,
                    isExporting = isExporting,
                    onSelectTab = editorViewModel::selectTab,
                    onSelectBaseWallpaper = editorViewModel::loadWallpaper,
                    onImportCustomPhoto = editorViewModel::loadCustomPhoto,
                    onSelectFilter = editorViewModel::selectFilter,
                    onExposureChange = editorViewModel::setExposure,
                    onContrastChange = editorViewModel::setContrast,
                    onSaturationChange = editorViewModel::setSaturation,
                    onBlurChange = editorViewModel::setBlurRadius,
                    onAspectRatioChange = editorViewModel::selectAspectRatio,
                    onRotate90 = editorViewModel::rotate90,
                    onFlipHorizontal = editorViewModel::toggleFlipHorizontal,
                    onOverlayTextChange = editorViewModel::setOverlayText,
                    onOverlayColorChange = editorViewModel::setOverlayColor,
                    onOverlayTextSizeChange = editorViewModel::setOverlayTextSize,
                    onMoveOverlay = editorViewModel::moveOverlay,
                    onToggleOverlayBackdrop = editorViewModel::toggleOverlayBackdrop,
                    onBorderStyleChange = editorViewModel::selectBorderStyle,
                    onReset = editorViewModel::resetEdits,
                    onSavePreset = editorViewModel::savePresetToCloud,
                    onApplyWallpaper = { target ->
                        editorViewModel.applyEditedWallpaper(context, activity, target)
                    },
                    onExportGallery = {
                        editorViewModel.exportEditedToGallery(context)
                    }
                )
            }

            composable(ROUTE_PROFILE) {
                GuestProfileScreen(
                    favoriteIds = guestFavorites,
                    gridColumns = gridColumns,
                    onAuthSuccess = onAuthSuccess,
                    onOpenWallpaper = { item -> navController.navigate("detail/${item.id}") },
                    onExitGuest = onExitGuest
                )
            }

            composable(
                route = ROUTE_DETAIL,
                arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType })
            ) { entry ->
                val wallpaperId = entry.arguments?.getString("wallpaperId")
                val pagerItems = remember(filteredItems, wallpaperId) {
                    if (wallpaperId != null && filteredItems.any { it.id == wallpaperId }) {
                        filteredItems
                    } else {
                        WallpaperCatalog.items
                    }
                }
                val initialId = wallpaperId?.takeIf { id -> pagerItems.any { it.id == id } }
                    ?: pagerItems.first().id

                DetailPreviewScreen(
                    items = pagerItems,
                    initialWallpaperId = initialId,
                    favoriteIds = guestFavorites,
                    unlockedIds = emptySet(),
                    gridColumns = gridColumns,
                    isBusy = isGuestBusy,
                    onBack = { navController.popBackStack() },
                    onToggleFavorite = { targetItem, currentlyFav ->
                        guestFavorites = if (currentlyFav) {
                            guestFavorites - targetItem.id
                        } else {
                            guestFavorites + targetItem.id
                        }
                    },
                    onEditInStudio = { targetItem ->
                        editorViewModel.loadWallpaper(targetItem.id)
                        navController.popBackStack()
                        navigateTopLevel(ROUTE_STUDIO)
                    },
                    onUnlockClick = { targetItem -> signInRequiredItem = targetItem },
                    onApplyStaticTarget = { targetItem, target, dimFraction, blurDp ->
                        if (!isGuestBusy) {
                            scope.launch {
                                isGuestBusy = true
                                val base = WallpaperBitmapRenderer.renderBaseBitmap(context, targetItem.artSource, null)
                                val bitmap = WallpaperBitmapRenderer.applyPreviewTweaks(base, dimFraction, blurDp)
                                val res = WallpaperApplier.applyBitmapWallpaper(context, bitmap, target)
                                if (bitmap !== base) base.recycle()
                                bitmap.recycle()
                                isGuestBusy = false
                                res.onSuccess { msg ->
                                    snackbarHostState.showSnackbar(msg)
                                    activity?.let { adMobManager.maybeShowInterstitial(it) }
                                }.onFailure {
                                    snackbarHostState.showSnackbar(it.localizedMessage ?: "Failed to apply wallpaper.")
                                }
                            }
                        }
                    },
                    onSaveCopy = { targetItem, dimFraction, blurDp ->
                        if (!isGuestBusy) {
                            scope.launch {
                                isGuestBusy = true
                                val base = WallpaperBitmapRenderer.renderBaseBitmap(context, targetItem.artSource, null)
                                val bitmap = WallpaperBitmapRenderer.applyPreviewTweaks(base, dimFraction, blurDp)
                                val res = WallpaperBitmapRenderer.saveBitmapToGallery(context, bitmap, targetItem.title)
                                if (bitmap !== base) base.recycle()
                                bitmap.recycle()
                                isGuestBusy = false
                                res.onSuccess { snackbarHostState.showSnackbar(it) }
                                    .onFailure { snackbarHostState.showSnackbar(it.localizedMessage ?: "Failed to save copy.") }
                            }
                        }
                    },
                    onApplyDualPair = { targetItem ->
                        if (!isGuestBusy) {
                            scope.launch {
                                isGuestBusy = true
                                val lockArt = targetItem.dualLockArtSource ?: targetItem.artSource
                                val res = WallpaperApplier.applyDualPair(context, targetItem.artSource, lockArt)
                                isGuestBusy = false
                                res.onSuccess { msg ->
                                    snackbarHostState.showSnackbar(msg)
                                    activity?.let { adMobManager.maybeShowInterstitial(it) }
                                }.onFailure {
                                    snackbarHostState.showSnackbar(it.localizedMessage ?: "Failed to apply dual pair.")
                                }
                            }
                        }
                    },
                    onLaunchLivePicker = { targetItem ->
                        val preset = targetItem.livePreset ?: return@DetailPreviewScreen
                        scope.launch {
                            WallpaperApplier.launchLiveWallpaperPicker(context, preset)
                                .onSuccess { snackbarHostState.showSnackbar(it) }
                                .onFailure { snackbarHostState.showSnackbar(it.localizedMessage ?: "Live picker unavailable.") }
                        }
                    },
                    onShowMessage = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                )
            }
        }
    }

    val lockedItem = signInRequiredItem
    if (lockedItem != null) {
        AlertDialog(
            onDismissRequest = { signInRequiredItem = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Sign in to Unlock ${lockedItem.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Sign in with Google to get 100 free starter coins, earn rewarded ad coins, and unlock ${lockedItem.title} (${lockedItem.coinCost} coins).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GoogleSignInButton(
                        onAuthSuccess = {
                            signInRequiredItem = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            signInRequiredItem = null
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { signInRequiredItem = null }) {
                    Text("Keep Browsing as Guest")
                }
            }
        )
    }
}

@Composable
private fun AuthenticatedShell(
    user: FirebaseUser,
    windowSizeClass: WindowSizeClass,
    adMobManager: AdMobManager,
    onSignOutClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val uid = user.uid

    val galleryViewModel: GalleryViewModel = viewModel(
        key = "gallery_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                GalleryViewModel(UserRepository(db), adMobManager, uid)
            }
        }
    )

    val editorViewModel: EditorViewModel = viewModel(
        key = "editor_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                EditorViewModel(UserRepository(db), adMobManager, uid)
            }
        }
    )

    val walletViewModel: WalletViewModel = viewModel(
        key = "wallet_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                WalletViewModel(UserRepository(db), adMobManager, uid)
            }
        }
    )

    LaunchedEffect(uid) {
        val db = FirebaseFirestore.getInstance(context.applicationContext.getString(R.string.firestore_database_id))
        UserRepository(db).ensureUserProfile(user)
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val authScope = rememberCoroutineScope()
    LaunchedEffect(galleryViewModel, editorViewModel, walletViewModel) {
        galleryViewModel.events.collect { snackbarHostState.showSnackbar(it) }
    }
    LaunchedEffect(editorViewModel) {
        editorViewModel.events.collect { snackbarHostState.showSnackbar(it) }
    }
    LaunchedEffect(walletViewModel) {
        walletViewModel.events.collect { snackbarHostState.showSnackbar(it) }
    }

    val feedState by galleryViewModel.feedState.collectAsStateWithLifecycle()
    val galleryBusy by galleryViewModel.isBusy.collectAsStateWithLifecycle()
    val isRewardedReady by galleryViewModel.isRewardedReady.collectAsStateWithLifecycle()

    val editorState by editorViewModel.editorState.collectAsStateWithLifecycle()
    val isExporting by editorViewModel.isExporting.collectAsStateWithLifecycle()

    val walletState by walletViewModel.dashboardState.collectAsStateWithLifecycle()
    val walletRewardedLoading by walletViewModel.isRewardedLoading.collectAsStateWithLifecycle()

    var pendingUnlockItem by remember { mutableStateOf<WallpaperItem?>(null) }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    AdaptiveNavScaffold(
        windowSizeClass = windowSizeClass,
        navController = navController,
        snackbarHostState = snackbarHostState
    ) { topSafeModifier, gridColumns ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_EXPLORE,
            enterTransition = { fadeIn(tween(180)) },
            exitTransition = { fadeOut(tween(140)) },
            popEnterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(140)) },
            modifier = topSafeModifier
        ) {
            composable(ROUTE_EXPLORE) {
                when (val state = feedState) {
                    UiState.Loading -> LoadingStateView()
                    is UiState.Error -> ErrorStateView(state.message) { navigateTopLevel(ROUTE_EXPLORE) }
                    is UiState.Success -> {
                        ExploreScreen(
                            feed = state.data,
                            gridColumns = gridColumns,
                            onSelectKind = galleryViewModel::selectKind,
                            onSelectCategory = galleryViewModel::selectCategory,
                            onSearchChange = galleryViewModel::updateSearchQuery,
                            onWallpaperClick = { item -> navController.navigate("detail/${item.id}") },
                            onEditClick = { item ->
                                editorViewModel.loadWallpaper(item.id)
                                navigateTopLevel(ROUTE_STUDIO)
                            },
                            onFavoriteToggle = { item, currentlyFav ->
                                galleryViewModel.toggleFavorite(item.id, currentlyFav)
                            },
                            onOpenStudio = { navigateTopLevel(ROUTE_STUDIO) },
                            onOpenWallet = { navigateTopLevel(ROUTE_PROFILE) }
                        )
                    }
                }
            }

            composable(ROUTE_DUAL_LIVE) {
                when (val state = feedState) {
                    UiState.Loading -> LoadingStateView()
                    is UiState.Error -> ErrorStateView(state.message) {}
                    is UiState.Success -> {
                        DualAndLiveScreen(
                            feed = state.data,
                            isWideLayout = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact,
                            onPreviewItem = { item -> navController.navigate("detail/${item.id}") },
                            onApplyDual = { item -> galleryViewModel.applyDualWallpaper(context, activity, item) },
                            onLaunchLive = { item -> galleryViewModel.launchLiveWallpaper(context, item) },
                            onUnlockRequest = { item -> pendingUnlockItem = item },
                            onOpenWallet = { navigateTopLevel(ROUTE_PROFILE) }
                        )
                    }
                }
            }

            composable(ROUTE_STUDIO) {
                StudioEditorScreen(
                    state = editorState,
                    isExporting = isExporting,
                    onSelectTab = editorViewModel::selectTab,
                    onSelectBaseWallpaper = editorViewModel::loadWallpaper,
                    onImportCustomPhoto = editorViewModel::loadCustomPhoto,
                    onSelectFilter = editorViewModel::selectFilter,
                    onExposureChange = editorViewModel::setExposure,
                    onContrastChange = editorViewModel::setContrast,
                    onSaturationChange = editorViewModel::setSaturation,
                    onBlurChange = editorViewModel::setBlurRadius,
                    onAspectRatioChange = editorViewModel::selectAspectRatio,
                    onRotate90 = editorViewModel::rotate90,
                    onFlipHorizontal = editorViewModel::toggleFlipHorizontal,
                    onOverlayTextChange = editorViewModel::setOverlayText,
                    onOverlayColorChange = editorViewModel::setOverlayColor,
                    onOverlayTextSizeChange = editorViewModel::setOverlayTextSize,
                    onMoveOverlay = editorViewModel::moveOverlay,
                    onToggleOverlayBackdrop = editorViewModel::toggleOverlayBackdrop,
                    onBorderStyleChange = editorViewModel::selectBorderStyle,
                    onReset = editorViewModel::resetEdits,
                    onSavePreset = editorViewModel::savePresetToCloud,
                    onApplyWallpaper = { target ->
                        editorViewModel.applyEditedWallpaper(context, activity, target)
                    },
                    onExportGallery = {
                        editorViewModel.exportEditedToGallery(context)
                    }
                )
            }

            composable(ROUTE_PROFILE) {
                when (val state = walletState) {
                    UiState.Loading -> LoadingStateView()
                    is UiState.Error -> ErrorStateView(state.message) { walletViewModel.refreshAds() }
                    is UiState.Success -> {
                        ProfileWalletScreen(
                            data = state.data,
                            gridColumns = gridColumns,
                            isRewardedReady = isRewardedReady,
                            isRewardedLoading = walletRewardedLoading,
                            onWatchRewardedAd = { balance ->
                                activity?.let { walletViewModel.watchRewardedAd(it, balance) }
                            },
                            onClaimDailyCheckIn = walletViewModel::claimDailyCheckIn,
                            onOpenWallpaper = { item -> navController.navigate("detail/${item.id}") },
                            onOpenSavedEdit = { edit ->
                                editorViewModel.loadSavedPreset(edit)
                                navigateTopLevel(ROUTE_STUDIO)
                            },
                            onDeleteSavedEdit = walletViewModel::deleteSavedEdit,
                            onSignOut = onSignOutClick
                        )
                    }
                }
            }

            composable(
                route = ROUTE_DETAIL,
                arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType })
            ) { entry ->
                val wallpaperId = entry.arguments?.getString("wallpaperId")
                val successFeed = (feedState as? UiState.Success)?.data
                val feedItems = successFeed?.items.orEmpty()
                val pagerItems = remember(feedItems, wallpaperId) {
                    if (wallpaperId != null && feedItems.any { it.id == wallpaperId }) {
                        feedItems
                    } else {
                        WallpaperCatalog.items
                    }
                }
                val initialId = wallpaperId?.takeIf { id -> pagerItems.any { it.id == id } }
                    ?: pagerItems.first().id

                DetailPreviewScreen(
                    items = pagerItems,
                    initialWallpaperId = initialId,
                    favoriteIds = successFeed?.favoriteIds ?: emptySet(),
                    unlockedIds = successFeed?.unlockedIds ?: emptySet(),
                    gridColumns = gridColumns,
                    isBusy = galleryBusy,
                    onBack = { navController.popBackStack() },
                    onToggleFavorite = { targetItem, currentlyFav ->
                        galleryViewModel.toggleFavorite(targetItem.id, currentlyFav)
                    },
                    onEditInStudio = { targetItem ->
                        editorViewModel.loadWallpaper(targetItem.id)
                        navController.popBackStack()
                        navigateTopLevel(ROUTE_STUDIO)
                    },
                    onUnlockClick = { targetItem -> pendingUnlockItem = targetItem },
                    onApplyStaticTarget = { targetItem, target, dimFraction, blurDp ->
                        galleryViewModel.applyStaticWallpaper(context, activity, targetItem, target, dimFraction, blurDp)
                    },
                    onSaveCopy = { targetItem, dimFraction, blurDp ->
                        galleryViewModel.saveWallpaperToDevice(context, targetItem, dimFraction, blurDp)
                    },
                    onApplyDualPair = { targetItem ->
                        galleryViewModel.applyDualWallpaper(context, activity, targetItem)
                    },
                    onLaunchLivePicker = { targetItem ->
                        galleryViewModel.launchLiveWallpaper(context, targetItem)
                    },
                    onShowMessage = { msg ->
                        authScope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                )
            }
        }
    }

    val unlockTarget = pendingUnlockItem
    if (unlockTarget != null) {
        val currentBalance = (feedState as? UiState.Success)?.data?.profile?.coinBalance ?: 0L
        UnlockItemDialog(
            item = unlockTarget,
            coinBalance = currentBalance,
            isRewardedReady = isRewardedReady,
            onUnlock = {
                galleryViewModel.unlockWallpaper(unlockTarget, currentBalance)
                pendingUnlockItem = null
            },
            onWatchAd = {
                pendingUnlockItem = null
                activity?.let { galleryViewModel.watchRewardedAdForCoins(it, currentBalance) }
            },
            onDismiss = { pendingUnlockItem = null }
        )
    }
}

@Composable
private fun LoadingStateView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorStateView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Something went wrong", style = MaterialTheme.typography.titleLarge)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 10.dp)
        )
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
