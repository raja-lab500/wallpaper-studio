package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PexelsUrlsTest {

    @Test
    fun curatedUrlHasPageAndPerPage() {
        assertEquals(
            "https://api.pexels.com/v1/curated?per_page=30&page=3",
            PexelsUrls.build(null, 3),
        )
    }

    @Test
    fun blankQueryMeansCurated() {
        assertEquals(PexelsUrls.build(null, 1), PexelsUrls.build("   ", 1))
    }

    @Test
    fun searchUrlIsPortraitAndEncoded() {
        assertEquals(
            "https://api.pexels.com/v1/search?query=blue%20sky&orientation=portrait&per_page=30&page=2",
            PexelsUrls.build("blue sky", 2),
        )
    }

    @Test
    fun specialCharactersCannotChangeThePath() {
        val url = PexelsUrls.build("a/b?c=d&e #f", 1)
        assertTrue(url.startsWith("https://api.pexels.com/v1/search?query=a%2Fb%3Fc%3Dd%26e%20%23f&"))
    }

    @Test
    fun queryIsTrimmedAndSpacesCollapsed() {
        assertEquals("forest green", PexelsUrls.normaliseQuery("  forest    green  "))
    }

    @Test
    fun overlongQueryIsCut() {
        val long = "x".repeat(500)
        assertEquals(100, PexelsUrls.normaliseQuery(long)!!.length)
    }

    @Test
    fun pageBelowOneIsRaisedToOne() {
        assertTrue(PexelsUrls.build(null, 0).endsWith("page=1"))
    }

    @Test
    fun perPageIsCapped() {
        assertTrue(PexelsUrls.build(null, 1, perPage = 500).contains("per_page=80"))
    }

    @Test
    fun blankNormalisesToNull() {
        assertNull(PexelsUrls.normaliseQuery(""))
    }
}
