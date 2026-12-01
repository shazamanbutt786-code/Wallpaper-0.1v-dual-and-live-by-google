package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.WallpaperItem
import com.example.model.WallpaperKind
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LuminousViolet
import com.example.wallpaper.WallpaperTarget

@Composable
fun CoinBalancePill(
    balance: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF241D0E), Color(0xFF171A24))
                )
            )
            .border(1.dp, AmberGold.copy(alpha = 0.5f), RoundedCornerShape(50))
            .minimumInteractiveComponentSize()
            .testTag("coin_balance_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Coin balance",
                tint = AmberGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = balance.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = AmberGold
            )
        }
    }
}

@Composable
fun WallpaperGridCard(
    item: WallpaperItem,
    isUnlocked: Boolean,
    isFavorite: Boolean,
    onCardClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 500f),
        label = "card_scale"
    )
    val locked = item.coinCost > 0 && !isUnlocked

    val borderBrush = when (item.kind) {
        WallpaperKind.LIVE -> Brush.verticalGradient(
            listOf(LuminousViolet.copy(alpha = 0.65f), ElectricCyan.copy(alpha = 0.28f))
        )
        WallpaperKind.DUAL -> Brush.verticalGradient(
            listOf(ElectricCyan.copy(alpha = 0.6f), MaterialTheme.colorScheme.outlineVariant)
        )
        WallpaperKind.SIMPLE -> Brush.verticalGradient(
            listOf(EmeraldSuccess.copy(alpha = 0.42f), MaterialTheme.colorScheme.outlineVariant)
        )
        else -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.14f), MaterialTheme.colorScheme.outlineVariant)
        )
    }

    Box(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .aspectRatio(0.62f)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = if (item.kind == WallpaperKind.LIVE || item.kind == WallpaperKind.DUAL) 1.3.dp else 1.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onCardClick)
            .testTag("wallpaper_card_${item.id}")
    ) {
        // Use fast RGB_565 downsampled thumbnail decoding & static canvas in grid for 60fps scrolling
        WallpaperArtView(
            artSource = item.artSource,
            livePreset = item.livePreset,
            animateLive = false,
            isThumbnail = true,
            contentDescription = item.title,
            modifier = Modifier.fillMaxSize()
        )

        // Top type / cost badge row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            when (item.kind) {
                WallpaperKind.LIVE -> {
                    BadgePill(
                        label = "LIVE",
                        accent = LuminousViolet,
                        icon = Icons.Rounded.PlayCircle
                    )
                }
                WallpaperKind.DUAL -> {
                    BadgePill(
                        label = "DUAL 2X",
                        accent = ElectricCyan,
                        icon = Icons.Rounded.AutoAwesome
                    )
                }
                WallpaperKind.SIMPLE -> {
                    BadgePill(
                        label = "SIMPLE",
                        accent = EmeraldSuccess,
                        icon = null
                    )
                }
                else -> {
                    BadgePill(
                        label = "4K",
                        accent = Color.White,
                        icon = null
                    )
                }
            }

            if (locked) {
                BadgePill(
                    label = "${item.coinCost}",
                    accent = AmberGold,
                    icon = Icons.Rounded.MonetizationOn
                )
            } else if (item.kind == WallpaperKind.DUAL && item.dualLockArtSource != null) {
                // Visual mini Lock Screen thumbnail so users immediately spot Dual 2-screen pairs
                Box(
                    modifier = Modifier
                        .size(width = 30.dp, height = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.2.dp, ElectricCyan, RoundedCornerShape(8.dp))
                ) {
                    WallpaperArtView(
                        artSource = item.dualLockArtSource,
                        isThumbnail = true,
                        contentDescription = "Lock screen pair preview",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Bottom frosted metadata bar (uncluttered with 48dp accessible favorite target)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xC2090B10),
                            Color(0xF5090B10)
                        )
                    )
                )
                .padding(start = 12.dp, end = 4.dp, top = 18.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when (item.kind) {
                        WallpaperKind.SIMPLE -> "Clean • Icon Safe"
                        WallpaperKind.DUAL -> "Lock + Home Pair"
                        WallpaperKind.LIVE -> "60fps Motion"
                        else -> item.resolutionLabel
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when (item.kind) {
                        WallpaperKind.SIMPLE -> EmeraldSuccess.copy(alpha = 0.9f)
                        WallpaperKind.DUAL -> ElectricCyan.copy(alpha = 0.9f)
                        WallpaperKind.LIVE -> LuminousViolet.copy(alpha = 0.95f)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("favorite_btn_${item.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                    tint = if (isFavorite) Color(0xFFF43F5E) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun BadgePill(
    label: String,
    accent: Color,
    icon: ImageVector?,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xC8090B10))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
    }
}

@Composable
fun UnlockItemDialog(
    item: WallpaperItem,
    coinBalance: Long,
    isRewardedReady: Boolean,
    onUnlock: () -> Unit,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit
) {
    val canAfford = coinBalance >= item.coinCost
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Unlock ${item.title}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (canAfford) {
                        "Unlock permanent access across all your devices for ${item.coinCost} coins."
                    } else {
                        "You need ${item.coinCost} coins (current balance: $coinBalance). Watch a short rewarded ad to earn +50 coins."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = AmberGold
                    )
                    Text(
                        text = "Your Wallet: $coinBalance Coins",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberGold
                    )
                }
            }
        },
        confirmButton = {
            if (canAfford) {
                Button(
                    onClick = onUnlock,
                    modifier = Modifier.testTag("confirm_unlock_button")
                ) {
                    Text("Unlock (${item.coinCost})")
                }
            } else {
                Button(
                    onClick = onWatchAd,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = Color.Black),
                    modifier = Modifier.testTag("watch_ad_from_unlock_button")
                ) {
                    Text(if (isRewardedReady) "Watch Ad (+50)" else "Earn Coins (+50)")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyWallpaperBottomSheet(
    title: String,
    onApplyTarget: (WallpaperTarget) -> Unit,
    onSaveCopy: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Apply $title",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Choose where you want this artwork applied.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))

            ApplyOptionRow(
                icon = Icons.Rounded.Home,
                title = "Home Screen",
                subtitle = "Set behind your app icons and widgets",
                tag = "apply_home_button",
                onClick = { onApplyTarget(WallpaperTarget.HOME) }
            )
            ApplyOptionRow(
                icon = Icons.Rounded.Lock,
                title = "Lock Screen",
                subtitle = "Set on your lock screen clock canvas",
                tag = "apply_lock_button",
                onClick = { onApplyTarget(WallpaperTarget.LOCK) }
            )
            ApplyOptionRow(
                icon = Icons.Rounded.PhoneAndroid,
                title = "Both Screens",
                subtitle = "Unified look across Lock & Home",
                tag = "apply_both_button",
                onClick = { onApplyTarget(WallpaperTarget.BOTH) }
            )
            if (onSaveCopy != null) {
                OutlinedButton(
                    onClick = onSaveCopy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_copy_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Copy to Photos")
                }
            }
        }
    }
}

@Composable
private fun ApplyOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
