package com.arpit.wallpaperstudio.core

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure colour maths on ARGB ints (0xAARRGGBB). No android.graphics here,
 * so everything runs in plain JVM unit tests.
 */
object ColorMath {

    const val WHITE = -1          // 0xFFFFFFFF
    const val BLACK = -16777216   // 0xFF000000

    fun argb(a: Int, r: Int, g: Int, b: Int): Int =
        ((a and 0xFF) shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

    fun alpha(c: Int): Int = (c ushr 24) and 0xFF
    fun red(c: Int): Int = (c shr 16) and 0xFF
    fun green(c: Int): Int = (c shr 8) and 0xFF
    fun blue(c: Int): Int = c and 0xFF

    /** Same colour with a new alpha (0-255). */
    fun withAlpha(c: Int, alpha: Int): Int = (c and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)

    /** HSV to ARGB. hue in degrees (wraps), sat and value in 0..1. */
    fun hsvToArgb(hue: Float, sat: Float, value: Float, alpha: Int = 0xFF): Int {
        val h = ((hue % 360f) + 360f) % 360f
        val s = sat.coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)
        val chroma = v * s
        val hp = h / 60f
        val x = chroma * (1f - abs(hp % 2f - 1f))
        val r1: Float
        val g1: Float
        val b1: Float
        when {
            hp < 1f -> { r1 = chroma; g1 = x; b1 = 0f }
            hp < 2f -> { r1 = x; g1 = chroma; b1 = 0f }
            hp < 3f -> { r1 = 0f; g1 = chroma; b1 = x }
            hp < 4f -> { r1 = 0f; g1 = x; b1 = chroma }
            hp < 5f -> { r1 = x; g1 = 0f; b1 = chroma }
            else -> { r1 = chroma; g1 = 0f; b1 = x }
        }
        val m = v - chroma
        return argb(
            alpha,
            ((r1 + m) * 255f).roundToInt(),
            ((g1 + m) * 255f).roundToInt(),
            ((b1 + m) * 255f).roundToInt()
        )
    }

    /** ARGB to [hue (0..360), saturation (0..1), value (0..1)]. */
    fun argbToHsv(c: Int): FloatArray {
        val r = red(c) / 255f
        val g = green(c) / 255f
        val b = blue(c) / 255f
        val mx = max(r, max(g, b))
        val mn = min(r, min(g, b))
        val d = mx - mn
        var h = when {
            d == 0f -> 0f
            mx == r -> 60f * (((g - b) / d) % 6f)
            mx == g -> 60f * ((b - r) / d + 2f)
            else -> 60f * ((r - g) / d + 4f)
        }
        if (h < 0f) h += 360f
        val s = if (mx == 0f) 0f else d / mx
        return floatArrayOf(h, s, mx)
    }

    fun hueOf(c: Int): Float = argbToHsv(c)[0]

    /**
     * Sets the hue of a colour for the hue slider. Keeps alpha. Greys and very dark
     * colours get a usable saturation and brightness, so the slider always shows a change.
     */
    fun setHue(c: Int, hue: Float): Int {
        val hsv = argbToHsv(c)
        val s = if (hsv[1] < 0.2f) 0.7f else hsv[1]
        val v = if (hsv[2] < 0.25f) 0.9f else hsv[2]
        return hsvToArgb(hue, s, v, alpha(c))
    }

    /** Rotates the hue by a number of degrees (used for "add a third colour"). */
    fun rotateHue(c: Int, degrees: Float): Int = setHue(c, hueOf(c) + degrees)

    /** WCAG relative luminance, 0 (black) to 1 (white). */
    fun luminance(c: Int): Double {
        fun lin(v: Int): Double {
            val x = v / 255.0
            return if (x <= 0.03928) x / 12.92 else ((x + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * lin(red(c)) + 0.7152 * lin(green(c)) + 0.0722 * lin(blue(c))
    }

    /** WCAG contrast ratio between two colours, from 1.0 to 21.0. */
    fun contrastRatio(a: Int, b: Int): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    /** White or black, whichever reads better on this background. */
    fun bestTextColour(background: Int): Int =
        if (contrastRatio(WHITE, background) >= contrastRatio(BLACK, background)) WHITE else BLACK

    /** Straight channel mix. t = 0 gives a, t = 1 gives b. */
    fun mix(a: Int, b: Int, t: Float): Int {
        val k = t.coerceIn(0f, 1f)
        fun ch(x: Int, y: Int): Int = (x + (y - x) * k).roundToInt()
        return argb(
            ch(alpha(a), alpha(b)),
            ch(red(a), red(b)),
            ch(green(a), green(b)),
            ch(blue(a), blue(b))
        )
    }

    /** "AARRGGBB" upper case. */
    fun toHex(c: Int): String = "%08X".format(c)

    /** Accepts RRGGBB (opaque) or AARRGGBB, with optional #. Returns null if invalid. */
    fun fromHex(text: String): Int? {
        val t = text.trim().removePrefix("#")
        if (!HEX.matches(t)) return null
        return when (t.length) {
            6 -> (0xFF000000L or t.toLong(16)).toInt()
            8 -> t.toLong(16).toInt()
            else -> null
        }
    }

    private val HEX = Regex("[0-9a-fA-F]+")
}
