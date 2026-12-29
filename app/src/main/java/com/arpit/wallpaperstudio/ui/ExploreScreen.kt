@file:OptIn(ExperimentalMaterial3Api::class)

package com.arpit.wallpaperstudio.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arpit.wallpaperstudio.core.Catalog
import com.arpit.wallpaperstudio.core.Category
import com.arpit.wallpaperstudio.core.WallpaperSpec

@Composable
fun ExploreScreen(onOpen: (WallpaperSpec) -> Unit) {
    var categoryName by rememberSaveable { mutableStateOf(Category.ALL.name) }
    val category = Category.valueOf(categoryName)
    val wallpapers = remember(category) { Catalog.gradientsFor(category) }
    val starters = remember { Catalog.patternStarters() }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text("Explore", style = MaterialTheme.typography.headlineMedium)
                Text("Tap a wallpaper to preview it.", style = MaterialTheme.typography.bodyMedium)
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text(
                    "Patterns",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    starters.forEach { spec ->
                        WallpaperCard(
                            spec = spec,
                            label = spec.style.label,
                            onClick = { onOpen(spec) },
                            modifier = Modifier.width(120.dp),
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Category.values().forEach { c ->
                    FilterChip(
                        selected = c == category,
                        onClick = { categoryName = c.name },
                        label = { Text(c.label) },
                    )
                }
            }
        }

        items(wallpapers, key = { it.name }) { builtIn ->
            WallpaperCard(
                spec = builtIn.spec,
                label = builtIn.name,
                onClick = { onOpen(builtIn.spec) },
            )
        }
    }
}
