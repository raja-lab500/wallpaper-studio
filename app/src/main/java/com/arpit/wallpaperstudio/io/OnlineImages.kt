package com.arpit.wallpaperstudio.io

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.arpit.wallpaperstudio.core.ImageMath
import com.arpit.wallpaperstudio.core.PexelsHosts
import com.arpit.wallpaperstudio.net.FetchResult
import com.arpit.wallpaperstudio.net.HttpFetch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Loads Pexels pictures. Only images.pexels.com is ever fetched. */
object OnlineImages {

    const val THUMB_WIDTH = 240
    const val THUMB_HEIGHT = 400
    private const val THUMB_CACHE_KB = 8 * 1024
    private const val MAX_IMAGE_BYTES = 40_000_000

    private val thumbs = object : LruCache<String, Bitmap>(THUMB_CACHE_KB) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    /** A small picture for the grid. Cached, so scrolling back is instant. Null when it cannot load. */
    suspend fun thumbnail(url: String): Bitmap? {
        if (!PexelsHosts.isImageUrl(url)) return null
        thumbs.get(url)?.let { return it }
        val bytes = download(url) ?: return null
        val bitmap = withContext(Dispatchers.Default) { decodeSampled(bytes, THUMB_WIDTH, THUMB_HEIGHT) } ?: return null
        thumbs.put(url, bitmap)
        return bitmap
    }

    /** A picture shrunk to fit the screen, for the detail view. Not cropped. */
    suspend fun screenSized(url: String, screenWidth: Int, screenHeight: Int): Bitmap? {
        if (!PexelsHosts.isImageUrl(url)) return null
        val bytes = download(url) ?: return null
        return withContext(Dispatchers.Default) { decodeSampled(bytes, screenWidth, screenHeight) }
    }

    /**
     * The full picture, shrunk just enough to cover the screen, then centre-cropped to the
     * screen's shape. Used for Set as wallpaper and Save to Gallery.
     */
    suspend fun wallpaperSized(url: String, screenWidth: Int, screenHeight: Int): Bitmap? {
        if (!PexelsHosts.isImageUrl(url)) return null
        val bytes = download(url) ?: return null
        return withContext(Dispatchers.Default) {
            val source = decodeSampled(bytes, screenWidth, screenHeight) ?: return@withContext null
            val box = ImageMath.centreCrop(source.width, source.height, screenWidth, screenHeight)
            val cropped = Bitmap.createBitmap(source, box.left, box.top, box.width, box.height)
            if (cropped !== source) source.recycle()
            val scaled = Bitmap.createScaledBitmap(cropped, screenWidth, screenHeight, true)
            if (scaled !== cropped) cropped.recycle()
            scaled
        }
    }

    private suspend fun download(url: String): ByteArray? =
        when (val result = HttpFetch.get(url, emptyMap(), MAX_IMAGE_BYTES)) {
            is FetchResult.Body -> result.bytes
            else -> null
        }

    /**
     * Decodes at the smallest size that still covers the request, so big photos do not run out of memory.
     * Call off the main thread.
     */
    internal fun decodeSampled(bytes: ByteArray, reqWidth: Int, reqHeight: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = ImageMath.sampleSize(bounds.outWidth, bounds.outHeight, reqWidth, reqHeight)
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }
}
