package com.arpit.wallpaperstudio.core

/** Pure size maths for decoding and cropping pictures. */
object ImageMath {

    /** A rectangle inside a picture. */
    data class CropBox(val left: Int, val top: Int, val width: Int, val height: Int)

    /**
     * The largest power-of-two shrink that still leaves the picture at least as big as the
     * requested size in both directions. Decoding at this size keeps memory low and quality good.
     */
    fun sampleSize(srcWidth: Int, srcHeight: Int, reqWidth: Int, reqHeight: Int): Int {
        if (srcWidth <= 0 || srcHeight <= 0 || reqWidth <= 0 || reqHeight <= 0) return 1
        var sample = 1
        while (srcWidth / (sample * 2) >= reqWidth && srcHeight / (sample * 2) >= reqHeight) {
            sample *= 2
        }
        return sample
    }

    /** The largest centred box with the target's aspect ratio that fits inside the picture. */
    fun centreCrop(srcWidth: Int, srcHeight: Int, dstWidth: Int, dstHeight: Int): CropBox {
        require(srcWidth > 0 && srcHeight > 0 && dstWidth > 0 && dstHeight > 0) { "Sizes must be positive" }
        val srcIsWider = srcWidth.toLong() * dstHeight > srcHeight.toLong() * dstWidth
        return if (srcIsWider) {
            val width = (srcHeight.toLong() * dstWidth / dstHeight).toInt().coerceIn(1, srcWidth)
            CropBox((srcWidth - width) / 2, 0, width, srcHeight)
        } else {
            val height = (srcWidth.toLong() * dstHeight / dstWidth).toInt().coerceIn(1, srcHeight)
            CropBox(0, (srcHeight - height) / 2, srcWidth, height)
        }
    }
}
