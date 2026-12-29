package com.arpit.wallpaperstudio.core

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * One line per online photo: "pexels|id|large|thumb|photographer|photoUrl".
 * Every field is URL-encoded, so a line never contains a line break or an extra separator.
 */
object OnlinePhotoCodec {
    const val TAG = "pexels"
    private const val FIELD_COUNT = 6

    fun encode(photo: OnlinePhoto): String = listOf(
        TAG,
        photo.pexelsId.toString(),
        enc(photo.largeUrl),
        enc(photo.thumbUrl),
        enc(photo.photographer),
        enc(photo.photoUrl),
    ).joinToString("|")

    /** Returns null for anything broken or pointing outside the Pexels hosts. Never throws. */
    fun decode(line: String): OnlinePhoto? {
        val parts = line.trim().split('|')
        if (parts.size != FIELD_COUNT || parts[0] != TAG) return null
        val id = parts[1].toLongOrNull()?.takeIf { it > 0L } ?: return null
        val large = dec(parts[2]) ?: return null
        val thumb = dec(parts[3]) ?: return null
        val name = dec(parts[4]) ?: return null
        val pageUrl = dec(parts[5]) ?: return null
        if (!PexelsHosts.isImageUrl(large) || !PexelsHosts.isImageUrl(thumb) || !PexelsHosts.isSiteUrl(pageUrl)) {
            return null
        }
        val photographer = name.trim().ifEmpty { PexelsHosts.UNKNOWN_PHOTOGRAPHER }
        return OnlinePhoto(id, photographer, pageUrl, large, thumb)
    }

    private fun enc(text: String): String = URLEncoder.encode(text, "UTF-8")

    private fun dec(text: String): String? = try {
        URLDecoder.decode(text, "UTF-8")
    } catch (e: IllegalArgumentException) {
        null
    }
}

/**
 * Everything in the Favourites tab. Recipe lines are exactly the old 1.0.0 format,
 * so existing favourites still load unchanged.
 */
sealed class FavouriteEntry {
    abstract fun encode(): String

    data class Recipe(val spec: WallpaperSpec) : FavouriteEntry() {
        override fun encode(): String = spec.encode()
    }

    data class Online(val photo: OnlinePhoto) : FavouriteEntry() {
        override fun encode(): String = OnlinePhotoCodec.encode(photo)
    }
}

object FavouriteEntries {

    fun encode(items: List<FavouriteEntry>): String =
        items.distinct().take(FavouritesCodec.MAX_ITEMS).joinToString("\n") { it.encode() }

    /** Skips blank, broken and duplicate lines. Never throws. */
    fun decode(text: String): List<FavouriteEntry> =
        text.lineSequence()
            .mapNotNull { decodeLine(it) }
            .distinct()
            .take(FavouritesCodec.MAX_ITEMS)
            .toList()

    fun decodeLine(line: String): FavouriteEntry? {
        val trimmed = line.trim()
        return if (trimmed.startsWith(OnlinePhotoCodec.TAG + "|")) {
            OnlinePhotoCodec.decode(trimmed)?.let { FavouriteEntry.Online(it) }
        } else {
            WallpaperSpec.decode(trimmed)?.let { FavouriteEntry.Recipe(it) }
        }
    }

    /** Adds the entry at the front if missing, removes it if present. */
    fun toggle(items: List<FavouriteEntry>, entry: FavouriteEntry): List<FavouriteEntry> =
        if (items.contains(entry)) {
            items.filterNot { it == entry }
        } else {
            (listOf(entry) + items).distinct().take(FavouritesCodec.MAX_ITEMS)
        }
}
