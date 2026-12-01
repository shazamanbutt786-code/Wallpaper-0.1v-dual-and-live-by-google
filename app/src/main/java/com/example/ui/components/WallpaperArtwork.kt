package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.LiveWallpaperPreset
import com.example.model.ProceduralStyle
import com.example.model.WallpaperArtSource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WallpaperArtView(
    artSource: WallpaperArtSource?,
    modifier: Modifier = Modifier,
    customImageUri: Uri? = null,
    livePreset: LiveWallpaperPreset? = null,
    animateLive: Boolean = true,
    colorFilter: ColorFilter? = null,
    blurRadiusDp: Float = 0f,
    contentScale: ContentScale = ContentScale.Crop,
    isThumbnail: Boolean = false,
    contentDescription: String = "Wallpaper preview"
) {
    val context = LocalContext.current
    val blurModifier = if (blurRadiusDp > 0.5f) {
        Modifier.blur(blurRadiusDp.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier) {
        when {
            customImageUri != null -> {
                val request = remember(customImageUri, context) {
                    ImageRequest.Builder(context)
                        .data(customImageUri)
                        .crossfade(150)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            livePreset != null && animateLive -> {
                LiveWallpaperCanvas(
                    preset = livePreset,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            artSource is WallpaperArtSource.DrawableAsset -> {
                val request = remember(artSource.resId, context, isThumbnail) {
                    ImageRequest.Builder(context)
                        .data(artSource.resId)
                        .apply {
                            if (isThumbnail) {
                                size(480, 780)
                                precision(Precision.INEXACT)
                                allowRgb565(true)
                            }
                        }
                        .crossfade(140)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            artSource is WallpaperArtSource.ProceduralArt -> {
                ProceduralWallpaperCanvas(
                    art = artSource,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
        }
    }
}

@Composable
fun ProceduralWallpaperCanvas(
    art: WallpaperArtSource.ProceduralArt,
    modifier: Modifier = Modifier
) {
    val primary = remember(art.primaryHex) { Color(art.primaryHex) }
    val secondary = remember(art.secondaryHex) { Color(art.secondaryHex) }
    val accent = remember(art.accentHex) { Color(art.accentHex) }

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            when (art.style) {
                ProceduralStyle.MATTE_SOLID -> {
                    val baseBrush = Brush.linearGradient(
                        colors = listOf(primary, secondary),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val glowBrush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.35f),
                        radius = (w * 0.7f).coerceAtLeast(1f)
                    )
                    onDrawBehind {
                        drawRect(brush = baseBrush)
                        drawRect(brush = glowBrush)
                    }
                }
                ProceduralStyle.SOFT_GRADIENT -> {
                    val gradBrush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0f to primary,
                            0.72f to secondary,
                            1f to accent.copy(alpha = 0.22f)
                        ),
                        start = Offset.Zero,
                        end = Offset(w * 0.4f, h)
                    )
                    onDrawBehind {
                        drawRect(brush = gradBrush)
                    }
                }
                ProceduralStyle.MINIMAL_HORIZON -> {
                    val bgBrush = Brush.verticalGradient(colors = listOf(primary, secondary))
                    val horizonY = h * 0.56f
                    val haloRadius = (w * 0.65f).coerceAtLeast(1f)
                    val haloBrush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.4f), Color.Transparent),
                        center = Offset(w * 0.5f, horizonY),
                        radius = haloRadius
                    )
                    val strokeW = (w * 0.006f).coerceAtLeast(2f)
                    onDrawBehind {
                        drawRect(brush = bgBrush)
                        drawCircle(
                            brush = haloBrush,
                            center = Offset(w * 0.5f, horizonY),
                            radius = haloRadius
                        )
                        drawLine(
                            color = accent,
                            start = Offset(0f, horizonY),
                            end = Offset(w, horizonY),
                            strokeWidth = strokeW
                        )
                    }
                }
                ProceduralStyle.SWISS_GRID -> {
                    val step = (w / 10f).coerceAtLeast(16f)
                    val gridColor = secondary.copy(alpha = 0.4f)
                    val glowRadius = (w * 0.6f).coerceAtLeast(1f)
                    val glowBrush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.45f),
                        radius = glowRadius
                    )
                    onDrawBehind {
                        drawRect(color = primary)
                        var x = step
                        while (x < w) {
                            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.5f)
                            x += step
                        }
                        var y = step
                        while (y < h) {
                            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                            y += step
                        }
                        drawCircle(
                            brush = glowBrush,
                            center = Offset(w * 0.5f, h * 0.45f),
                            radius = glowRadius
                        )
                    }
                }
                ProceduralStyle.AMOLED_ORBIT -> {
                    val cx = w * 0.5f
                    val cy = h * 0.45f
                    val coreRadius = (w * 0.25f).coerceAtLeast(1f)
                    val coreBrush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = coreRadius
                    )
                    val strokeStyle = Stroke(width = (w * 0.005f).coerceAtLeast(1.5f))
                    onDrawBehind {
                        drawRect(color = primary)
                        listOf(0.18f, 0.28f, 0.40f, 0.54f).forEachIndexed { idx, r ->
                            drawCircle(
                                color = accent.copy(alpha = (0.75f - idx * 0.16f).coerceAtLeast(0.15f)),
                                radius = w * r,
                                center = Offset(cx, cy),
                                style = strokeStyle
                            )
                        }
                        drawCircle(
                            brush = coreBrush,
                            center = Offset(cx, cy),
                            radius = coreRadius
                        )
                    }
                }
                ProceduralStyle.AURORA_RIBBON, ProceduralStyle.NORDIC_WAVES, ProceduralStyle.DUSK_MONOLITH -> {
                    val bgBrush = Brush.linearGradient(
                        colors = listOf(primary, secondary),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val aura1 = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.46f), Color.Transparent),
                        center = Offset(w * 0.25f, h * 0.3f),
                        radius = (w * 0.75f).coerceAtLeast(1f)
                    )
                    val aura2 = Brush.radialGradient(
                        colors = listOf(secondary.copy(alpha = 0.52f), Color.Transparent),
                        center = Offset(w * 0.8f, h * 0.68f),
                        radius = (w * 0.7f).coerceAtLeast(1f)
                    )
                    onDrawBehind {
                        drawRect(brush = bgBrush)
                        drawRect(brush = aura1)
                        drawRect(brush = aura2)
                    }
                }
            }
        }
    )
}

@Composable
fun LiveWallpaperCanvas(
    preset: LiveWallpaperPreset,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null
) {
    val transition = rememberInfiniteTransition(label = "live_wallpaper_${preset.id}")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "live_phase"
    )

    val primary = remember(preset.primaryHex) { Color(preset.primaryHex) }
    val secondary = remember(preset.secondaryHex) { Color(preset.secondaryHex) }
    val accent = remember(preset.accentHex) { Color(preset.accentHex) }
    val secondaryStops = remember(secondary) { listOf(secondary.copy(alpha = 0.52f), Color.Transparent) }
    val accentStops = remember(accent) { listOf(accent.copy(alpha = 0.44f), Color.Transparent) }
    val gridLineColor = remember(secondary) { secondary.copy(alpha = 0.55f) }
    val gridRayColor = remember(accent) { accent.copy(alpha = 0.45f) }
    val gridWash = remember(secondary) { listOf(Color.Transparent, secondary.copy(alpha = 0.24f)) }
    val cosmicCoreStops = remember(secondary) { listOf(secondary.copy(alpha = 0.34f), Color.Transparent) }
    val starAlphaBuckets = remember(accent) {
        List(8) { idx -> accent.copy(alpha = (0.20f + idx * 0.105f).coerceIn(0.15f, 0.95f)) }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        drawRect(color = primary)

        when (preset) {
            LiveWallpaperPreset.AURORA_WAVES, LiveWallpaperPreset.LIQUID_PRISM -> {
                val x1 = w * (0.5f + 0.28f * sin(phase))
                val y1 = h * (0.35f + 0.14f * cos(phase * 0.8f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = secondaryStops,
                        center = Offset(x1, y1),
                        radius = w * 0.8f
                    ),
                    colorFilter = colorFilter
                )
                val x2 = w * (0.5f - 0.25f * cos(phase))
                val y2 = h * (0.65f + 0.12f * sin(phase * 1.1f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = accentStops,
                        center = Offset(x2, y2),
                        radius = w * 0.75f
                    ),
                    colorFilter = colorFilter
                )
            }
            LiveWallpaperPreset.NEON_GRID -> {
                val horizon = h * 0.52f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = gridWash,
                        startY = horizon - 40f,
                        endY = h
                    )
                )
                for (i in 0..9) {
                    val frac = ((i / 9f) + (phase / (2f * PI.toFloat()))) % 1f
                    val y = horizon + frac * frac * (h - horizon)
                    drawLine(gridLineColor, Offset(0f, y), Offset(w, y), strokeWidth = 2f)
                }
                for (i in -4..4) {
                    drawLine(
                        color = gridRayColor,
                        start = Offset(w * 0.5f, horizon),
                        end = Offset(w * 0.5f + i * (w * 0.24f), h),
                        strokeWidth = 2f
                    )
                }
            }
            LiveWallpaperPreset.COSMIC_DRIFT -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = cosmicCoreStops,
                        center = Offset(
                            w * (0.5f + 0.15f * sin(phase)),
                            h * (0.45f + 0.1f * cos(phase))
                        ),
                        radius = w * 0.7f
                    )
                )
                for (i in 0..22) {
                    val sx = ((i * 73f + phase * 32f * ((i % 3) + 1)) % w)
                    val sy = ((i * 137f) % h)
                    val norm = ((0.5f + 0.5f * sin(phase * 2f + i)) * 7f).toInt().coerceIn(0, 7)
                    drawCircle(
                        color = starAlphaBuckets[norm],
                        radius = (i % 3 + 1.8f),
                        center = Offset(sx, sy)
                    )
                }
            }
        }
    }
}
