package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PexelsErrorsTest {

    @Test
    fun unauthorisedMeansInvalidKey() {
        assertEquals(PexelsError.InvalidKey, PexelsErrors.forHttpCode(401))
    }

    @Test
    fun forbiddenMeansInvalidKey() {
        assertEquals(PexelsError.InvalidKey, PexelsErrors.forHttpCode(403))
    }

    @Test
    fun tooManyRequestsMeansRateLimit() {
        assertEquals(PexelsError.RateLimited, PexelsErrors.forHttpCode(429))
    }

    @Test
    fun otherCodesKeepTheCode() {
        assertEquals(PexelsError.Server(500), PexelsErrors.forHttpCode(500))
        assertEquals(PexelsError.Server(404), PexelsErrors.forHttpCode(404))
    }

    @Test
    fun invalidKeyMessageIsFriendly() {
        assertEquals("API key invalid. Check the key in Settings.", PexelsError.InvalidKey.message)
    }

    @Test
    fun keyIsTrimmed() {
        assertEquals("abcdefghijklmnop1234", PexelsApiKey.normalise("  abcdefghijklmnop1234 \n"))
    }

    @Test
    fun tooShortKeyIsRejected() {
        assertNull(PexelsApiKey.normalise("short"))
    }

    @Test
    fun blankOrNullKeyIsRejected() {
        assertNull(PexelsApiKey.normalise(null))
        assertNull(PexelsApiKey.normalise("   "))
    }

    @Test
    fun keyWithInnerSpaceIsRejected() {
        assertNull(PexelsApiKey.normalise("abcdefgh ijklmnop1234"))
    }

    @Test
    fun keyWithControlCharacterIsRejected() {
        assertNull(PexelsApiKey.normalise("abcdefghijklmnop\u0007"))
    }

    @Test
    fun overlongKeyIsRejected() {
        assertNull(PexelsApiKey.normalise("a".repeat(PexelsApiKey.MAX_LENGTH + 1)))
    }
}
