package com.example.model

import android.net.Uri
import androidx.annotation.DrawableRes

enum class WallpaperKind(val label: String, val firestoreKey: String) {
    ALL("All", "all"),
    SIMPLE("Simple", "simple"),
    STATIC("4K Art", "static"),
    DUAL("Dual", "dual"),
    LIVE("Live", "live")
}

enum class WallpaperCategory(val label: String) {
    ALL("Featured"),
    SIMPLE("Simple"),
    MINIMAL("Minimal"),
    AMOLED("AMOLED"),
    ABSTRACT("Abstract"),
    NATURE("Nature"),
    CYBER("Cyber")
}

enum class ProceduralStyle {
    MATTE_SOLID,
    SOFT_GRADIENT,
    MINIMAL_HORIZON,
    SWISS_GRID,
    AMOLED_ORBIT,
    AURORA_RIBBON,
    DUSK_MONOLITH,
    NORDIC_WAVES
}

enum class LiveWallpaperPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long
) {
    AURORA_WAVES(
        id = "live_aurora",
        title = "Aurora Borealis Flow",
        subtitle = "60fps fluid northern lights",
        primaryHex = 0xFF07131E,
        secondaryHex = 0xFF38BDF8,
        accentHex = 0xFFA78BFA
    ),
    NEON_GRID(
        id = "live_grid",
        title = "Cyber Horizon Pulse",
        subtitle = "Perspective vector wavefield",
        primaryHex = 0xFF090B10,
        secondaryHex = 0xFF22D3EE,
        accentHex = 0xFFC084FC
    ),
    COSMIC_DRIFT(
        id = "live_cosmic",
        title = "Deep Space Drift",
        subtitle = "Parallax stardust & nebula",
        primaryHex = 0xFF05070D,
        secondaryHex = 0xFF60A5FA,
        accentHex = 0xFFFBBF24
    ),
    LIQUID_PRISM(
        id = "live_prism",
        title = "Liquid Silk Aura",
        subtitle = "Morphing glass gradient",
        primaryHex = 0xFF0B0F1A,
        secondaryHex = 0xFF34D399,
        accentHex = 0xFF38BDF8
    )
}

sealed interface WallpaperArtSource {
    data class DrawableAsset(@DrawableRes val resId: Int) : WallpaperArtSource
    data class ProceduralArt(
        val style: ProceduralStyle,
        val primaryHex: Long,
        val secondaryHex: Long,
        val accentHex: Long
    ) : WallpaperArtSource
}

data class WallpaperItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: WallpaperCategory,
    val kind: WallpaperKind,
    val coinCost: Int,
    val resolutionLabel: String,
    val artSource: WallpaperArtSource,
    val dualLockArtSource: WallpaperArtSource? = null,
    val livePreset: LiveWallpaperPreset? = null,
    val tags: List<String> = emptyList()
)

enum class FilterPreset(
    val label: String,
    val saturationMult: Float,
    val contrastMult: Float,
    val exposureOffset: Float,
    val tintColorHex: Long? = null,
    val tintAlpha: Float = 0f
) {
    ORIGINAL("Original", 1.0f, 1.0f, 0.0f),
    OBSIDIAN_NOIR("Noir", 0.0f, 1.28f, -0.04f),
    CYBER_GLOW("Cyber", 1.28f, 1.16f, 0.02f, 0xFF38BDF8, 0.14f),
    AURORA_COOL("Aurora", 1.15f, 1.08f, 0.0f, 0xFFA78BFA, 0.14f),
    SOLAR_WARM("Amber", 1.18f, 1.10f, 0.04f, 0xFFFBBF24, 0.12f),
    MATTE_FADE("Matte", 0.85f, 0.88f, 0.05f)
}

enum class AspectRatioOption(val label: String, val ratioValue: Float) {
    RATIO_9_16("9:16", 9f / 16f),
    RATIO_9_20("9:20", 9f / 20f),
    RATIO_4_5("4:5", 4f / 5f),
    RATIO_1_1("1:1", 1f),
    RATIO_16_9("16:9", 16f / 9f)
}

enum class BorderFrameStyle(
    val firestoreKey: String,
    val label: String,
    val startColorHex: Long,
    val endColorHex: Long
) {
    NONE("none", "None", 0x00000000, 0x00000000),
    CYAN_GLOW("cyan_glow", "Cyan Glow", 0xFF38BDF8, 0xFF22D3EE),
    VIOLET_AURA("violet_aura", "Violet Aura", 0xFFA78BFA, 0xFF38BDF8),
    AMBER_GOLD("amber_gold", "Solar Gold", 0xFFFBBF24, 0xFFF97316),
    MINIMAL_FROST("minimal_frost", "Frost Hairline", 0xFFF8FAFC, 0xFF94A3B8)
}

enum class EditorToolTab(val label: String) {
    FILTERS("Filters"),
    ADJUST("Adjust"),
    CROP_FRAME("Transform"),
    TEXT_BORDER("Overlay")
}

data class EditorState(
    val sourceWallpaperId: String = "simple_obsidian_mist",
    val customImageUri: Uri? = null,
    val activeTab: EditorToolTab = EditorToolTab.FILTERS,
    val filterPreset: FilterPreset = FilterPreset.ORIGINAL,
    val exposure: Float = 0.0f,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f,
    val blurRadius: Float = 0.0f,
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_9_16,
    val rotationDeg: Int = 0,
    val flipHorizontal: Boolean = false,
    val overlayText: String = "",
    val overlayTextColorHex: Long = 0xFFF8FAFC,
    val overlayTextSizeSp: Float = 26f,
    val overlayOffsetXFraction: Float = 0f,
    val overlayOffsetYFraction: Float = 0.22f,
    val overlayBackdropPill: Boolean = false,
    val borderStyle: BorderFrameStyle = BorderFrameStyle.NONE,
    val borderWidthDp: Float = 6f
)
