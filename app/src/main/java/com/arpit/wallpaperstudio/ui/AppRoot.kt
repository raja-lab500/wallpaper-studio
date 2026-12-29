package com.arpit.wallpaperstudio.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.arpit.wallpaperstudio.core.Catalog
import com.arpit.wallpaperstudio.core.FavouriteEntry
import com.arpit.wallpaperstudio.core.OnlinePhoto
import com.arpit.wallpaperstudio.core.WallpaperSpec
import com.arpit.wallpaperstudio.data.ApiKeyStore
import com.arpit.wallpaperstudio.data.FavouritesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

enum class Tab(val label: String, val icon: ImageVector) {
    EXPLORE("Explore", Icons.Filled.Home),
    ONLINE("Online", Icons.Filled.Star),
    CREATE("Create", Icons.Filled.Add),
    FAVOURITES("Favourites", Icons.Filled.Favorite),
    SETTINGS("Settings", Icons.Filled.Settings),
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val store = remember { FavouritesStore(context) }
    val keyStore = remember { ApiKeyStore(context) }
    var favourites by remember { mutableStateOf(store.load()) }

    // Lives as long as the app screen, so the Online grid survives tab changes.
    val appScope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main) }
    DisposableEffect(Unit) { onDispose { appScope.cancel() } }
    val onlineFeed = remember {
        OnlineFeedHolder(appScope, context.applicationContext).also { it.useKey(keyStore.load()) }
    }

    var tabName by rememberSaveable { mutableStateOf(Tab.EXPLORE.name) }
    val tab = Tab.valueOf(tabName)
    var draftText by rememberSaveable { mutableStateOf(Catalog.defaultDraft().encode()) }
    var previewText by rememberSaveable { mutableStateOf<String?>(null) }
    var openPhoto by remember { mutableStateOf<OnlinePhoto?>(null) }

    val draft = remember(draftText) { WallpaperSpec.decode(draftText) ?: Catalog.defaultDraft() }
    val preview = previewText?.let { WallpaperSpec.decode(it) }

    // Back closes the full preview first, then an open online photo, then returns to Explore from other tabs.
    BackHandler(enabled = preview != null) { previewText = null }
    BackHandler(enabled = preview == null && openPhoto != null) { openPhoto = null }
    BackHandler(enabled = preview == null && openPhoto == null && tab != Tab.EXPLORE) {
        tabName = Tab.EXPLORE.name
    }

    val photo = openPhoto
    if (preview != null) {
        PreviewScreen(
            spec = preview,
            isFavourite = favourites.contains(FavouriteEntry.Recipe(preview)),
            onBack = { previewText = null },
            onToggleFavourite = { favourites = store.toggle(FavouriteEntry.Recipe(preview)) },
            onSpecChange = { previewText = it.encode() },
        )
    } else if (photo != null) {
        OnlineDetailScreen(
            photo = photo,
            isFavourite = favourites.contains(FavouriteEntry.Online(photo)),
            onBack = { openPhoto = null },
            onToggleFavourite = { favourites = store.toggle(FavouriteEntry.Online(photo)) },
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    Tab.values().forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tabName = t.name },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = { Text(t.label) },
                        )
                    }
                }
            },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                when (tab) {
                    Tab.EXPLORE -> ExploreScreen(onOpen = { previewText = it.encode() })
                    Tab.ONLINE -> OnlineScreen(
                        holder = onlineFeed,
                        onOpen = { openPhoto = it },
                        onOpenSettings = { tabName = Tab.SETTINGS.name },
                    )
                    Tab.CREATE -> CreateScreen(
                        draft = draft,
                        onDraftChange = { draftText = it.encode() },
                        onPreview = { previewText = it.encode() },
                    )
                    Tab.FAVOURITES -> FavouritesScreen(
                        favourites = favourites,
                        onOpenRecipe = { previewText = it.encode() },
                        onOpenOnline = { openPhoto = it },
                        onRemove = { favourites = store.remove(it) },
                    )
                    Tab.SETTINGS -> SettingsScreen(
                        apiKeyStore = keyStore,
                        onKeyChanged = { onlineFeed.useKey(keyStore.load()) },
                    )
                }
            }
        }
    }
}
