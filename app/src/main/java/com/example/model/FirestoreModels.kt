package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val coinBalance: Long = 0L,
    val totalWallpapersApplied: Long = 0L,
    val totalEditsSaved: Long = 0L,
    val dailyStreakCount: Long = 0L,
    val lastCheckInDate: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UnlockedItem(
    @DocumentId val id: String = "",
    val itemId: String = "",
    val itemType: String = "static",
    val title: String = "",
    val costPaid: Long = 0L,
    @ServerTimestamp val unlockedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val wallpaperId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoinTransaction(
    @DocumentId val id: String = "",
    val type: String = "welcome_bonus",
    val amount: Long = 0L,
    val description: String = "",
    val referenceId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedStudioEdit(
    @DocumentId val id: String = "",
    val title: String = "",
    val baseWallpaperId: String = "",
    val filterName: String = "Original",
    val exposure: Double = 0.0,
    val contrast: Double = 1.0,
    val saturation: Double = 1.0,
    val blurRadius: Double = 0.0,
    val aspectRatio: String = "9:16",
    val rotationDeg: Long = 0L,
    val overlayText: String? = null,
    val borderStyle: String = "none",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
