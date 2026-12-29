@file:OptIn(ExperimentalMaterial3Api::class)

package com.arpit.wallpaperstudio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arpit.wallpaperstudio.core.Catalog
import com.arpit.wallpaperstudio.core.FavouriteEntry
import com.arpit.wallpaperstudio.core.OnlinePhoto
import com.arpit.wallpaperstudio.core.WallpaperSpec

/** Recipe wallpapers and saved Pexels photos, in one grid. */
@Composable
fun FavouritesScreen(
    favourites: List<FavouriteEntry>,
    onOpenRecipe: (WallpaperSpec) -> Unit,
    onOpenOnline: (OnlinePhoto) -> Unit,
    onRemove: (FavouriteEntry) -> Unit,
) {
    if (favourites.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "No favourites yet",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Tap the heart on a wallpaper or a Pexels photo to keep it here.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "Favourites",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            items(favourites, key = { it.encode() }) { entry ->
                when (entry) {
                    is FavouriteEntry.Recipe -> Column {
                        WallpaperCard(
                            spec = entry.spec,
                            label = Catalog.nameFor(entry.spec) ?: entry.spec.style.label,
                            onClick = { onOpenRecipe(entry.spec) },
                        )
                        TextButton(onClick = { onRemove(entry) }) { Text("Remove") }
                    }
                    is FavouriteEntry.Online -> Column {
                        OnlineThumb(photo = entry.photo, onClick = { onOpenOnline(entry.photo) })
                        Text(
                            "Photo by ${entry.photo.photographer}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        )
                        TextButton(onClick = { onRemove(entry) }) { Text("Remove") }
                    }
                }
            }
        }
    }
}
