package com.zyn.launcher.ui.icon

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IconPixelsTest {
    private val size = 96
    private val blue = 0xFF1A73E8.toInt()

    @Test
    fun fullBleedSquareTileIsRecognizedForDefaultLegacyDrawing() {
        val pixels = IntArray(size * size) { blue }
        val bounds = opaqueBounds(pixels, size)
        assertEquals(PixelBox(0, 0, size, size), bounds)
        assertTrue(fillsBounds(pixels, size, bounds!!))
    }

    @Test
    fun circularLegacyIconIsNotTreatedAsAFullBleedTile() {
        val pixels = IntArray(size * size) { index ->
            val x = index % size - size / 2 + 0.5f
            val y = index / size - size / 2 + 0.5f
            if (x * x + y * y < (size * 0.45f) * (size * 0.45f)) blue else 0
        }
        val bounds = opaqueBounds(pixels, size)
        assertTrue(bounds != null)
        assertFalse(fillsBounds(pixels, size, bounds!!))
    }

    @Test
    fun transparentLegacyIconHasNoOpaqueBounds() {
        assertNull(opaqueBounds(IntArray(size * size), size))
        assertEquals(0, alpha(0))
        assertEquals(255, alpha(blue))
    }
}
