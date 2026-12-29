package com.arpit.wallpaperstudio.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arpit.wallpaperstudio.core.FeedController
import com.arpit.wallpaperstudio.core.FeedReducer
import com.arpit.wallpaperstudio.core.FeedState
import com.arpit.wallpaperstudio.core.PexelsUrls
import com.arpit.wallpaperstudio.net.Connectivity
import com.arpit.wallpaperstudio.net.PexelsHttpApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Keeps the Online grid alive while the member moves between tabs.
 * Owned by AppRoot, so it is not rebuilt when a tab is left and come back to.
 */
class OnlineFeedHolder(
    private val scope: CoroutineScope,
    private val appContext: Context,
) {
    var state by mutableStateOf(FeedState())
        private set

    /** True when a key is saved, so the grid can load. */
    var keyPresent by mutableStateOf(false)
        private set

    /** The normalised search text, or null for the curated list. */
    var query by mutableStateOf<String?>(null)
        private set

    private var key: String? = null
    private var controller: FeedController? = null
    private var job: Job? = null

    /** Called when the key is saved, changed or removed. Clears the grid when the key changes. */
    fun useKey(newKey: String?) {
        if (newKey == key) return
        job?.cancel()
        job = null
        key = newKey
        keyPresent = newKey != null
        controller = newKey?.let { k ->
            FeedController(PexelsHttpApi(k) { Connectivity.isOnline(appContext) }) { state = it }
        }
        state = FeedState()
    }

    fun search(raw: String?) {
        query = PexelsUrls.normaliseQuery(raw)
        restart()
    }

    /** Loads the first page again for the current search. Also used for Try again. */
    fun restart() {
        val c = controller ?: return
        job?.cancel()
        val q = query
        job = scope.launch { c.restart(q) }
    }

    fun loadMore() {
        val c = controller ?: return
        if (job?.isActive == true || !FeedReducer.canLoadMore(state)) return
        job = scope.launch { c.loadMore() }
    }
}
