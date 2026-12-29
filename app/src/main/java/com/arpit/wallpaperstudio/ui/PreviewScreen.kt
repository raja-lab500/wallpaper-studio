package com.arpit.wallpaperstudio.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arpit.wallpaperstudio.core.Catalog
import com.arpit.wallpaperstudio.core.WallpaperSpec
import com.arpit.wallpaperstudio.io.GallerySaver
import com.arpit.wallpaperstudio.io.WallpaperSetter
import com.arpit.wallpaperstudio.io.WallpaperTarget
import com.arpit.wallpaperstudio.render.WallpaperRenderer
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    spec: WallpaperSpec,
    isFavourite: Boolean,
    onBack: () -> Unit,
    onToggleFavourite: () -> Unit,
    onSpecChange: (WallpaperSpec) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var busy by remember { mutableStateOf(false) }

    val metrics = context.resources.displayMetrics
    val screenWidth = metrics.widthPixels
    val screenHeight = metrics.heightPixels

    // Full-size render at the real screen size, done off the main thread.
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = spec) {
        value = withContext(Dispatchers.Default) {
            WallpaperRenderer.render(spec, screenWidth, screenHeight)
        }
    }

    fun saveNow() {
        val current = bitmap ?: return
        busy = true
        scope.launch {
            val name = "wallpaper_${System.currentTimeMillis()}"
            val result = GallerySaver.save(context, current, name)
            busy = false
            snackbar.showSnackbar(
                if (result.isSuccess) "Saved to your Gallery in WallpaperStudio."
                else "Could not save the picture. Please try again.",
            )
        }
    }

    val storagePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            saveNow()
        } else {
            scope.launch { snackbar.showSnackbar("Storage permission is needed to save pictures on this Android version.") }
        }
    }

    fun setWallpaper(target: WallpaperTarget) {
        val current = bitmap ?: return
        if (!WallpaperSetter.isAllowed(context)) {
            scope.launch { snackbar.showSnackbar("Changing the wallpaper is not allowed on this phone.") }
            return
        }
        busy = true
        scope.launch {
            val result = WallpaperSetter.apply(context, current, target)
            busy = false
            snackbar.showSnackbar(
                if (result.isSuccess) "Wallpaper updated."
                else "Could not set the wallpaper. Please try again.",
            )
        }
    }

    Box(Modifier.fillMaxSize()) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            IconButton(onClick = onToggleFavourite) {
                Icon(
                    if (isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavourite) "Remove from favourites" else "Add to favourites",
                )
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    Catalog.nameFor(spec) ?: spec.style.label,
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(
                    onClick = { setWallpaper(WallpaperTarget.HOME) },
                    enabled = bitmap != null && !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Set as Home") }
                Button(
                    onClick = { setWallpaper(WallpaperTarget.LOCK) },
                    enabled = bitmap != null && !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Set as Lock") }
                Button(
                    onClick = { setWallpaper(WallpaperTarget.BOTH) },
                    enabled = bitmap != null && !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Set as Both") }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val needsPermission = GallerySaver.needsLegacyStoragePermission() &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                ) != PackageManager.PERMISSION_GRANTED
                            if (needsPermission) {
                                storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            } else {
                                saveNow()
                            }
                        },
                        enabled = bitmap != null && !busy,
                        modifier = Modifier.weight(1f),
                    ) { Text("Save to Gallery") }
                    if (spec.style.usesSeed) {
                        OutlinedButton(
                            onClick = { onSpecChange(spec.shuffled()) },
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Text("  Shuffle")
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding(),
        ) { data -> Snackbar(snackbarData = data) }
    }
}
