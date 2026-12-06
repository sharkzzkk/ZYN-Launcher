package com.zyn.launcher.keyboard

/** The three sets of keys of the keyboard, like the iPhone's letters, numbers and symbols. */
enum class KeyboardLayer { Letters, Numbers, Symbols }

/**
 * The characters on every layer of the keyboard, in reading order.
 *
 * Pure data, so the layout can be checked by unit tests and shared by the live keyboard and
 * by the preview in the settings.
 */
object KeyboardLayout {
    /** Top row of the letter layer. */
    val letterTop = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")

    /** Middle row of the letter layer; the iPhone insets it by half a key on both sides. */
    val letterMiddle = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")

    /** Bottom row of the letter layer; the shift and the backspace keys share it. */
    val letterBottom = listOf("z", "x", "c", "v", "b", "n", "m")

    /** Top row of the number layer. */
    val numberTop = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

    /** Middle row of the number layer. */
    val numberMiddle = listOf("-", "/", ";", ":", "(", ")", "$", "&", "@", "\"")

    /** Top row of the symbol layer. */
    val symbolTop = listOf("[", "]", "{", "}", "#", "%", "^", "*", "+", "=")

    /** Middle row of the symbol layer. */
    val symbolMiddle = listOf("_", "\\", "|", "~", "<", ">", "€", "£", "¥", "•")

    /** Punctuation row, shared by the number and the symbol layer. */
    val punctuation = listOf(".", ",", "?", "!", "'")

    /** The three rows of characters of a layer, top to bottom. */
    fun rows(layer: KeyboardLayer): List<List<String>> = when (layer) {
        KeyboardLayer.Letters -> listOf(letterTop, letterMiddle, letterBottom)
        KeyboardLayer.Numbers -> listOf(numberTop, numberMiddle, punctuation)
        KeyboardLayer.Symbols -> listOf(symbolTop, symbolMiddle, punctuation)
    }

    /** Whether the bottom row of a layer carries the letters, and so the shift key. */
    fun hasShift(layer: KeyboardLayer): Boolean = layer == KeyboardLayer.Letters

    /**
     * The layer the key at the bottom left opens: the letters go to the numbers, the numbers
     * and the symbols swap between each other, like on the iPhone.
     */
    fun nextLayer(layer: KeyboardLayer): KeyboardLayer = when (layer) {
        KeyboardLayer.Letters -> KeyboardLayer.Numbers
        KeyboardLayer.Numbers -> KeyboardLayer.Symbols
        KeyboardLayer.Symbols -> KeyboardLayer.Numbers
    }

    /** The layer the key at the bottom left returns to. */
    fun previousLayer(layer: KeyboardLayer): KeyboardLayer = when (layer) {
        KeyboardLayer.Letters -> KeyboardLayer.Letters
        KeyboardLayer.Numbers -> KeyboardLayer.Letters
        KeyboardLayer.Symbols -> KeyboardLayer.Numbers
    }
}