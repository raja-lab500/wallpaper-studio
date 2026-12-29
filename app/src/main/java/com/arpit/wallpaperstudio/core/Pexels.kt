package com.arpit.wallpaperstudio.core

import org.json.JSONException
import org.json.JSONObject
import java.net.URLEncoder

/** One free Pexels photo, reduced to what the app needs. */
data class OnlinePhoto(
    val pexelsId: Long,
    val photographer: String,
    /** The Pexels page for this photo. Used for the credit link. */
    val photoUrl: String,
    /** The full-size picture used for wallpapers and saving. */
    val largeUrl: String,
    /** A tall picture for grids. */
    val thumbUrl: String,
)

/** One page of results. [hasNext] says whether another page can be asked for. */
data class PexelsPage(val photos: List<OnlinePhoto>, val hasNext: Boolean, val totalResults: Int?)

/** The only web addresses the app talks to or opens. */
object PexelsHosts {
    const val API_BASE = "https://api.pexels.com/v1/"
    const val IMAGE_PREFIX = "https://images.pexels.com/"
    const val SITE_PREFIX = "https://www.pexels.com/"
    const val API_KEY_PAGE = "https://www.pexels.com/api/"
    const val UNKNOWN_PHOTOGRAPHER = "Unknown photographer"

    private const val MAX_URL_LENGTH = 2048

    fun isImageUrl(url: String?): Boolean = isUnder(url, IMAGE_PREFIX)

    fun isSiteUrl(url: String?): Boolean = isUnder(url, SITE_PREFIX)

    private fun isUnder(url: String?, prefix: String): Boolean =
        url != null && url.length <= MAX_URL_LENGTH && url.startsWith(prefix) && url.none { it.isWhitespace() }
}

/** Reads Pexels JSON. Never throws: anything unreadable gives null or is skipped. */
object PexelsParser {

    /** Largest first, so the full picture is the best one available. */
    private val FULL_SIZES = listOf("original", "large2x", "large", "portrait")
    private val THUMB_SIZES = listOf("portrait", "medium", "small", "tiny")
    private const val DEFAULT_PER_PAGE = 30

    /** Returns null when the text is not a Pexels photo list. */
    fun parsePage(text: String, requestedPage: Int = 1): PexelsPage? {
        val root = try {
            JSONObject(text)
        } catch (e: JSONException) {
            return null
        }
        val array = root.optJSONArray("photos") ?: return null
        val photos = ArrayList<OnlinePhoto>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            parsePhoto(item)?.let { photos += it }
        }
        val total: Int? = if (root.has("total_results")) root.optInt("total_results", -1).takeIf { it >= 0 } else null
        val perPage = root.optInt("per_page", DEFAULT_PER_PAGE).takeIf { it > 0 } ?: DEFAULT_PER_PAGE
        val nextPresent = text(root, "next_page").isNotEmpty()
        val moreByTotal = total != null &&
            requestedPage.coerceAtLeast(1).toLong() * perPage < total
        val hasNext = photos.isNotEmpty() && (nextPresent || moreByTotal)
        return PexelsPage(photos, hasNext, total)
    }

    /** Skips a photo with no usable id or no picture from the Pexels picture host. */
    internal fun parsePhoto(item: JSONObject): OnlinePhoto? {
        val id = item.optLong("id", 0L)
        if (id <= 0L) return null
        val sizes = item.optJSONObject("src") ?: return null
        val full = firstAllowed(sizes, FULL_SIZES) ?: return null
        val thumb = firstAllowed(sizes, THUMB_SIZES) ?: full
        val pageUrl = text(item, "url").takeIf { PexelsHosts.isSiteUrl(it) } ?: PexelsHosts.SITE_PREFIX
        val name = text(item, "photographer").ifEmpty { PexelsHosts.UNKNOWN_PHOTOGRAPHER }
        return OnlinePhoto(id, name, pageUrl, full, thumb)
    }

    private fun firstAllowed(sizes: JSONObject, keys: List<String>): String? =
        keys.asSequence().map { text(sizes, it) }.firstOrNull { PexelsHosts.isImageUrl(it) }

    private fun text(obj: JSONObject, key: String): String =
        if (obj.isNull(key)) "" else obj.optString(key, "").trim()
}

/** Builds the Pexels REST addresses. Queries are encoded so no input can change the path. */
object PexelsUrls {
    const val PER_PAGE = 30
    private const val MAX_PER_PAGE = 80
    private const val MAX_QUERY_LENGTH = 100

    /** Trims, collapses spaces and limits length. Blank becomes null, which means "curated". */
    fun normaliseQuery(raw: String?): String? {
        val collapsed = raw.orEmpty().trim().replace(Regex("\\s+"), " ").take(MAX_QUERY_LENGTH).trim()
        return collapsed.ifEmpty { null }
    }

    fun build(query: String?, page: Int, perPage: Int = PER_PAGE): String {
        val safePage = page.coerceAtLeast(1)
        val safePerPage = perPage.coerceIn(1, MAX_PER_PAGE)
        val q = normaliseQuery(query)
        return if (q == null) {
            "${PexelsHosts.API_BASE}curated?per_page=$safePerPage&page=$safePage"
        } else {
            "${PexelsHosts.API_BASE}search?query=${encode(q)}&orientation=portrait&per_page=$safePerPage&page=$safePage"
        }
    }

    /** Form encoding, but spaces become %20 so every part of the address is plain. */
    fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
}

/** What the member sees when something goes wrong. Messages never contain raw server text. */
sealed class PexelsError(val message: String) {
    object NoKey : PexelsError("Add your free Pexels API key in Settings to see photos here.")
    object NoNetwork : PexelsError("No internet connection. Connect and try again.")
    object InvalidKey : PexelsError("API key invalid. Check the key in Settings.")
    object RateLimited : PexelsError("Rate limit reached, try later.")
    data class Server(val code: Int) : PexelsError("Pexels is not available right now. Try again later.")
    object Network : PexelsError("Could not reach Pexels. Check your connection and try again.")
    object BadResponse : PexelsError("Pexels sent a reply the app could not read. Try again later.")
}

object PexelsErrors {
    fun forHttpCode(code: Int): PexelsError = when (code) {
        401, 403 -> PexelsError.InvalidKey
        429 -> PexelsError.RateLimited
        else -> PexelsError.Server(code)
    }
}

/** The key is pasted by the member. It is never written into the source or logged. */
object PexelsApiKey {
    const val MIN_LENGTH = 16
    const val MAX_LENGTH = 128

    /** Trims the pasted text. Returns null when it cannot be a key. */
    fun normalise(raw: String?): String? {
        val key = raw?.trim().orEmpty()
        if (key.length !in MIN_LENGTH..MAX_LENGTH) return null
        if (key.any { it.isWhitespace() || it.isISOControl() }) return null
        return key
    }
}

sealed class PexelsOutcome {
    class Ok(val page: PexelsPage) : PexelsOutcome()
    class Failed(val error: PexelsError) : PexelsOutcome()
}

/** Network access sits behind this interface so the feed logic can be tested without a network. */
interface PexelsApi {
    /** [query] null means the curated list. Pages start at 1. */
    suspend fun photos(query: String?, page: Int): PexelsOutcome
}
