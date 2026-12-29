package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperSpecTest {

    private val two = listOf(0xFF0B3D91.toInt(), 0xFF1C7ED6.toInt())
    private val three = listOf(0xFF0B3D91.toInt(), 0xFF1C7ED6.toInt(), 0xFFF59E0B.toInt())

    @Test
    fun encodesToKnownText() {
        val spec = WallpaperSpec(WallpaperStyle.MESH, two, 42L)
        assertEquals("mesh|2a|FF0B3D91,FF1C7ED6", spec.encode())
    }

    @Test
    fun roundTripsTwoColours() {
        val spec = WallpaperSpec(WallpaperStyle.WAVES, two, 7L)
        assertEquals(spec, WallpaperSpec.decode(spec.encode()))
    }

    @Test
    fun roundTripsThreeColours() {
        val spec = WallpaperSpec(WallpaperStyle.STARS, three, 123456789L)
        assertEquals(spec, WallpaperSpec.decode(spec.encode()))
    }

    @Test
    fun roundTripsNegativeSeedAsUnsignedHex() {
        val spec = WallpaperSpec(WallpaperStyle.GRADIENT, listOf(ColorMath.WHITE, ColorMath.BLACK), -1L)
        assertEquals("ffffffffffffffff", spec.encode().split("|")[1])
        assertEquals(spec, WallpaperSpec.decode(spec.encode()))
    }

    @Test
    fun roundTripsExtremeSeeds() {
        for (seed in listOf(Long.MIN_VALUE, Long.MAX_VALUE, 0L)) {
            val spec = WallpaperSpec(WallpaperStyle.BOKEH, two, seed)
            assertEquals(spec, WallpaperSpec.decode(spec.encode()))
        }
    }

    @Test
    fun encodeHasNoNewlines() {
        assertFalse(WallpaperSpec(WallpaperStyle.STRIPES, three, 9L).encode().contains('\n'))
    }

    @Test
    fun decodeTrimsSurroundingSpace() {
        val decoded = WallpaperSpec.decode("  mesh|2a|FF0B3D91,FF1C7ED6 \n")
        assertEquals(WallpaperSpec(WallpaperStyle.MESH, two, 42L), decoded)
    }

    @Test
    fun decodeAcceptsLowerCaseSeedAndColours() {
        val decoded = WallpaperSpec.decode("mesh|2A|ff0b3d91,ff1c7ed6")
        assertEquals(WallpaperSpec(WallpaperStyle.MESH, two, 42L), decoded)
    }

    @Test
    fun rejectsUnknownStyle() {
        assertNull(WallpaperSpec.decode("zigzag|2a|FF000000,FFFFFFFF"))
    }

    @Test
    fun rejectsOneColour() {
        assertNull(WallpaperSpec.decode("mesh|2a|FF000000"))
    }

    @Test
    fun rejectsFourColours() {
        assertNull(WallpaperSpec.decode("mesh|2a|FF000000,FF111111,FF222222,FF333333"))
    }

    @Test
    fun rejectsBadColourHex() {
        assertNull(WallpaperSpec.decode("mesh|2a|FF000000,GG000000"))
    }

    @Test
    fun rejectsBadSeed() {
        assertNull(WallpaperSpec.decode("mesh|zz|FF000000,FFFFFFFF"))
    }

    @Test
    fun rejectsMissingParts() {
        assertNull(WallpaperSpec.decode("mesh|2a"))
        assertNull(WallpaperSpec.decode("mesh"))
        assertNull(WallpaperSpec.decode(""))
    }

    @Test
    fun constructorRejectsOneColour() {
        assertThrows(IllegalArgumentException::class.java) {
            WallpaperSpec(WallpaperStyle.MESH, listOf(ColorMath.WHITE), 1L)
        }
    }

    @Test
    fun seedsAreDeterministic() {
        assertEquals(Seeds.next(42L), Seeds.next(42L))
        assertNotEquals(Seeds.next(1L), Seeds.next(2L))
    }

    @Test
    fun shuffledKeepsStyleAndColoursButChangesSeed() {
        val spec = WallpaperSpec(WallpaperStyle.GEOMETRIC, three, 5L)
        val shuffled = spec.shuffled()
        assertEquals(spec.style, shuffled.style)
        assertEquals(spec.colors, shuffled.colors)
        assertNotEquals(spec.seed, shuffled.seed)
    }

    @Test
    fun hundredShufflesAreAllDifferent() {
        var spec = WallpaperSpec(WallpaperStyle.MESH, two, 42L)
        val seeds = HashSet<Long>()
        repeat(100) {
            spec = spec.shuffled()
            seeds.add(spec.seed)
        }
        assertEquals(100, seeds.size)
    }

    @Test
    fun styleIdsRoundTrip() {
        for (style in WallpaperStyle.values()) {
            assertEquals(style, WallpaperStyle.fromId(style.id))
        }
        assertNull(WallpaperStyle.fromId("nope"))
    }

    @Test
    fun gradientDoesNotUseSeedButPatternsDo() {
        assertFalse(WallpaperStyle.GRADIENT.usesSeed)
        assertTrue(WallpaperStyle.MESH.usesSeed)
    }

    @Test
    fun patternListHasSixStylesAndNoGradient() {
        assertEquals(6, WallpaperStyle.PATTERNS.size)
        assertFalse(WallpaperStyle.PATTERNS.contains(WallpaperStyle.GRADIENT))
    }

    @Test
    fun threeColourEncodingHasTwoSeparators() {
        val parts = WallpaperSpec(WallpaperStyle.STARS, three, 1L).encode().split("|")
        assertEquals(3, parts.size)
        assertEquals(2, parts[2].count { it == ',' })
    }
}
