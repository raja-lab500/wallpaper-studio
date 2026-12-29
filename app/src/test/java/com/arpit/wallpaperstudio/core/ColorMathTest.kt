package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ColorMathTest {

    private val red = 0xFFFF0000.toInt()
    private val green = 0xFF00FF00.toInt()
    private val blue = 0xFF0000FF.toInt()
    private val yellow = 0xFFFFFF00.toInt()
    private val navy = 0xFF0B1020.toInt()

    @Test
    fun hsvPrimaries() {
        assertEquals(red, ColorMath.hsvToArgb(0f, 1f, 1f))
        assertEquals(green, ColorMath.hsvToArgb(120f, 1f, 1f))
        assertEquals(blue, ColorMath.hsvToArgb(240f, 1f, 1f))
    }

    @Test
    fun negativeHueWrapsToBlue() {
        assertEquals(blue, ColorMath.hsvToArgb(-120f, 1f, 1f))
    }

    @Test
    fun argbToHsvOfRedIsHueZero() {
        val hsv = ColorMath.argbToHsv(red)
        assertEquals(0f, hsv[0], 0.5f)
        assertEquals(1f, hsv[1], 0.01f)
        assertEquals(1f, hsv[2], 0.01f)
    }

    @Test
    fun hsvRoundTripStaysWithinTolerance() {
        for (c in listOf(navy, yellow, 0xFF8AB4F8.toInt(), 0xFFA78BFA.toInt(), 0xFFF59E0B.toInt())) {
            val hsv = ColorMath.argbToHsv(c)
            val back = ColorMath.hsvToArgb(hsv[0], hsv[1], hsv[2])
            assertTrue("channel drift", abs(ColorMath.red(c) - ColorMath.red(back)) <= 1.5)
            assertTrue("channel drift", abs(ColorMath.green(c) - ColorMath.green(back)) <= 1.5)
            assertTrue("channel drift", abs(ColorMath.blue(c) - ColorMath.blue(back)) <= 1.5)
        }
    }

    @Test
    fun setHueKeepsAlpha() {
        val semi = 0x80FF0000.toInt()
        assertEquals(0x80, ColorMath.alpha(ColorMath.setHue(semi, 200f)))
    }

    @Test
    fun setHueOnGreyGivesVisibleColour() {
        val grey = 0xFF808080.toInt()
        val out = ColorMath.setHue(grey, 200f)
        assertTrue(ColorMath.argbToHsv(out)[1] > 0.6f)
        assertEquals(200f, ColorMath.hueOf(out), 1f)
    }

    @Test
    fun rotateHueByOneThirdTurnFromRedIsGreen() {
        val rotated = ColorMath.rotateHue(red, 120f)
        assertEquals(120f, ColorMath.hueOf(rotated), 1f)
    }

    @Test
    fun luminanceEndpoints() {
        assertEquals(1.0, ColorMath.luminance(ColorMath.WHITE), 1e-6)
        assertEquals(0.0, ColorMath.luminance(ColorMath.BLACK), 1e-6)
    }

    @Test
    fun contrastBlackOnWhiteIsTwentyOne() {
        assertEquals(21.0, ColorMath.contrastRatio(ColorMath.WHITE, ColorMath.BLACK), 0.01)
    }

    @Test
    fun contrastIsSymmetricAndSameColourIsOne() {
        assertEquals(
            ColorMath.contrastRatio(navy, yellow),
            ColorMath.contrastRatio(yellow, navy),
            1e-9,
        )
        assertEquals(1.0, ColorMath.contrastRatio(navy, navy), 1e-9)
    }

    @Test
    fun bestTextIsWhiteOnBlack() {
        assertEquals(ColorMath.WHITE, ColorMath.bestTextColour(ColorMath.BLACK))
    }

    @Test
    fun bestTextIsBlackOnWhite() {
        assertEquals(ColorMath.BLACK, ColorMath.bestTextColour(ColorMath.WHITE))
    }

    @Test
    fun bestTextIsBlackOnYellow() {
        assertEquals(ColorMath.BLACK, ColorMath.bestTextColour(yellow))
    }

    @Test
    fun mixEndpoints() {
        assertEquals(ColorMath.BLACK, ColorMath.mix(ColorMath.BLACK, ColorMath.WHITE, 0f))
        assertEquals(ColorMath.WHITE, ColorMath.mix(ColorMath.BLACK, ColorMath.WHITE, 1f))
    }

    @Test
    fun mixHalfOfBlackAndWhiteIsMidGrey() {
        val half = ColorMath.red(ColorMath.mix(ColorMath.BLACK, ColorMath.WHITE, 0.5f))
        assertTrue(half == 127 || half == 128)
    }

    @Test
    fun withAlphaClampsToByteRange() {
        assertEquals(255, ColorMath.alpha(ColorMath.withAlpha(ColorMath.WHITE, 300)))
        assertEquals(0, ColorMath.alpha(ColorMath.withAlpha(ColorMath.WHITE, -5)))
    }

    @Test
    fun argbChannelsAreReadBack() {
        val c = ColorMath.argb(0x12, 0x34, 0x56, 0x78)
        assertEquals(0x12, ColorMath.alpha(c))
        assertEquals(0x34, ColorMath.red(c))
        assertEquals(0x56, ColorMath.green(c))
        assertEquals(0x78, ColorMath.blue(c))
    }

    @Test
    fun toHexUsesEightUpperCaseDigits() {
        assertEquals("FF0B1020", ColorMath.toHex(navy))
        assertEquals("00000000", ColorMath.toHex(0))
        assertEquals("FFFFFFFF", ColorMath.toHex(ColorMath.WHITE))
    }

    @Test
    fun fromHexAcceptsSixAndEightDigits() {
        assertEquals(navy, ColorMath.fromHex("FF0B1020"))
        assertEquals(navy, ColorMath.fromHex("#FF0B1020"))
        assertEquals(navy, ColorMath.fromHex("0B1020"))
        assertEquals(0xFF0B1020.toInt(), ColorMath.fromHex("0b1020"))
    }

    @Test
    fun fromHexRejectsBadText() {
        assertNull(ColorMath.fromHex("ZZZZZZ"))
        assertNull(ColorMath.fromHex(""))
        assertNull(ColorMath.fromHex("12345"))
    }

    @Test
    fun hueOfBlueIsTwoForty() {
        assertEquals(240f, ColorMath.hueOf(blue), 0.5f)
    }

    @Test
    fun argbOfFullChannelsIsWhite() {
        assertTrue(ColorMath.argb(255, 255, 255, 255) == ColorMath.WHITE)
    }
}
