package com.arpit.wallpaperstudio.ui

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arpit.wallpaperstudio.core.WallpaperSpec
import com.arpit.wallpaperstudio.render.WallpaperRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Small renders shown in grids. Cached so scrolling back is instant. */
object ThumbnailCache {
    const val WIDTH = 240
    const val HEIGHT = 400
    private val cache = LruCache<WallpaperSpec, Bitmap>(48)

    fun get(spec: WallpaperSpec): Bitmap {
        cache.get(spec)?.let { return it }
        val bitmap = WallpaperRenderer.render(spec, WIDTH, HEIGHT)
        cache.put(spec, bitmap)
        return bitmap
    }
}

/** A wallpaper thumbnail. Rendering happens off the main thread. */
@Composable
fun SpecThumbnail(spec: WallpaperSpec, modifier: Modifier = Modifier, debounceMs: Long = 0L) {
    val image by produceState<ImageBitmap?>(initialValue = null, key1 = spec) {
        if (debounceMs > 0) delay(debounceMs)
        value = withContext(Dispatchers.Default) { ThumbnailCache.get(spec).asImageBitmap() }
    }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        image?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

/** A thumbnail with its name underneath. Tapping it runs onClick. */
@Composable
fun WallpaperCard(spec: WallpaperSpec, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.clickable(onClick = onClick)) {
        SpecThumbnail(
            spec = spec,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
                .clip(RoundedCornerShape(14.dp)),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp, start = 2.dp),
        )
    }
}
