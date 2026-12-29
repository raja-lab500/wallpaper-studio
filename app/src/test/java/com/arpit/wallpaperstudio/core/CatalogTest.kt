package com.arpit.wallpaperstudio.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {

    @Test
    fun thereAreThirtyBuiltIns() {
        assertEquals(30, Catalog.builtIns.size)
    }

    @Test
    fun eachCategoryHasSixBuiltIns() {
        for (category in Category.values().filter { it != Category.ALL }) {
            assertEquals(category.name, 6, Catalog.builtIns.count { it.category == category })
        }
    }

    @Test
    fun builtInNamesAreUnique() {
        assertEquals(Catalog.builtIns.size, Catalog.builtIns.map { it.name }.toSet().size)
    }

    @Test
    fun builtInsAreGradientsWithTwoOrThreeColours() {
        for (b in Catalog.builtIns) {
            assertEquals(b.name, WallpaperStyle.GRADIENT, b.spec.style)
            assertTrue(b.name, b.spec.colors.size in 2..3)
        }
    }

    @Test
    fun gradientsForFiltersByCategory() {
        assertEquals(30, Catalog.gradientsFor(Category.ALL).size)
        val dark = Catalog.gradientsFor(Category.DARK)
        assertEquals(6, dark.size)
        assertTrue(dark.all { it.category == Category.DARK })
    }

    @Test
    fun thereAreEightPalettesOfTwoOrThreeColours() {
        assertEquals(8, Catalog.palettes.size)
        for (p in Catalog.palettes) {
            assertTrue(p.name, p.colors.size in 2..3)
        }
    }

    @Test
    fun swatchesAreOpaqueAndNonEmpty() {
        assertEquals(18, Catalog.swatches.size)
        assertTrue(Catalog.swatches.all { ColorMath.alpha(it) == 0xFF })
    }

    @Test
    fun everyBuiltInColourHasReadableText() {
        for (b in Catalog.builtIns) {
            for (c in b.spec.colors) {
                val text = ColorMath.bestTextColour(c)
                assertTrue(b.name, ColorMath.contrastRatio(c, text) >= 4.5)
            }
        }
    }

    @Test
    fun patternStartersCoverEveryPatternStyle() {
        val starters = Catalog.patternStarters()
        assertEquals(WallpaperStyle.PATTERNS.size, starters.size)
        assertEquals(WallpaperStyle.PATTERNS.toSet(), starters.map { it.style }.toSet())
    }

    @Test
    fun defaultDraftIsMeshFromFirstPalette() {
        val draft = Catalog.defaultDraft()
        assertEquals(WallpaperStyle.MESH, draft.style)
        assertEquals(Catalog.palettes[0].colors, draft.colors)
        assertEquals(42L, draft.seed)
    }

    @Test
    fun nameForFindsBuiltInsOnly() {
        val first = Catalog.builtIns[0]
        assertEquals(first.name, Catalog.nameFor(first.spec))
        assertNull(Catalog.nameFor(Catalog.defaultDraft().copy(seed = 999L)))
    }

    @Test
    fun builtInsSurviveTextRoundTrip() {
        for (b in Catalog.builtIns) {
            assertEquals(b.spec, WallpaperSpec.decode(b.spec.encode()))
        }
    }
}
