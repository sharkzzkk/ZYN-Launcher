package com.zyn.launcher.ui.theme

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyn.launcher.keyboard.KeyboardLayer
import com.zyn.launcher.keyboard.KeyboardLayout

/**
 * The keyboard of ZYN, drawn like the iPhone one.
 *
 * The same artwork is used by the live keyboard and by the preview in the settings, so what
 * the user sees there is what they get on the phone.
 *
 * @param suggestions words offered above the keys; tapping one replaces the word being typed.
 * @param sessionId grows with every new field; the keyboard starts fresh for it.
 * @param dark the appearance of the keyboard; by default the one of the device.
 */
@Composable
fun ZynKeyboard(
    modifier: Modifier = Modifier,
    suggestions: List<String> = emptyList(),
    onSuggestion: (String) -> Unit = {},
    onText: (String) -> Unit = {},
    onDelete: () -> Unit = {},
    onEnter: () -> Unit = {},
    onSwitchKeyboard: () -> Unit,
    interactive: Boolean = true,
    aiEnabled: Boolean = false,
    aiLoading: Boolean = false,
    onRequestAi: () -> Unit = {},
    sessionId: Int = 0,
    dark: Boolean = isSystemInDarkTheme(),
) {
    val palette = remember(dark) { KeyboardTokens.palette(dark) }
    var layer by remember(sessionId) { mutableStateOf(KeyboardLayer.Letters) }
    var shift by remember(sessionId) { mutableStateOf(ShiftState.On) }
    var lastShiftTap by remember { mutableLongStateOf(0L) }
    var lastSpaceTap by remember { mutableLongStateOf(0L) }

    val emit: (String) -> Unit = { label ->
        val letter = layer == KeyboardLayer.Letters && label.length == 1 && label[0].isLetter()
        if (letter) {
            onText(if (shift == ShiftState.Off) label else label.uppercase())
            if (shift != ShiftState.CapsLock) shift = ShiftState.Off
        } else {
            onText(label)
            // The iPhone starts a new sentence after a space or a full stop.
            if (shift == ShiftState.Off && (label == " " || label == ".")) shift = ShiftState.On
        }
    }
    val onShift: () -> Unit = {
        val now = SystemClock.uptimeMillis()
        val doubleTap = now - lastShiftTap < KeyboardTokens.DoubleTapWindowMs
        lastShiftTap = if (doubleTap) 0L else now
        shift = when {
            doubleTap -> ShiftState.CapsLock
            shift == ShiftState.CapsLock -> ShiftState.Off
            shift == ShiftState.On -> ShiftState.Off
            else -> ShiftState.On
        }
    }
    val onSpace: () -> Unit = {
        val now = SystemClock.uptimeMillis()
        if (now - lastSpaceTap < KeyboardTokens.DoubleTapWindowMs) {
            lastSpaceTap = 0L
            emit(".")
        } else {
            lastSpaceTap = now
            emit(" ")
        }
    }

    Column(
        modifier
            .fillMaxWidth()
            .background(
                palette.panel,
                RoundedCornerShape(topStart = KeyboardTokens.PanelRadius, topEnd = KeyboardTokens.PanelRadius),
            )
            .padding(horizontal = 3.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(KeyboardTokens.KeyGap),
    ) {
        SuggestionBar(
            palette = palette,
            suggestions = suggestions,
            interactive = interactive,
            aiEnabled = aiEnabled,
            aiLoading = aiLoading,
            onSuggestion = onSuggestion,
            onRequestAi = onRequestAi,
        )
        if (layer == KeyboardLayer.Letters) {
            CharacterRow(KeyboardLayout.letterTop, palette, emit)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyboardTokens.KeyGap)) {
                Spacer(Modifier.weight(0.5f))
                KeyboardLayout.letterMiddle.forEach { label ->
                    KeyboardKey(label, Modifier.weight(1f), palette) { emit(label) }
                }
                Spacer(Modifier.weight(0.5f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyboardTokens.KeyGap)) {
                KeyboardKey(
                    label = "shift",
                    modifier = Modifier.weight(1.4f),
                    palette = palette,
                    action = true,
                    icon = if (shift == ShiftState.CapsLock) Icons.Rounded.KeyboardCapslock else Icons.Rounded.KeyboardArrowUp,
                    iconTint = palette.ink.copy(alpha = if (shift == ShiftState.Off) 0.55f else 1f),
                ) { onShift() }
                KeyboardLayout.letterBottom.forEach { label ->
                    KeyboardKey(label, Modifier.weight(1f), palette) { emit(label) }
                }
                BackspaceKey(Modifier.weight(1.4f), palette, onDelete)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyboardTokens.KeyGap)) {
                KeyboardKey("123", Modifier.weight(1.4f), palette, action = true, fontSize = KeyboardTokens.LabelSize) {
                    layer = KeyboardLayer.Numbers
                    shift = ShiftState.Off
                }
                KeyboardKey("globe", Modifier.weight(0.9f), palette, action = true, icon = Icons.Rounded.Language) { onSwitchKeyboard() }
                KeyboardKey("emoji", Modifier.weight(0.9f), palette, action = true, icon = Icons.Rounded.EmojiEmotions) { onText("🙂") }
                KeyboardKey("space", Modifier.weight(4.5f), palette, fontSize = KeyboardTokens.LabelSize) { onSpace() }
                KeyboardKey(".", Modifier.weight(0.9f), palette) { emit(".") }
                KeyboardKey("return", Modifier.weight(1.4f), palette, action = true, icon = Icons.Rounded.KeyboardReturn) { onEnter() }
            }
        } else {
            val rows = KeyboardLayout.rows(layer)
            CharacterRow(rows[0], palette, emit)
            CharacterRow(rows[1], palette, emit)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyboardTokens.KeyGap)) {
                KeyboardKey("#+=", Modifier.weight(1.4f), palette, action = true, fontSize = KeyboardTokens.LabelSize) {
                    layer = KeyboardLayout.nextLayer(layer)
                }
                KeyboardLayout.punctuation.forEach { label ->
                    KeyboardKey(label, Modifier.weight(1f), palette) { emit(label) }
                }
                BackspaceKey(Modifier.weight(1.4f), palette, onDelete)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyboardTokens.KeyGap)) {
                KeyboardKey("ABC", Modifier.weight(1.4f), palette, action = true, fontSize = KeyboardTokens.LabelSize) {
                    layer = KeyboardLayout.previousLayer(layer)
                    shift = ShiftState.Off
                }
                KeyboardKey("globe", Modifier.weight(0.9f), palette, action = true, icon = Icons.Rounded.Language) { onSwitchKeyboard() }
                KeyboardKey("space", Modifier.weight(5.2f), palette, fontSize = KeyboardTokens.LabelSize) { onSpace() }
                KeyboardKey("return", Modifier.weight(1.4f), palette, action = true, icon = Icons.Rounded.KeyboardReturn) { onEnter() }
            }
        }
    }
}

/** A row of character keys, all of the same width. */
@Composable
private fun CharacterRow(labels: List<String>, palette: KeyboardTokens.Palette, onKey: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyboardTokens.KeyGap)) {
        labels.forEach { label ->
            KeyboardKey(label, Modifier.weight(1f), palette) { onKey(label) }
        }
    }
}

/**
 * The bar above the keys: the AI button on the left and the three suggestions, each in its
 * own slot.
 */
@Composable
private fun SuggestionBar(
    palette: KeyboardTokens.Palette,
    suggestions: List<String>,
    interactive: Boolean,
    aiEnabled: Boolean,
    aiLoading: Boolean,
    onSuggestion: (String) -> Unit,
    onRequestAi: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(KeyboardTokens.BarHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(KeyboardTokens.BarHeight)
                .clickable(enabled = interactive && aiEnabled && !aiLoading, onClick = onRequestAi),
            contentAlignment = Alignment.Center,
        ) {
            when {
                aiLoading -> CircularProgressIndicator(
                    modifier = Modifier.size(15.dp),
                    color = KeyboardTokens.Ai,
                    strokeWidth = 2.dp,
                )
                aiEnabled -> Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = KeyboardTokens.Ai,
                    modifier = Modifier.size(19.dp),
                )
                else -> Text("ZYN", color = palette.subtleInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        repeat(3) { index ->
            if (index > 0) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(palette.subtleInk.copy(alpha = 0.16f)),
                )
            }
            val candidate = suggestions.getOrNull(index)
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(enabled = interactive && candidate != null) { candidate?.let(onSuggestion) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = candidate.orEmpty(),
                    color = palette.ink,
                    fontSize = KeyboardTokens.SuggestionSize,
                    maxLines = 1,
                )
            }
        }
    }
}

/** The three states of the shift key: off, on for the next letter, and locked. */
private enum class ShiftState { Off, On, CapsLock }
