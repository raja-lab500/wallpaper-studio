package com.arpit.wallpaperstudio.core

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineFeedTest {

    private fun photo(id: Long) = OnlinePhoto(
        id, "P$id", "https://www.pexels.com/photo/$id/",
        "https://images.pexels.com/photos/$id/large.jpg", "https://images.pexels.com/photos/$id/portrait.jpg",
    )

    private fun pageOf(vararg ids: Long, hasNext: Boolean) =
        PexelsPage(ids.map { photo(it) }, hasNext, null)

    /** Replies with queued outcomes in order and records the requests. */
    private class FakeApi(private val replies: MutableList<PexelsOutcome>) : PexelsApi {
        val calls = mutableListOf<Pair<String?, Int>>()
        override suspend fun photos(query: String?, page: Int): PexelsOutcome {
            calls += query to page
            return replies.removeAt(0)
        }
    }

    @Test
    fun firstPageReplacesEmptyGridAndKeepsMore() {
        val state = FeedReducer.pageLoaded(FeedReducer.start(null), 1, pageOf(1, 2, hasNext = true))
        assertEquals(listOf(1L, 2L), state.photos.map { it.pexelsId })
        assertEquals(1, state.lastPage)
        assertTrue(state.hasMore)
        assertFalse(state.loading)
    }

    @Test
    fun nextPageAppendsWithoutDuplicates() {
        val first = FeedReducer.pageLoaded(FeedReducer.start(null), 1, pageOf(1, 2, hasNext = true))
        val second = FeedReducer.pageLoaded(first, 2, pageOf(2, 3, hasNext = true))
        assertEquals(listOf(1L, 2L, 3L), second.photos.map { it.pexelsId })
        assertEquals(2, second.lastPage)
    }

    @Test
    fun emptyPageEndsPaginationEvenIfServerSaidMore() {
        val first = FeedReducer.pageLoaded(FeedReducer.start(null), 1, pageOf(1, hasNext = true))
        val end = FeedReducer.pageLoaded(first, 2, pageOf(hasNext = true))
        assertFalse(end.hasMore)
        assertFalse(FeedReducer.canLoadMore(end))
    }

    @Test
    fun failedLoadMoreKeepsPhotosShown() {
        val first = FeedReducer.pageLoaded(FeedReducer.start(null), 1, pageOf(1, 2, hasNext = true))
        val failed = FeedReducer.failed(FeedReducer.requested(first), PexelsError.RateLimited)
        assertEquals(2, failed.photos.size)
        assertEquals(PexelsError.RateLimited, failed.error)
        assertFalse(failed.loading)
    }

    @Test
    fun cannotLoadMoreWhileLoading() {
        assertFalse(FeedReducer.canLoadMore(FeedReducer.start("sea")))
    }

    @Test
    fun emptySearchResultIsFlaggedAsEmpty() {
        val state = FeedReducer.pageLoaded(FeedReducer.start("zzzz"), 1, pageOf(hasNext = false))
        assertTrue(state.isEmptyResult)
    }

    @Test
    fun restartLoadsFirstPageOfCategory() = runBlocking {
        val api = FakeApi(mutableListOf(PexelsOutcome.Ok(pageOf(10, hasNext = true))))
        var last = FeedState()
        val controller = FeedController(api) { last = it }
        controller.restart(OnlineCategory.NATURE.query)
        assertEquals(listOf("nature" to 1), api.calls)
        assertEquals(listOf(10L), last.photos.map { it.pexelsId })
        assertEquals(1, last.lastPage)
    }

    @Test
    fun loadMoreRequestsNextPageOfSameQuery() = runBlocking {
        val api = FakeApi(
            mutableListOf(
                PexelsOutcome.Ok(pageOf(1, hasNext = true)),
                PexelsOutcome.Ok(pageOf(2, hasNext = false)),
            ),
        )
        var last = FeedState()
        val controller = FeedController(api) { last = it }
        controller.restart("sea")
        controller.loadMore()
        assertEquals(listOf("sea" to 1, "sea" to 2), api.calls)
        assertEquals(listOf(1L, 2L), last.photos.map { it.pexelsId })
        assertFalse(last.hasMore)
    }

    @Test
    fun errorFromServerIsShownAndGridKept() = runBlocking {
        val api = FakeApi(mutableListOf(PexelsOutcome.Failed(PexelsError.InvalidKey)))
        var last = FeedState()
        FeedController(api) { last = it }.restart(null)
        assertEquals(PexelsError.InvalidKey, last.error)
        assertTrue(last.photos.isEmpty())
    }

    @Test
    fun staleAnswerForOldSearchIsDropped() = runBlocking {
        // A new search starts before the first one answers. The old answer must not land.
        lateinit var controller: FeedController
        var last = FeedState()
        val api = object : PexelsApi {
            var count = 0
            override suspend fun photos(query: String?, page: Int): PexelsOutcome {
                count++
                if (count == 1) {
                    controller.restart("new")
                }
                return PexelsOutcome.Ok(pageOf(if (query == "old") 100 else 200, hasNext = false))
            }
        }
        controller = FeedController(api) { last = it }
        controller.restart("old")
        assertEquals(listOf(200L), last.photos.map { it.pexelsId })
    }

    @Test
    fun resetClearsTheGrid() {
        val controller = FeedController(object : PexelsApi {
            override suspend fun photos(query: String?, page: Int) = PexelsOutcome.Failed(PexelsError.NoKey)
        }) {}
        controller.reset()
        assertEquals(FeedState(), controller.current())
        assertNull(controller.current().error)
    }

    @Test
    fun categoryQueriesAreLowercaseAndUnique() {
        val queries = OnlineCategory.values().map { it.query }
        assertEquals(8, queries.toSet().size)
        assertEquals("architecture", OnlineCategory.ARCHITECTURE.query)
    }
}
