package com.example.wallpaper

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.example.model.LiveWallpaperPreset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class LuminaLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = LuminaEngine()

    inner class LuminaEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var phase = 0f

        private val drawRunnable = Runnable { drawFrame() }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                handler.post(drawRunnable)
            } else {
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            visible = false
            handler.removeCallbacks(drawRunnable)
        }

        override fun onDestroy() {
            super.onDestroy()
            visible = false
            handler.removeCallbacks(drawRunnable)
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val preset = WallpaperApplier.getSelectedLivePreset(applicationContext)
                    renderPresetFrame(canvas, preset, phase)
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
            phase = (phase + 0.025f) % (2f * PI.toFloat())
            if (visible) {
                handler.removeCallbacks(drawRunnable)
                handler.postDelayed(drawRunnable, 33L)
            }
        }

        private fun renderPresetFrame(canvas: Canvas, preset: LiveWallpaperPreset, t: Float) {
            val w = canvas.width.toFloat()
            val h = canvas.height.toFloat()
            val primary = preset.primaryHex.toInt()
            val secondary = preset.secondaryHex.toInt()
            val accent = preset.accentHex.toInt()

            canvas.drawColor(primary)

            when (preset) {
                LiveWallpaperPreset.AURORA_WAVES, LiveWallpaperPreset.LIQUID_PRISM -> {
                    val x1 = w * (0.5f + 0.28f * sin(t))
                    val y1 = h * (0.35f + 0.14f * cos(t * 0.8f))
                    val p1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            x1, y1, w * 0.8f,
                            intArrayOf((secondary and 0x00FFFFFF) or 0x77000000, 0x00000000),
                            null,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, 0f, w, h, p1)

                    val x2 = w * (0.5f - 0.25f * cos(t))
                    val y2 = h * (0.65f + 0.12f * sin(t * 1.1f))
                    val p2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            x2, y2, w * 0.75f,
                            intArrayOf((accent and 0x00FFFFFF) or 0x66000000, 0x00000000),
                            null,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, 0f, w, h, p2)
                }
                LiveWallpaperPreset.NEON_GRID -> {
                    val horizon = h * 0.52f
                    val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, horizon - 120f, 0f, h,
                            intArrayOf(0x00000000, (secondary and 0x00FFFFFF) or 0x33000000),
                            null,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, horizon - 120f, w, h, glow)
                    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = (secondary and 0x00FFFFFF) or 0x77000000
                        strokeWidth = 2.5f
                    }
                    for (i in 0..10) {
                        val frac = ((i / 10f) + (t / (2f * PI.toFloat()))) % 1f
                        val y = horizon + frac * frac * (h - horizon)
                        canvas.drawLine(0f, y, w, y, linePaint)
                    }
                    for (i in -5..5) {
                        canvas.drawLine(w * 0.5f, horizon, w * 0.5f + i * (w * 0.22f), h, linePaint)
                    }
                }
                LiveWallpaperPreset.COSMIC_DRIFT -> {
                    val nebula = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            w * (0.5f + 0.15f * sin(t)),
                            h * (0.45f + 0.1f * cos(t)),
                            w * 0.7f,
                            intArrayOf((secondary and 0x00FFFFFF) or 0x44000000, 0x00000000),
                            null,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, 0f, w, h, nebula)
                    val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = accent
                    }
                    for (i in 0..28) {
                        val sx = ((i * 173 + t * 40f * ((i % 3) + 1)) % w)
                        val sy = ((i * 293) % h.toInt()).toFloat()
                        starPaint.alpha = (110 + 120 * sin(t * 2f + i)).toInt().coerceIn(40, 235)
                        canvas.drawCircle(sx, sy, (i % 3 + 2).toFloat(), starPaint)
                    }
                }
            }
        }
    }
}
