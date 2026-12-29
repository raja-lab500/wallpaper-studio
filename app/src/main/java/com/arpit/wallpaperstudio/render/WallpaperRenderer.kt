package com.arpit.wallpaperstudio.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import com.arpit.wallpaperstudio.core.ColorMath
import com.arpit.wallpaperstudio.core.WallpaperSpec
import com.arpit.wallpaperstudio.core.WallpaperStyle
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Draws a WallpaperSpec into a bitmap. The same spec always gives the same picture.
 * Sizes are scaled from a 2400 px reference, so a thumbnail and a full-screen render
 * show the same composition.
 */
object WallpaperRenderer {

    private const val REFERENCE = 2400f
    private const val TAU = 6.2831855f

    fun render(spec: WallpaperSpec, width: Int, height: Int): Bitmap {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val scale = max(w, h) / REFERENCE
        val rnd = Random(spec.seed)
        val colors = spec.colors
        when (spec.style) {
            WallpaperStyle.GRADIENT -> drawGradient(canvas, colors, w, h)
            WallpaperStyle.MESH -> drawMesh(canvas, colors, w, h, rnd)
            WallpaperStyle.WAVES -> drawWaves(canvas, colors, w, h, scale, rnd)
            WallpaperStyle.GEOMETRIC -> drawGeometric(canvas, colors, w, h, scale, rnd)
            WallpaperStyle.STARS -> drawStars(canvas, colors, w, h, scale, rnd)
            WallpaperStyle.BOKEH -> drawBokeh(canvas, colors, w, h, scale, rnd)
            WallpaperStyle.STRIPES -> drawStripes(canvas, colors, w, h, scale, rnd)
        }
        return bitmap
    }

    private fun paint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun drawGradient(c: Canvas, colors: List<Int>, w: Int, h: Int) {
        val p = paint()
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(), colors.toIntArray(), null, Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
    }

    private fun drawMesh(c: Canvas, colors: List<Int>, w: Int, h: Int, rnd: Random) {
        drawGradient(c, colors, w, h)
        val diag = max(w, h).toFloat()
        val p = paint()
        repeat(6) { i ->
            val cx = rnd.nextFloat() * w
            val cy = rnd.nextFloat() * h
            val radius = diag * (0.35f + rnd.nextFloat() * 0.45f)
            val col = colors[i % colors.size]
            p.shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(ColorMath.withAlpha(col, 210), ColorMath.withAlpha(col, 0)),
                null, Shader.TileMode.CLAMP
            )
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        }
    }

    private fun drawWaves(c: Canvas, colors: List<Int>, w: Int, h: Int, scale: Float, rnd: Random) {
        drawGradient(c, colors, w, h)
        val fw = w.toFloat()
        val fh = h.toFloat()
        val p = paint()
        val layers = 9 + rnd.nextInt(5)
        for (i in 0 until layers) {
            val baseY = fh * (i + 0.5f) / layers + (rnd.nextFloat() - 0.5f) * fh / layers
            val amp = (40f + rnd.nextFloat() * 140f) * scale
            val wavelength = fw * (0.6f + rnd.nextFloat() * 1.2f)
            val phase = rnd.nextFloat() * TAU
            val path = Path()
            path.moveTo(0f, fh)
            val steps = 48
            for (k in 0..steps) {
                val x = fw * k / steps
                path.lineTo(x, baseY + amp * sin(TAU * x / wavelength + phase))
            }
            path.lineTo(fw, fh)
            path.close()
            p.color = ColorMath.withAlpha(colors[i % colors.size], 110 + rnd.nextInt(110))
            c.drawPath(path, p)
        }
    }

    private fun drawGeometric(c: Canvas, colors: List<Int>, w: Int, h: Int, scale: Float, rnd: Random) {
        c.drawColor(colors[0])
        val p = paint()
        val cell = 230f * scale.coerceAtLeast(0.2f)
        val nx = (w / cell).toInt() + 3
        val ny = (h / cell).toInt() + 3
        val jx = Array(ny) { FloatArray(nx) { (rnd.nextFloat() - 0.5f) * cell * 0.5f } }
        val jy = Array(ny) { FloatArray(nx) { (rnd.nextFloat() - 0.5f) * cell * 0.5f } }
        fun px(i: Int, j: Int): Float = (i - 1) * cell + jx[j][i]
        fun py(i: Int, j: Int): Float = (j - 1) * cell + jy[j][i]
        for (j in 0 until ny - 1) {
            for (i in 0 until nx - 1) {
                drawTriangle(
                    c, p, colors, rnd,
                    px(i, j), py(i, j),
                    px(i + 1, j), py(i + 1, j),
                    px(i, j + 1), py(i, j + 1)
                )
                drawTriangle(
                    c, p, colors, rnd,
                    px(i + 1, j), py(i + 1, j),
                    px(i + 1, j + 1), py(i + 1, j + 1),
                    px(i, j + 1), py(i, j + 1)
                )
            }
        }
    }

    private fun drawTriangle(
        c: Canvas, p: Paint, colors: List<Int>, rnd: Random,
        ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float,
    ) {
        val path = Path()
        path.moveTo(ax, ay)
        path.lineTo(bx, by)
        path.lineTo(cx, cy)
        path.close()
        val base = colors[rnd.nextInt(colors.size)]
        val tinted = ColorMath.mix(colors[0], base, 0.35f + rnd.nextFloat() * 0.6f)
        p.color = ColorMath.withAlpha(tinted, 190 + rnd.nextInt(65))
        c.drawPath(path, p)
    }

    private fun drawStars(c: Canvas, colors: List<Int>, w: Int, h: Int, scale: Float, rnd: Random) {
        drawGradient(c, colors, w, h)
        val fw = w.toFloat()
        val fh = h.toFloat()
        val glow = colors.last()
        val p = paint()
        repeat(3) {
            val cx = rnd.nextFloat() * fw
            val cy = rnd.nextFloat() * fh
            val radius = max(fw, fh) * (0.25f + rnd.nextFloat() * 0.25f)
            p.shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(ColorMath.withAlpha(glow, 110), ColorMath.withAlpha(glow, 0)),
                null, Shader.TileMode.CLAMP
            )
            c.drawRect(0f, 0f, fw, fh, p)
        }
        p.shader = null
        val count = 220 + rnd.nextInt(140)
        repeat(count) {
            val x = rnd.nextFloat() * fw
            val y = rnd.nextFloat() * fh
            val r = (0.6f + rnd.nextFloat() * rnd.nextFloat() * 3.2f) * scale
            val star = ColorMath.mix(ColorMath.WHITE, glow, 0.25f * rnd.nextFloat())
            p.color = ColorMath.withAlpha(star, 120 + rnd.nextInt(136))
            c.drawCircle(x, y, r, p)
        }
    }

    private fun drawBokeh(c: Canvas, colors: List<Int>, w: Int, h: Int, scale: Float, rnd: Random) {
        drawGradient(c, colors, w, h)
        val fw = w.toFloat()
        val fh = h.toFloat()
        val p = paint()
        repeat(45 + rnd.nextInt(30)) {
            val cx = rnd.nextFloat() * fw
            val cy = rnd.nextFloat() * fh
            val r = (30f + rnd.nextFloat() * 220f) * scale
            val col = colors[rnd.nextInt(colors.size)]
            p.shader = RadialGradient(
                cx, cy, r,
                intArrayOf(
                    ColorMath.withAlpha(col, 170),
                    ColorMath.withAlpha(col, 120),
                    ColorMath.withAlpha(col, 0)
                ),
                floatArrayOf(0f, 0.75f, 1f),
                Shader.TileMode.CLAMP
            )
            c.drawCircle(cx, cy, r, p)
        }
    }

    private fun drawStripes(c: Canvas, colors: List<Int>, w: Int, h: Int, scale: Float, rnd: Random) {
        c.drawColor(colors[0])
        val cx = w / 2f
        val cy = h / 2f
        val diag = sqrt(w.toFloat() * w + h.toFloat() * h)
        val angle = 15f + rnd.nextFloat() * 55f
        val p = paint()
        c.save()
        c.rotate(angle, cx, cy)
        var x = cx - diag
        var i = 0
        while (x < cx + diag) {
            val band = (40f + rnd.nextFloat() * 180f) * scale
            if (rnd.nextFloat() < 0.65f) {
                p.color = ColorMath.withAlpha(colors[i % colors.size], 200)
                c.drawRect(x, cy - diag, x + band, cy + diag, p)
            }
            x += band + (12f + rnd.nextFloat() * 70f) * scale
            i++
        }
        c.restore()
    }
}
