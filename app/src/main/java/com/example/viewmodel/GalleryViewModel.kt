package com.example.viewmodel

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdMobManager
import com.example.data.UserRepository
import com.example.data.WallpaperCatalog
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WallpaperCategory
import com.example.model.WallpaperItem
import com.example.model.WallpaperKind
import com.example.wallpaper.WallpaperApplier
import com.example.wallpaper.WallpaperBitmapRenderer
import com.example.wallpaper.WallpaperTarget
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GalleryFeedData(
    val profile: UserProfile?,
    val items: List<WallpaperItem>,
    val favoriteIds: Set<String>,
    val unlockedIds: Set<String>,
    val selectedKind: WallpaperKind,
    val selectedCategory: WallpaperCategory,
    val searchQuery: String
)

class GalleryViewModel(
    private val repository: UserRepository,
    private val adMobManager: AdMobManager,
    private val currentUserId: String
) : ViewModel() {

    private val selectedKind = MutableStateFlow(WallpaperKind.ALL)
    private val selectedCategory = MutableStateFlow(WallpaperCategory.ALL)
    private val searchQuery = MutableStateFlow("")

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val isRewardedReady: StateFlow<Boolean> = adMobManager.isRewardedReady

    val feedState: StateFlow<UiState<GalleryFeedData>> = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeFavorites(currentUserId),
        repository.observeUnlocks(currentUserId),
        selectedKind,
        selectedCategory,
        searchQuery
    ) { values ->
        val profile = values[0] as UserProfile?
        @Suppress("UNCHECKED_CAST")
        val favorites = values[1] as List<com.example.model.FavoriteItem>
        @Suppress("UNCHECKED_CAST")
        val unlocks = values[2] as List<com.example.model.UnlockedItem>
        val kind = values[3] as WallpaperKind
        val category = values[4] as WallpaperCategory
        val query = values[5] as String

        val filtered = WallpaperCatalog.items.filter { item ->
            val kindMatches = kind == WallpaperKind.ALL || item.kind == kind
            val categoryMatches = category == WallpaperCategory.ALL || item.category == category
            val queryClean = query.trim().lowercase()
            val queryMatches = queryClean.isEmpty() ||
                item.title.lowercase().contains(queryClean) ||
                item.subtitle.lowercase().contains(queryClean) ||
                item.tags.any { it.contains(queryClean) }
            kindMatches && categoryMatches && queryMatches
        }

        UiState.Success(
            GalleryFeedData(
                profile = profile,
                items = filtered,
                favoriteIds = favorites.map { it.wallpaperId }.toSet(),
                unlockedIds = unlocks.map { it.itemId }.toSet(),
                selectedKind = kind,
                selectedCategory = category,
                searchQuery = query
            )
        ) as UiState<GalleryFeedData>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing gallery state", rootError)
        emit(UiState.Error(rootError.message ?: "Unable to load your wallpaper gallery."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    fun selectKind(kind: WallpaperKind) {
        selectedKind.value = kind
    }

    fun selectCategory(category: WallpaperCategory) {
        selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleFavorite(wallpaperId: String, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleFavorite(currentUserId, wallpaperId, currentlyFavorite)
            result.onFailure {
                _events.emit(it.localizedMessage ?: "Couldn't update favorite.")
            }
        }
    }

    fun unlockWallpaper(item: WallpaperItem, currentBalance: Long) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.unlockItemWithCoins(currentUserId, currentBalance, item)
            _isBusy.value = false
            result.onSuccess {
                _events.emit("Unlocked ${item.title}!")
            }.onFailure {
                _events.emit(it.localizedMessage ?: "Unlock failed.")
            }
        }
    }

    fun applyStaticWallpaper(
        context: Context,
        activity: Activity?,
        item: WallpaperItem,
        target: WallpaperTarget,
        dimFraction: Float = 0f,
        blurRadiusDp: Float = 0f
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val base = WallpaperBitmapRenderer.renderBaseBitmap(context, item.artSource, null)
            val bitmap = WallpaperBitmapRenderer.applyPreviewTweaks(base, dimFraction, blurRadiusDp)
            val applyResult = WallpaperApplier.applyBitmapWallpaper(context, bitmap, target)
            if (bitmap !== base) base.recycle()
            bitmap.recycle()
            _isBusy.value = false
            applyResult.onSuccess { msg ->
                repository.recordWallpaperApplied(currentUserId)
                _events.emit(msg)
                activity?.let { adMobManager.maybeShowInterstitial(it) }
            }.onFailure {
                _events.emit(it.localizedMessage ?: "Failed to set wallpaper.")
            }
        }
    }

    fun applyDualWallpaper(context: Context, activity: Activity?, item: WallpaperItem) {
        val lockArt = item.dualLockArtSource ?: item.artSource
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = WallpaperApplier.applyDualPair(context, item.artSource, lockArt)
            _isBusy.value = false
            result.onSuccess { msg ->
                repository.recordWallpaperApplied(currentUserId)
                _events.emit(msg)
                activity?.let { adMobManager.maybeShowInterstitial(it) }
            }.onFailure {
                _events.emit(it.localizedMessage ?: "Failed to apply dual wallpaper.")
            }
        }
    }

    fun saveWallpaperToDevice(
        context: Context,
        item: WallpaperItem,
        dimFraction: Float = 0f,
        blurRadiusDp: Float = 0f
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val base = WallpaperBitmapRenderer.renderBaseBitmap(context, item.artSource, null)
            val bitmap = WallpaperBitmapRenderer.applyPreviewTweaks(base, dimFraction, blurRadiusDp)
            val saveResult = WallpaperBitmapRenderer.saveBitmapToGallery(context, bitmap, item.title)
            if (bitmap !== base) base.recycle()
            bitmap.recycle()
            _isBusy.value = false
            saveResult.onSuccess { msg ->
                _events.emit(msg)
            }.onFailure {
                _events.emit(it.localizedMessage ?: "Failed to save wallpaper.")
            }
        }
    }

    fun launchLiveWallpaper(context: Context, item: WallpaperItem) {
        val preset = item.livePreset ?: return
        viewModelScope.launch {
            val result = WallpaperApplier.launchLiveWallpaperPicker(context, preset)
            result.onSuccess { msg ->
                repository.recordWallpaperApplied(currentUserId)
                _events.emit(msg)
            }.onFailure {
                _events.emit(it.localizedMessage ?: "Live wallpaper picker unavailable.")
            }
        }
    }

    fun watchRewardedAdForCoins(activity: Activity, currentBalance: Long) {
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    repository.grantRewardedAdCoins(currentUserId, currentBalance, 50L)
                        .onSuccess { _events.emit("+50 coins added to your wallet!") }
                        .onFailure { _events.emit(it.localizedMessage ?: "Could not credit coins.") }
                }
            },
            onUnavailable = { message ->
                viewModelScope.launch { _events.emit(message) }
            }
        )
    }

    companion object {
        private const val TAG = "GalleryVM"
    }
}
