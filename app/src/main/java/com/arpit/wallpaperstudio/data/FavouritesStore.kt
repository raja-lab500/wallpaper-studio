package com.arpit.wallpaperstudio.data

import android.content.Context
import com.arpit.wallpaperstudio.core.FavouriteEntries
import com.arpit.wallpaperstudio.core.FavouriteEntry

/**
 * Keeps favourites in SharedPreferences. Recipes and online photos share one list.
 * Only links and names are stored for online photos, never the pictures themselves.
 * The key is unchanged, so 1.0.0 favourites still load.
 */
class FavouritesStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): List<FavouriteEntry> = FavouriteEntries.decode(prefs.getString(KEY, "").orEmpty())

    /** Adds the entry if it is not a favourite yet, removes it if it is. Returns the new list. */
    fun toggle(entry: FavouriteEntry): List<FavouriteEntry> {
        val next = FavouriteEntries.toggle(load(), entry)
        prefs.edit().putString(KEY, FavouriteEntries.encode(next)).apply()
        return next
    }

    /** Removes an entry. Returns the new list. */
    fun remove(entry: FavouriteEntry): List<FavouriteEntry> {
        val next = load().filterNot { it == entry }
        prefs.edit().putString(KEY, FavouriteEntries.encode(next)).apply()
        return next
    }

    private companion object {
        const val PREFS = "wallpaper_studio"
        const val KEY = "favourites_v1"
    }
}
