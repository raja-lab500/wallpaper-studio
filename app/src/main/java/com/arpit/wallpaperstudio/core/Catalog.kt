package com.arpit.wallpaperstudio.core

enum class Category(val label: String) {
    ALL("All"),
    DARK("Dark"),
    COLOURFUL("Colourful"),
    NATURE("Nature tones"),
    MINIMAL("Minimal"),
    NEON("Neon"),
}

data class BuiltIn(val name: String, val category: Category, val spec: WallpaperSpec)

data class Palette(val name: String, val colors: List<Int>)

/** Built-in content: the gradient collection, colour presets and pattern starters. Pure data. */
object Catalog {

    private fun p(vararg hex: Long): List<Int> = hex.map { it.toInt() }

    private fun g(name: String, category: Category, vararg hex: Long): BuiltIn =
        BuiltIn(name, category, WallpaperSpec(WallpaperStyle.GRADIENT, p(*hex), 0L))

    /** Named colour presets for the Create screen. Each has 2 or 3 colours. */
    val palettes: List<Palette> = listOf(
        Palette("Ocean", p(0xFF0B3D91, 0xFF1C7ED6, 0xFF74C0FC)),
        Palette("Sunset", p(0xFFFF512F, 0xFFF09819, 0xFFFFD166)),
        Palette("Forest", p(0xFF14532D, 0xFF4D7C0F, 0xFFBEF264)),
        Palette("Neon", p(0xFF0D0221, 0xFFFF2A6D, 0xFF05D9E8)),
        Palette("Mono", p(0xFF111827, 0xFF6B7280, 0xFFF3F4F6)),
        Palette("Candy", p(0xFFFF6A88, 0xFFFF99AC, 0xFFA18CD1)),
        Palette("Desert", p(0xFFB5651D, 0xFFE9A46B, 0xFFF5DEB3)),
        Palette("Night", p(0xFF020617, 0xFF1E1B4B, 0xFF7C3AED)),
    )

    /** Single swatches for the colour picker. */
    val swatches: List<Int> = p(
        0xFFEF4444, 0xFFF97316, 0xFFF59E0B, 0xFFEAB308, 0xFF84CC16, 0xFF22C55E,
        0xFF14B8A6, 0xFF06B6D4, 0xFF0EA5E9, 0xFF3B82F6, 0xFF6366F1, 0xFF8B5CF6,
        0xFFA855F7, 0xFFEC4899, 0xFFF43F5E, 0xFF0B1020, 0xFF6B7280, 0xFFFFFFFF,
    )

    /** Thirty built-in gradient wallpapers, six per category. */
    val builtIns: List<BuiltIn> = listOf(
        g("Midnight", Category.DARK, 0xFF0F172A, 0xFF1E293B),
        g("Deep Ocean", Category.DARK, 0xFF020617, 0xFF0C4A6E),
        g("Charcoal", Category.DARK, 0xFF111111, 0xFF2B2B2B, 0xFF0A0A0A),
        g("Obsidian Violet", Category.DARK, 0xFF09090B, 0xFF2E1065),
        g("Night Indigo", Category.DARK, 0xFF1E1B4B, 0xFF312E81, 0xFF0F0A1F),
        g("Graphite Teal", Category.DARK, 0xFF0F1419, 0xFF134E4A),
        g("Sunset Blaze", Category.COLOURFUL, 0xFFFF512F, 0xFFF09819),
        g("Candy Pop", Category.COLOURFUL, 0xFFFF6A88, 0xFFFF99AC),
        g("Tropical Burst", Category.COLOURFUL, 0xFF00C9FF, 0xFF92FE9D),
        g("Aurora Joy", Category.COLOURFUL, 0xFF7F00FF, 0xFFE100FF, 0xFF00D4FF),
        g("Sherbet", Category.COLOURFUL, 0xFFFFAFBD, 0xFFFFC3A0, 0xFFA18CD1),
        g("Citrus Splash", Category.COLOURFUL, 0xFFF9D423, 0xFFFF4E50),
        g("Sage Meadow", Category.NATURE, 0xFFB2C2A3, 0xFF6B8E6B),
        g("Desert Dusk", Category.NATURE, 0xFFE9A46B, 0xFFB5651D, 0xFF5C3A21),
        g("Forest Mist", Category.NATURE, 0xFF2F4F4F, 0xFF8FB8A8),
        g("Clay and Sand", Category.NATURE, 0xFFD9C3A5, 0xFFA0785A),
        g("Ocean Pebble", Category.NATURE, 0xFF9DB4C0, 0xFF5C6B73, 0xFF253237),
        g("Autumn Moss", Category.NATURE, 0xFFC9A66B, 0xFF7A8450, 0xFF3E4A2B),
        g("Paper White", Category.MINIMAL, 0xFFFAFAFA, 0xFFE5E7EB),
        g("Soft Fog", Category.MINIMAL, 0xFFF1F5F9, 0xFFCBD5E1),
        g("Blush Sand", Category.MINIMAL, 0xFFFDF2F8, 0xFFF5E0D5),
        g("Pale Sky", Category.MINIMAL, 0xFFEFF6FF, 0xFFBFDBFE),
        g("Ivory Stone", Category.MINIMAL, 0xFFFFFBEB, 0xFFD6D3CD),
        g("Mist Grey", Category.MINIMAL, 0xFFF5F5F4, 0xFFA8A29E),
        g("Cyber Pink", Category.NEON, 0xFF0D0221, 0xFFFF2A6D, 0xFF05D9E8),
        g("Electric Lime", Category.NEON, 0xFF000000, 0xFFB6FF00),
        g("Synth Wave", Category.NEON, 0xFF2D00F7, 0xFFFF00C8, 0xFFFFB800),
        g("Laser Teal", Category.NEON, 0xFF001219, 0xFF00F5D4),
        g("Hot Violet", Category.NEON, 0xFF1A001F, 0xFFD500F9),
        g("Neon Night", Category.NEON, 0xFF050A30, 0xFF00FFF0, 0xFFFF10F0),
    )

    /** One starter per pattern style, each with its own fixed seed. */
    fun patternStarters(): List<WallpaperSpec> =
        WallpaperStyle.PATTERNS.mapIndexed { i, style ->
            WallpaperSpec(style, palettes[i % palettes.size].colors, 1000L + i)
        }

    /** What the Create screen starts with. */
    fun defaultDraft(): WallpaperSpec = WallpaperSpec(WallpaperStyle.MESH, palettes[0].colors, 42L)

    fun gradientsFor(category: Category): List<BuiltIn> =
        if (category == Category.ALL) builtIns else builtIns.filter { it.category == category }

    /** The built-in name for a spec, if it is one of the collection. */
    fun nameFor(spec: WallpaperSpec): String? = builtIns.firstOrNull { it.spec == spec }?.name
}
