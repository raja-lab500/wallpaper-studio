package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineFavouritesTest {

    private val photo = OnlinePhoto(
        pexelsId = 555L,
        photographer = "Li Wei | Studio, \"North\"",
        photoUrl = "https://www.pexels.com/photo/555/",
        largeUrl = "https://images.pexels.com/photos/555/large.jpg",
        thumbUrl = "https://images.pexels.com/photos/555/portrait.jpg",
    )

    private val recipe = WallpaperSpec(WallpaperStyle.WAVES, listOf(0xFF102030.toInt(), 0xFFAABBCC.toInt()), 99L)

    @Test
    fun onlinePhotoRoundTripsIncludingAwkwardNames() {
        val line = OnlinePhotoCodec.encode(photo)
        assertEquals(photo, OnlinePhotoCodec.decode(line))
    }

    @Test
    fun encodedLineHasNoLineBreaksOrExtraSeparators() {
        val line = OnlinePhotoCodec.encode(photo)
        assertEquals(1, line.lines().size)
        assertEquals(6, line.split('|').size)
    }

    @Test
    fun onlinePhotoWithOutsideImageHostIsRejected() {
        val bad = photo.copy(largeUrl = "https://evil.example.com/a.jpg")
        assertNull(OnlinePhotoCodec.decode(OnlinePhotoCodec.encode(bad)))
    }

    @Test
    fun brokenOnlineLineGivesNull() {
        assertNull(OnlinePhotoCodec.decode("pexels|abc|x|y|z|w"))
        assertNull(OnlinePhotoCodec.decode("pexels|1|only-two"))
        assertNull(OnlinePhotoCodec.decode("pexels|1|%ZZ|a|b|c"))
    }

    @Test
    fun oldRecipeLinesStillLoadAsRecipes() {
        val oldLine = recipe.encode()
        val decoded = FavouriteEntries.decode(oldLine)
        assertEquals(listOf<FavouriteEntry>(FavouriteEntry.Recipe(recipe)), decoded)
    }

    @Test
    fun oldFormatListIsReadUnchanged() {
        val oldText = listOf(recipe, recipe.copy(seed = 1L)).joinToString("\n") { it.encode() }
        val decoded = FavouriteEntries.decode(oldText)
        assertEquals(2, decoded.size)
        assertTrue(decoded.all { it is FavouriteEntry.Recipe })
    }

    @Test
    fun mixedListRoundTrips() {
        val items = listOf<FavouriteEntry>(FavouriteEntry.Online(photo), FavouriteEntry.Recipe(recipe))
        assertEquals(items, FavouriteEntries.decode(FavouriteEntries.encode(items)))
    }

    @Test
    fun brokenAndBlankLinesAreSkipped() {
        val text = "\n  \ngarbage line\npexels|bad\n" + FavouriteEntries.encode(listOf(FavouriteEntry.Online(photo)))
        assertEquals(listOf<FavouriteEntry>(FavouriteEntry.Online(photo)), FavouriteEntries.decode(text))
    }

    @Test
    fun duplicatesAreRemovedOnDecode() {
        val line = FavouriteEntry.Online(photo).encode()
        assertEquals(1, FavouriteEntries.decode("$line\n$line").size)
    }

    @Test
    fun togglingOnlinePhotoAddsThenRemoves() {
        val entry = FavouriteEntry.Online(photo)
        val added = FavouriteEntries.toggle(emptyList(), entry)
        assertEquals(listOf(entry), added)
        assertEquals(emptyList<FavouriteEntry>(), FavouriteEntries.toggle(added, entry))
    }
}
