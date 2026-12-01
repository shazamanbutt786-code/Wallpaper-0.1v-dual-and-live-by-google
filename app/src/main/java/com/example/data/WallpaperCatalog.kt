package com.example.data

import com.example.R
import com.example.model.LiveWallpaperPreset
import com.example.model.ProceduralStyle
import com.example.model.WallpaperArtSource
import com.example.model.WallpaperCategory
import com.example.model.WallpaperItem
import com.example.model.WallpaperKind

object WallpaperCatalog {

    val items: List<WallpaperItem> = listOf(
        // --- 4K GENERATED HERO & FEATURED STATIC WALLPAPERS ---
        WallpaperItem(
            id = "aurora_peaks",
            title = "Aurora Peaks",
            subtitle = "Lofoten twilight & cyan aurora",
            category = WallpaperCategory.NATURE,
            kind = WallpaperKind.STATIC,
            coinCost = 0,
            resolutionLabel = "4K UHD",
            artSource = WallpaperArtSource.DrawableAsset(R.drawable.img_wall_aurora_peaks_1796086700501),
            tags = listOf("nordic", "aurora", "mountains", "fjord")
        ),
        WallpaperItem(
            id = "cyber_prism",
            title = "Cyber Prism",
            subtitle = "Refracted obsidian crystal monolith",
            category = WallpaperCategory.CYBER,
            kind = WallpaperKind.STATIC,
            coinCost = 30,
            resolutionLabel = "4K UHD",
            artSource = WallpaperArtSource.DrawableAsset(R.drawable.img_wall_cyber_prism_1796086700357),
            tags = listOf("cyber", "crystal", "3d", "glow")
        ),
        WallpaperItem(
            id = "nordic_dune",
            title = "Nordic Dune",
            subtitle = "Twilight sand & amber rim light",
            category = WallpaperCategory.MINIMAL,
            kind = WallpaperKind.STATIC,
            coinCost = 0,
            resolutionLabel = "4K UHD",
            artSource = WallpaperArtSource.DrawableAsset(R.drawable.img_wall_nordic_dune_1796086700633),
            tags = listOf("dune", "calm", "european", "amber")
        ),
        WallpaperItem(
            id = "amoled_silk",
            title = "AMOLED Silk",
            subtitle = "Pure black waves with neon rim",
            category = WallpaperCategory.AMOLED,
            kind = WallpaperKind.STATIC,
            coinCost = 25,
            resolutionLabel = "4K OLED",
            artSource = WallpaperArtSource.DrawableAsset(R.drawable.img_wall_amoled_silk_1796086701220),
            tags = listOf("amoled", "black", "silk", "cyan")
        ),

        // --- SIMPLE & MINIMAL COLLECTION (Clean, Calm, Effortless) ---
        WallpaperItem(
            id = "simple_obsidian_mist",
            title = "Obsidian Mist",
            subtitle = "Pure matte charcoal for clean icons",
            category = WallpaperCategory.SIMPLE,
            kind = WallpaperKind.SIMPLE,
            coinCost = 0,
            resolutionLabel = "Vector HD",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.MATTE_SOLID,
                primaryHex = 0xFF0D1117,
                secondaryHex = 0xFF161D2A,
                accentHex = 0xFF38BDF8
            ),
            tags = listOf("simple", "clean", "matte", "dark")
        ),
        WallpaperItem(
            id = "simple_nordic_slate",
            title = "Nordic Slate",
            subtitle = "Soft twilight blue-grey gradient",
            category = WallpaperCategory.SIMPLE,
            kind = WallpaperKind.SIMPLE,
            coinCost = 0,
            resolutionLabel = "Vector HD",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.SOFT_GRADIENT,
                primaryHex = 0xFF0F172A,
                secondaryHex = 0xFF1E293B,
                accentHex = 0xFF64748B
            ),
            tags = listOf("simple", "slate", "nordic", "gradient")
        ),
        WallpaperItem(
            id = "simple_midnight_horizon",
            title = "Midnight Horizon",
            subtitle = "Single glowing line on calm darkness",
            category = WallpaperCategory.SIMPLE,
            kind = WallpaperKind.SIMPLE,
            coinCost = 0,
            resolutionLabel = "Vector HD",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.MINIMAL_HORIZON,
                primaryHex = 0xFF07090E,
                secondaryHex = 0xFF111827,
                accentHex = 0xFF38BDF8
            ),
            tags = listOf("simple", "minimal", "horizon", "line")
        ),
        WallpaperItem(
            id = "simple_swiss_grid",
            title = "Swiss Grid",
            subtitle = "Architectural European hairline mesh",
            category = WallpaperCategory.MINIMAL,
            kind = WallpaperKind.SIMPLE,
            coinCost = 0,
            resolutionLabel = "Vector HD",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.SWISS_GRID,
                primaryHex = 0xFF0B0E14,
                secondaryHex = 0xFF1C2536,
                accentHex = 0xFFA78BFA
            ),
            tags = listOf("simple", "swiss", "grid", "minimal")
        ),
        WallpaperItem(
            id = "simple_warm_espresso",
            title = "Warm Espresso",
            subtitle = "Subtle bronze fade for cozy setups",
            category = WallpaperCategory.SIMPLE,
            kind = WallpaperKind.SIMPLE,
            coinCost = 0,
            resolutionLabel = "Vector HD",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.SOFT_GRADIENT,
                primaryHex = 0xFF14100E,
                secondaryHex = 0xFF2B1E17,
                accentHex = 0xFFFBBF24
            ),
            tags = listOf("simple", "warm", "cozy", "amber")
        ),
        WallpaperItem(
            id = "amoled_orbit",
            title = "AMOLED Orbit",
            subtitle = "Zero-pixel true black concentric halo",
            category = WallpaperCategory.AMOLED,
            kind = WallpaperKind.STATIC,
            coinCost = 0,
            resolutionLabel = "4K OLED",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.AMOLED_ORBIT,
                primaryHex = 0xFF000000,
                secondaryHex = 0xFF090D16,
                accentHex = 0xFF38BDF8
            ),
            tags = listOf("amoled", "orbit", "battery", "black")
        ),
        WallpaperItem(
            id = "abstract_aurora_ribbon",
            title = "Velvet Ribbon",
            subtitle = "Layered emerald and cobalt silk curve",
            category = WallpaperCategory.ABSTRACT,
            kind = WallpaperKind.STATIC,
            coinCost = 20,
            resolutionLabel = "4K UHD",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.AURORA_RIBBON,
                primaryHex = 0xFF080C14,
                secondaryHex = 0xFF0E7490,
                accentHex = 0xFFA78BFA
            ),
            tags = listOf("abstract", "ribbon", "smooth")
        ),

        // --- DUAL WALLPAPERS (Paired Lock Screen + Home Screen) ---
        WallpaperItem(
            id = "dual_arctic_pair",
            title = "Arctic Eclipse Pair",
            subtitle = "Lock: Aurora Peaks • Home: Calm Horizon",
            category = WallpaperCategory.NATURE,
            kind = WallpaperKind.DUAL,
            coinCost = 0,
            resolutionLabel = "Dual 4K",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.MINIMAL_HORIZON,
                primaryHex = 0xFF07111C,
                secondaryHex = 0xFF0E2238,
                accentHex = 0xFF38BDF8
            ),
            dualLockArtSource = WallpaperArtSource.DrawableAsset(R.drawable.img_wall_aurora_peaks_1796086700501),
            tags = listOf("dual", "lock", "home", "aurora")
        ),
        WallpaperItem(
            id = "dual_cyber_monolith",
            title = "Prism Focus Pair",
            subtitle = "Lock: Cyber Prism • Home: Obsidian Orbit",
            category = WallpaperCategory.CYBER,
            kind = WallpaperKind.DUAL,
            coinCost = 40,
            resolutionLabel = "Dual 4K",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.AMOLED_ORBIT,
                primaryHex = 0xFF05070B,
                secondaryHex = 0xFF15192B,
                accentHex = 0xFFA78BFA
            ),
            dualLockArtSource = WallpaperArtSource.DrawableAsset(R.drawable.img_wall_cyber_prism_1796086700357),
            tags = listOf("dual", "cyber", "prism", "amoled")
        ),
        WallpaperItem(
            id = "dual_nordic_calm",
            title = "Dune & Slate Pair",
            subtitle = "Lock: Nordic Dune • Home: Minimal Slate",
            category = WallpaperCategory.MINIMAL,
            kind = WallpaperKind.DUAL,
            coinCost = 0,
            resolutionLabel = "Dual 4K",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.SOFT_GRADIENT,
                primaryHex = 0xFF10151F,
                secondaryHex = 0xFF1E2634,
                accentHex = 0xFFFBBF24
            ),
            dualLockArtSource = WallpaperArtSource.DrawableAsset(R.drawable.img_wall_nordic_dune_1796086700633),
            tags = listOf("dual", "minimal", "dune", "calm")
        ),
        WallpaperItem(
            id = "dual_silk_noir",
            title = "Silk & Swiss Pair",
            subtitle = "Lock: AMOLED Silk • Home: Swiss Grid",
            category = WallpaperCategory.AMOLED,
            kind = WallpaperKind.DUAL,
            coinCost = 35,
            resolutionLabel = "Dual OLED",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.SWISS_GRID,
                primaryHex = 0xFF040508,
                secondaryHex = 0xFF121826,
                accentHex = 0xFF38BDF8
            ),
            dualLockArtSource = WallpaperArtSource.DrawableAsset(R.drawable.img_wall_amoled_silk_1796086701220),
            tags = listOf("dual", "amoled", "swiss")
        ),

        // --- LIVE WALLPAPERS (Animated Preview + System WallpaperService) ---
        WallpaperItem(
            id = "live_aurora",
            title = "Aurora Borealis Flow",
            subtitle = "Silky northern lights in 60fps motion",
            category = WallpaperCategory.NATURE,
            kind = WallpaperKind.LIVE,
            coinCost = 0,
            resolutionLabel = "Live 60fps",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.AURORA_RIBBON,
                primaryHex = LiveWallpaperPreset.AURORA_WAVES.primaryHex,
                secondaryHex = LiveWallpaperPreset.AURORA_WAVES.secondaryHex,
                accentHex = LiveWallpaperPreset.AURORA_WAVES.accentHex
            ),
            livePreset = LiveWallpaperPreset.AURORA_WAVES,
            tags = listOf("live", "aurora", "animated", "motion")
        ),
        WallpaperItem(
            id = "live_grid",
            title = "Cyber Horizon Pulse",
            subtitle = "Glowing vector grid with neon depth",
            category = WallpaperCategory.CYBER,
            kind = WallpaperKind.LIVE,
            coinCost = 45,
            resolutionLabel = "Live 60fps",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.SWISS_GRID,
                primaryHex = LiveWallpaperPreset.NEON_GRID.primaryHex,
                secondaryHex = LiveWallpaperPreset.NEON_GRID.secondaryHex,
                accentHex = LiveWallpaperPreset.NEON_GRID.accentHex
            ),
            livePreset = LiveWallpaperPreset.NEON_GRID,
            tags = listOf("live", "cyber", "grid", "neon")
        ),
        WallpaperItem(
            id = "live_cosmic",
            title = "Deep Space Drift",
            subtitle = "Floating starlight & warm solar glow",
            category = WallpaperCategory.AMOLED,
            kind = WallpaperKind.LIVE,
            coinCost = 0,
            resolutionLabel = "Live 60fps",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.AMOLED_ORBIT,
                primaryHex = LiveWallpaperPreset.COSMIC_DRIFT.primaryHex,
                secondaryHex = LiveWallpaperPreset.COSMIC_DRIFT.secondaryHex,
                accentHex = LiveWallpaperPreset.COSMIC_DRIFT.accentHex
            ),
            livePreset = LiveWallpaperPreset.COSMIC_DRIFT,
            tags = listOf("live", "space", "stars", "amoled")
        ),
        WallpaperItem(
            id = "live_prism",
            title = "Liquid Silk Aura",
            subtitle = "Morphing glass emerald & cyan waves",
            category = WallpaperCategory.ABSTRACT,
            kind = WallpaperKind.LIVE,
            coinCost = 35,
            resolutionLabel = "Live 60fps",
            artSource = WallpaperArtSource.ProceduralArt(
                style = ProceduralStyle.NORDIC_WAVES,
                primaryHex = LiveWallpaperPreset.LIQUID_PRISM.primaryHex,
                secondaryHex = LiveWallpaperPreset.LIQUID_PRISM.secondaryHex,
                accentHex = LiveWallpaperPreset.LIQUID_PRISM.accentHex
            ),
            livePreset = LiveWallpaperPreset.LIQUID_PRISM,
            tags = listOf("live", "liquid", "abstract", "waves")
        )
    )

    val simpleItems: List<WallpaperItem> by lazy { items.filter { it.kind == WallpaperKind.SIMPLE } }
    val staticItems: List<WallpaperItem> by lazy { items.filter { it.kind == WallpaperKind.STATIC } }
    val dualItems: List<WallpaperItem> by lazy { items.filter { it.kind == WallpaperKind.DUAL } }
    val liveItems: List<WallpaperItem> by lazy { items.filter { it.kind == WallpaperKind.LIVE } }

    fun findById(id: String): WallpaperItem? = items.firstOrNull { it.id == id }

    fun recommendedFor(item: WallpaperItem, limit: Int = 6): List<WallpaperItem> {
        return items
            .asSequence()
            .filter { it.id != item.id }
            .sortedByDescending { candidate ->
                var score = 0
                if (candidate.category == item.category) score += 5
                if (candidate.kind == item.kind) score += 2
                if (item.kind == WallpaperKind.STATIC && candidate.kind == WallpaperKind.DUAL) score += 1
                val sharedTags = candidate.tags.count { it in item.tags }
                score += sharedTags * 3
                if (candidate.coinCost == 0) score += 1
                score
            }
            .take(limit)
            .toList()
    }
}
