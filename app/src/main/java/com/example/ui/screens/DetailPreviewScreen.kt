package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WallpaperCatalog
import com.example.model.WallpaperArtSource
import com.example.model.WallpaperItem
import com.example.model.WallpaperKind
import com.example.preview.DevicePreviewHelper
import com.example.preview.InstalledAppTile
import com.example.preview.LiveClockSnapshot
import com.example.preview.RealDeviceSpecs
import com.example.preview.rememberLiveClockState
import com.example.ui.components.ApplyWallpaperBottomSheet
import com.example.ui.components.BadgePill
import com.example.ui.components.WallpaperArtView
import com.example.ui.components.WallpaperGridCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LuminousViolet
import com.example.wallpaper.WallpaperTarget
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailPreviewScreen(
    items: List<WallpaperItem>,
    initialWallpaperId: String,
    favoriteIds: Set<String>,
    unlockedIds: Set<String>,
    gridColumns: Int,
    isBusy: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: (WallpaperItem, Boolean) -> Unit,
    onEditInStudio: (WallpaperItem) -> Unit,
    onUnlockClick: (WallpaperItem) -> Unit,
    onApplyStaticTarget: (WallpaperItem, WallpaperTarget, Float, Float) -> Unit,
    onSaveCopy: (WallpaperItem, Float, Float) -> Unit,
    onApplyDualPair: (WallpaperItem) -> Unit,
    onLaunchLivePicker: (WallpaperItem) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var browsingItems by remember(items) { mutableStateOf(items.ifEmpty { WallpaperCatalog.items }) }
    val initialIndex = remember(browsingItems, initialWallpaperId) {
        browsingItems.indexOfFirst { it.id == initialWallpaperId }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { browsingItems.size })
    val currentItem = browsingItems.getOrElse(pagerState.currentPage) { browsingItems.first() }
    val isUnlocked = currentItem.coinCost == 0 || unlockedIds.contains(currentItem.id)
    val isFavorite = favoriteIds.contains(currentItem.id)

    // Real device specs, live clock, and real installed apps from PackageManager
    val deviceSpecs = remember(context) { DevicePreviewHelper.readDeviceSpecs(context) }
    val clockSnapshot = rememberLiveClockState()
    var installedApps by remember { mutableStateOf<List<InstalledAppTile>>(emptyList()) }
    LaunchedEffect(context) {
        installedApps = DevicePreviewHelper.loadInstalledHomeApps(context)
    }

    // Dominant colors extracted from current artwork (cached)
    var paletteColors by remember { mutableStateOf<List<Long>>(emptyList()) }
    LaunchedEffect(currentItem.id) {
        paletteColors = DevicePreviewHelper.extractDominantPalette(context, currentItem.artSource)
    }

    // Preview controls tailored to the current wallpaper kind
    var isHomeScreenView by remember(currentItem.id) {
        mutableStateOf(currentItem.kind == WallpaperKind.SIMPLE)
    }
    var swapDualScreens by remember(currentItem.id) { mutableStateOf(false) }
    var liveMotionPlaying by remember(currentItem.id) { mutableStateOf(true) }
    var isFullScreenPreview by rememberSaveable { mutableStateOf(false) }
    var fullScreenHideHud by remember { mutableStateOf(false) }
    var advancedExpanded by rememberSaveable { mutableStateOf(true) }
    var previewDimFraction by remember(currentItem.id) { mutableFloatStateOf(0f) }
    var previewBlurDp by remember(currentItem.id) { mutableFloatStateOf(0f) }
    var fitCenterMode by remember(currentItem.id) { mutableStateOf(false) }
    var applySheetItem by remember { mutableStateOf<WallpaperItem?>(null) }
    var isActionWorking by remember { mutableStateOf(false) }

    val recommendedItems = remember(currentItem.id) {
        WallpaperCatalog.recommendedFor(currentItem, limit = 6)
    }
    val recommendedRows = remember(recommendedItems, gridColumns) {
        recommendedItems.chunked(gridColumns.coerceAtLeast(2))
    }

    fun jumpToCatalogItem(target: WallpaperItem) {
        val existingIndex = browsingItems.indexOfFirst { it.id == target.id }
        scope.launch {
            if (existingIndex >= 0) {
                pagerState.animateScrollToPage(existingIndex)
            } else {
                browsingItems = WallpaperCatalog.items
                val fullIdx = WallpaperCatalog.items.indexOfFirst { it.id == target.id }
                if (fullIdx >= 0) pagerState.scrollToPage(fullIdx)
            }
            scrollState.animateScrollTo(0)
        }
    }

    if (isFullScreenPreview) {
        BackHandler { isFullScreenPreview = false }
        FullScreenRealDeviceOverlay(
            item = currentItem,
            isHomeScreenView = isHomeScreenView,
            swapDualScreens = swapDualScreens,
            liveMotionPlaying = liveMotionPlaying,
            hideHud = fullScreenHideHud,
            dimFraction = previewDimFraction,
            blurDp = previewBlurDp,
            fitCenterMode = fitCenterMode,
            deviceSpecs = deviceSpecs,
            clockSnapshot = clockSnapshot,
            installedApps = installedApps,
            isUnlocked = isUnlocked,
            isBusy = isBusy || isActionWorking,
            onToggleHud = { fullScreenHideHud = !fullScreenHideHud },
            onSetHomeView = { isHomeScreenView = it },
            onExitFullScreen = { isFullScreenPreview = false },
            onPrimaryAction = {
                when {
                    !isUnlocked -> onUnlockClick(currentItem)
                    currentItem.kind == WallpaperKind.LIVE -> onLaunchLivePicker(currentItem)
                    currentItem.kind == WallpaperKind.DUAL -> onApplyDualPair(
                        if (swapDualScreens && currentItem.dualLockArtSource != null) {
                            currentItem.copy(
                                artSource = currentItem.dualLockArtSource,
                                dualLockArtSource = currentItem.artSource
                            )
                        } else {
                            currentItem
                        }
                    )
                    else -> applySheetItem = currentItem
                }
            }
        )
    } else {
        val isWideTablet = gridColumns >= 3
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(scrollState)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Toolbar
            Row(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .testTag("detail_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }

                // Clear Kind Identity Pill right at the top
                KindIdentityHeaderPill(
                    kind = currentItem.kind,
                    deviceModel = deviceSpecs.shortModel,
                    pageNumber = pagerState.currentPage + 1,
                    totalPages = browsingItems.size
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isUnlocked && currentItem.kind != WallpaperKind.LIVE) {
                        FilledTonalIconButton(
                            onClick = {
                                if (!isActionWorking) {
                                    scope.launch {
                                        isActionWorking = true
                                        val res = DevicePreviewHelper.shareWallpaper(
                                            context = context,
                                            artSource = currentItem.artSource,
                                            title = currentItem.title,
                                            dimFraction = previewDimFraction,
                                            blurRadiusDp = previewBlurDp
                                        )
                                        isActionWorking = false
                                        res.onFailure { onShowMessage(it.localizedMessage ?: "Share unavailable.") }
                                    }
                                }
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onBackground
                            ),
                            modifier = Modifier
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                .testTag("detail_share_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share wallpaper")
                        }
                    }

                    FilledTonalIconButton(
                        onClick = { onToggleFavorite(currentItem, isFavorite) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = if (isFavorite) Color(0xFFF43F5E) else MaterialTheme.colorScheme.onBackground
                        ),
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .testTag("detail_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove favorite" else "Add favorite"
                        )
                    }
                }
            }

            // Adaptive Main Showcase + Details Container
            if (isWideTablet) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 980.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.weight(0.95f)) {
                        PreviewStageContainer(
                            browsingItems = browsingItems,
                            pagerState = pagerState,
                            currentItem = currentItem,
                            isHomeScreenView = isHomeScreenView,
                            swapDualScreens = swapDualScreens,
                            liveMotionPlaying = liveMotionPlaying,
                            dimFraction = previewDimFraction,
                            blurDp = previewBlurDp,
                            fitCenterMode = fitCenterMode,
                            paletteColors = paletteColors,
                            deviceSpecs = deviceSpecs,
                            clockSnapshot = clockSnapshot,
                            installedApps = installedApps,
                            onSetHomeView = { isHomeScreenView = it },
                            onToggleSwapDual = { swapDualScreens = !swapDualScreens },
                            onToggleLiveMotion = { liveMotionPlaying = !liveMotionPlaying },
                            onSelectQuickSimpleTone = { dim, blur ->
                                previewDimFraction = dim
                                previewBlurDp = blur
                            },
                            onSwitchLiveItem = ::jumpToCatalogItem,
                            onExpandFullScreen = { isFullScreenPreview = true },
                            onAnimatePagerTo = { page -> scope.launch { pagerState.animateScrollToPage(page) } }
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1.05f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DetailsAndOptionsSection(
                            currentItem = currentItem,
                            isUnlocked = isUnlocked,
                            isBusy = isBusy,
                            isActionWorking = isActionWorking,
                            swapDualScreens = swapDualScreens,
                            previewDimFraction = previewDimFraction,
                            previewBlurDp = previewBlurDp,
                            fitCenterMode = fitCenterMode,
                            advancedExpanded = advancedExpanded,
                            paletteColors = paletteColors,
                            deviceSpecs = deviceSpecs,
                            onToggleAdvanced = { advancedExpanded = !advancedExpanded },
                            onDimChange = { previewDimFraction = it },
                            onBlurChange = { previewBlurDp = it },
                            onFitChange = { fitCenterMode = it },
                            onResetTweaks = {
                                previewDimFraction = 0f
                                previewBlurDp = 0f
                                fitCenterMode = false
                            },
                            onToggleSwapDual = { swapDualScreens = !swapDualScreens },
                            onEditInStudio = onEditInStudio,
                            onSaveCopy = onSaveCopy,
                            onUnlockClick = onUnlockClick,
                            onLaunchLivePicker = onLaunchLivePicker,
                            onApplyDualPair = onApplyDualPair,
                            onOpenApplySheet = { applySheetItem = currentItem },
                            onApplyStaticTarget = onApplyStaticTarget,
                            onLaunchSystemCrop = { art ->
                                scope.launch {
                                    isActionWorking = true
                                    val res = DevicePreviewHelper.launchSystemCropAndSet(
                                        context = context,
                                        artSource = art,
                                        id = currentItem.id,
                                        dimFraction = previewDimFraction,
                                        blurRadiusDp = previewBlurDp
                                    )
                                    isActionWorking = false
                                    res.onFailure { onShowMessage(it.localizedMessage ?: "System cropper unavailable.") }
                                }
                            },
                            onCopyHex = { hex ->
                                val copied = DevicePreviewHelper.copyHexToClipboard(context, hex)
                                onShowMessage("Copied $copied")
                            }
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    PreviewStageContainer(
                        browsingItems = browsingItems,
                        pagerState = pagerState,
                        currentItem = currentItem,
                        isHomeScreenView = isHomeScreenView,
                        swapDualScreens = swapDualScreens,
                        liveMotionPlaying = liveMotionPlaying,
                        dimFraction = previewDimFraction,
                        blurDp = previewBlurDp,
                        fitCenterMode = fitCenterMode,
                        paletteColors = paletteColors,
                        deviceSpecs = deviceSpecs,
                        clockSnapshot = clockSnapshot,
                        installedApps = installedApps,
                        onSetHomeView = { isHomeScreenView = it },
                        onToggleSwapDual = { swapDualScreens = !swapDualScreens },
                        onToggleLiveMotion = { liveMotionPlaying = !liveMotionPlaying },
                        onSelectQuickSimpleTone = { dim, blur ->
                            previewDimFraction = dim
                            previewBlurDp = blur
                        },
                        onSwitchLiveItem = ::jumpToCatalogItem,
                        onExpandFullScreen = { isFullScreenPreview = true },
                        onAnimatePagerTo = { page -> scope.launch { pagerState.animateScrollToPage(page) } }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DetailsAndOptionsSection(
                        currentItem = currentItem,
                        isUnlocked = isUnlocked,
                        isBusy = isBusy,
                        isActionWorking = isActionWorking,
                        swapDualScreens = swapDualScreens,
                        previewDimFraction = previewDimFraction,
                        previewBlurDp = previewBlurDp,
                        fitCenterMode = fitCenterMode,
                        advancedExpanded = advancedExpanded,
                        paletteColors = paletteColors,
                        deviceSpecs = deviceSpecs,
                        onToggleAdvanced = { advancedExpanded = !advancedExpanded },
                        onDimChange = { previewDimFraction = it },
                        onBlurChange = { previewBlurDp = it },
                        onFitChange = { fitCenterMode = it },
                        onResetTweaks = {
                            previewDimFraction = 0f
                            previewBlurDp = 0f
                            fitCenterMode = false
                        },
                        onToggleSwapDual = { swapDualScreens = !swapDualScreens },
                        onEditInStudio = onEditInStudio,
                        onSaveCopy = onSaveCopy,
                        onUnlockClick = onUnlockClick,
                        onLaunchLivePicker = onLaunchLivePicker,
                        onApplyDualPair = onApplyDualPair,
                        onOpenApplySheet = { applySheetItem = currentItem },
                        onApplyStaticTarget = onApplyStaticTarget,
                        onLaunchSystemCrop = { art ->
                            scope.launch {
                                isActionWorking = true
                                val res = DevicePreviewHelper.launchSystemCropAndSet(
                                    context = context,
                                    artSource = art,
                                    id = currentItem.id,
                                    dimFraction = previewDimFraction,
                                    blurRadiusDp = previewBlurDp
                                )
                                isActionWorking = false
                                res.onFailure { onShowMessage(it.localizedMessage ?: "System cropper unavailable.") }
                            }
                        },
                        onCopyHex = { hex ->
                            val copied = DevicePreviewHelper.copyHexToClipboard(context, hex)
                            onShowMessage("Copied $copied")
                        }
                    )
                }
            }

            // RECOMMENDED WALLPAPERS SECTION RIGHT BELOW
            if (recommendedItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .widthIn(max = 980.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Recommended for You",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Curated ${currentItem.category.label} & matching styles",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.testTag("detail_recommended_grid")
                    ) {
                        recommendedRows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { recItem ->
                                    val recFav = favoriteIds.contains(recItem.id)
                                    val recUnlocked = recItem.coinCost == 0 || unlockedIds.contains(recItem.id)
                                    WallpaperGridCard(
                                        item = recItem,
                                        isUnlocked = recUnlocked,
                                        isFavorite = recFav,
                                        onCardClick = { jumpToCatalogItem(recItem) },
                                        onFavoriteClick = { onToggleFavorite(recItem, recFav) },
                                        onEditClick = { onEditInStudio(recItem) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat((gridColumns.coerceAtLeast(2)) - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val sheetTarget = applySheetItem
    if (sheetTarget != null) {
        ApplyWallpaperBottomSheet(
            title = sheetTarget.title,
            onApplyTarget = { target ->
                applySheetItem = null
                onApplyStaticTarget(sheetTarget, target, previewDimFraction, previewBlurDp)
            },
            onSaveCopy = {
                applySheetItem = null
                onSaveCopy(sheetTarget, previewDimFraction, previewBlurDp)
            },
            onDismiss = { applySheetItem = null }
        )
    }
}

@Composable
private fun KindIdentityHeaderPill(
    kind: WallpaperKind,
    deviceModel: String,
    pageNumber: Int,
    totalPages: Int
) {
    val (label, accent, icon) = when (kind) {
        WallpaperKind.SIMPLE -> Triple("SIMPLE • CLEAN", EmeraldSuccess, Icons.Rounded.Spa)
        WallpaperKind.DUAL -> Triple("DUAL • 2-SCREEN", ElectricCyan, Icons.Rounded.AutoAwesome)
        WallpaperKind.LIVE -> Triple("LIVE • 60FPS", LuminousViolet, Icons.Rounded.PlayCircle)
        else -> Triple("4K UHD ART", AmberGold, Icons.Rounded.Wallpaper)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.5f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("detail_kind_identity_pill")
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "$label • $pageNumber/$totalPages",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1
        )
        Text(
            text = "• ${deviceModel.take(10)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun PreviewStageContainer(
    browsingItems: List<WallpaperItem>,
    pagerState: androidx.compose.foundation.pager.PagerState,
    currentItem: WallpaperItem,
    isHomeScreenView: Boolean,
    swapDualScreens: Boolean,
    liveMotionPlaying: Boolean,
    dimFraction: Float,
    blurDp: Float,
    fitCenterMode: Boolean,
    paletteColors: List<Long>,
    deviceSpecs: RealDeviceSpecs,
    clockSnapshot: LiveClockSnapshot,
    installedApps: List<InstalledAppTile>,
    onSetHomeView: (Boolean) -> Unit,
    onToggleSwapDual: () -> Unit,
    onToggleLiveMotion: () -> Unit,
    onSelectQuickSimpleTone: (Float, Float) -> Unit,
    onSwitchLiveItem: (WallpaperItem) -> Unit,
    onExpandFullScreen: () -> Unit,
    onAnimatePagerTo: (Int) -> Unit
) {
    val stageAccent = when (currentItem.kind) {
        WallpaperKind.SIMPLE -> EmeraldSuccess
        WallpaperKind.DUAL -> ElectricCyan
        WallpaperKind.LIVE -> LuminousViolet
        else -> paletteColors.lastOrNull()?.let { Color(it) } ?: ElectricCyan
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        stageAccent.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .border(1.dp, stageAccent.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
            .padding(vertical = 14.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mode Explanation Banner inside stage so user immediately knows Simple vs Dual vs Live vs 4K
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x88090B10))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (currentItem.kind) {
                    WallpaperKind.SIMPLE -> "Simple Focus Canvas • Designed for crisp app icon clarity"
                    WallpaperKind.DUAL -> "Dual Sync Pair • Left Lock Screen + Right Home Screen"
                    WallpaperKind.LIVE -> "Live 60fps Shader • Animates smoothly on Home & Lock"
                    else -> "4K Editorial Artwork • Flip between Lock & Home views"
                },
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.weight(1f)
            )
            if (currentItem.kind == WallpaperKind.LIVE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(LuminousViolet.copy(alpha = 0.22f))
                        .clickable(onClick = onToggleLiveMotion)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (liveMotionPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = LuminousViolet,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (liveMotionPlaying) "60FPS" else "PAUSED",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LuminousViolet
                    )
                }
            }
        }

        // Swipeable Stage Pager
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (browsingItems.size > 1 && pagerState.currentPage > 0) {
                FilledTonalIconButton(
                    onClick = { onAnimatePagerTo(pagerState.currentPage - 1) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(38.dp)
                        .testTag("detail_prev_wallpaper")
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous wallpaper")
                }
            }

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                key = { idx -> browsingItems[idx].id },
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val pageItem = browsingItems[page]
                val isActivePage = page == pagerState.currentPage
                val effectiveDim = if (isActivePage) dimFraction else 0f
                val effectiveBlur = if (isActivePage) blurDp else 0f
                val effectiveFit = if (isActivePage) fitCenterMode else false

                if (pageItem.kind == WallpaperKind.DUAL) {
                    // DISTINCT DUAL STAGE: Side-by-side Lock Screen + Home Screen Twin Phones!
                    DualTwinPhonesStage(
                        item = pageItem,
                        swapDualScreens = if (isActivePage) swapDualScreens else false,
                        dimFraction = effectiveDim,
                        blurDp = effectiveBlur,
                        fitCenterMode = effectiveFit,
                        deviceSpecs = deviceSpecs,
                        clockSnapshot = clockSnapshot,
                        installedApps = installedApps,
                        onTapLockPhone = {
                            onSetHomeView(false)
                            onExpandFullScreen()
                        },
                        onTapHomePhone = {
                            onSetHomeView(true)
                            onExpandFullScreen()
                        }
                    )
                } else {
                    // Single Flippable Real-Device Phone Mockup (with Live/Simple/4K distinct styling)
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 264.dp)
                                .fillMaxWidth(0.72f)
                        ) {
                            FlippableRealPhoneMockup(
                                item = pageItem,
                                isHomeScreenView = isHomeScreenView,
                                isActivePage = isActivePage,
                                liveMotionPlaying = if (isActivePage) liveMotionPlaying else false,
                                dimFraction = effectiveDim,
                                blurDp = effectiveBlur,
                                fitCenterMode = effectiveFit,
                                deviceSpecs = deviceSpecs,
                                clockSnapshot = clockSnapshot,
                                installedApps = installedApps,
                                frameAccent = stageAccent,
                                onTapPhone = { onSetHomeView(!isHomeScreenView) },
                                onExpandFullScreen = onExpandFullScreen
                            )
                        }
                    }
                }
            }

            if (browsingItems.size > 1 && pagerState.currentPage < browsingItems.lastIndex) {
                FilledTonalIconButton(
                    onClick = { onAnimatePagerTo(pagerState.currentPage + 1) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(38.dp)
                        .testTag("detail_next_wallpaper")
                ) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next wallpaper")
                }
            }
        }

        // Mode-Specific Stage Control Bar below the phone(s)
        when (currentItem.kind) {
            WallpaperKind.DUAL -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onToggleSwapDual,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("dual_swap_pair_button")
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (swapDualScreens) "Swapped (Home ⇄ Lock)" else "Swap Lock ⇄ Home")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalIconButton(
                        onClick = onExpandFullScreen,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        modifier = Modifier
                            .size(42.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .testTag("detail_fullscreen_button")
                    ) {
                        Icon(Icons.Rounded.Fullscreen, contentDescription = "Full screen dual preview")
                    }
                }
            }
            WallpaperKind.SIMPLE -> {
                // Quick 1-Tap Simple Readability Presets + Lock/Home flip
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StandardFlipAndFullscreenBar(
                        isHomeScreenView = isHomeScreenView,
                        accent = EmeraldSuccess,
                        onSetHomeView = onSetHomeView,
                        onExpandFullScreen = onExpandFullScreen
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SimpleToneChip(
                            label = "Pure",
                            selected = dimFraction < 0.02f && blurDp < 0.5f,
                            onClick = { onSelectQuickSimpleTone(0f, 0f) }
                        )
                        SimpleToneChip(
                            label = "Dim 15%",
                            selected = dimFraction in 0.12f..0.18f && blurDp < 0.5f,
                            onClick = { onSelectQuickSimpleTone(0.15f, 0f) }
                        )
                        SimpleToneChip(
                            label = "Night 30%",
                            selected = dimFraction >= 0.27f && blurDp < 0.5f,
                            onClick = { onSelectQuickSimpleTone(0.30f, 0f) }
                        )
                        SimpleToneChip(
                            label = "Soft Blur",
                            selected = blurDp >= 5f,
                            onClick = { onSelectQuickSimpleTone(0.08f, 8f) }
                        )
                    }
                }
            }
            WallpaperKind.LIVE -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StandardFlipAndFullscreenBar(
                        isHomeScreenView = isHomeScreenView,
                        accent = LuminousViolet,
                        onSetHomeView = onSetHomeView,
                        onExpandFullScreen = onExpandFullScreen
                    )
                    // Live Shader Audition Strip so users can test all Live shaders right here
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(WallpaperCatalog.liveItems, key = { it.id }) { liveItem ->
                            val selected = liveItem.id == currentItem.id
                            val dotColor = Color(liveItem.livePreset?.secondaryHex ?: 0xFFA78BFA)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) LuminousViolet.copy(alpha = 0.22f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) LuminousViolet else MaterialTheme.colorScheme.outlineVariant,
                                        CircleShape
                                    )
                                    .clickable { onSwitchLiveItem(liveItem) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Text(
                                    text = liveItem.title.substringBefore(" "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) LuminousViolet else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                StandardFlipAndFullscreenBar(
                    isHomeScreenView = isHomeScreenView,
                    accent = ElectricCyan,
                    onSetHomeView = onSetHomeView,
                    onExpandFullScreen = onExpandFullScreen
                )
            }
        }
    }
}

@Composable
private fun StandardFlipAndFullscreenBar(
    isHomeScreenView: Boolean,
    accent: Color,
    onSetHomeView: (Boolean) -> Unit,
    onExpandFullScreen: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .padding(4.dp)
        ) {
            PreviewModePill(
                label = "Lock Screen",
                icon = Icons.Rounded.Lock,
                selected = !isHomeScreenView,
                accent = accent,
                testTag = "detail_lock_flip_chip",
                onClick = { onSetHomeView(false) }
            )
            FilledTonalIconButton(
                onClick = { onSetHomeView(!isHomeScreenView) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = accent
                ),
                modifier = Modifier
                    .size(36.dp)
                    .testTag("detail_flip_toggle_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flip,
                    contentDescription = "Flip between Lock and Home preview",
                    modifier = Modifier.size(18.dp)
                )
            }
            PreviewModePill(
                label = "Home Screen",
                icon = Icons.Rounded.Home,
                selected = isHomeScreenView,
                accent = accent,
                testTag = "detail_home_flip_chip",
                onClick = { onSetHomeView(true) }
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        FilledTonalIconButton(
            onClick = onExpandFullScreen,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier
                .size(44.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .testTag("detail_fullscreen_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Fullscreen,
                contentDescription = "Full screen real device preview"
            )
        }
    }
}

@Composable
private fun SimpleToneChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        ),
        color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) EmeraldSuccess else MaterialTheme.colorScheme.surfaceVariant)
            .border(
                1.dp,
                if (selected) EmeraldSuccess else MaterialTheme.colorScheme.outlineVariant,
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
private fun DualTwinPhonesStage(
    item: WallpaperItem,
    swapDualScreens: Boolean,
    dimFraction: Float,
    blurDp: Float,
    fitCenterMode: Boolean,
    deviceSpecs: RealDeviceSpecs,
    clockSnapshot: LiveClockSnapshot,
    installedApps: List<InstalledAppTile>,
    onTapLockPhone: () -> Unit,
    onTapHomePhone: () -> Unit
) {
    val baseLock = item.dualLockArtSource ?: item.artSource
    val baseHome = item.artSource
    val lockArt = if (swapDualScreens) baseHome else baseLock
    val homeArt = if (swapDualScreens) baseLock else baseHome

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Twin Phone: REAL LOCK SCREEN
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(deviceSpecs.screenAspectRatio)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF05070B))
                        .border(2.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                        .clickable(onClick = onTapLockPhone)
                        .testTag("dual_stage_lock_phone")
                ) {
                    WallpaperArtView(
                        artSource = lockArt,
                        blurRadiusDp = blurDp * 0.5f,
                        contentScale = if (fitCenterMode) ContentScale.Fit else ContentScale.Crop,
                        contentDescription = "${item.title} Lock",
                        modifier = Modifier.fillMaxSize()
                    )
                    if (dimFraction > 0.005f) {
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = dimFraction)))
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = clockSnapshot.shortDateText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = clockSnapshot.timeText,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        text = "LOCK SCREEN",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = ElectricCyan,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                            .clip(CircleShape)
                            .background(Color(0xBB090B10))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Right Twin Phone: REAL HOME SCREEN WITH INSTALLED APPS
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(deviceSpecs.screenAspectRatio)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF05070B))
                        .border(2.dp, LuminousViolet.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                        .clickable(onClick = onTapHomePhone)
                        .testTag("dual_stage_home_phone")
                ) {
                    WallpaperArtView(
                        artSource = homeArt,
                        blurRadiusDp = blurDp,
                        contentScale = if (fitCenterMode) ContentScale.Fit else ContentScale.Crop,
                        contentDescription = "${item.title} Home",
                        modifier = Modifier.fillMaxSize()
                    )
                    if (dimFraction > 0.005f) {
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = dimFraction)))
                    }
                    val gridApps = installedApps.drop(4).take(4)
                    val dockApps = installedApps.take(4)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = clockSnapshot.statusBarTime,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (gridApps.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    gridApps.forEach { app ->
                                        Image(
                                            bitmap = app.icon,
                                            contentDescription = app.label,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                    }
                                }
                            }
                            if (dockApps.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x88090B10))
                                        .padding(vertical = 5.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    dockApps.forEach { app ->
                                        Image(
                                            bitmap = app.icon,
                                            contentDescription = app.label,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = "HOME SCREEN",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = LuminousViolet,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                            .clip(CircleShape)
                            .background(Color(0xBB090B10))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Central Sync Link Pill
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, ElectricCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Link,
                contentDescription = "Synced Dual Pair",
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsAndOptionsSection(
    currentItem: WallpaperItem,
    isUnlocked: Boolean,
    isBusy: Boolean,
    isActionWorking: Boolean,
    swapDualScreens: Boolean,
    previewDimFraction: Float,
    previewBlurDp: Float,
    fitCenterMode: Boolean,
    advancedExpanded: Boolean,
    paletteColors: List<Long>,
    deviceSpecs: RealDeviceSpecs,
    onToggleAdvanced: () -> Unit,
    onDimChange: (Float) -> Unit,
    onBlurChange: (Float) -> Unit,
    onFitChange: (Boolean) -> Unit,
    onResetTweaks: () -> Unit,
    onToggleSwapDual: () -> Unit,
    onEditInStudio: (WallpaperItem) -> Unit,
    onSaveCopy: (WallpaperItem, Float, Float) -> Unit,
    onUnlockClick: (WallpaperItem) -> Unit,
    onLaunchLivePicker: (WallpaperItem) -> Unit,
    onApplyDualPair: (WallpaperItem) -> Unit,
    onOpenApplySheet: () -> Unit,
    onApplyStaticTarget: (WallpaperItem, WallpaperTarget, Float, Float) -> Unit,
    onLaunchSystemCrop: (WallpaperArtSource) -> Unit,
    onCopyHex: (Long) -> Unit
) {
    // Title & Device Match Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = currentItem.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "${currentItem.subtitle} • ${currentItem.resolutionLabel}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Real preview for ${deviceSpecs.shortModel} (${deviceSpecs.resolutionLabel})",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldSuccess
                )
            }
        }

        if (!isUnlocked) {
            BadgePill(
                label = "${currentItem.coinCost} Coins",
                accent = AmberGold,
                icon = Icons.Rounded.MonetizationOn
            )
        }
    }

    // Primary Action Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (currentItem.kind != WallpaperKind.LIVE) {
            OutlinedButton(
                onClick = { onEditInStudio(currentItem) },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("detail_edit_studio_button")
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Studio")
            }

            if (isUnlocked && currentItem.kind != WallpaperKind.DUAL) {
                OutlinedButton(
                    onClick = { onSaveCopy(currentItem, previewDimFraction, previewBlurDp) },
                    enabled = !isBusy && !isActionWorking,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("detail_save_copy_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = "Save HD", modifier = Modifier.size(20.dp))
                }
            }
        }

        Button(
            onClick = {
                when {
                    !isUnlocked -> onUnlockClick(currentItem)
                    currentItem.kind == WallpaperKind.LIVE -> onLaunchLivePicker(currentItem)
                    currentItem.kind == WallpaperKind.DUAL -> {
                        val effectiveDual = if (swapDualScreens && currentItem.dualLockArtSource != null) {
                            currentItem.copy(
                                artSource = currentItem.dualLockArtSource,
                                dualLockArtSource = currentItem.artSource
                            )
                        } else {
                            currentItem
                        }
                        onApplyDualPair(effectiveDual)
                    }
                    else -> onOpenApplySheet()
                }
            },
            enabled = !isBusy && !isActionWorking,
            shape = RoundedCornerShape(14.dp),
            colors = when {
                !isUnlocked -> ButtonDefaults.buttonColors(
                    containerColor = AmberGold,
                    contentColor = Color.Black
                )
                currentItem.kind == WallpaperKind.LIVE -> ButtonDefaults.buttonColors(
                    containerColor = LuminousViolet,
                    contentColor = Color.Black
                )
                currentItem.kind == WallpaperKind.SIMPLE -> ButtonDefaults.buttonColors(
                    containerColor = EmeraldSuccess,
                    contentColor = Color.Black
                )
                else -> ButtonDefaults.buttonColors()
            },
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("detail_primary_action_button")
        ) {
            Icon(
                imageVector = when {
                    !isUnlocked -> Icons.Rounded.MonetizationOn
                    currentItem.kind == WallpaperKind.LIVE -> Icons.Rounded.PlayCircle
                    else -> Icons.Rounded.Wallpaper
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                when {
                    isBusy || isActionWorking -> "Applying..."
                    !isUnlocked -> "Unlock (${currentItem.coinCost})"
                    currentItem.kind == WallpaperKind.LIVE -> "Open Live Picker"
                    currentItem.kind == WallpaperKind.DUAL -> "Apply Synced Dual"
                    previewDimFraction > 0.01f || previewBlurDp > 0.5f -> "Apply With Tweaks"
                    else -> "Set Wallpaper"
                }
            )
        }
    }

    // Type-Specific Quick Actions Strip
    if (isUnlocked && currentItem.kind == WallpaperKind.DUAL) {
        val baseLock = currentItem.dualLockArtSource ?: currentItem.artSource
        val baseHome = currentItem.artSource
        val effectiveLock = if (swapDualScreens) baseHome else baseLock
        val effectiveHome = if (swapDualScreens) baseLock else baseHome

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickTargetPill(
                label = "Lock Only",
                icon = Icons.Rounded.Lock,
                enabled = !isBusy && !isActionWorking,
                onClick = {
                    onApplyStaticTarget(
                        currentItem.copy(artSource = effectiveLock),
                        WallpaperTarget.LOCK,
                        previewDimFraction,
                        previewBlurDp
                    )
                },
                modifier = Modifier.weight(1f)
            )
            QuickTargetPill(
                label = "Home Only",
                icon = Icons.Rounded.Home,
                enabled = !isBusy && !isActionWorking,
                onClick = {
                    onApplyStaticTarget(
                        currentItem.copy(artSource = effectiveHome),
                        WallpaperTarget.HOME,
                        previewDimFraction,
                        previewBlurDp
                    )
                },
                modifier = Modifier.weight(1f)
            )
            QuickTargetPill(
                label = "Swap Screens",
                icon = Icons.Rounded.SwapHoriz,
                enabled = !isBusy && !isActionWorking,
                onClick = onToggleSwapDual,
                modifier = Modifier.weight(1f)
            )
        }
    } else if (isUnlocked && (currentItem.kind == WallpaperKind.STATIC || currentItem.kind == WallpaperKind.SIMPLE)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickTargetPill(
                label = "Home",
                icon = Icons.Rounded.Home,
                enabled = !isBusy && !isActionWorking,
                onClick = {
                    onApplyStaticTarget(currentItem, WallpaperTarget.HOME, previewDimFraction, previewBlurDp)
                },
                modifier = Modifier.weight(1f)
            )
            QuickTargetPill(
                label = "Lock",
                icon = Icons.Rounded.Lock,
                enabled = !isBusy && !isActionWorking,
                onClick = {
                    onApplyStaticTarget(currentItem, WallpaperTarget.LOCK, previewDimFraction, previewBlurDp)
                },
                modifier = Modifier.weight(1f)
            )
            QuickTargetPill(
                label = "Both",
                icon = Icons.Rounded.PhoneAndroid,
                enabled = !isBusy && !isActionWorking,
                onClick = {
                    onApplyStaticTarget(currentItem, WallpaperTarget.BOTH, previewDimFraction, previewBlurDp)
                },
                modifier = Modifier.weight(1f)
            )
            QuickTargetPill(
                label = "Crop",
                icon = Icons.Rounded.Crop,
                enabled = !isBusy && !isActionWorking,
                onClick = { onLaunchSystemCrop(currentItem.artSource) },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // ADVANCED OPTIONS CARD (Depth Blur, Readability Dim, Fit Mode, Extracted Color Palette & Specs)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleAdvanced)
                .testTag("detail_advanced_options_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Advanced Options & Palette",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
            Icon(
                imageVector = if (advancedExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = "Toggle advanced options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        AnimatedVisibility(
            visible = advancedExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (currentItem.kind != WallpaperKind.LIVE) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Icon Readability Dim",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${(previewDimFraction * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                        }
                        Slider(
                            value = previewDimFraction,
                            onValueChange = onDimChange,
                            valueRange = 0f..0.45f,
                            modifier = Modifier.testTag("detail_dim_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Home Depth Blur",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${previewBlurDp.roundToInt()} dp",
                                style = MaterialTheme.typography.labelMedium,
                                color = LuminousViolet
                            )
                        }
                        Slider(
                            value = previewBlurDp,
                            onValueChange = onBlurChange,
                            valueRange = 0f..18f,
                            modifier = Modifier.testTag("detail_blur_slider")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !fitCenterMode,
                                onClick = { onFitChange(false) },
                                label = { Text("Fill Screen") }
                            )
                            FilterChip(
                                selected = fitCenterMode,
                                onClick = { onFitChange(true) },
                                label = { Text("Fit Artwork") }
                            )
                        }

                        if (previewDimFraction > 0.01f || previewBlurDp > 0.5f || fitCenterMode) {
                            TextButton(onClick = onResetTweaks) {
                                Text("Reset")
                            }
                        }
                    }
                }

                if (paletteColors.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Extracted Palette (Tap to copy hex)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            paletteColors.forEach { hex ->
                                val hexStr = remember(hex) {
                                    String.format("#%06X", (0xFFFFFFL and hex))
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onCopyHex(hex) }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    )
                                    Text(
                                        text = hexStr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                if (currentItem.tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        currentItem.tags.forEach { tag ->
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlippableRealPhoneMockup(
    item: WallpaperItem,
    isHomeScreenView: Boolean,
    isActivePage: Boolean,
    liveMotionPlaying: Boolean,
    dimFraction: Float,
    blurDp: Float,
    fitCenterMode: Boolean,
    deviceSpecs: RealDeviceSpecs,
    clockSnapshot: LiveClockSnapshot,
    installedApps: List<InstalledAppTile>,
    frameAccent: Color,
    onTapPhone: () -> Unit,
    onExpandFullScreen: () -> Unit
) {
    val rotationY by animateFloatAsState(
        targetValue = if (isHomeScreenView) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 340f),
        label = "phone_flip_rotation"
    )
    val showingBack = rotationY > 90f
    val displayedArt = if (item.kind == WallpaperKind.DUAL && !showingBack) {
        item.dualLockArtSource ?: item.artSource
    } else {
        item.artSource
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(deviceSpecs.screenAspectRatio)
            .graphicsLayer {
                this.rotationY = rotationY
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFF05070B))
            .border(
                width = 2.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.35f),
                        frameAccent.copy(alpha = 0.65f),
                        Color.White.copy(alpha = 0.16f)
                    )
                ),
                shape = RoundedCornerShape(30.dp)
            )
            .clickable(onClick = onTapPhone)
            .testTag("detail_phone_mockup")
    ) {
        WallpaperArtView(
            artSource = displayedArt,
            livePreset = item.livePreset,
            animateLive = item.kind == WallpaperKind.LIVE && isActivePage && liveMotionPlaying,
            blurRadiusDp = blurDp,
            contentScale = if (fitCenterMode) ContentScale.Fit else ContentScale.Crop,
            contentDescription = item.title,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (showingBack) -1f else 1f
                }
        )

        if (dimFraction > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimFraction))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (showingBack) this.rotationY = 180f
                }
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (showingBack) clockSnapshot.statusBarTime else deviceSpecs.shortModel.take(12),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(0.7.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    if (deviceSpecs.hasWifi) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    } else if (deviceSpecs.hasNetwork) {
                        Icon(
                            imageVector = Icons.Rounded.SignalCellularAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Icon(
                        imageVector = if (deviceSpecs.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${deviceSpecs.batteryPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White
                    )
                }
            }

            if (!showingBack) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = clockSnapshot.dateText,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Text(
                        text = clockSnapshot.timeText,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 46.sp
                        ),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x9910141D))
                            .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        val selfTile = installedApps.lastOrNull()
                        if (selfTile != null) {
                            Image(
                                bitmap = selfTile.icon,
                                contentDescription = selfTile.label,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lock Screen Preview",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "${item.title} • Tap card to flip",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 14.dp, start = 8.dp, end = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0x88090B10)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlashlightOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xAA090B10))
                            .clickable(onClick = onExpandFullScreen)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "LOCK • FULL",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = frameAccent
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0x88090B10)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            } else {
                val dockApps = installedApps.take(4)
                val gridApps = installedApps.drop(4).take(8)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 28.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = clockSnapshot.dateText,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        Text(
                            text = "${deviceSpecs.shortModel} • Android ${deviceSpecs.androidVersion}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        gridApps.chunked(4).forEach { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                rowApps.forEach { app ->
                                    RealAppIconCell(app = app, iconSize = 30, showLabel = true)
                                }
                                repeat(4 - rowApps.size) {
                                    Spacer(modifier = Modifier.width(36.dp))
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(Color(0x99121620))
                                .border(0.6.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Search apps & web",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }

                        if (dockApps.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x780A0D14))
                                    .padding(vertical = 6.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                dockApps.forEach { app ->
                                    RealAppIconCell(app = app, iconSize = 30, showLabel = false)
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .width(56.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.72f))
            )
        }
    }
}

@Composable
private fun RealAppIconCell(
    app: InstalledAppTile,
    iconSize: Int,
    showLabel: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.width((iconSize + 14).dp)
    ) {
        Image(
            bitmap = app.icon,
            contentDescription = app.label,
            modifier = Modifier
                .size(iconSize.dp)
                .clip(RoundedCornerShape((iconSize * 0.26f).dp))
        )
        if (showLabel) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FullScreenRealDeviceOverlay(
    item: WallpaperItem,
    isHomeScreenView: Boolean,
    swapDualScreens: Boolean,
    liveMotionPlaying: Boolean,
    hideHud: Boolean,
    dimFraction: Float,
    blurDp: Float,
    fitCenterMode: Boolean,
    deviceSpecs: RealDeviceSpecs,
    clockSnapshot: LiveClockSnapshot,
    installedApps: List<InstalledAppTile>,
    isUnlocked: Boolean,
    isBusy: Boolean,
    onToggleHud: () -> Unit,
    onSetHomeView: (Boolean) -> Unit,
    onExitFullScreen: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val displayedArt = if (item.kind == WallpaperKind.DUAL) {
        val lockArt = item.dualLockArtSource ?: item.artSource
        val homeArt = item.artSource
        when {
            !isHomeScreenView && !swapDualScreens -> lockArt
            !isHomeScreenView && swapDualScreens -> homeArt
            isHomeScreenView && !swapDualScreens -> homeArt
            else -> lockArt
        }
    } else {
        item.artSource
    }
    val tapSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(interactionSource = tapSource, indication = null, onClick = onToggleHud)
    ) {
        WallpaperArtView(
            artSource = displayedArt,
            livePreset = item.livePreset,
            animateLive = item.kind == WallpaperKind.LIVE && liveMotionPlaying,
            blurRadiusDp = blurDp,
            contentScale = if (fitCenterMode) ContentScale.Fit else ContentScale.Crop,
            contentDescription = item.title,
            modifier = Modifier.fillMaxSize()
        )

        if (dimFraction > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimFraction))
            )
        }

        if (!isHomeScreenView) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 72.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = clockSnapshot.dateText,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
                Text(
                    text = clockSnapshot.timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 78.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        } else {
            val dockApps = installedApps.take(4)
            val gridApps = installedApps.drop(4).take(8)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 22.dp)
                    .padding(top = 74.dp, bottom = 94.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = clockSnapshot.dateText,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                    Text(
                        text = "${deviceSpecs.shortModel} • ${deviceSpecs.batteryPercent}% Battery",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    gridApps.chunked(4).forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowApps.forEach { app ->
                                RealAppIconCell(app = app, iconSize = 52, showLabel = true)
                            }
                            repeat(4 - rowApps.size) {
                                Spacer(modifier = Modifier.width(66.dp))
                            }
                        }
                    }

                    if (dockApps.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0x780A0D14))
                                .padding(vertical = 12.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            dockApps.forEach { app ->
                                RealAppIconCell(app = app, iconSize = 52, showLabel = false)
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !hideHud,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = onExitFullScreen,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color(0xB8090B10),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.FullscreenExit, contentDescription = "Exit full screen")
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xC8090B10))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PreviewModePill(
                            label = "Lock",
                            icon = Icons.Rounded.Lock,
                            selected = !isHomeScreenView,
                            accent = ElectricCyan,
                            testTag = "fullscreen_lock_pill",
                            onClick = { onSetHomeView(false) }
                        )
                        PreviewModePill(
                            label = "Home",
                            icon = Icons.Rounded.Home,
                            selected = isHomeScreenView,
                            accent = LuminousViolet,
                            testTag = "fullscreen_home_pill",
                            onClick = { onSetHomeView(true) }
                        )
                    }
                }

                Button(
                    onClick = onPrimaryAction,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        when {
                            isBusy -> "Applying..."
                            !isUnlocked -> "Unlock (${item.coinCost} Coins)"
                            item.kind == WallpaperKind.LIVE -> "Open Live Picker"
                            item.kind == WallpaperKind.DUAL -> "Apply Synced Dual"
                            else -> "Set Wallpaper"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.Black else Color.White,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color.Black else Color.White
        )
    }
}

@Composable
private fun QuickTargetPill(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}
