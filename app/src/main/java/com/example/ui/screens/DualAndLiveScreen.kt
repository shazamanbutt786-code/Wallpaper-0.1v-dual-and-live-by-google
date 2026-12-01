package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.data.WallpaperCatalog
import com.example.model.WallpaperItem
import com.example.model.WallpaperKind
import com.example.preview.DevicePreviewHelper
import com.example.preview.InstalledAppTile
import com.example.preview.rememberLiveClockState
import com.example.ui.components.BadgePill
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.WallpaperArtView
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuminousViolet
import com.example.viewmodel.GalleryFeedData

@Composable
fun DualAndLiveScreen(
    feed: GalleryFeedData,
    isWideLayout: Boolean,
    onPreviewItem: (WallpaperItem) -> Unit,
    onApplyDual: (WallpaperItem) -> Unit,
    onLaunchLive: (WallpaperItem) -> Unit,
    onUnlockRequest: (WallpaperItem) -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val dualItems = WallpaperCatalog.dualItems
    val liveItems = WallpaperCatalog.liveItems
    val columns = if (isWideLayout) 2 else 1

    val context = LocalContext.current
    val clock = rememberLiveClockState()
    var installedApps by remember { mutableStateOf<List<InstalledAppTile>>(emptyList()) }
    LaunchedEffect(context) {
        installedApps = DevicePreviewHelper.loadInstalledHomeApps(context)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Dual & Live",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Paired screens & 60fps animated shaders",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CoinBalancePill(
                balance = feed.profile?.coinBalance ?: 0L,
                onClick = onOpenWallet
            )
        }

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                modifier = Modifier.testTag("tab_dual_wallpapers")
            ) {
                Text("Dual Pairs (${dualItems.size})")
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = { Icon(Icons.Rounded.PlayCircle, contentDescription = null) },
                modifier = Modifier.testTag("tab_live_wallpapers")
            ) {
                Text("Live Motion (${liveItems.size})")
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (selectedTab == 0) {
                items(dualItems, key = { it.id }) { item ->
                    val unlocked = item.coinCost == 0 || feed.unlockedIds.contains(item.id)
                    DualPairCard(
                        item = item,
                        isUnlocked = unlocked,
                        clockTime = clock.timeText,
                        dockApps = installedApps.take(4),
                        onPreview = { onPreviewItem(item) },
                        onApplyOrUnlock = {
                            if (unlocked) onApplyDual(item) else onUnlockRequest(item)
                        }
                    )
                }
            } else {
                items(liveItems, key = { it.id }) { item ->
                    val unlocked = item.coinCost == 0 || feed.unlockedIds.contains(item.id)
                    LiveWallpaperCard(
                        item = item,
                        isUnlocked = unlocked,
                        onPreview = { onPreviewItem(item) },
                        onSetOrUnlock = {
                            if (unlocked) onLaunchLive(item) else onUnlockRequest(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DualPairCard(
    item: WallpaperItem,
    isUnlocked: Boolean,
    clockTime: String,
    dockApps: List<InstalledAppTile>,
    onPreview: () -> Unit,
    onApplyOrUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .clickable(onClick = onPreview)
            .padding(16.dp)
            .testTag("dual_card_${item.id}"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isUnlocked) {
                BadgePill(
                    label = "${item.coinCost}",
                    accent = AmberGold,
                    icon = Icons.Rounded.MonetizationOn
                )
            } else {
                BadgePill(
                    label = "READY",
                    accent = ElectricCyan,
                    icon = Icons.Rounded.CheckCircle
                )
            }
        }

        // Side-by-side Lock Screen + Home Screen mini phone mockups with real time & real device dock icons
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Lock Screen Mockup
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.62f)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.5.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                ) {
                    WallpaperArtView(
                        artSource = item.dualLockArtSource ?: item.artSource,
                        isThumbnail = true,
                        contentDescription = "${item.title} Lock Screen",
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = clockTime,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        text = "LOCK SCREEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xAA090B10))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Home Screen Mockup with real device dock icons
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.62f)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.5.dp, LuminousViolet.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                ) {
                    WallpaperArtView(
                        artSource = item.artSource,
                        isThumbnail = true,
                        contentDescription = "${item.title} Home Screen",
                        modifier = Modifier.fillMaxSize()
                    )
                    if (dockApps.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x88090B10))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dockApps.forEach { app ->
                                Image(
                                    bitmap = app.icon,
                                    contentDescription = app.label,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                )
                            }
                        }
                    }
                    Text(
                        text = "HOME SCREEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xAA090B10))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Central synced pair pill
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, ElectricCyan.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = "Synchronized dual pair",
                    tint = ElectricCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Button(
            onClick = onApplyOrUnlock,
            shape = RoundedCornerShape(14.dp),
            colors = if (isUnlocked) {
                ButtonDefaults.buttonColors()
            } else {
                ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = Color.Black)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("dual_action_${item.id}")
        ) {
            Icon(
                imageVector = if (isUnlocked) Icons.Rounded.Wallpaper else Icons.Rounded.MonetizationOn,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                if (isUnlocked) "Apply Dual Pair" else "Unlock Pair (${item.coinCost} Coins)"
            )
        }
    }
}

@Composable
private fun LiveWallpaperCard(
    item: WallpaperItem,
    isUnlocked: Boolean,
    onPreview: () -> Unit,
    onSetOrUnlock: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .clickable(onClick = onPreview)
            .testTag("live_card_${item.id}")
    ) {
        WallpaperArtView(
            artSource = item.artSource,
            livePreset = item.livePreset,
            animateLive = true,
            contentDescription = item.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xCC090B10), Color(0xF0090B10))
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BadgePill(
                label = "LIVE 60FPS",
                accent = LuminousViolet,
                icon = Icons.Rounded.PlayCircle
            )
            if (!isUnlocked) {
                BadgePill(
                    label = "${item.coinCost}",
                    accent = AmberGold,
                    icon = Icons.Rounded.MonetizationOn
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = item.title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onSetOrUnlock,
                shape = RoundedCornerShape(14.dp),
                colors = if (isUnlocked) {
                    ButtonDefaults.buttonColors(
                        containerColor = LuminousViolet,
                        contentColor = Color.Black
                    )
                } else {
                    ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = Color.Black)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("live_action_${item.id}")
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Rounded.PlayCircle else Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isUnlocked) "Set Live Wallpaper" else "Unlock Live (${item.coinCost} Coins)"
                )
            }
        }
    }
}
