package com.arpit.wallpaperstudio.core

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Shortcut chips above the Online grid. The query is what gets searched. */
enum class OnlineCategory(val label: String) {
    NATURE("Nature"),
    ABSTRACT("Abstract"),
    DARK("Dark"),
    CITY("City"),
    SPACE("Space"),
    MINIMAL("Minimal"),
    ANIMALS("Animals"),
    ARCHITECTURE("Architecture");

    val query: String
        get() = label.lowercase()
}

/** What the Online grid shows. [query] null means the curated list. */
data class FeedState(
    val photos: List<OnlinePhoto> = emptyList(),
    val query: String? = null,
    /** The last page that was loaded successfully. 0 means nothing loaded yet. */
    val lastPage: Int = 0,
    val hasMore: Boolean = true,
    val loading: Boolean = false,
    val error: PexelsError? = null,
) {
    /** True when a search finished and found no photos. */
    val isEmptyResult: Boolean
        get() = lastPage > 0 && photos.isEmpty() && !loading && error == null
}

/** Pure state changes for the feed. No network and no UI here. */
object FeedReducer {

    fun start(query: String?): FeedState = FeedState(query = PexelsUrls.normaliseQuery(query), loading = true)

    fun canLoadMore(state: FeedState): Boolean = !state.loading && state.hasMore

    fun requested(state: FeedState): FeedState = state.copy(loading = true, error = null)

    /** Adds a page after the photos already shown. Photos seen before are not repeated. */
    fun pageLoaded(state: FeedState, page: Int, result: PexelsPage): FeedState {
        val seen = state.photos.mapTo(HashSet()) { it.pexelsId }
        val fresh = result.photos.filter { seen.add(it.pexelsId) }
        return state.copy(
            photos = state.photos + fresh,
            lastPage = page,
            // An empty page means the end, even if the server said there was more.
            hasMore = result.hasNext && result.photos.isNotEmpty(),
            loading = false,
            error = null,
        )
    }

    /** Keeps the photos already shown, so a failed "load more" does not wipe the grid. */
    fun failed(state: FeedState, error: PexelsError): FeedState =
        state.copy(loading = false, error = error)
}

/**
 * Drives the feed through [PexelsApi]. Every new search bumps a generation number,
 * so a slow answer for an old search is dropped instead of shown.
 */
class FeedController(
    private val api: PexelsApi,
    private val onState: (FeedState) -> Unit,
) {
    private var state = FeedState()
    private var generation = 0

    fun current(): FeedState = state

    /** Clears the grid, for example after the key is changed. */
    fun reset() {
        generation++
        publish(FeedState())
    }

    suspend fun restart(query: String?) {
        val gen = ++generation
        val started = FeedReducer.start(query)
        publish(started)
        fetch(gen, started.query, 1)
    }

    suspend fun loadMore() {
        val current = state
        if (!FeedReducer.canLoadMore(current)) return
        publish(FeedReducer.requested(current))
        fetch(generation, current.query, current.lastPage + 1)
    }

    private suspend fun fetch(gen: Int, query: String?, page: Int) {
        val outcome = api.photos(query, page)
        currentCoroutineContext().ensureActive()
        if (gen != generation) return
        publish(
            when (outcome) {
                is PexelsOutcome.Ok -> FeedReducer.pageLoaded(state, page, outcome.page)
                is PexelsOutcome.Failed -> FeedReducer.failed(state, outcome.error)
            },
        )
    }

    private fun publish(next: FeedState) {
        state = next
        onState(next)
    }
}
