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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ads.AdaptiveBannerAd
import com.example.data.WallpaperCatalog
import com.example.model.CoinTransaction
import com.example.model.SavedStudioEdit
import com.example.model.UserProfile
import com.example.model.WallpaperItem
import com.example.ui.components.WallpaperArtView
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LuminousViolet
import com.example.viewmodel.WalletDashboardData

@Composable
fun ProfileWalletScreen(
    data: WalletDashboardData,
    gridColumns: Int,
    isRewardedReady: Boolean,
    isRewardedLoading: Boolean,
    onWatchRewardedAd: (Long) -> Unit,
    onClaimDailyCheckIn: (UserProfile) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onOpenSavedEdit: (SavedStudioEdit) -> Unit,
    onDeleteSavedEdit: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = data.profile
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    val favoriteWallpapers = remember(data.favorites) {
        data.favorites.mapNotNull { WallpaperCatalog.findById(it.wallpaperId) }
    }
    val favoriteRows = remember(favoriteWallpapers, gridColumns) {
        favoriteWallpapers.chunked(gridColumns.coerceAtLeast(2))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // User Profile Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (!profile?.photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile?.photoUrl,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, ElectricCyan, CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (profile?.displayName?.firstOrNull() ?: 'L').uppercaseChar().toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ElectricCyan
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = profile?.displayName ?: "Lumina Creator",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Cloud Synced • ${data.unlocks.size} Unlocked",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("profile_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Sign out",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Coin Wallet & 7-Day Visual Streak Hero Card
            item {
                val streak = (profile?.dailyStreakCount ?: 0L).toInt().coerceAtLeast(0)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1A1E2B), Color(0xFF111827))
                            )
                        )
                        .border(1.dp, AmberGold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "COIN WALLET",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = AmberGold,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "${profile?.coinBalance ?: 0}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$streak Day Streak",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSuccess
                            )
                            Text(
                                text = "+25 daily check-in",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 7-Day Visual Streak Strip
                    SevenDayStreakStrip(
                        streakCount = streak,
                        hasCheckedInToday = data.hasCheckedInToday
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onWatchRewardedAd(profile?.coinBalance ?: 0L) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("wallet_watch_rewarded_ad_button")
                        ) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                when {
                                    isRewardedLoading -> "Loading Ad..."
                                    isRewardedReady -> "Watch Ad +50"
                                    else -> "Reward Ad +50"
                                }
                            )
                        }

                        OutlinedButton(
                            onClick = { if (profile != null) onClaimDailyCheckIn(profile) },
                            enabled = profile != null && !data.hasCheckedInToday,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_daily_checkin_button")
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (data.hasCheckedInToday) "Claimed" else "Daily +25")
                        }
                    }

                    // Transparent Ad & Reward Status Footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x55090B10))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isRewardedReady -> EmeraldSuccess
                                            isRewardedLoading -> AmberGold
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                            )
                            Text(
                                text = when {
                                    isRewardedReady -> "Rewarded Video Ready (+50 Coins)"
                                    isRewardedLoading -> "Preparing Rewarded Video..."
                                    else -> "Tap Reward Ad to preload"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Light Ad Cap",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }
            }

            // Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Applied",
                        value = "${profile?.totalWallpapersApplied ?: 0}",
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Edits",
                        value = "${profile?.totalEditsSaved ?: 0}",
                        accent = LuminousViolet,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Favorites",
                        value = "${favoriteWallpapers.size}",
                        accent = Color(0xFFF43F5E),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Banner Ad
            item {
                AdaptiveBannerAd()
            }

            // Sub-view Switcher
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        icon = { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("profile_tab_favorites")
                    ) {
                        Text("Favorites")
                    }
                    SegmentedButton(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        icon = { Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("profile_tab_edits")
                    ) {
                        Text("Edits")
                    }
                    SegmentedButton(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        icon = { Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("profile_tab_ledger")
                    ) {
                        Text("Ledger")
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    if (favoriteWallpapers.isEmpty()) {
                        item {
                            EmptyCollectionNotice(
                                title = "No favorites yet",
                                subtitle = "Tap the heart on any Simple, 4K, Dual, or Live wallpaper to save it here."
                            )
                        }
                    } else {
                        items(favoriteRows) { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { wallpaper ->
                                    FavoriteVisualTile(
                                        item = wallpaper,
                                        onClick = { onOpenWallpaper(wallpaper) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat((gridColumns.coerceAtLeast(2) - rowItems.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (data.savedEdits.isEmpty()) {
                        item {
                            EmptyCollectionNotice(
                                title = "No saved studio presets",
                                subtitle = "Customize any wallpaper or photo in Studio and tap Save to sync your presets."
                            )
                        }
                    } else {
                        items(data.savedEdits, key = { it.id }) { edit ->
                            SavedEditCard(
                                edit = edit,
                                onOpen = { onOpenSavedEdit(edit) },
                                onDelete = { onDeleteSavedEdit(edit.id) }
                            )
                        }
                    }
                }
                else -> {
                    if (data.transactions.isEmpty()) {
                        item {
                            EmptyCollectionNotice(
                                title = "No coin activity yet",
                                subtitle = "Claim your daily check-in or watch a rewarded ad to start earning."
                            )
                        }
                    } else {
                        items(data.transactions, key = { it.id }) { tx ->
                            TransactionRow(tx = tx)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SevenDayStreakStrip(
    streakCount: Int,
    hasCheckedInToday: Boolean
) {
    val filledCount = (streakCount % 7).let { mod ->
        if (streakCount > 0 && mod == 0) 7 else mod
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x66090B10))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (day in 1..7) {
            val completed = day <= filledCount
            val isTodayNext = !hasCheckedInToday && day == (filledCount + 1).coerceAtMost(7)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                completed -> EmeraldSuccess
                                isTodayNext -> AmberGold.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = when {
                                completed -> EmeraldSuccess
                                isTodayNext -> AmberGold
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (completed) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Day $day completed",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = "$day",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isTodayNext) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "D$day",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (completed) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .padding(vertical = 14.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun FavoriteVisualTile(
    item: WallpaperItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.74f)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        WallpaperArtView(
            artSource = item.artSource,
            livePreset = item.livePreset,
            animateLive = false,
            isThumbnail = true,
            contentDescription = item.title,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0xEC090B10)))
                )
                .padding(10.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.kind.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SavedEditCard(
    edit: SavedStudioEdit,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val baseItem = remember(edit.baseWallpaperId) {
        WallpaperCatalog.findById(edit.baseWallpaperId) ?: WallpaperCatalog.items.first()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .clickable(onClick = onOpen)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        WallpaperArtView(
            artSource = baseItem.artSource,
            animateLive = false,
            isThumbnail = true,
            blurRadiusDp = (edit.blurRadius.toFloat() / 4f).coerceIn(0f, 6f),
            modifier = Modifier
                .size(width = 58.dp, height = 74.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = edit.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${edit.filterName} • ${edit.aspectRatio} • ${edit.rotationDeg}°",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!edit.overlayText.isNullOrBlank()) {
                Text(
                    text = "\"${edit.overlayText}\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete preset",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TransactionRow(tx: CoinTransaction) {
    val positive = tx.amount >= 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = tx.description, style = MaterialTheme.typography.titleSmall)
            Text(
                text = tx.type.replace("_", " ").uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = if (positive) "+${tx.amount}" else "${tx.amount}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (positive) EmeraldSuccess else AmberGold
        )
    }
}

@Composable
private fun EmptyCollectionNotice(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(30.dp)
        )
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
