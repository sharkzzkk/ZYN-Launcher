package com.zyn.launcher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * A key of the keyboard: a label or an icon on a tile that floats over the panel.
 *
 * The face of the key is drawn one hairline above a darker edge, the way the iPhone lifts
 * every key off the panel.
 */
@Composable
fun KeyboardKey(
    label: String,
    modifier: Modifier = Modifier,
    palette: KeyboardTokens.Palette,
    action: Boolean = false,
    fontSize: TextUnit = KeyboardTokens.LetterSize,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(KeyboardTokens.KeyRadius)
    Box(
        modifier
            .height(KeyboardTokens.KeyHeight)
            .background(palette.keyEdge, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(KeyboardTokens.KeyHeight - 1.dp)
                .align(Alignment.TopCenter)
                .background(if (action) palette.actionKey else palette.key, shape),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint ?: palette.ink,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Text(
                    text = label,
                    color = palette.ink,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (pressed) Box(Modifier.matchParentSize().background(palette.press))
    }
}

/**
 * The backspace key. It deletes right away and keeps deleting while it is held down, the way
 * the iPhone does.
 */
@Composable
fun BackspaceKey(
    modifier: Modifier = Modifier,
    palette: KeyboardTokens.Palette,
    onDelete: () -> Unit,
) {
    var repeating by remember { mutableStateOf(false) }
    var pressed by remember { mutableStateOf(false) }
    val delete by rememberUpdatedState(onDelete)
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(KeyboardTokens.KeyRadius)

    LaunchedEffect(repeating) {
        if (!repeating) return@LaunchedEffect
        while (repeating) {
            delete()
            delay(KeyboardTokens.DeleteRepeatMs)
        }
    }

    Box(
        modifier
            .height(KeyboardTokens.KeyHeight)
            .background(palette.keyEdge, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    pressed = true
                    haptic.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                    delete()
                    val longPress = viewConfiguration.longPressTimeoutMillis
                    var repeated = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.changedToUpIgnoreConsumed()) break
                            if (!repeated && change.uptimeMillis - down.uptimeMillis >= longPress) {
                                repeated = true
                                repeating = true
                            }
                        }
                    } finally {
                        repeating = false
                        pressed = false
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(KeyboardTokens.KeyHeight - 1.dp)
                .align(Alignment.TopCenter)
                .background(palette.actionKey, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Backspace,
                contentDescription = "delete",
                tint = palette.ink,
                modifier = Modifier.size(22.dp),
            )
        }
        if (pressed) Box(Modifier.matchParentSize().background(palette.press))
    }
}
