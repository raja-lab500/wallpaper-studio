package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FavouritesTest {

    private fun spec(seed: Long) = WallpaperSpec(WallpaperStyle.WAVES, listOf(ColorMath.BLACK, ColorMath.WHITE), seed)

    private val a = spec(1L)
    private val b = spec(2L)
    private val c = spec(3L)

    @Test
    fun roundTripKeepsOrder() {
        val list = listOf(c, a, b)
        assertEquals(list, FavouritesCodec.decode(FavouritesCodec.encode(list)))
    }

    @Test
    fun emptyListEncodesToEmptyText() {
        assertEquals("", FavouritesCodec.encode(emptyList()))
        assertTrue(FavouritesCodec.decode("").isEmpty())
    }

    @Test
    fun brokenAndBlankLinesAreSkipped() {
        val text = "bogus line\n\n${a.encode()}\n   \nnot|valid|text\n"
        assertEquals(listOf(a), FavouritesCodec.decode(text))
    }

    @Test
    fun duplicatesAreRemovedOnDecode() {
        val text = "${a.encode()}\n${a.encode()}\n${b.encode()}"
        assertEquals(listOf(a, b), FavouritesCodec.decode(text))
    }

    @Test
    fun duplicatesAreRemovedOnEncode() {
        val text = FavouritesCodec.encode(listOf(a, a, b))
        assertEquals(listOf(a, b), FavouritesCodec.decode(text))
    }

    @Test
    fun toggleAddsToFront() {
        assertEquals(listOf(b, a), FavouritesCodec.toggle(listOf(a), b))
    }

    @Test
    fun toggleRemovesWhenPresent() {
        assertEquals(listOf(b), FavouritesCodec.toggle(listOf(a, b), a))
    }

    @Test
    fun toggleTwiceReturnsOriginal() {
        val start = listOf(a, b)
        assertEquals(start, FavouritesCodec.toggle(FavouritesCodec.toggle(start, c), c))
    }

    @Test
    fun capIsTwoHundredOnEncode() {
        assertEquals(200, FavouritesCodec.MAX_ITEMS)
        val many = (0L until 250L).map { spec(it) }
        assertEquals(200, FavouritesCodec.decode(FavouritesCodec.encode(many)).size)
    }

    @Test
    fun capIsTwoHundredOnToggle() {
        val full = (0L until 200L).map { spec(it) }
        val added = FavouritesCodec.toggle(full, spec(9999L))
        assertEquals(200, added.size)
        assertEquals(spec(9999L), added.first())
    }

    @Test
    fun windowsLineEndingsAreHandled() {
        val text = "${a.encode()}\r\n${b.encode()}\r\n"
        assertEquals(listOf(a, b), FavouritesCodec.decode(text))
    }
}
