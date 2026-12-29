package com.arpit.wallpaperstudio.data

import android.content.Context
import com.arpit.wallpaperstudio.core.PexelsApiKey

/**
 * Keeps the member's own Pexels key on this device only. The key is never logged,
 * never shown in full, and never written into the source code.
 */
class ApiKeyStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): String? = prefs.getString(KEY, null)?.let { PexelsApiKey.normalise(it) }

    fun hasKey(): Boolean = load() != null

    /** Returns false when the text is not a plausible key, and then nothing is saved. */
    fun save(raw: String): Boolean {
        val key = PexelsApiKey.normalise(raw) ?: return false
        prefs.edit().putString(KEY, key).apply()
        return true
    }

    fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private companion object {
        const val PREFS = "wallpaper_studio"
        const val KEY = "pexels_api_key"
    }
}
