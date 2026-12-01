package com.example.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdMobManager
import com.example.data.UserRepository
import com.example.model.CoinTransaction
import com.example.model.FavoriteItem
import com.example.model.SavedStudioEdit
import com.example.model.UiState
import com.example.model.UnlockedItem
import com.example.model.UserProfile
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

data class WalletDashboardData(
    val profile: UserProfile?,
    val transactions: List<CoinTransaction>,
    val favorites: List<FavoriteItem>,
    val unlocks: List<UnlockedItem>,
    val savedEdits: List<SavedStudioEdit>,
    val hasCheckedInToday: Boolean
)

class WalletViewModel(
    private val repository: UserRepository,
    private val adMobManager: AdMobManager,
    private val currentUserId: String
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val isRewardedReady: StateFlow<Boolean> = adMobManager.isRewardedReady
    val isRewardedLoading: StateFlow<Boolean> = adMobManager.isRewardedLoading

    val dashboardState: StateFlow<UiState<WalletDashboardData>> = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeTransactions(currentUserId),
        repository.observeFavorites(currentUserId),
        repository.observeUnlocks(currentUserId),
        repository.observeSavedEdits(currentUserId)
    ) { profile, transactions, favorites, unlocks, savedEdits ->
        val today = UserRepository.todayIsoDate()
        UiState.Success(
            WalletDashboardData(
                profile = profile,
                transactions = transactions,
                favorites = favorites,
                unlocks = unlocks,
                savedEdits = savedEdits,
                hasCheckedInToday = profile?.lastCheckInDate == today
            )
        ) as UiState<WalletDashboardData>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing wallet dashboard", rootError)
        emit(UiState.Error(rootError.message ?: "Unable to load profile and coin wallet."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    fun claimDailyCheckIn(profile: UserProfile) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.claimDailyCheckIn(currentUserId, profile)
            _isBusy.value = false
            result.onSuccess { earned ->
                _events.emit("Daily check-in claimed! +$earned coins")
            }.onFailure {
                _events.emit(it.localizedMessage ?: "Daily check-in unavailable.")
            }
        }
    }

    fun watchRewardedAd(activity: Activity, currentBalance: Long) {
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    repository.grantRewardedAdCoins(currentUserId, currentBalance, 50L)
                        .onSuccess { _events.emit("Rewarded! +50 coins added to your wallet") }
                        .onFailure { _events.emit(it.localizedMessage ?: "Failed to save reward.") }
                }
            },
            onUnavailable = { msg ->
                viewModelScope.launch { _events.emit(msg) }
            }
        )
    }

    fun refreshAds() {
        adMobManager.loadRewardedAd()
    }

    fun deleteSavedEdit(editId: String) {
        viewModelScope.launch {
            repository.deleteStudioEdit(currentUserId, editId)
                .onSuccess { _events.emit("Studio preset removed.") }
                .onFailure { _events.emit(it.localizedMessage ?: "Could not remove preset.") }
        }
    }

    companion object {
        private const val TAG = "WalletVM"
    }
}
