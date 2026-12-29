package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PexelsParserTest {

    private fun photoJson(id: Long, photographer: String? = "Ana Ruiz", withSrc: Boolean = true): String {
        val name = photographer?.let { "\"photographer\": \"$it\"," } ?: ""
        val src = if (withSrc) {
            """"src": {
                "original": "https://images.pexels.com/photos/$id/original.jpg",
                "large2x": "https://images.pexels.com/photos/$id/large2x.jpg",
                "large": "https://images.pexels.com/photos/$id/large.jpg",
                "portrait": "https://images.pexels.com/photos/$id/portrait.jpg",
                "medium": "https://images.pexels.com/photos/$id/medium.jpg",
                "tiny": "https://images.pexels.com/photos/$id/tiny.jpg"
            }"""
        } else {
            """"src": {}"""
        }
        return """{"id": $id, $name "url": "https://www.pexels.com/photo/$id/", $src}"""
    }

    private fun page(vararg photos: String, next: String = "", total: Int = 100, perPage: Int = 30): String {
        val nextPart = if (next.isEmpty()) "" else "\"next_page\": \"$next\","
        return """{"page": 1, "per_page": $perPage, "total_results": $total, $nextPart "photos": [${photos.joinToString(",")}]}"""
    }

    @Test
    fun parsesOnePhotoWithAllFields() {
        val result = PexelsParser.parsePage(page(photoJson(42)))!!
        assertEquals(1, result.photos.size)
        val photo = result.photos[0]
        assertEquals(42L, photo.pexelsId)
        assertEquals("Ana Ruiz", photo.photographer)
        assertEquals("https://www.pexels.com/photo/42/", photo.photoUrl)
        assertEquals("https://images.pexels.com/photos/42/original.jpg", photo.largeUrl)
        assertEquals("https://images.pexels.com/photos/42/portrait.jpg", photo.thumbUrl)
    }

    @Test
    fun emptyPhotoListGivesNoPhotosAndNoNextPage() {
        val result = PexelsParser.parsePage(page(total = 0))!!
        assertTrue(result.photos.isEmpty())
        assertFalse(result.hasNext)
        assertEquals(0, result.totalResults)
    }

    @Test
    fun missingPhotographerUsesPlaceholderName() {
        val photo = PexelsParser.parsePage(page(photoJson(7, photographer = null)))!!.photos.single()
        assertEquals(PexelsHosts.UNKNOWN_PHOTOGRAPHER, photo.photographer)
    }

    @Test
    fun photoWithoutSourcesIsSkippedButOthersKept() {
        val result = PexelsParser.parsePage(page(photoJson(1, withSrc = false), photoJson(2)))!!
        assertEquals(listOf(2L), result.photos.map { it.pexelsId })
    }

    @Test
    fun photoWithPictureFromOtherHostIsSkipped() {
        val evil = """{"id": 9, "url": "https://www.pexels.com/photo/9/", "photographer": "X",
            "src": {"original": "https://evil.example.com/a.jpg", "large": "http://images.pexels.com/x.jpg"}}"""
        assertTrue(PexelsParser.parsePage(page(evil))!!.photos.isEmpty())
    }

    @Test
    fun photoWithoutIdIsSkipped() {
        val noId = """{"url": "https://www.pexels.com/photo/0/", "src": {"large": "https://images.pexels.com/a.jpg"}}"""
        assertTrue(PexelsParser.parsePage(page(noId))!!.photos.isEmpty())
    }

    @Test
    fun brokenJsonGivesNull() {
        assertNull(PexelsParser.parsePage("{not json"))
    }

    @Test
    fun jsonWithoutPhotosArrayGivesNull() {
        assertNull(PexelsParser.parsePage("""{"error": "nope"}"""))
    }

    @Test
    fun nextPageLinkMeansMorePages() {
        val result = PexelsParser.parsePage(page(photoJson(1), next = "https://api.pexels.com/v1/curated?page=2"))!!
        assertTrue(result.hasNext)
    }

    @Test
    fun totalResultsDecidesMoreWhenNoNextLink() {
        assertTrue(PexelsParser.parsePage(page(photoJson(1), total = 100, perPage = 30), requestedPage = 1)!!.hasNext)
        assertFalse(PexelsParser.parsePage(page(photoJson(1), total = 30, perPage = 30), requestedPage = 1)!!.hasNext)
    }

    @Test
    fun noPhotosMeansNoNextPageEvenWithLink() {
        val result = PexelsParser.parsePage(page(next = "https://api.pexels.com/v1/x"))!!
        assertFalse(result.hasNext)
    }
}
