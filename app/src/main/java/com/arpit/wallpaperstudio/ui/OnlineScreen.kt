@file:OptIn(ExperimentalMaterial3Api::class)

package com.arpit.wallpaperstudio.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import com.arpit.wallpaperstudio.core.OnlineCategory
import com.arpit.wallpaperstudio.core.OnlinePhoto
import com.arpit.wallpaperstudio.io.OnlineImages

private val CellShape = RoundedCornerShape(14.dp)

/** How far down a drag must go before the grid retries. */
private const val PULL_TO_RETRY_PX = 120f

private class PullState {
    var total = 0f
}

@Composable
fun OnlineScreen(
    holder: OnlineFeedHolder,
    onOpen: (OnlinePhoto) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val feed = holder.state
    var text by rememberSaveable { mutableStateOf("") }
    val gridState = rememberLazyGridState()
    val pull = remember { PullState() }

    // First load, once a key is saved. Also runs when the tab is opened again after a key change.
    LaunchedEffect(holder.keyPresent) {
        if (holder.keyPresent && feed.lastPage == 0 && !feed.loading && feed.error == null) {
            holder.restart()
        }
    }

    // Near the end of the grid, fetch the next page.
    val nearEnd by remember {
        derivedStateOf {
            val last = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            feed.photos.isNotEmpty() && last >= gridState.layoutInfo.totalItemsCount - 6
        }
    }
    LaunchedEffect(nearEnd) {
        if (nearEnd) holder.loadMore()
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Text(
            "Online",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        PexelsCredit(Modifier.padding(bottom = 8.dp))

        if (!holder.keyPresent) {
            NoKeyCard(onOpenSettings = onOpenSettings)
            return@Column
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            label = { Text("Search photos") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { holder.search(text) }),
            modifier = Modifier.fillMaxWidth(),
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(OnlineCategory.values().toList()) { category ->
                FilterChip(
                    selected = holder.query == category.query,
                    onClick = {
                        text = category.label
                        holder.search(category.query)
                    },
                    label = { Text(category.label) },
                )
            }
        }

        if (feed.photos.isEmpty()) {
            // No grid to scroll here, so pulling down retries.
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { pull.total = 0f },
                            onDragEnd = {
                                if (pull.total > PULL_TO_RETRY_PX) holder.restart()
                                pull.total = 0f
                            },
                            onDragCancel = { pull.total = 0f },
                        ) { change, dragAmount ->
                            change.consume()
                            pull.total += dragAmount
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                val error = feed.error
                when {
                    feed.loading -> CircularProgressIndicator()
                    error != null -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text(error.message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                        Button(onClick = { holder.restart() }) { Text("Try again") }
                        Text(
                            "You can also pull down to retry.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                        )
                    }
                    feed.isEmptyResult -> Text(
                        "No photos found for this search. Try another word, or pull down to refresh.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp),
                    )
                    else -> CircularProgressIndicator()
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(feed.photos, key = { it.pexelsId }) { photo ->
                    OnlineThumb(photo = photo, onClick = { onOpen(photo) })
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val error = feed.error
                        when {
                            feed.loading -> CircularProgressIndicator(Modifier.size(24.dp))
                            error != null -> {
                                Text(error.message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                                OutlinedButton(onClick = { holder.loadMore() }) { Text("Try again") }
                            }
                            feed.hasMore -> TextButton(onClick = { holder.loadMore() }) { Text("Load more") }
                            else -> Text("That's all for this search.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoKeyCard(onOpenSettings: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Add your free Pexels key to browse photos", style = MaterialTheme.typography.titleMedium)
            Text(
                "Get a free key at pexels.com/api, then paste it in Settings. The key stays on this phone.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = onOpenSettings) { Text("Open Settings") }
        }
    }
}

/** One portrait photo in a grid. Shows a spinner while loading and a short note if it fails. */
@Composable
internal fun OnlineThumb(photo: OnlinePhoto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val result by produceState<Pair<Boolean, Bitmap?>>(initialValue = false to null, photo.thumbUrl) {
        value = true to OnlineImages.thumbnail(photo.thumbUrl)
    }
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(2f / 3f)
            .clip(CellShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val image = result.second
        when {
            image != null -> Image(
                bitmap = image.asImageBitmap(),
                contentDescription = "Photo by ${photo.photographer}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            result.first -> Text("Could not load", style = MaterialTheme.typography.bodySmall)
            else -> CircularProgressIndicator(Modifier.size(24.dp))
        }
    }
}
