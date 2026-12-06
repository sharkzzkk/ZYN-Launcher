package com.zyn.launcher.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The layout of the keyboard is plain data; these tests keep the layers in the iOS order. */
class KeyboardLayoutTest {
    @Test
    fun theLetterLayerKeepsTheQwertyOrder() {
        val rows = KeyboardLayout.rows(KeyboardLayer.Letters)
        assertEquals(listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"), rows[0])
        assertEquals(listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"), rows[1])
        assertEquals(listOf("z", "x", "c", "v", "b", "n", "m"), rows[2])
    }

    @Test
    fun everyLayerHasThreeRows() {
        KeyboardLayer.values().forEach { layer ->
            assertEquals(3, KeyboardLayout.rows(layer).size)
        }
    }

    @Test
    fun theNumberAndSymbolLayersShareThePunctuationRow() {
        assertEquals(KeyboardLayout.punctuation, KeyboardLayout.rows(KeyboardLayer.Numbers)[2])
        assertEquals(KeyboardLayout.punctuation, KeyboardLayout.rows(KeyboardLayer.Symbols)[2])
    }

    @Test
    fun onlyTheLetterLayerHasTheShiftKey() {
        assertTrue(KeyboardLayout.hasShift(KeyboardLayer.Letters))
        assertFalse(KeyboardLayout.hasShift(KeyboardLayer.Numbers))
        assertFalse(KeyboardLayout.hasShift(KeyboardLayer.Symbols))
    }

    @Test
    fun theBottomLeftKeyWalksThroughTheLayers() {
        assertEquals(KeyboardLayer.Numbers, KeyboardLayout.nextLayer(KeyboardLayer.Letters))
        assertEquals(KeyboardLayer.Symbols, KeyboardLayout.nextLayer(KeyboardLayer.Numbers))
        assertEquals(KeyboardLayer.Numbers, KeyboardLayout.nextLayer(KeyboardLayer.Symbols))
        assertEquals(KeyboardLayer.Letters, KeyboardLayout.previousLayer(KeyboardLayer.Letters))
        assertEquals(KeyboardLayer.Letters, KeyboardLayout.previousLayer(KeyboardLayer.Numbers))
        assertEquals(KeyboardLayer.Numbers, KeyboardLayout.previousLayer(KeyboardLayer.Symbols))
    }

    @Test
    fun aCharacterIsNeverTwiceInTheSameRow() {
        KeyboardLayer.values().forEach { layer ->
            KeyboardLayout.rows(layer).forEach { row ->
                assertEquals(row.size, row.toSet().size)
            }
        }
    }
}
