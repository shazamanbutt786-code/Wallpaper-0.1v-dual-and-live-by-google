package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CoinTransaction
import com.example.model.EditorState
import com.example.model.FavoriteItem
import com.example.model.SavedStudioEdit
import com.example.model.UnlockedItem
import com.example.model.UserProfile
import com.example.model.WallpaperItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    rethrowIfCancellationAndLog(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeUnlocks(userId: String): Flow<List<UnlockedItem>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId/unlocks"
        emitAll(
            userDoc(userId).collection("unlocks")
                .snapshots()
                .map { it.toObjects(UnlockedItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    rethrowIfCancellationAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId/favorites"
        emitAll(
            userDoc(userId).collection("favorites")
                .snapshots()
                .map { it.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    rethrowIfCancellationAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<CoinTransaction>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId/transactions"
        emitAll(
            userDoc(userId).collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(CoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    rethrowIfCancellationAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeSavedEdits(userId: String): Flow<List<SavedStudioEdit>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId/edits"
        emitAll(
            userDoc(userId).collection("edits")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(SavedStudioEdit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    rethrowIfCancellationAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Authenticated user mismatch." }

            val snapshot = userDoc(uid).get().await()
            val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Lumina Creator").take(80)
            val safePhoto = user.photoUrl?.toString()?.take(500)

            if (!snapshot.exists()) {
                val batch = db.batch()
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "coinBalance" to 100L,
                    "totalWallpapersApplied" to 0L,
                    "totalEditsSaved" to 0L,
                    "dailyStreakCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }

                val txRef = userDoc(uid).collection("transactions").document()
                val txPayload = mapOf(
                    "type" to "welcome_bonus",
                    "amount" to 100L,
                    "description" to "Welcome gift to start your collection",
                    "createdAt" to FieldValue.serverTimestamp()
                )
                batch.set(userDoc(uid), profilePayload)
                batch.set(txRef, txPayload)
                batch.commit().await()
            } else {
                val existingName = snapshot.getString("displayName")
                val existingPhoto = snapshot.getString("photoUrl")
                if (existingName != safeName || (safePhoto != null && existingPhoto != safePhoto)) {
                    val updatePayload = mapOf(
                        "displayName" to safeName,
                        "photoUrl" to safePhoto,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    userDoc(uid).update(updatePayload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(userId: String, wallpaperId: String, currentlyFavorite: Boolean): Result<Unit> {
        val path = "users/$userId/favorites/$wallpaperId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(wallpaperId.isNotBlank() && wallpaperId.length <= 64)

            val docRef = userDoc(uid).collection("favorites").document(wallpaperId)
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "wallpaperId" to wallpaperId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyCheckIn(userId: String, profile: UserProfile): Result<Long> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val today = todayIsoDate()
            if (profile.lastCheckInDate == today) {
                return Result.failure(IllegalStateException("Today's bonus has already been claimed."))
            }

            val reward = 25L
            val newBalance = (profile.coinBalance + reward).coerceAtMost(1_000_000L)
            val newStreak = (profile.dailyStreakCount + 1L).coerceAtMost(3650L)

            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "coinBalance" to newBalance,
                    "dailyStreakCount" to newStreak,
                    "lastCheckInDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txRef = userDoc(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "type" to "daily_checkin",
                    "amount" to reward,
                    "description" to "Daily check-in streak #$newStreak",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(reward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun grantRewardedAdCoins(userId: String, currentBalance: Long, rewardCoins: Long = 50L): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(rewardCoins in 1L..100L)
            val newBalance = (currentBalance + rewardCoins).coerceAtMost(1_000_000L)

            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "coinBalance" to newBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txRef = userDoc(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "type" to "rewarded_ad",
                    "amount" to rewardCoins,
                    "description" to "Watched rewarded video ad",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unlockItemWithCoins(userId: String, currentBalance: Long, item: WallpaperItem): Result<Unit> {
        val path = "users/$userId/unlocks/${item.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cost = item.coinCost.toLong()
            require(cost in 1L..10000L) { "Invalid unlock cost." }
            if (currentBalance < cost) {
                return Result.failure(IllegalStateException("Not enough coins. Watch a rewarded ad or claim your daily bonus."))
            }

            val batch = db.batch()
            val unlockRef = userDoc(uid).collection("unlocks").document(item.id)
            batch.set(
                unlockRef,
                mapOf(
                    "itemId" to item.id,
                    "itemType" to item.kind.firestoreKey,
                    "title" to item.title.take(80),
                    "costPaid" to cost,
                    "unlockedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userDoc(uid),
                mapOf(
                    "coinBalance" to (currentBalance - cost),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txRef = userDoc(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "type" to "unlock_spend",
                    "amount" to -cost,
                    "description" to "Unlocked ${item.title}".take(120),
                    "referenceId" to item.id.take(64),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordWallpaperApplied(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).update(
                mapOf(
                    "totalWallpapersApplied" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStudioEdit(userId: String, title: String, state: EditorState): Result<Unit> {
        val path = "users/$userId/edits"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTitle = title.trim().ifBlank { "Custom Studio Mix" }.take(80)
            val safeOverlay = state.overlayText.trim().take(80).takeIf { it.isNotEmpty() }
            val baseId = state.sourceWallpaperId.ifBlank { "custom_photo" }.take(64)

            val batch = db.batch()
            val editRef = userDoc(uid).collection("edits").document()
            val editPayload = mapOf(
                "title" to safeTitle,
                "baseWallpaperId" to baseId,
                "filterName" to state.filterPreset.label.take(40),
                "exposure" to state.exposure.toDouble().coerceIn(-1.0, 1.0),
                "contrast" to state.contrast.toDouble().coerceIn(0.5, 2.0),
                "saturation" to state.saturation.toDouble().coerceIn(0.0, 2.0),
                "blurRadius" to state.blurRadius.toDouble().coerceIn(0.0, 30.0),
                "aspectRatio" to state.aspectRatio.label,
                "rotationDeg" to ((state.rotationDeg % 360 + 360) % 360).toLong(),
                "overlayText" to safeOverlay,
                "borderStyle" to state.borderStyle.firestoreKey,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            batch.set(editRef, editPayload)
            batch.update(
                userDoc(uid),
                mapOf(
                    "totalEditsSaved" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudioEdit(userId: String, editId: String): Result<Unit> {
        val path = "users/$userId/edits/$editId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(editId.isNotBlank())
            userDoc(uid).collection("edits").document(editId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun rethrowIfCancellationAndLog(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    companion object {
        fun todayIsoDate(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        }
    }
}
