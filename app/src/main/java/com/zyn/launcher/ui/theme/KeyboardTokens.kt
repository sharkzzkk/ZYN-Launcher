package com.zyn.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The colours, the proportions and the small timings of the iOS keyboard.
 *
 * The palette is the one of the iPhone keyboard in both appearances, so the keyboard of ZYN
 * sits next to the system one without looking foreign.
 */
object KeyboardTokens {
    /** Panel behind the keys. */
    val LightPanel = Color(0xFFD1D3D9)
    /** Letter and number keys. */
    val LightKey = Color(0xFFFFFFFF)
    /** Keys that do something else: shift, backspace, 123, return. */
    val LightActionKey = Color(0xFFADB3BC)
    /** Letters on the keys. */
    val LightInk = Color(0xFF1C1C1E)
    /** The hairline under a key that lifts it off the panel. */
    val LightKeyEdge = Color(0xFF9EA3AC)
    /** Text that is not a key label, like the suggestions. */
    val LightSubtleInk = Color(0xFF6E7178)

    val DarkPanel = Color(0xFF2C2C2E)
    val DarkKey = Color(0xFF636366)
    val DarkActionKey = Color(0xFF48484A)
    val DarkInk = Color(0xFFFFFFFF)
    val DarkKeyEdge = Color(0xFF3A3A3C)
    val DarkSubtleInk = Color(0xFFB4B4B8)

    /** Corner radius of a key. */
    val KeyRadius = 6.dp
    /** Corner radius of the panel where it meets the app. */
    val PanelRadius = 14.dp
    /** Space between two keys, across and down. */
    val KeyGap = 6.dp
    /** Height of a row of keys. */
    val KeyHeight = 42.dp
    /** Height of the bar with the suggestions. */
    val BarHeight = 34.dp
    /** Corner radius of the field above the keyboard in the settings preview. */
    val FieldRadius = 10.dp

    /** Size of a letter. */
    val LetterSize = 22.sp
    /** Size of a symbol. */
    val SymbolSize = 19.sp
    /** Size of the text in the bar with the suggestions. */
    val SuggestionSize = 15.sp
    /** Size of the labels that are not letters, like "123" or "space". */
    val LabelSize = 15.sp

    /** Purple of the AI button. */
    val Ai = Color(0xFF7C6AFF)

    /** How long two taps in a row count as one double tap. */
    const val DoubleTapWindowMs = 400L
    /** Delay between two deletions while the backspace key is held down. */
    const val DeleteRepeatMs = 60L

    /** The colours of one appearance of the keyboard. */
    data class Palette(
        /** Panel behind the keys. */
        val panel: Color,
        /** Letter and number keys. */
        val key: Color,
        /** Keys that do something else. */
        val actionKey: Color,
        /** Letters on the keys. */
        val ink: Color,
        /** Text that is not a key label. */
        val subtleInk: Color,
        /** The hairline under a key. */
        val keyEdge: Color,
        /** The veil drawn over a key while it is held. */
        val press: Color,
    )

    /** The palette of the keyboard in the given appearance. */
    fun palette(dark: Boolean): Palette = if (dark) {
        Palette(
            panel = DarkPanel,
            key = DarkKey,
            actionKey = DarkActionKey,
            ink = DarkInk,
            subtleInk = DarkSubtleInk,
            keyEdge = DarkKeyEdge,
            press = Color.White.copy(alpha = 0.16f),
        )
    } else {
        Palette(
            panel = LightPanel,
            key = LightKey,
            actionKey = LightActionKey,
            ink = LightInk,
            subtleInk = LightSubtleInk,
            keyEdge = LightKeyEdge,
            press = Color.Black.copy(alpha = 0.12f),
        )
    }
}
