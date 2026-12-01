package com.example.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import com.example.model.LiveWallpaperPreset
import com.example.model.WallpaperArtSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class WallpaperTarget(val label: String) {
    HOME("Home Screen"),
    LOCK("Lock Screen"),
    BOTH("Both Screens")
}

object WallpaperApplier {

    private const val LIVE_PREFS = "lumina_live_prefs"
    private const val KEY_ACTIVE_PRESET = "active_live_preset_id"

    suspend fun applyBitmapWallpaper(
        context: Context,
        bitmap: Bitmap,
        target: WallpaperTarget
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val manager = WallpaperManager.getInstance(context)
            when (target) {
                WallpaperTarget.HOME -> {
                    manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                    Result.success("Applied to Home Screen")
                }
                WallpaperTarget.LOCK -> {
                    manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                    Result.success("Applied to Lock Screen")
                }
                WallpaperTarget.BOTH -> {
                    manager.setBitmap(
                        bitmap,
                        null,
                        true,
                        WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    )
                    Result.success("Applied to Home & Lock Screen")
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun applyDualPair(
        context: Context,
        homeArt: WallpaperArtSource,
        lockArt: WallpaperArtSource
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val homeBitmap = WallpaperBitmapRenderer.renderBaseBitmap(context, homeArt, null)
            val lockBitmap = WallpaperBitmapRenderer.renderBaseBitmap(context, lockArt, null)
            val manager = WallpaperManager.getInstance(context)
            manager.setBitmap(lockBitmap, null, true, WallpaperManager.FLAG_LOCK)
            manager.setBitmap(homeBitmap, null, true, WallpaperManager.FLAG_SYSTEM)
            Result.success("Dual Lock & Home wallpapers applied")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchLiveWallpaperPicker(
        context: Context,
        preset: LiveWallpaperPreset
    ): Result<String> {
        return try {
            context.getSharedPreferences(LIVE_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ACTIVE_PRESET, preset.id)
                .apply()

            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(context, LuminaLiveWallpaperService::class.java)
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                Result.success("Opening system live wallpaper preview")
            } else {
                val chooser = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (chooser.resolveActivity(context.packageManager) != null) {
                    context.startActivity(chooser)
                    Result.success("Opening live wallpaper chooser")
                } else {
                    Result.failure(IllegalStateException("Live wallpaper chooser is unavailable on this device."))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getSelectedLivePreset(context: Context): LiveWallpaperPreset {
        val id = context.getSharedPreferences(LIVE_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_PRESET, LiveWallpaperPreset.AURORA_WAVES.id)
        return LiveWallpaperPreset.entries.firstOrNull { it.id == id } ?: LiveWallpaperPreset.AURORA_WAVES
    }
}
