package com.arpit.wallpaperstudio.core

/** The kinds of wallpaper the app can draw. GRADIENT is used by the built-in collection. */
enum class WallpaperStyle(val id: String, val label: String) {
    GRADIENT("gradient", "Gradient"),
    MESH("mesh", "Mesh glow"),
    WAVES("waves", "Waves"),
    GEOMETRIC("geometric", "Triangles"),
    STARS("stars", "Night sky"),
    BOKEH("bokeh", "Bokeh"),
    STRIPES("stripes", "Stripes");

    /** True when the seed changes the picture. Plain gradients ignore the seed. */
    val usesSeed: Boolean
        get() = this != GRADIENT

    companion object {
        /** The procedural pattern styles shown in the Create screen and the Explore row. */
        val PATTERNS: List<WallpaperStyle> = listOf(MESH, WAVES, GEOMETRIC, STARS, BOKEH, STRIPES)

        fun fromId(id: String): WallpaperStyle? = values().firstOrNull { it.id == id }
    }
}

/**
 * The recipe for a wallpaper: style, 2 or 3 colours (ARGB) and a seed.
 * The picture is never stored, only this recipe, so the same spec always draws the same image.
 */
data class WallpaperSpec(
    val style: WallpaperStyle,
    val colors: List<Int>,
    val seed: Long,
) {
    init {
        require(colors.size in MIN_COLORS..MAX_COLORS) { "A wallpaper needs 2 or 3 colours" }
    }

    /** Text form: "style|seedHex|AARRGGBB,AARRGGBB[,AARRGGBB]". Never contains a newline. */
    fun encode(): String {
        val colourText = colors.joinToString(",") { ColorMath.toHex(it) }
        return "${style.id}|${seed.toULong().toString(16)}|$colourText"
    }

    /** A new variant with the same style and colours but a different seed. */
    fun shuffled(): WallpaperSpec = copy(seed = Seeds.next(seed))

    companion object {
        const val MIN_COLORS = 2
        const val MAX_COLORS = 3

        /** Returns null for anything that is not a valid encoded spec. Never throws. */
        fun decode(text: String): WallpaperSpec? {
            val parts = text.trim().split('|')
            if (parts.size != 3) return null
            val style = WallpaperStyle.fromId(parts[0]) ?: return null
            val seed = parts[1].toULongOrNull(16)?.toLong() ?: return null
            val colors = parts[2].split(',').map { ColorMath.fromHex(it) ?: return null }
            if (colors.size !in MIN_COLORS..MAX_COLORS) return null
            return WallpaperSpec(style, colors, seed)
        }
    }
}

/** Deterministic seed maths. */
object Seeds {
    /** One splitmix64 step: a well mixed new seed from an old one. Same input, same output. */
    fun next(seed: Long): Long {
        var z = seed - 0x61c8864680b583ebL // adds the golden-ratio increment
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }

    /** A fresh random seed for "Shuffle". */
    fun random(): Long = kotlin.random.Random.nextLong()
}
