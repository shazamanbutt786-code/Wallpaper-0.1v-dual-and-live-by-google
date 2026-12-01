package com.example.preview

import android.app.WallpaperManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.text.format.DateFormat
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import com.example.model.WallpaperArtSource
import com.example.wallpaper.WallpaperBitmapRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

data class RealDeviceSpecs(
    val shortModel: String,
    val androidVersion: String,
    val widthPx: Int,
    val heightPx: Int,
    val screenAspectRatio: Float,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val hasWifi: Boolean,
    val hasNetwork: Boolean
) {
    val resolutionLabel: String get() = "${widthPx}×${heightPx}"
}

data class LiveClockSnapshot(
    val timeText: String,
    val statusBarTime: String,
    val dateText: String,
    val shortDateText: String
)

data class InstalledAppTile(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap
)

object DevicePreviewHelper {

    @Volatile
    private var cachedAppTiles: List<InstalledAppTile>? = null
    private val paletteCache = ConcurrentHashMap<Int, List<Long>>()

    fun readDeviceSpecs(context: Context): RealDeviceSpecs {
        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val rawModel = Build.MODEL.orEmpty().trim()
        val displayModel = when {
            rawModel.isBlank() -> "Android Phone"
            manufacturer.isNotBlank() && !rawModel.startsWith(manufacturer, ignoreCase = true) -> {
                val capMfg = manufacturer.replaceFirstChar { it.uppercase() }
                "$capMfg $rawModel"
            }
            else -> rawModel
        }.take(24)

        val (wPx, hPx) = readScreenPixelSize(context)
        val portraitW = minOf(wPx, hPx).coerceAtLeast(360)
        val portraitH = maxOf(wPx, hPx).coerceAtLeast(640)
        val ratio = (portraitW.toFloat() / portraitH.toFloat()).coerceIn(0.43f, 0.68f)

        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val batteryIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val levelFromIntent = batteryIntent?.let { intent ->
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) (level * 100) / scale else -1
        } ?: -1
        val propCapacity = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        val batteryPct = when {
            levelFromIntent in 0..100 -> levelFromIntent
            propCapacity in 0..100 -> propCapacity
            else -> 100
        }
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = batteryManager?.isCharging == true ||
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val hasNetwork = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        return RealDeviceSpecs(
            shortModel = displayModel,
            androidVersion = Build.VERSION.RELEASE ?: "14",
            widthPx = portraitW,
            heightPx = portraitH,
            screenAspectRatio = ratio,
            batteryPercent = batteryPct,
            isCharging = isCharging,
            hasWifi = hasWifi,
            hasNetwork = hasNetwork
        )
    }

    private fun readScreenPixelSize(context: Context): Pair<Int, Int> {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        if (wm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.currentWindowMetrics.bounds
            if (bounds.width() > 0 && bounds.height() > 0) {
                return bounds.width() to bounds.height()
            }
        }
        val dm = context.resources.displayMetrics
        return dm.widthPixels to dm.heightPixels
    }

    fun currentClockSnapshot(context: Context): LiveClockSnapshot {
        val now = Date()
        val locale = Locale.getDefault()
        val is24h = DateFormat.is24HourFormat(context)
        val timeFmt = SimpleDateFormat(if (is24h) "HH:mm" else "h:mm", locale)
        val statusFmt = SimpleDateFormat(if (is24h) "HH:mm" else "h:mm", locale)
        val dateFmt = SimpleDateFormat("EEEE, MMM d", locale)
        val shortDateFmt = SimpleDateFormat("EEE, MMM d", locale)
        return LiveClockSnapshot(
            timeText = timeFmt.format(now),
            statusBarTime = statusFmt.format(now),
            dateText = dateFmt.format(now),
            shortDateText = shortDateFmt.format(now)
        )
    }

    suspend fun loadInstalledHomeApps(context: Context): List<InstalledAppTile> {
        cachedAppTiles?.let { if (it.isNotEmpty()) return it }

        return withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val seenPackages = LinkedHashSet<String>()
            val tiles = mutableListOf<InstalledAppTile>()

            fun tryAddResolve(intent: Intent) {
                val matches = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
                    }
                }.getOrDefault(emptyList())

                for (info in matches) {
                    val pkg = info.activityInfo?.packageName ?: continue
                    if (seenPackages.add(pkg)) {
                        val iconDrawable = runCatching { info.loadIcon(pm) }.getOrNull() ?: continue
                        val label = runCatching { info.loadLabel(pm).toString() }.getOrNull().orEmpty().ifBlank { pkg }
                        tiles += InstalledAppTile(
                            packageName = pkg,
                            label = label,
                            icon = drawableToImageBitmap(iconDrawable)
                        )
                        if (tiles.size >= 12) return
                    }
                }
            }

            // Priority dock/home intents from user's actual device
            val intents = listOf(
                Intent(Intent.ACTION_DIAL),
                Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
                Intent(MediaStore.ACTION_IMAGE_CAPTURE),
                Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MAPS),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC),
                Intent(AlarmClock.ACTION_SHOW_ALARMS),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR),
                Intent(Settings.ACTION_SETTINGS)
            )

            for (intent in intents) {
                if (tiles.size >= 12) break
                tryAddResolve(intent)
            }

            // Include this app itself so it sits on the user's simulated real home screen
            val selfPkg = context.packageName
            if (seenPackages.add(selfPkg)) {
                runCatching {
                    val appInfo = pm.getApplicationInfo(selfPkg, 0)
                    val icon = pm.getApplicationIcon(appInfo)
                    val label = pm.getApplicationLabel(appInfo).toString()
                    tiles += InstalledAppTile(
                        packageName = selfPkg,
                        label = label,
                        icon = drawableToImageBitmap(icon)
                    )
                }
            }

            if (tiles.isNotEmpty()) {
                cachedAppTiles = tiles
            }
            tiles
        }
    }

    private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int = 96): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    suspend fun extractDominantPalette(
        context: Context,
        artSource: WallpaperArtSource
    ): List<Long> = withContext(Dispatchers.Default) {
        when (artSource) {
            is WallpaperArtSource.ProceduralArt -> {
                val mid1 = blendArgb(artSource.primaryHex.toInt(), artSource.secondaryHex.toInt(), 0.5f)
                val mid2 = blendArgb(artSource.secondaryHex.toInt(), artSource.accentHex.toInt(), 0.45f)
                listOf(
                    artSource.primaryHex,
                    mid1,
                    artSource.secondaryHex,
                    mid2,
                    artSource.accentHex
                ).distinct()
            }
            is WallpaperArtSource.DrawableAsset -> {
                paletteCache[artSource.resId]?.let { return@withContext it }
                val opts = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                BitmapFactory.decodeResource(context.resources, artSource.resId, opts)
                var sample = 1
                while (opts.outWidth / sample > 64 || opts.outHeight / sample > 64) {
                    sample *= 2
                }
                val thumb = BitmapFactory.decodeResource(
                    context.resources,
                    artSource.resId,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                ) ?: return@withContext emptyList()

                val buckets = HashMap<Int, Int>()
                val stepX = (thumb.width / 16).coerceAtLeast(1)
                val stepY = (thumb.height / 16).coerceAtLeast(1)
                for (y in 0 until thumb.height step stepY) {
                    for (x in 0 until thumb.width step stepX) {
                        val px = thumb.getPixel(x, y)
                        // Quantize into 5-bit per channel buckets for grouping similar colors
                        val qr = (AndroidColor.red(px) and 0xE0)
                        val qg = (AndroidColor.green(px) and 0xE0)
                        val qb = (AndroidColor.blue(px) and 0xE0)
                        val key = (0xFF shl 24) or (qr shl 16) or (qg shl 8) or qb
                        buckets[key] = (buckets[key] ?: 0) + 1
                    }
                }
                thumb.recycle()

                val sorted = buckets.entries
                    .sortedByDescending { (color, count) ->
                        val hsv = FloatArray(3)
                        AndroidColor.colorToHSV(color, hsv)
                        // Boost colorful/accent pixels slightly so dark backgrounds don't hide accents
                        count * (1f + hsv[1] * 1.4f)
                    }
                    .map { it.key }

                val distinctColors = mutableListOf<Long>()
                for (c in sorted) {
                    val tooClose = distinctColors.any { existing ->
                        colorDistance(existing.toInt(), c) < 55
                    }
                    if (!tooClose) {
                        distinctColors += c.toLong() and 0xFFFFFFFFL
                        if (distinctColors.size >= 5) break
                    }
                }
                paletteCache[artSource.resId] = distinctColors
                distinctColors
            }
        }
    }

    private fun blendArgb(c1: Int, c2: Int, ratio: Float): Long {
        val inv = 1f - ratio
        val r = (AndroidColor.red(c1) * inv + AndroidColor.red(c2) * ratio).toInt().coerceIn(0, 255)
        val g = (AndroidColor.green(c1) * inv + AndroidColor.green(c2) * ratio).toInt().coerceIn(0, 255)
        val b = (AndroidColor.blue(c1) * inv + AndroidColor.blue(c2) * ratio).toInt().coerceIn(0, 255)
        return ((0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong())
    }

    private fun colorDistance(a: Int, b: Int): Int {
        return abs(AndroidColor.red(a) - AndroidColor.red(b)) +
            abs(AndroidColor.green(a) - AndroidColor.green(b)) +
            abs(AndroidColor.blue(a) - AndroidColor.blue(b))
    }

    fun copyHexToClipboard(context: Context, colorHex: Long): String {
        val hexString = String.format("#%06X", (0xFFFFFFL and colorHex))
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Wallpaper Color", hexString))
        return hexString
    }

    suspend fun shareWallpaper(
        context: Context,
        artSource: WallpaperArtSource,
        title: String,
        dimFraction: Float = 0f,
        blurRadiusDp: Float = 0f
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val base = WallpaperBitmapRenderer.renderBaseBitmap(context, artSource, null)
            val finalBitmap = WallpaperBitmapRenderer.applyPreviewTweaks(base, dimFraction, blurRadiusDp)
            val uri = writeTempShareUri(context, finalBitmap, "share_${title.hashCode()}")
            if (finalBitmap !== base) base.recycle()
            finalBitmap.recycle()

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "$title — Created with LuminaWalls")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share $title").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success("Opening share sheet")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun launchSystemCropAndSet(
        context: Context,
        artSource: WallpaperArtSource,
        id: String,
        dimFraction: Float = 0f,
        blurRadiusDp: Float = 0f
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val base = WallpaperBitmapRenderer.renderBaseBitmap(context, artSource, null)
            val finalBitmap = WallpaperBitmapRenderer.applyPreviewTweaks(base, dimFraction, blurRadiusDp)
            val uri = writeTempShareUri(context, finalBitmap, "crop_$id")
            if (finalBitmap !== base) base.recycle()
            finalBitmap.recycle()

            val manager = WallpaperManager.getInstance(context)
            val cropIntent = manager.getCropAndSetWallpaperIntent(uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(cropIntent)
            Result.success("Opening system wallpaper cropper")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun writeTempShareUri(context: Context, bitmap: Bitmap, namePrefix: String): Uri {
        val dir = File(context.cacheDir, "shared").apply { if (!exists()) mkdirs() }
        // Clean up old cache files beyond 4 entries so cache stays tiny
        dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(4)?.forEach { it.delete() }
        val file = File(dir, "${namePrefix}_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}

@Composable
fun rememberLiveClockState(): LiveClockSnapshot {
    val context = androidx.compose.ui.platform.LocalContext.current
    var snapshot by remember { mutableStateOf(DevicePreviewHelper.currentClockSnapshot(context)) }
    LaunchedEffect(context) {
        while (true) {
            snapshot = DevicePreviewHelper.currentClockSnapshot(context)
            delay(15_000L)
        }
    }
    return snapshot
}
