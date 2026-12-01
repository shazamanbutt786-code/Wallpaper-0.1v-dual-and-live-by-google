package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.ads.AdaptiveBannerAd
import com.example.data.WallpaperCatalog
import com.example.model.WallpaperCategory
import com.example.model.WallpaperItem
import com.example.model.WallpaperKind
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.WallpaperArtView
import com.example.ui.components.WallpaperGridCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LuminousViolet
import com.example.viewmodel.GalleryFeedData

@Composable
fun ExploreScreen(
    feed: GalleryFeedData,
    gridColumns: Int,
    onSelectKind: (WallpaperKind) -> Unit,
    onSelectCategory: (WallpaperCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onWallpaperClick: (WallpaperItem) -> Unit,
    onEditClick: (WallpaperItem) -> Unit,
    onFavoriteToggle: (WallpaperItem, Boolean) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var categoriesExpanded by rememberSaveable { mutableStateOf(false) }
    val hero = remember { WallpaperCatalog.items.first() }

    val firstBatchCount = gridColumns * 2
    val topBatch = remember(feed.items, firstBatchCount) { feed.items.take(firstBatchCount) }
    val restBatch = remember(feed.items, firstBatchCount) { feed.items.drop(firstBatchCount) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Slim Editorial Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(ElectricCyan, LuminousViolet))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "LuminaWalls",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${feed.items.size} curated • Simple, 4K, Dual & Live",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { categoriesExpanded = !categoriesExpanded },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (categoriesExpanded || feed.selectedCategory != WallpaperCategory.ALL) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .testTag("explore_category_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterList,
                        contentDescription = "Filter by mood or category",
                        modifier = Modifier.size(20.dp)
                    )
                }
                FilledTonalIconButton(
                    onClick = {
                        searchExpanded = !searchExpanded
                        if (!searchExpanded) onSearchChange("")
                    },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (searchExpanded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .testTag("explore_search_toggle")
                ) {
                    Icon(
                        imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Search wallpapers",
                        modifier = Modifier.size(20.dp)
                    )
                }
                CoinBalancePill(
                    balance = feed.profile?.coinBalance ?: 0L,
                    onClick = onOpenWallet
                )
            }
        }

        AnimatedVisibility(
            visible = searchExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            OutlinedTextField(
                value = feed.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search simple, aurora, dual, amoled...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (feed.searchQuery.isNotEmpty()) {
                        FilledTonalIconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(16.dp))
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp)
                    .testTag("explore_search_input")
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Compact Featured Hero Card (leaves Row 1 immediately visible above the fold)
            if (feed.searchQuery.isBlank() && feed.selectedKind == WallpaperKind.ALL && feed.selectedCategory == WallpaperCategory.ALL) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    HeroShowcaseBanner(
                        heroItem = hero,
                        onPreviewHero = { onWallpaperClick(hero) },
                        onOpenStudio = onOpenStudio
                    )
                }
            }

            // Streamlined Single-Row Kind Filter Rail (+ Expandable Category Strip)
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WallpaperKind.entries) { kind ->
                            val selected = feed.selectedKind == kind
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectKind(kind) },
                                label = {
                                    Text(
                                        text = kind.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.testTag("kind_chip_${kind.firestoreKey}")
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = categoriesExpanded || feed.selectedCategory != WallpaperCategory.ALL,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WallpaperCategory.entries) { category ->
                                val selected = feed.selectedCategory == category
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectCategory(category) },
                                    label = { Text(category.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                    ),
                                    modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                                )
                            }
                        }
                    }

                    if (feed.selectedKind != WallpaperKind.ALL) {
                        val (accentColor, contextNote) = when (feed.selectedKind) {
                            WallpaperKind.SIMPLE -> EmeraldSuccess to "Simple • Distraction-free matte & soft gradients built for crisp icon readability"
                            WallpaperKind.STATIC -> ElectricCyan to "4K Art • Ultra-high-detail editorial artwork with palette & depth options"
                            WallpaperKind.DUAL -> ElectricCyan to "Dual Pairs • Coordinated Lock Screen + calm Home Screen combos"
                            WallpaperKind.LIVE -> LuminousViolet to "Live 60fps • Hardware-smooth animated shader wallpapers"
                            WallpaperKind.ALL -> ElectricCyan to ""
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(accentColor.copy(alpha = 0.1f))
                                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                            Text(
                                text = contextNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            if (feed.items.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                            .padding(vertical = 36.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No matching wallpapers",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Try resetting filters or exploring Simple and 4K collections.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                onSelectKind(WallpaperKind.ALL)
                                onSelectCategory(WallpaperCategory.ALL)
                                onSearchChange("")
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset Filters")
                        }
                    }
                }
            } else {
                // First gallery rows render immediately above the ad banner for fast first paint
                items(topBatch, key = { it.id }) { item ->
                    val isFav = feed.favoriteIds.contains(item.id)
                    val isUnlocked = item.coinCost == 0 || feed.unlockedIds.contains(item.id)
                    WallpaperGridCard(
                        item = item,
                        isUnlocked = isUnlocked,
                        isFavorite = isFav,
                        onCardClick = { onWallpaperClick(item) },
                        onFavoriteClick = { onFavoriteToggle(item, isFav) },
                        onEditClick = { onEditClick(item) }
                    )
                }

                // Deferred Adaptive AdMob Banner placement below initial wallpaper rows
                item(span = { GridItemSpan(maxLineSpan) }) {
                    AdaptiveBannerAd()
                }

                items(restBatch, key = { it.id }) { item ->
                    val isFav = feed.favoriteIds.contains(item.id)
                    val isUnlocked = item.coinCost == 0 || feed.unlockedIds.contains(item.id)
                    WallpaperGridCard(
                        item = item,
                        isUnlocked = isUnlocked,
                        isFavorite = isFav,
                        onCardClick = { onWallpaperClick(item) },
                        onFavoriteClick = { onFavoriteToggle(item, isFav) },
                        onEditClick = { onEditClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroShowcaseBanner(
    heroItem: WallpaperItem,
    onPreviewHero: () -> Unit,
    onOpenStudio: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(182.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = 0.55f),
                        LuminousViolet.copy(alpha = 0.35f),
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onPreviewHero)
            .testTag("hero_showcase_banner")
    ) {
        WallpaperArtView(
            artSource = heroItem.artSource,
            contentDescription = heroItem.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xEE090B10),
                            Color(0xA6090B10),
                            Color(0x1F090B10)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xB8090B10))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "EDITOR'S PICK • 4K UHD",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = heroItem.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = heroItem.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onPreviewHero,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("hero_preview_button")
                    ) {
                        Text("Preview")
                    }
                    Button(
                        onClick = onOpenStudio,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .testTag("hero_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Studio")
                    }
                }
            }
        }
    }
}
