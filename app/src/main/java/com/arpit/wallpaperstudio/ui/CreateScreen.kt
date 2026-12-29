@file:OptIn(ExperimentalMaterial3Api::class)

package com.arpit.wallpaperstudio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arpit.wallpaperstudio.core.ColorMath
import com.arpit.wallpaperstudio.core.Catalog
import com.arpit.wallpaperstudio.core.WallpaperSpec
import com.arpit.wallpaperstudio.core.WallpaperStyle

@Composable
fun CreateScreen(
    draft: WallpaperSpec,
    onDraftChange: (WallpaperSpec) -> Unit,
    onPreview: (WallpaperSpec) -> Unit,
) {
    var slotIndex by rememberSaveable { mutableStateOf(0) }
    val slot = slotIndex.coerceIn(0, draft.colors.lastIndex)
    val styles = remember { WallpaperStyle.values().toList() }

    fun setColours(colors: List<Int>, style: WallpaperStyle = draft.style, seed: Long = draft.seed) {
        onDraftChange(WallpaperSpec(style, colors, seed))
    }

    fun setSlot(value: Int) {
        setColours(draft.colors.toMutableList().also { it[slot] = value })
    }

    val worstContrast = draft.colors.minOf { ColorMath.contrastRatio(it, ColorMath.bestTextColour(it)) }
    val textIsWhite = ColorMath.bestTextColour(draft.colors[0]) == ColorMath.WHITE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Create", style = MaterialTheme.typography.headlineMedium)

        Box(
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            SpecThumbnail(
                spec = draft,
                debounceMs = 120L,
                modifier = Modifier
                    .width(200.dp)
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(16.dp)),
            )
        }

        Text("Style", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            styles.forEach { style ->
                FilterChip(
                    selected = draft.style == style,
                    onClick = { setColours(draft.colors, style = style) },
                    label = { Text(style.label) },
                )
            }
        }

        Text("Colours", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            draft.colors.forEachIndexed { i, c ->
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .border(
                            width = if (i == slot) 3.dp else 1.dp,
                            color = if (i == slot) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape,
                        )
                        .clickable { slotIndex = i },
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (draft.colors.size < WallpaperSpec.MAX_COLORS) {
                TextButton(onClick = {
                    setColours(draft.colors + ColorMath.rotateHue(draft.colors.last(), 120f))
                }) { Text("Add a third colour") }
            } else {
                TextButton(onClick = {
                    setColours(draft.colors.dropLast(1))
                    slotIndex = 0
                }) { Text("Use two colours") }
            }
        }

        Text("Hue", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = ColorMath.hueOf(draft.colors[slot]),
            onValueChange = { hue -> setSlot(ColorMath.setHue(draft.colors[slot], hue)) },
            valueRange = 0f..360f,
        )

        Text("Swatches", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Catalog.swatches.forEach { swatch ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(swatch))
                        .clickable { setSlot(swatch) },
                )
            }
        }

        Text("Preset palettes", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Catalog.palettes.forEach { palette ->
                Column(
                    modifier = Modifier.clickable {
                        setColours(palette.colors)
                        slotIndex = 0
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 96.dp, height = 40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.horizontalGradient(palette.colors.map { Color(it) })),
                    )
                    Text(palette.name, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Text(
            "Text on this wallpaper: ${if (textIsWhite) "white" else "black"} " +
                "is easiest to read (at least %.1f to 1 contrast).".format(worstContrast),
            style = MaterialTheme.typography.bodyMedium,
        )

        if (draft.style.usesSeed) {
            OutlinedButton(
                onClick = { onDraftChange(draft.shuffled()) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Text("  Shuffle")
            }
        }

        Button(onClick = { onPreview(draft) }, modifier = Modifier.fillMaxWidth()) {
            Text("Open full preview")
        }
    }
}
