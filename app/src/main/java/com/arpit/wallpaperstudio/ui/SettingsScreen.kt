@file:OptIn(ExperimentalMaterial3Api::class)

package com.arpit.wallpaperstudio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.arpit.wallpaperstudio.data.ApiKeyStore

@Composable
fun SettingsScreen(
    apiKeyStore: ApiKeyStore,
    onKeyChanged: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        PexelsKeyCard(apiKeyStore = apiKeyStore, onKeyChanged = onKeyChanged)

        SettingsCard(
            title = "About",
            lines = listOf(
                "Wallpaper Studio",
                "Version 1.1.0 (2)",
                "Recipe wallpapers are drawn on your phone and work fully offline.",
                "Online photos need internet access. The app uses it only to load Pexels photos, from api.pexels.com and images.pexels.com.",
            ),
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Photos", style = MaterialTheme.typography.titleMedium)
                PexelsCredit()
            }
        }
        SettingsCard(
            title = "Theme",
            lines = listOf(
                "The app always uses its dark look, whatever your phone's light or dark setting is.",
            ),
        )
        SettingsCard(
            title = "Saving",
            lines = listOf(
                "Saved pictures go to Pictures/WallpaperStudio in your Gallery.",
                "On Android 8 and 9 the app asks for storage permission the first time you save.",
            ),
        )
    }
}

@Composable
private fun PexelsKeyCard(apiKeyStore: ApiKeyStore, onKeyChanged: () -> Unit) {
    var hasKey by remember { mutableStateOf(apiKeyStore.hasKey()) }
    // The typed key is kept in memory only, never in saved instance state. It is hidden unless the member asks.
    var input by remember { mutableStateOf("") }
    var showKey by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Pexels API key", style = MaterialTheme.typography.titleMedium)
            Text(
                "Paste your own free Pexels key to browse online photos. Get a free key at pexels.com/api",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                if (hasKey) "A key is saved on this phone." else "No key saved yet.",
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                label = { Text("Paste key here") },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (apiKeyStore.save(input)) {
                            input = ""
                            hasKey = true
                            message = "Key saved."
                            onKeyChanged()
                        } else {
                            message = "That does not look like a Pexels key. Check it and try again."
                        }
                    },
                    enabled = input.isNotBlank(),
                ) { Text("Save") }
                OutlinedButton(onClick = { showKey = !showKey }) {
                    Text(if (showKey) "Hide" else "Show")
                }
                OutlinedButton(
                    onClick = {
                        apiKeyStore.clear()
                        input = ""
                        hasKey = false
                        message = "Key removed from this phone."
                        onKeyChanged()
                    },
                    enabled = hasKey,
                ) { Text("Clear") }
            }
            message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
private fun SettingsCard(title: String, lines: List<String>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
