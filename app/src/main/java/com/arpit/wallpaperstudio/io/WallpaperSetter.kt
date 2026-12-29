package com.arpit.wallpaperstudio.io

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class WallpaperTarget { HOME, LOCK, BOTH }

object WallpaperSetter {

    /** True when this phone supports wallpapers and the app is allowed to change them. */
    fun isAllowed(context: Context): Boolean {
        val wm = WallpaperManager.getInstance(context)
        return wm.isWallpaperSupported && wm.isSetWallpaperAllowed
    }

    /** Sets the bitmap off the main thread. Errors come back as a failed Result, never a crash. */
    suspend fun apply(context: Context, bitmap: Bitmap, target: WallpaperTarget): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val flags = when (target) {
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, flags)
                Unit
            }
        }
}
