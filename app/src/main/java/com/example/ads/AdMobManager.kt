package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object AdUnitIds {
    // Official Google AdMob Test Ad Unit IDs
    const val BANNER_TEST = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL_TEST = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_TEST = "ca-app-pub-3940256099942544/5224354917"
}

class AdMobManager(private val appContext: Context) {

    private val adScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var initialized = false
    private var rewardedAd: RewardedAd? = null
    private var interstitialAd: InterstitialAd? = null
    private var applyActionCounter = 0

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    private val _isRewardedLoading = MutableStateFlow(false)
    val isRewardedLoading: StateFlow<Boolean> = _isRewardedLoading.asStateFlow()

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    fun initialize() {
        if (initialized) return
        initialized = true
        adScope.launch {
            try {
                MobileAds.initialize(appContext) {
                    adScope.launch(Dispatchers.Main) {
                        loadRewardedAd()
                        loadInterstitialAd()
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "MobileAds initialization skipped or failed: ${e.message}")
            }
        }
    }

    fun loadRewardedAd() {
        if (_isRewardedLoading.value || rewardedAd != null) return
        _isRewardedLoading.value = true
        try {
            RewardedAd.load(
                appContext,
                AdUnitIds.REWARDED_TEST,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _isRewardedReady.value = true
                        _isRewardedLoading.value = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Rewarded ad failed to load: ${error.message}")
                        rewardedAd = null
                        _isRewardedReady.value = false
                        _isRewardedLoading.value = false
                    }
                }
            )
        } catch (e: Exception) {
            Log.w(TAG, "Rewarded load exception: ${e.message}")
            _isRewardedLoading.value = false
            _isRewardedReady.value = false
        }
    }

    fun loadInterstitialAd() {
        if (interstitialAd != null) return
        try {
            InterstitialAd.load(
                appContext,
                AdUnitIds.INTERSTITIAL_TEST,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        _isInterstitialReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Interstitial ad failed to load: ${error.message}")
                        interstitialAd = null
                        _isInterstitialReady.value = false
                    }
                }
            )
        } catch (e: Exception) {
            Log.w(TAG, "Interstitial load exception: ${e.message}")
            _isInterstitialReady.value = false
        }
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadRewardedAd()
            onUnavailable("Ad is preparing. Please check your connection and try again in a moment.")
            return
        }
        var rewardGranted = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewardedAd()
                if (!rewardGranted) {
                    onUnavailable("Watch the full ad to earn +50 coins.")
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewardedAd()
                onUnavailable("Unable to display ad right now: ${error.message}")
            }
        }
        ad.show(activity) {
            rewardGranted = true
            onRewardEarned()
        }
    }

    fun maybeShowInterstitial(activity: Activity) {
        applyActionCounter++
        // Frequency cap: only show every 2nd wallpaper application for effortless UX
        if (applyActionCounter % 2 != 0) return
        val ad = interstitialAd ?: run {
            loadInterstitialAd()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _isInterstitialReady.value = false
                loadInterstitialAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                _isInterstitialReady.value = false
                loadInterstitialAd()
            }
        }
        ad.show(activity)
    }

    companion object {
        private const val TAG = "AdMobManager"
    }
}

private enum class BannerLoadState {
    LOADING,
    LOADED,
    FAILED
}

@Composable
fun AdaptiveBannerAd(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var loadState by remember { mutableStateOf(BannerLoadState.LOADING) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SPONSORED",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = when (loadState) {
                    BannerLoadState.LOADING -> "Loading ad"
                    BannerLoadState.LOADED -> "AdMob Partner"
                    BannerLoadState.FAILED -> "Ad-Supported Free Gallery"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .height(60.dp),
            contentAlignment = Alignment.Center
        ) {
            val availableWidthDp = maxWidth.value.toInt().coerceAtLeast(320)
            val adView = remember(availableWidthDp) {
                AdView(context).apply {
                    setAdSize(
                        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, availableWidthDp)
                    )
                    adUnitId = AdUnitIds.BANNER_TEST
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            loadState = BannerLoadState.LOADED
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.w("AdMobManager", "Banner ad failed: ${error.message}")
                            loadState = BannerLoadState.FAILED
                        }
                    }
                    try {
                        loadAd(AdRequest.Builder().build())
                    } catch (e: Exception) {
                        Log.w("AdMobManager", "Banner ad load failed: ${e.message}")
                        loadState = BannerLoadState.FAILED
                    }
                }
            }

            DisposableEffect(adView, lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                        Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    runCatching { adView.destroy() }
                }
            }

            when (loadState) {
                BannerLoadState.LOADING -> {
                    BannerShimmerPlaceholder()
                }
                BannerLoadState.FAILED -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(AmberGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Free 4K & Live Wallpapers",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Earn +50 coins anytime in Wallet",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                BannerLoadState.LOADED -> Unit
            }

            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { adView }
            )
        }
    }
}

@Composable
private fun BannerShimmerPlaceholder() {
    val transition = rememberInfiniteTransition(label = "ad_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ad_shimmer_alpha"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ElectricCyan.copy(alpha = alpha * 0.4f))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = alpha * 0.3f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.35f)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = alpha * 0.2f))
            )
        }
    }
}
