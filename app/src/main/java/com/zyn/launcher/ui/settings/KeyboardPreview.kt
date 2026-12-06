package com.zyn.launcher.ui.settings

import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyn.launcher.R
import com.zyn.launcher.keyboard.KeyboardText
import com.zyn.launcher.keyboard.LocalKeyboardLearning
import com.zyn.launcher.ui.theme.KeyboardTokens
import com.zyn.launcher.ui.theme.ZynKeyboard

/**
 * A working copy of the keyboard on the settings page: the same artwork as the live one, so
 * the user can try the keys before switching to it.
 *
 * The text is typed into the field above the keys, the way it would be typed into any app.
 */
@Composable
fun KeyboardPreviewCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val palette = remember(dark) { KeyboardTokens.palette(dark) }
    var typed by remember { mutableStateOf("") }
    val suggestions = remember(typed) { LocalKeyboardLearning.suggestions(context, typed) }
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier
            .fillMaxWidth()
            .shadow(14.dp, shape)
            .clip(shape)
            .background(palette.panel),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 10.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(KeyboardTokens.FieldRadius))
                .background(if (dark) Color(0xFF1C1C1E) else Color.White)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (typed.isEmpty()) {
                Text(
                    text = stringResource(R.string.keyboard_preview_field),
                    color = palette.subtleInk,
                    fontSize = 14.sp,
                )
            } else {
                Text(
                    text = typed,
                    color = palette.ink,
                    fontSize = 15.sp,
                    maxLines = 1,
                )
            }
        }
        ZynKeyboard(
            suggestions = suggestions,
            onSuggestion = { word -> typed = KeyboardText.applySuggestion(typed, word) },
            onText = { text -> typed = KeyboardText.insert(typed, text) },
            onDelete = { typed = KeyboardText.deleteLast(typed) },
            onEnter = { typed = "" },
            onSwitchKeyboard = {
                context.getSystemService(InputMethodManager::class.java).showInputMethodPicker()
            },
            aiEnabled = false,
        )
    }
}
