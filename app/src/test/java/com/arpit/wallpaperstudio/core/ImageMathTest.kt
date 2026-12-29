package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageMathTest {

    @Test
    fun sampleSizeIsOneWhenPictureIsSmall() {
        assertEquals(1, ImageMath.sampleSize(300, 500, 1080, 1920))
    }

    @Test
    fun sampleSizeShrinksByPowersOfTwo() {
        assertEquals(2, ImageMath.sampleSize(4000, 6000, 1080, 1920))
    }

    @Test
    fun sampleSizeNeverGoesBelowRequestedSize() {
        val sample = ImageMath.sampleSize(3000, 4000, 1000, 1000)
        assertEquals(2, sample)
        assertTrue(3000 / sample >= 1000 && 4000 / sample >= 1000)
    }

    @Test
    fun sampleSizeWithBadSizeIsOne() {
        assertEquals(1, ImageMath.sampleSize(0, 100, 10, 10))
    }

    @Test
    fun centreCropTallPictureKeepsWidth() {
        val box = ImageMath.centreCrop(1000, 2000, 9, 16)
        assertEquals(ImageMath.CropBox(0, 111, 1000, 1777), box)
    }

    @Test
    fun centreCropWidePictureCentresHorizontally() {
        val box = ImageMath.centreCrop(2000, 1000, 9, 16)
        assertEquals(ImageMath.CropBox((2000 - 562) / 2, 0, 562, 1000), box)
    }

    @Test
    fun centreCropMatchingAspectUsesWholePicture() {
        assertEquals(ImageMath.CropBox(0, 0, 900, 1600), ImageMath.centreCrop(900, 1600, 9, 16))
    }
}
