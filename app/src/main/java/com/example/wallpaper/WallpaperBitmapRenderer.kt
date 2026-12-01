package com.example.wallpaper

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.model.EditorState
import com.example.model.ProceduralStyle
import com.example.model.WallpaperArtSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min
import kotlin.math.roundToInt

object WallpaperBitmapRenderer {

    suspend fun renderBaseBitmap(
        context: Context,
        artSource: WallpaperArtSource?,
        customUri: Uri?,
        targetWidth: Int = 1080,
        targetHeight: Int = 1920
    ): Bitmap = withContext(Dispatchers.Default) {
        if (customUri != null) {
            decodeSampledUri(context, customUri, 1440, 2560)?.let { return@withContext it }
        }
        when (artSource) {
            is WallpaperArtSource.DrawableAsset -> {
                decodeSampledResource(context, artSource.resId, 1440, 2560)
                    ?: renderProceduralBitmap(
                        WallpaperArtSource.ProceduralArt(
                            ProceduralStyle.AURORA_RIBBON,
                            0xFF090B10,
                            0xFF0C4A6E,
                            0xFF38BDF8
                        ),
                        targetWidth,
                        targetHeight
                    )
            }
            is WallpaperArtSource.ProceduralArt -> renderProceduralBitmap(artSource, targetWidth, targetHeight)
            null -> renderProceduralBitmap(
                WallpaperArtSource.ProceduralArt(
                    ProceduralStyle.MATTE_SOLID,
                    0xFF0D1117,
                    0xFF161D2A,
                    0xFF38BDF8
                ),
                targetWidth,
                targetHeight
            )
        }
    }

    fun renderProceduralBitmap(
        art: WallpaperArtSource.ProceduralArt,
        width: Int = 1080,
        height: Int = 1920
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = width.toFloat()
        val h = height.toFloat()

        val primary = art.primaryHex.toInt()
        val secondary = art.secondaryHex.toInt()
        val accent = art.accentHex.toInt()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (art.style) {
            ProceduralStyle.MATTE_SOLID -> {
                bgPaint.shader = LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(primary, secondary),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, bgPaint)
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w * 0.5f, h * 0.35f, w * 0.7f,
                        intArrayOf((accent and 0x00FFFFFF) or 0x22000000, 0x00000000),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, w, h, glow)
            }
            ProceduralStyle.SOFT_GRADIENT -> {
                bgPaint.shader = LinearGradient(
                    0f, 0f, w * 0.4f, h,
                    intArrayOf(primary, secondary, (accent and 0x00FFFFFF) or 0x33000000),
                    floatArrayOf(0f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, bgPaint)
            }
            ProceduralStyle.MINIMAL_HORIZON -> {
                bgPaint.shader = LinearGradient(0f, 0f, 0f, h, primary, secondary, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, bgPaint)
                val horizonY = h * 0.56f
                val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w * 0.5f, horizonY, w * 0.65f,
                        intArrayOf((accent and 0x00FFFFFF) or 0x66000000, 0x00000000),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, horizonY - w * 0.5f, w, horizonY + w * 0.5f, haloPaint)
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    strokeWidth = w * 0.0045f
                }
                canvas.drawLine(0f, horizonY, w, horizonY, linePaint)
            }
            ProceduralStyle.SWISS_GRID -> {
                canvas.drawColor(primary)
                val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = (secondary and 0x00FFFFFF) or 0x55000000
                    strokeWidth = 2f
                }
                val step = w / 10f
                var x = step
                while (x < w) {
                    canvas.drawLine(x, 0f, x, h, gridPaint)
                    x += step
                }
                var y = step
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, gridPaint)
                    y += step
                }
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w * 0.5f, h * 0.45f, w * 0.6f,
                        intArrayOf((accent and 0x00FFFFFF) or 0x44000000, 0x00000000),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(w * 0.5f, h * 0.45f, w * 0.6f, glow)
            }
            ProceduralStyle.AMOLED_ORBIT -> {
                canvas.drawColor(primary)
                val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = (accent and 0x00FFFFFF) or 0x88000000.toInt()
                    strokeWidth = w * 0.004f
                }
                val cx = w * 0.5f
                val cy = h * 0.45f
                listOf(0.18f, 0.28f, 0.40f, 0.54f).forEachIndexed { idx, r ->
                    ringPaint.alpha = 200 - idx * 45
                    canvas.drawCircle(cx, cy, w * r, ringPaint)
                }
                val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cx, cy, w * 0.25f,
                        intArrayOf((accent and 0x00FFFFFF) or 0x77000000, 0x00000000),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(cx, cy, w * 0.25f, core)
            }
            ProceduralStyle.AURORA_RIBBON, ProceduralStyle.NORDIC_WAVES, ProceduralStyle.DUSK_MONOLITH -> {
                bgPaint.shader = LinearGradient(0f, 0f, w, h, primary, secondary, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, bgPaint)
                val aura1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w * 0.25f, h * 0.3f, w * 0.75f,
                        intArrayOf((accent and 0x00FFFFFF) or 0x77000000, 0x00000000),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                val aura2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w * 0.8f, h * 0.68f, w * 0.7f,
                        intArrayOf((secondary and 0x00FFFFFF) or 0x88000000.toInt(), 0x00000000),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, w, h, aura1)
                canvas.drawRect(0f, 0f, w, h, aura2)
            }
        }
        return bitmap
    }

    suspend fun renderEditedBitmap(
        source: Bitmap,
        state: EditorState
    ): Bitmap = withContext(Dispatchers.Default) {
        // 1. Apply rotation & horizontal flip
        val transformMatrix = Matrix().apply {
            if (state.rotationDeg != 0) postRotate(state.rotationDeg.toFloat())
            if (state.flipHorizontal) postScale(-1f, 1f)
        }
        val transformed = if (!transformMatrix.isIdentity) {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, transformMatrix, true)
        } else {
            source
        }

        // 2. Crop to target aspect ratio
        val targetRatio = state.aspectRatio.ratioValue
        val srcW = transformed.width.toFloat()
        val srcH = transformed.height.toFloat()
        val srcRatio = srcW / srcH
        val cropW: Int
        val cropH: Int
        val cropX: Int
        val cropY: Int
        if (srcRatio > targetRatio) {
            cropH = transformed.height
            cropW = (cropH * targetRatio).roundToInt().coerceIn(1, transformed.width)
            cropX = ((transformed.width - cropW) / 2).coerceAtLeast(0)
            cropY = 0
        } else {
            cropW = transformed.width
            cropH = (cropW / targetRatio).roundToInt().coerceIn(1, transformed.height)
            cropX = 0
            cropY = ((transformed.height - cropH) / 2).coerceAtLeast(0)
        }
        val cropped = Bitmap.createBitmap(transformed, cropX, cropY, cropW, cropH)
        if (transformed !== source && transformed !== cropped) transformed.recycle()

        // 3. Apply fast blur if requested
        val blurred = if (state.blurRadius >= 1f) {
            fastBlur(cropped, state.blurRadius.roundToInt().coerceIn(1, 30))
        } else {
            cropped
        }
        if (blurred !== cropped && cropped !== source) cropped.recycle()

        // 4. Composite ColorMatrix (filter + exposure + contrast + saturation), tint, border, and text
        val output = Bitmap.createBitmap(blurred.width, blurred.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val matrix = buildColorMatrix(state)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        }
        canvas.drawBitmap(blurred, 0f, 0f, paint)
        if (blurred !== source) blurred.recycle()

        // Filter tint wash
        val tintHex = state.filterPreset.tintColorHex
        if (tintHex != null && state.filterPreset.tintAlpha > 0f) {
            val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = tintHex.toInt()
                alpha = (state.filterPreset.tintAlpha * 255).roundToInt().coerceIn(0, 255)
            }
            canvas.drawRect(0f, 0f, output.width.toFloat(), output.height.toFloat(), tintPaint)
        }

        // Gradient border frame
        if (state.borderStyle.firestoreKey != "none") {
            val borderPx = (min(output.width, output.height) * (state.borderWidthDp / 360f))
                .coerceIn(6f, 64f)
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = borderPx
                shader = LinearGradient(
                    0f, 0f, output.width.toFloat(), output.height.toFloat(),
                    state.borderStyle.startColorHex.toInt(),
                    state.borderStyle.endColorHex.toInt(),
                    Shader.TileMode.CLAMP
                )
            }
            val inset = borderPx / 2f
            val rect = RectF(inset, inset, output.width - inset, output.height - inset)
            canvas.drawRoundRect(rect, borderPx * 1.4f, borderPx * 1.4f, borderPaint)
        }

        // Custom text overlay
        val text = state.overlayText.trim()
        if (text.isNotEmpty()) {
            val scaledTextSize = (output.width / 360f) * state.overlayTextSizeSp
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = state.overlayTextColorHex.toInt()
                textSize = scaledTextSize
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                setShadowLayer(scaledTextSize * 0.2f, 0f, scaledTextSize * 0.08f, 0xAA000000.toInt())
            }
            val tx = output.width * (0.5f + state.overlayOffsetXFraction.coerceIn(-0.4f, 0.4f))
            val ty = output.height * (0.5f + state.overlayOffsetYFraction.coerceIn(-0.42f, 0.42f))
            if (state.overlayBackdropPill) {
                val textWidth = textPaint.measureText(text)
                val padX = scaledTextSize * 0.7f
                val padY = scaledTextSize * 0.45f
                val fm = textPaint.fontMetrics
                val pillRect = RectF(
                    tx - textWidth / 2f - padX,
                    ty + fm.ascent - padY,
                    tx + textWidth / 2f + padX,
                    ty + fm.descent + padY
                )
                val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xAA090B10.toInt()
                }
                val corner = pillRect.height() / 2f
                canvas.drawRoundRect(pillRect, corner, corner, pillPaint)
            }
            canvas.drawText(text, tx, ty, textPaint)
        }

        output
    }

    fun buildColorMatrix(state: EditorState): ColorMatrix {
        val totalSat = (state.saturation * state.filterPreset.saturationMult).coerceIn(0f, 2.5f)
        val totalContrast = (state.contrast * state.filterPreset.contrastMult).coerceIn(0.4f, 2.5f)
        val totalExposure = (state.exposure + state.filterPreset.exposureOffset).coerceIn(-1f, 1f)

        val satMatrix = ColorMatrix().apply { setSaturation(totalSat) }
        val translate = ((1f - totalContrast) * 128f) + (totalExposure * 110f)
        val contrastExposureMatrix = ColorMatrix(
            floatArrayOf(
                totalContrast, 0f, 0f, 0f, translate,
                0f, totalContrast, 0f, 0f, translate,
                0f, 0f, totalContrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        satMatrix.postConcat(contrastExposureMatrix)
        return satMatrix
    }

    private fun fastBlur(src: Bitmap, radius: Int): Bitmap {
        val scale = (1f - (radius / 42f)).coerceIn(0.18f, 0.7f)
        val smallW = (src.width * scale).roundToInt().coerceAtLeast(16)
        val smallH = (src.height * scale).roundToInt().coerceAtLeast(16)
        val downscaled = Bitmap.createScaledBitmap(src, smallW, smallH, true)
        val upscaled = Bitmap.createScaledBitmap(downscaled, src.width, src.height, true)
        if (downscaled !== upscaled) downscaled.recycle()
        return upscaled
    }

    fun applyPreviewTweaks(
        source: Bitmap,
        dimFraction: Float,
        blurRadiusDp: Float
    ): Bitmap {
        val clampedDim = dimFraction.coerceIn(0f, 0.65f)
        val clampedBlur = blurRadiusDp.roundToInt().coerceIn(0, 24)
        if (clampedDim < 0.01f && clampedBlur < 1) return source

        val blurred = if (clampedBlur >= 1) fastBlur(source, clampedBlur) else source
        if (clampedDim < 0.01f) return blurred

        val output = Bitmap.createBitmap(blurred.width, blurred.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawBitmap(blurred, 0f, 0f, null)
        if (blurred !== source) blurred.recycle()

        val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF000000.toInt()
            alpha = (clampedDim * 255f).roundToInt().coerceIn(0, 255)
        }
        canvas.drawRect(0f, 0f, output.width.toFloat(), output.height.toFloat(), dimPaint)
        return output
    }

    private fun decodeSampledResource(context: Context, resId: Int, maxW: Int, maxH: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxW || bounds.outHeight / sampleSize > maxH) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeSampledUri(context: Context, uri: Uri, maxW: Int, maxH: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxW || bounds.outHeight / sampleSize > maxH) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        title: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val safeName = "Lumina_${title.replace(Regex("[^a-zA-Z0-9_-]"), "_")}_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LuminaWalls")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext Result.failure(IllegalStateException("Unable to create MediaStore entry."))
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                Result.success("Saved to Pictures/LuminaWalls")
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "LuminaWalls")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, safeName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                Result.success("Saved to ${file.name}")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
