package com.arpit.wallpaperstudio.core

/**
 * Favourites are stored as one encoded spec per line, newest first.
 * Pictures are never stored, only the recipe.
 */
object FavouritesCodec {

    const val MAX_ITEMS = 200

    fun encode(items: List<WallpaperSpec>): String =
        items.distinct().take(MAX_ITEMS).joinToString("\n") { it.encode() }

    /** Skips blank and broken lines and duplicates. Never throws. */
    fun decode(text: String): List<WallpaperSpec> =
        text.lineSequence()
            .mapNotNull { WallpaperSpec.decode(it) }
            .distinct()
            .take(MAX_ITEMS)
            .toList()

    /** Adds the spec at the front if missing, removes it if present. */
    fun toggle(items: List<WallpaperSpec>, spec: WallpaperSpec): List<WallpaperSpec> =
        if (items.contains(spec)) {
            items.filterNot { it == spec }
        } else {
            (listOf(spec) + items).distinct().take(MAX_ITEMS)
        }
}
